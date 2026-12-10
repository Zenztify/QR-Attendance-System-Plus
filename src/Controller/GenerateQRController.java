package Controller;

import Database.DatabaseConnection;
import Model.QRCode;
import Model.Session;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GenerateQRController {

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

    public QRCode generateQRCode(String qrID,
                                 String sessionID,
                                 int expiryMinutes) throws Exception {

        if (sessionID == null || sessionID.trim().isEmpty()) {
            throw new IllegalArgumentException("Please select a valid Session ID.");
        }
        if (expiryMinutes <= 0) {
            throw new IllegalArgumentException("Expiry duration must be greater than 0 minutes.");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiry = now.plusMinutes(expiryMinutes);

        QRCode qrCode = new QRCode();
        qrCode.setQrID(qrID);
        qrCode.setSessionID(sessionID.trim());
        qrCode.setCreatedDateAndTime(now);
        qrCode.setExpiryDateandTime(expiry);

        String lecturerID = (Session.currentLecturerID != null && !Session.currentLecturerID.isEmpty())
                ? Session.currentLecturerID
                : "L001";

        String sql =
                "INSERT INTO QRCode (qrID, sessionID, createdDateTime, expiryDateTime, lecturerID) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                throw new Exception("Unable to connect to the database.");
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, qrCode.getQrID());
                ps.setString(2, qrCode.getSessionID());
                ps.setTimestamp(3, Timestamp.valueOf(qrCode.getCreatedDateAndTime()));
                ps.setTimestamp(4, Timestamp.valueOf(qrCode.getExpiryDateandTime()));
                ps.setString(5, lecturerID);
                ps.executeUpdate();
            }
        }

        return qrCode;
    }
}