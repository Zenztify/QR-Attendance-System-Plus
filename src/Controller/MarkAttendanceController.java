package Controller;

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
                "SELECT qrID, sessionID, createdDateTime, expiryDateTime " +
                "FROM QRCode " +
                "ORDER BY createdDateTime DESC " +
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

    public AttendanceRecord markAttendance(String matricNo, String sessionID) throws Exception {
        if (matricNo == null || matricNo.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter your Matric Number.");
        }
        if (sessionID == null || sessionID.trim().isEmpty()) {
            throw new IllegalArgumentException("No active class session found. Please refresh the QR code.");
        }

        String cleanMatric = matricNo.trim();
        String cleanSession = sessionID.trim();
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

            // 2. Verify latest QR code for this session exists and is not expired
            String qrID;
            LocalDateTime expiryTime;
            String qrSql =
                    "SELECT qrID, expiryDateTime FROM QRCode " +
                    "WHERE sessionID = ? " +
                    "ORDER BY createdDateTime DESC LIMIT 1";
            try (PreparedStatement ps = conn.prepareStatement(qrSql)) {
                ps.setString(1, cleanSession);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new Exception("No QR code has been generated for session " + cleanSession + ".");
                    }
                    qrID = rs.getString("qrID");
                    Timestamp expTs = rs.getTimestamp("expiryDateTime");
                    expiryTime = (expTs != null) ? expTs.toLocalDateTime() : null;
                }
            }

            if (expiryTime != null && now.isAfter(expiryTime)) {
                throw new Exception("QR Code has expired! Please ask your lecturer to generate a new QR code.");
            }

            // 3. Prevent duplicate attendance for the same student and session
            String dupSql =
                    "SELECT attendanceID FROM AttendanceRecord " +
                    "WHERE matricNo = ? AND sessionID = ? LIMIT 1";
            try (PreparedStatement ps = conn.prepareStatement(dupSql)) {
                ps.setString(1, cleanMatric);
                ps.setString(2, cleanSession);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        throw new Exception("Attendance has already been recorded for " + cleanMatric + " in " + cleanSession + ".");
                    }
                }
            }

            // 4. Get course code from ClassSession
            String courseCode;
            String courseSql = "SELECT courseCode FROM ClassSession WHERE sessionID = ?";
            try (PreparedStatement ps = conn.prepareStatement(courseSql)) {
                ps.setString(1, cleanSession);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        courseCode = rs.getString("courseCode");
                    } else {
                        throw new Exception("Class session '" + cleanSession + "' not found.");
                    }
                }
            }

            // 5. Insert attendance record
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

            // 6. Log scan in StudentQRscan
            String scanID = "SC" + System.currentTimeMillis();
            String scanSql =
                    "INSERT INTO StudentQRscan (scanID, qrID, matricNo, scanTime) " +
                    "VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(scanSql)) {
                ps.setString(1, scanID);
                ps.setString(2, qrID);
                ps.setString(3, cleanMatric);
                ps.setTimestamp(4, Timestamp.valueOf(now));
                ps.executeUpdate();
            }

            return attendance;
        }
    }
}