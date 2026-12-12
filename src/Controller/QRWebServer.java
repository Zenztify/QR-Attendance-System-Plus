package Controller;

import Model.AttendanceRecord;
import Model.QRCode;
import Model.Student;
import Model.SystemUser;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

import Database.DatabaseConnection;

/**
 * Lightweight embedded HTTP server (JDK built-in) for Sprint 2 real smartphone
 * rotating QR camera scanning with Campus IP + Geolocation anti-proxy checks.
 */
public class QRWebServer {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static HttpServer server;
    private static int activePort = -1;

    public static synchronized int startIfNeeded() throws IOException {
        if (server != null && activePort > 0) {
            return activePort;
        }

        IOException lastError = null;
        for (int port : new int[]{8080, 8081, 8082, 8090}) {
            try {
                HttpServer candidate = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
                candidate.createContext("/scan", QRWebServer::handleScan);
                candidate.createContext("/", QRWebServer::handleRoot);
                candidate.setExecutor(Executors.newCachedThreadPool());
                candidate.start();
                server = candidate;
                activePort = port;
                System.out.println("[QRWebServer] Sprint 2 server listening on http://0.0.0.0:" + activePort + "/scan");
                return activePort;
            } catch (IOException ex) {
                lastError = ex;
            }
        }
        throw new IOException("Could not start local QR web server on ports 8080-8090.", lastError);
    }

    public static int getActivePort() {
        return activePort;
    }

    public static String buildRotatingScanUrl(String hostIp, String sessionID, String token) {
        int port = (activePort > 0) ? activePort : 8080;
        String host = (hostIp != null && !hostIp.trim().isEmpty()) ? hostIp.trim() : getPreferredLanIp();
        return "http://" + host + ":" + port + "/scan?session="
                + urlEncode(sessionID) + "&token=" + urlEncode(token);
    }

    public static List<String> getAvailableLanIps() {
        List<String> preferred = new ArrayList<>();
        List<String> others = new ArrayList<>();

        try {
            Enumeration<NetworkInterface> ifaces = NetworkInterface.getNetworkInterfaces();
            while (ifaces.hasMoreElements()) {
                NetworkInterface iface = ifaces.nextElement();
                if (!iface.isUp() || iface.isLoopback() || iface.isVirtual()) {
                    continue;
                }
                String name = (iface.getDisplayName() + " " + iface.getName()).toLowerCase();
                boolean looksVirtual = name.contains("virtual") || name.contains("vmware")
                        || name.contains("vbox") || name.contains("docker")
                        || name.contains("hyper-v") || name.contains("wsl")
                        || name.contains("vethernet") || name.contains("tailscale");

                Enumeration<InetAddress> addrs = iface.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    InetAddress addr = addrs.nextElement();
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress() && !addr.isLinkLocalAddress()) {
                        String ip = addr.getHostAddress();
                        if (!looksVirtual && (name.contains("wi-fi") || name.contains("wifi")
                                || name.contains("wlan") || name.contains("wireless")
                                || ip.startsWith("192.168.") || ip.startsWith("10."))) {
                            if (!preferred.contains(ip)) {
                                preferred.add(ip);
                            }
                        } else if (!others.contains(ip)) {
                            others.add(ip);
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        List<String> result = new ArrayList<>(preferred);
        for (String ip : others) {
            if (!result.contains(ip)) {
                result.add(ip);
            }
        }
        if (result.isEmpty()) {
            result.add("127.0.0.1");
        }
        return result;
    }

    public static String getPreferredLanIp() {
        return getAvailableLanIps().get(0);
    }

    private static void handleRoot(HttpExchange exchange) throws IOException {
        String html = wrapPage(
                "QR Attendance System",
                "<div class='card'><h1>QR Attendance System</h1>"
                        + "<p class='muted'>Scan the dynamic rotating QR code on your lecturer's screen using your smartphone camera.</p></div>"
        );
        sendHtml(exchange, 200, html);
    }

    private static void handleScan(HttpExchange exchange) throws IOException {
        try {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                handleScanPost(exchange);
            } else {
                handleScanGet(exchange);
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendHtml(exchange, 500, wrapPage(
                    "Server Error",
                    "<div class='card error'><h2>System Error</h2><p>" + escapeHtml(e.getMessage()) + "</p></div>"
            ));
        }
    }

    private static void handleScanGet(HttpExchange exchange) throws IOException {
        Map<String, String> query = parseForm(exchange.getRequestURI().getRawQuery());
        String sessionID = query.getOrDefault("session", "");
        String token = query.getOrDefault("token", "");
        String remoteIp = extractClientIp(exchange);

        QRCode qr = findQrByToken(sessionID, token);
        boolean expiredOrInvalid = (qr == null)
                || !qr.isActive()
                || (qr.getExpiryDateandTime() != null && LocalDateTime.now().isAfter(qr.getExpiryDateandTime()));

        String statusBadge;
        if (qr == null) {
            statusBadge = "<div class='badge bad'>Invalid QR Token</div>";
        } else if (expiredOrInvalid) {
            statusBadge = "<div class='badge bad'>EXPIRED / ROTATED TOKEN — Screenshot Proxy Blocked!</div>";
        } else {
            String exp = (qr.getExpiryDateandTime() != null) ? qr.getExpiryDateandTime().format(TIME_FMT) : "Active";
            statusBadge = "<div class='badge ok'>Active Rotating Token — Valid until " + escapeHtml(exp) + "</div>";
        }

        StringBuilder body = new StringBuilder();
        body.append("<div class='card'>");
        body.append("<h1>UPM QR Attendance</h1>");
        body.append("<p class='sub'>SSW/SWE4201 — Sprint 2 Anti-Proxy Mobile Check-In</p>");
        body.append(statusBadge);
        body.append("<div class='meta'>")
                .append("<div><b>Session ID:</b> ").append(escapeHtml(sessionID)).append("</div>")
                .append("<div><b>QR Token:</b> ").append(escapeHtml(token)).append("</div>")
                .append("<div><b>Detected Phone IP:</b> ").append(escapeHtml(remoteIp)).append("</div>")
                .append("</div>");

        if (expiredOrInvalid) {
            body.append("<p class='err-text'>This QR code has expired or rotated. Scan the live QR code currently displayed in the lecture hall.</p>");
        } else {
            body.append("<form method='POST' action='/scan'>")
                    .append("<input type='hidden' name='session' value='").append(escapeHtml(sessionID)).append("'/>")
                    .append("<input type='hidden' name='token' value='").append(escapeHtml(token)).append("'/>")
                    .append("<label for='username'>Student Username (or Email)</label>")
                    .append("<input id='username' name='username' type='text' placeholder='e.g. ameer, zen, aisha, hongpu, fansen' required autocomplete='username'/>")
                    .append("<label for='password'>Password</label>")
                    .append("<input id='password' name='password' type='password' placeholder='Enter password' required autocomplete='current-password'/>")
                    .append("<label for='preset'>Location Verification (GPS)</label>")
                    .append("<select id='preset' onchange='applyPreset(this.value)'>")
                    .append("<option value='hall'>Inside FSKTM Lecture Hall (UPM Campus - Valid)</option>")
                    .append("<option value='offcampus'>Off-Campus Hostel (~2.7 km away - Blocked)</option>")
                    .append("</select>")
                    .append("<input type='hidden' id='lat' name='lat' value='2.999950'/>")
                    .append("<input type='hidden' id='lng' name='lng' value='101.707750'/>")
                    .append("<button type='submit'>Verify &amp; Mark Attendance</button>")
                    .append("</form>")
                    .append("<script>")
                    .append("function applyPreset(v){if(v==='offcampus'){document.getElementById('lat').value='3.021000';document.getElementById('lng').value='101.720000';}else{document.getElementById('lat').value='2.999950';document.getElementById('lng').value='101.707750';}}")
                    .append("</script>");
        }
        body.append("</div>");

        sendHtml(exchange, 200, wrapPage("Student Anti-Proxy QR Check-In", body.toString()));
    }

    private static void handleScanPost(HttpExchange exchange) throws IOException {
        String rawBody;
        try (InputStream is = exchange.getRequestBody()) {
            rawBody = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }

        Map<String, String> form = parseForm(rawBody);
        String sessionID = form.getOrDefault("session", "").trim();
        String token = form.getOrDefault("token", "").trim();
        String username = form.getOrDefault("username", "").trim();
        String password = form.getOrDefault("password", "");
        String remoteIp = extractClientIp(exchange);

        double lat = 2.999950;
        double lng = 101.707750;
        try {
            lat = Double.parseDouble(form.getOrDefault("lat", "2.999950"));
            lng = Double.parseDouble(form.getOrDefault("lng", "101.707750"));
        } catch (NumberFormatException ignored) {
        }

        String retryLink = "/scan?session=" + urlEncode(sessionID) + "&token=" + urlEncode(token);

        LoginController loginController = new LoginController();
        SystemUser user = loginController.login(username, password);

        if (user == null) {
            sendHtml(exchange, 401, wrapPage(
                    "Login Failed",
                    "<div class='card error'><h2>Invalid Credentials</h2>"
                            + "<p>Incorrect username or password.</p>"
                            + "<a class='btn-link' href='" + escapeHtml(retryLink) + "'>Try Again</a></div>"
            ));
            return;
        }

        if (!(user instanceof Student student)) {
            sendHtml(exchange, 403, wrapPage(
                    "Students Only",
                    "<div class='card error'><h2>Access Restricted</h2>"
                            + "<p>Only registered <b>Student</b> accounts can mark attendance.</p>"
                            + "<a class='btn-link' href='" + escapeHtml(retryLink) + "'>Back</a></div>"
            ));
            return;
        }

        try {
            MarkAttendanceController markController = new MarkAttendanceController();
            AttendanceRecord record = markController.markAttendanceSecure(
                    student.getMatricNo(), sessionID, token, remoteIp, lat, lng
            );

            String html = wrapPage(
                    "Attendance Verified",
                    "<div class='card success'>"
                            + "<div class='check'>&#10004;</div>"
                            + "<h2>Verified &amp; Recorded!</h2>"
                            + "<div class='meta'>"
                            + "<div><b>Student:</b> " + escapeHtml(student.getName()) + "</div>"
                            + "<div><b>Matric No:</b> " + escapeHtml(student.getMatricNo()) + "</div>"
                            + "<div><b>Course:</b> " + escapeHtml(record.getCourseCode()) + "</div>"
                            + "<div><b>Session:</b> " + escapeHtml(record.getSessionID()) + "</div>"
                            + "<div><b>Phone IP:</b> " + escapeHtml(remoteIp) + "</div>"
                            + "<div><b>Time:</b> " + escapeHtml(record.getScanTime().format(TIME_FMT)) + "</div>"
                            + "</div>"
                            + "<p class='muted'>Rotating token, campus IP, and lecture hall geofence passed!</p>"
                            + "</div>"
            );
            sendHtml(exchange, 200, html);
        } catch (Exception ex) {
            String html = wrapPage(
                    "Attendance Blocked",
                    "<div class='card error'>"
                            + "<div class='cross'>&#10006;</div>"
                            + "<h2>Attendance Blocked</h2>"
                            + "<p class='err-text'>" + escapeHtml(ex.getMessage()) + "</p>"
                            + "<a class='btn-link' href='" + escapeHtml(retryLink) + "'>Back to Check-In</a>"
                            + "</div>"
            );
            sendHtml(exchange, 400, html);
        }
    }

    private static QRCode findQrByToken(String sessionID, String token) {
        if (sessionID == null || sessionID.isEmpty() || token == null || token.isEmpty()) {
            return null;
        }
        String sql = "SELECT qrID, sessionID, token, isActive, createdDateTime, expiryDateTime " +
                "FROM QRCode WHERE sessionID = ? AND token = ? ORDER BY createdDateTime DESC LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null) {
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, sessionID);
                    ps.setString(2, token);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            QRCode qr = new QRCode();
                            qr.setQrID(rs.getString("qrID"));
                            qr.setSessionID(rs.getString("sessionID"));
                            qr.setToken(rs.getString("token"));
                            qr.setActive(rs.getBoolean("isActive"));
                            Timestamp created = rs.getTimestamp("createdDateTime");
                            Timestamp exp = rs.getTimestamp("expiryDateTime");
                            if (created != null) qr.setCreatedDateAndTime(created.toLocalDateTime());
                            if (exp != null) qr.setExpiryDateandTime(exp.toLocalDateTime());
                            return qr;
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private static String extractClientIp(HttpExchange exchange) {
        InetSocketAddress remote = exchange.getRemoteAddress();
        if (remote != null && remote.getAddress() != null) {
            String ip = remote.getAddress().getHostAddress();
            return "0:0:0:0:0:0:0:1".equals(ip) ? "127.0.0.1" : ip;
        }
        return "127.0.0.1";
    }

    private static Map<String, String> parseForm(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null || raw.isEmpty()) {
            return map;
        }
        for (String pair : raw.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                String k = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                String v = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                map.put(k, v);
            }
        }
        return map;
    }

    private static void sendHtml(HttpExchange exchange, int status, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String wrapPage(String title, String bodyHtml) {
        return "<!DOCTYPE html><html lang='en'><head>"
                + "<meta charset='UTF-8'/>"
                + "<meta name='viewport' content='width=device-width, initial-scale=1.0'/>"
                + "<title>" + escapeHtml(title) + "</title>"
                + "<style>"
                + "*{box-sizing:border-box;font-family:'Segoe UI',system-ui,sans-serif;}"
                + "body{margin:0;min-height:100vh;background:#f5eff5;display:flex;align-items:center;justify-content:center;padding:18px;}"
                + ".card{width:100%;max-width:420px;background:#fff;border-radius:14px;padding:24px;box-shadow:0 8px 24px rgba(102,51,102,0.14);border-top:6px solid #663366;}"
                + ".card.success{border-top-color:#1e7e34;text-align:center;}"
                + ".card.error{border-top-color:#c62828;text-align:center;}"
                + "h1,h2{margin:0 0 6px;color:#663366;text-align:center;}"
                + ".card.success h2{color:#1e7e34;}"
                + ".card.error h2{color:#c62828;}"
                + ".sub{margin:0 0 14px;text-align:center;color:#666;font-size:13px;}"
                + ".badge{padding:8px 12px;border-radius:8px;font-weight:700;font-size:13px;text-align:center;margin-bottom:14px;}"
                + ".badge.ok{background:#e8f5e9;color:#1b5e20;}"
                + ".badge.bad{background:#ffebee;color:#b71c1c;}"
                + ".meta{background:#faf6fa;border:1px solid #e6d8e6;border-radius:8px;padding:12px;margin:12px 0 16px;font-size:14px;text-align:left;line-height:1.7;}"
                + "label{display:block;font-weight:600;font-size:13px;margin:10px 0 4px;color:#333;}"
                + "input[type=text],input[type=password],select{width:100%;padding:11px 12px;border:1px solid #ccc;border-radius:8px;font-size:15px;background:#fff;}"
                + "button,.btn-link{display:block;width:100%;margin-top:16px;padding:12px;background:#663366;color:#fff;border:none;border-radius:8px;font-size:16px;font-weight:700;cursor:pointer;text-decoration:none;text-align:center;}"
                + "button:hover,.btn-link:hover{background:#4f264f;}"
                + ".check{font-size:46px;color:#1e7e34;line-height:1;margin-bottom:6px;}"
                + ".cross{font-size:46px;color:#c62828;line-height:1;margin-bottom:6px;}"
                + ".err-text{color:#b71c1c;font-weight:600;}"
                + ".muted{color:#666;font-size:13px;}"
                + "</style></head><body>" + bodyHtml + "</body></html>";
    }

    private static String urlEncode(String s) {
        return URLEncoder.encode(s != null ? s : "", StandardCharsets.UTF_8);
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
