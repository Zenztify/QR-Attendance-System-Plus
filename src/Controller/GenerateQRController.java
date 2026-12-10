package Controller;

import Database.DatabaseConnection;
import Model.QRCode;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDateTime;

public class GenerateQRController {

    public QRCode generateQRCode(String qrID,
                                 String sessionID,
                                 int expiryMinutes) {

        QRCode qrCode = new QRCode();

        qrCode.setQrID(qrID);
        qrCode.setSessionID(sessionID);
        qrCode.setCreatedDateAndTime(LocalDateTime.now());
        qrCode.setExpiryDateandTime(
                LocalDateTime.now().plusMinutes(expiryMinutes)
        );

        try {

            Connection conn =
                    DatabaseConnection.getConnection();

            String sql =
                    "INSERT INTO QRCode " +
                            "(qrID, sessionID, createdDateTime, expiryDateTime) " +
                            "VALUES (?, ?, ?, ?)";

            PreparedStatement ps =
                    conn.prepareStatement(sql);

            ps.setString(1, qrCode.getQrID());
            ps.setString(2, qrCode.getSessionID());
            ps.setTimestamp(
                    3,
                    java.sql.Timestamp.valueOf(
                            qrCode.getCreatedDateAndTime()));

            ps.setTimestamp(
                    4,
                    java.sql.Timestamp.valueOf(
                            qrCode.getExpiryDateandTime()));

            ps.executeUpdate();

            conn.close();

        } catch (Exception e) {

            e.printStackTrace();
        }

        return qrCode;
    }
}