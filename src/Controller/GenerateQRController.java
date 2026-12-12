package Controller;

import Database.DatabaseConnection;
import Model.QRCode;
import Model.Session;

import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GenerateQRController {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String TOKEN_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    public static class SessionGeofence {
        public final double allowedLat;
        public final double allowedLng;
        public final double allowedRadiusMeters;
        public final String allowedIpPrefixes;

        public SessionGeofence(double allowedLat, double allowedLng, double allowedRadiusMeters, String allowedIpPrefixes) {
            this.allowedLat = allowedLat;
            this.allowedLng = allowedLng;
            this.allowedRadiusMeters = allowedRadiusMeters;
            this.allowedIpPrefixes = allowedIpPrefixes;
        }
    }

    public List<String> getAvailableSessions() {
        List<String> sessions = new ArrayList<>();
        String sql = "SELECT sessionID FROM ClassSession ORDER BY sessionID";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null) {
                try (PreparedStatement ps = conn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        sessions.add(rs.getString("sessionID"));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (sessions.isEmpty()) {
            sessions.add("SESS001");
            sessions.add("SESS002");
            sessions.add("SESS003");
        }
        return sessions;
    }

    public SessionGeofence getSessionGeofence(String sessionID) {
        String sql = "SELECT allowedLat, allowedLng, allowedRadiusMeters, allowedIpPrefixes " +
                "FROM ClassSession WHERE sessionID = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null) {
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, sessionID);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            return new SessionGeofence(
                                    rs.getDouble("allowedLat"),
                                    rs.getDouble("allowedLng"),
                                    rs.getDouble("allowedRadiusMeters"),
                                    rs.getString("allowedIpPrefixes")
                            );
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new SessionGeofence(2.999900, 101.707700, 150.0, "127.0.0.1,10.,172.16.,192.168.,202.185.");
    }

    public void updateSessionGeofence(String sessionID, double lat, double lng, double radiusMeters, String allowedIpPrefixes) throws Exception {
        if (radiusMeters <= 0) {
            throw new IllegalArgumentException("Allowed radius must be greater than 0 meters.");
        }
        String sql = "UPDATE ClassSession SET allowedLat = ?, allowedLng = ?, allowedRadiusMeters = ?, allowedIpPrefixes = ? " +
                "WHERE sessionID = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                throw new Exception("Unable to connect to the database.");
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDouble(1, lat);
                ps.setDouble(2, lng);
                ps.setDouble(3, radiusMeters);
                ps.setString(4, allowedIpPrefixes != null ? allowedIpPrefixes.trim() : "");
                ps.setString(5, sessionID);
                ps.executeUpdate();
            }
        }
    }

    /**
     * Sprint 2 (US-S2-01): Generates a new rotating QR token valid for 10-15 seconds
     * and immediately invalidates all previously issued tokens for the same session.
     */
    public QRCode generateRotatingQRCode(String sessionID, int rotationSeconds) throws Exception {
        if (sessionID == null || sessionID.trim().isEmpty()) {
            throw new IllegalArgumentException("Please select a valid Session ID.");
        }
        if (rotationSeconds < 10 || rotationSeconds > 15) {
            throw new IllegalArgumentException("Rotation interval must be between 10 and 15 seconds.");
        }

        String qrID = "QR" + System.currentTimeMillis();
        String token = generateSecureToken();
        return persistNewActiveQR(qrID, sessionID.trim(), token, LocalDateTime.now().plusSeconds(rotationSeconds));
    }

    /**
     * Sprint 1 compatible fixed-duration QR generator (minutes).
     */
    public QRCode generateQRCode(String qrID, String sessionID, int expiryMinutes) throws Exception {
        if (sessionID == null || sessionID.trim().isEmpty()) {
            throw new IllegalArgumentException("Please select a valid Session ID.");
        }
        if (expiryMinutes <= 0) {
            throw new IllegalArgumentException("Expiry duration must be greater than 0 minutes.");
        }
        String token = generateSecureToken();
        return persistNewActiveQR(qrID, sessionID.trim(), token, LocalDateTime.now().plusMinutes(expiryMinutes));
    }

    /**
     * Immediately invalidates all active QR tokens for a session when the lecturer stops rotation.
     */
    public void stopSessionQR(String sessionID) {
        if (sessionID == null || sessionID.trim().isEmpty()) {
            return;
        }
        String sql = "UPDATE QRCode SET isActive = FALSE WHERE sessionID = ? AND isActive = TRUE";
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null) {
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, sessionID.trim());
                    ps.executeUpdate();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private QRCode persistNewActiveQR(String qrID, String sessionID, String token, LocalDateTime expiry) throws Exception {
        LocalDateTime now = LocalDateTime.now();

        QRCode qrCode = new QRCode();
        qrCode.setQrID(qrID);
        qrCode.setSessionID(sessionID);
        qrCode.setToken(token);
        qrCode.setActive(true);
        qrCode.setCreatedDateAndTime(now);
        qrCode.setExpiryDateandTime(expiry);

        String lecturerID = (Session.currentLecturerID != null && !Session.currentLecturerID.isEmpty())
                ? Session.currentLecturerID
                : "L001";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                throw new Exception("Unable to connect to the database.");
            }
            conn.setAutoCommit(false);
            try {
                // Immediately invalidate all previous tokens for this session (US-S2-01)
                try (PreparedStatement deactivatePs = conn.prepareStatement(
                        "UPDATE QRCode SET isActive = FALSE WHERE sessionID = ? AND isActive = TRUE")) {
                    deactivatePs.setString(1, sessionID);
                    deactivatePs.executeUpdate();
                }

                // Insert the new active rotating token
                String insertSql =
                        "INSERT INTO QRCode (qrID, sessionID, token, isActive, createdDateTime, expiryDateTime, lecturerID) " +
                        "VALUES (?, ?, ?, TRUE, ?, ?, ?)";
                try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
                    insertPs.setString(1, qrCode.getQrID());
                    insertPs.setString(2, qrCode.getSessionID());
                    insertPs.setString(3, qrCode.getToken());
                    insertPs.setTimestamp(4, Timestamp.valueOf(qrCode.getCreatedDateAndTime()));
                    insertPs.setTimestamp(5, Timestamp.valueOf(qrCode.getExpiryDateandTime()));
                    insertPs.setString(6, lecturerID);
                    insertPs.executeUpdate();
                }

                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            }
        }

        return qrCode;
    }

    private String generateSecureToken() {
        StringBuilder sb = new StringBuilder("TKN-");
        for (int i = 0; i < 8; i++) {
            sb.append(TOKEN_CHARS.charAt(RANDOM.nextInt(TOKEN_CHARS.length())));
        }
        return sb.toString();
    }
}