package Controller;

import Controller.LocationValidator.ValidationResult;
import Database.DatabaseConnection;
import Model.AttendanceRecord;
import Model.QRCode;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class MarkAttendanceController {

    public QRCode getLatestQRCode() {
        String sql =
                "SELECT qrID, sessionID, token, isActive, createdDateTime, expiryDateTime " +
                "FROM QRCode " +
                "ORDER BY isActive DESC, createdDateTime DESC " +
                "LIMIT 1";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                return null;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    QRCode qr = new QRCode();
                    qr.setQrID(rs.getString("qrID"));
                    qr.setSessionID(rs.getString("sessionID"));
                    qr.setToken(rs.getString("token"));
                    qr.setActive(rs.getBoolean("isActive"));
                    Timestamp created = rs.getTimestamp("createdDateTime");
                    Timestamp expiry = rs.getTimestamp("expiryDateTime");
                    if (created != null) {
                        qr.setCreatedDateAndTime(created.toLocalDateTime());
                    }
                    if (expiry != null) {
                        qr.setExpiryDateandTime(expiry.toLocalDateTime());
                    }
                    return qr;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Backwards-compatible wrapper using current active token + default local campus coordinates.
     */
    public AttendanceRecord markAttendance(String matricNo, String sessionID) throws Exception {
        QRCode latest = getLatestQRCode();
        String token = (latest != null && latest.getToken() != null) ? latest.getToken() : "";
        return markAttendanceSecure(
                matricNo,
                sessionID,
                token,
                LocationValidator.detectLocalIPAddress(),
                2.999900,
                101.707700
        );
    }

    /**
     * Sprint 2 Anti-Proxy Check-In:
     * - US-S2-03: Course enrollment verification (CourseRegistration)
     * - US-S2-01: Dynamic rotating token validation (must be active & non-expired)
     * - US-S2-02: Geolocation (Haversine) + Campus IP subnet fencing
     * - Logs both ACCEPTED and REJECTED attempts in StudentQRscan for auditability
     */
    public AttendanceRecord markAttendanceSecure(
            String matricNo,
            String sessionID,
            String scannedToken,
            String clientIp,
            double clientLat,
            double clientLng
    ) throws Exception {

        if (matricNo == null || matricNo.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter your Matric Number.");
        }
        if (sessionID == null || sessionID.trim().isEmpty()) {
            throw new IllegalArgumentException("No active class session found. Please refresh the QR code.");
        }
        if (scannedToken == null || scannedToken.trim().isEmpty()) {
            throw new IllegalArgumentException("Please provide or scan a valid QR token.");
        }

        String cleanMatric = matricNo.trim();
        String cleanSession = sessionID.trim();
        String cleanToken = scannedToken.trim();
        String cleanIp = (clientIp != null && !clientIp.trim().isEmpty()) ? clientIp.trim() : "0.0.0.0";
        LocalDateTime now = LocalDateTime.now();

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                throw new Exception("Unable to connect to the database.");
            }

            // 1. Verify student exists
            try (PreparedStatement ps = conn.prepareStatement("SELECT matricNo FROM Student WHERE matricNo = ?")) {
                ps.setString(1, cleanMatric);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new Exception("Student matric number '" + cleanMatric + "' was not found.");
                    }
                }
            }

            // 2. Load ClassSession details + geofence configuration
            String courseCode;
            double hallLat;
            double hallLng;
            double allowedRadius;
            String allowedIps;
            String sessionSql =
                    "SELECT courseCode, allowedLat, allowedLng, allowedRadiusMeters, allowedIpPrefixes " +
                    "FROM ClassSession WHERE sessionID = ?";
            try (PreparedStatement ps = conn.prepareStatement(sessionSql)) {
                ps.setString(1, cleanSession);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new Exception("Class session '" + cleanSession + "' not found.");
                    }
                    courseCode = rs.getString("courseCode");
                    hallLat = rs.getDouble("allowedLat");
                    hallLng = rs.getDouble("allowedLng");
                    allowedRadius = rs.getDouble("allowedRadiusMeters");
                    allowedIps = rs.getString("allowedIpPrefixes");
                }
            }

            // 3. US-S2-03 (REQ-4.1-4): Verify student enrollment in the session's course
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT 1 FROM CourseRegistration WHERE matricNo = ? AND courseCode = ?")) {
                ps.setString(1, cleanMatric);
                ps.setString(2, courseCode);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        String reason = "Student " + cleanMatric + " is not enrolled in course " + courseCode + ".";
                        logScanAttempt(conn, null, cleanMatric, now, cleanIp, clientLat, clientLng, -1, "REJECTED_NOT_ENROLLED", reason);
                        throw new Exception(reason);
                    }
                }
            }

            // 4. US-S2-01: Verify exact QR token is currently active & not expired
            String qrID;
            boolean isActive;
            LocalDateTime expiryTime;
            String qrSql =
                    "SELECT qrID, isActive, expiryDateTime FROM QRCode " +
                    "WHERE sessionID = ? AND token = ? " +
                    "ORDER BY createdDateTime DESC LIMIT 1";
            try (PreparedStatement ps = conn.prepareStatement(qrSql)) {
                ps.setString(1, cleanSession);
                ps.setString(2, cleanToken);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        String reason = "Invalid QR token '" + cleanToken + "' for session " + cleanSession + ".";
                        logScanAttempt(conn, null, cleanMatric, now, cleanIp, clientLat, clientLng, -1, "REJECTED_INVALID_TOKEN", reason);
                        throw new Exception(reason);
                    }
                    qrID = rs.getString("qrID");
                    isActive = rs.getBoolean("isActive");
                    Timestamp expTs = rs.getTimestamp("expiryDateTime");
                    expiryTime = (expTs != null) ? expTs.toLocalDateTime() : null;
                }
            }

            if (!isActive || (expiryTime != null && now.isAfter(expiryTime))) {
                String reason = "QR token '" + cleanToken + "' is expired or already rotated! Screenshot/proxy scans are blocked.";
                logScanAttempt(conn, qrID, cleanMatric, now, cleanIp, clientLat, clientLng, -1, "REJECTED_EXPIRED_TOKEN", reason);
                throw new Exception(reason);
            }

            // 5. US-S2-02: Verify physical presence via Geolocation & Campus IP fencing
            ValidationResult locResult = LocationValidator.validatePresence(
                    cleanIp, clientLat, clientLng, hallLat, hallLng, allowedRadius, allowedIps
            );
            if (!locResult.isAllowed()) {
                logScanAttempt(
                        conn, qrID, cleanMatric, now, cleanIp, clientLat, clientLng,
                        locResult.getDistanceMeters(), "REJECTED_LOCATION", locResult.getMessage()
                );
                throw new Exception(locResult.getMessage());
            }

            // 6. Prevent duplicate attendance for the same student and session
            String dupSql = "SELECT attendanceID FROM AttendanceRecord WHERE matricNo = ? AND sessionID = ? LIMIT 1";
            try (PreparedStatement ps = conn.prepareStatement(dupSql)) {
                ps.setString(1, cleanMatric);
                ps.setString(2, cleanSession);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        throw new Exception("Attendance has already been recorded for " + cleanMatric + " in " + cleanSession + ".");
                    }
                }
            }

            // 7. Insert AttendanceRecord
            AttendanceRecord attendance = new AttendanceRecord();
            attendance.setMatricNo(cleanMatric);
            attendance.setSessionID(cleanSession);
            attendance.setCourseCode(courseCode);
            attendance.setScanTime(now);
            attendance.setStatus("Present");

            String insertSql =
                    "INSERT INTO AttendanceRecord (matricNo, sessionID, courseCode, scanTime, status) " +
                    "VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setString(1, attendance.getMatricNo());
                ps.setString(2, attendance.getSessionID());
                ps.setString(3, attendance.getCourseCode());
                ps.setTimestamp(4, Timestamp.valueOf(attendance.getScanTime()));
                ps.setString(5, attendance.getStatus());
                ps.executeUpdate();
            }

            // 8. Log ACCEPTED scan in StudentQRscan
            logScanAttempt(
                    conn, qrID, cleanMatric, now, cleanIp, clientLat, clientLng,
                    locResult.getDistanceMeters(), "ACCEPTED", null
            );

            return attendance;
        }
    }

    private void logScanAttempt(
            Connection conn,
            String qrID,
            String matricNo,
            LocalDateTime scanTime,
            String ip,
            double lat,
            double lng,
            double distanceMeters,
            String scanResult,
            String rejectionReason
    ) {
        String scanID = "SC" + System.currentTimeMillis() + (int) (Math.random() * 90 + 10);
        String sql =
                "INSERT INTO StudentQRscan " +
                "(scanID, qrID, matricNo, scanTime, studentIP, studentLat, studentLng, distanceMeters, scanResult, rejectionReason) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, scanID);
            if (qrID != null) {
                ps.setString(2, qrID);
            } else {
                ps.setNull(2, java.sql.Types.VARCHAR);
            }
            ps.setString(3, matricNo);
            ps.setTimestamp(4, Timestamp.valueOf(scanTime));
            ps.setString(5, ip);
            ps.setDouble(6, lat);
            ps.setDouble(7, lng);
            ps.setDouble(8, distanceMeters);
            ps.setString(9, scanResult);
            if (rejectionReason != null) {
                ps.setString(10, rejectionReason.length() > 250 ? rejectionReason.substring(0, 250) : rejectionReason);
            } else {
                ps.setNull(10, java.sql.Types.VARCHAR);
            }
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}