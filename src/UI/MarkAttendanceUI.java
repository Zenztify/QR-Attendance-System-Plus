package UI;

import Controller.MarkAttendanceController;
import Database.DatabaseConnection;
import Model.AttendanceRecord;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.common.BitMatrix;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class MarkAttendanceUI extends JFrame {

    private JTextField txtMatricNo;
    private JTextField txtSessionID;
    private JButton btnMarkAttendance;
    private JLabel lblStatus;
    private JLabel lblQRDisplay;

    public MarkAttendanceUI() {

        Color plum = new Color(102, 51, 102);

        setTitle("Mark Attendance");
        setSize(900, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        JLabel title = new JLabel("MARK ATTENDANCE", SwingConstants.CENTER);

        title.setFont(new Font("Segoe UI", Font.BOLD,28));

        title.setForeground(plum);
        title.setBorder(new EmptyBorder(20, 0, 20, 0));

        lblQRDisplay = new JLabel();
        lblQRDisplay.setHorizontalAlignment(SwingConstants.CENTER);

        lblQRDisplay.setBorder(BorderFactory.createLineBorder(plum, 2));

        JPanel formPanel = new JPanel();
        formPanel.setBackground(Color.WHITE);
        formPanel.setLayout(new GridLayout(3, 2, 15, 15));

        formPanel.setBorder(new EmptyBorder(20, 40, 20, 40));

        formPanel.add(new JLabel("Matric Number:"));

        txtMatricNo = new JTextField();
        formPanel.add(txtMatricNo);

        formPanel.add(new JLabel("Session ID:"));

        txtSessionID = new JTextField();
        txtSessionID.setEditable(false);
        formPanel.add(txtSessionID);

        loadLatestQRCode();

        btnMarkAttendance =
                new JButton("Mark Attendance");

        btnMarkAttendance.setBackground(plum);
        btnMarkAttendance.setForeground(Color.WHITE);

        formPanel.add(new JLabel(""));
        formPanel.add(btnMarkAttendance);

        lblStatus = new JLabel(
                "Attendance Status Will Appear Here",
                SwingConstants.CENTER);

        lblStatus.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        18));

        lblStatus.setBorder(
                BorderFactory.createLineBorder(plum, 2));

        JPanel centerPanel =
                new JPanel(new BorderLayout());

        centerPanel.setBackground(Color.WHITE);

        centerPanel.setBorder(
                new EmptyBorder(20, 40, 40, 40));

        centerPanel.add(
                lblQRDisplay,
                BorderLayout.NORTH);

        centerPanel.add(
                formPanel,
                BorderLayout.CENTER);

        centerPanel.add(
                lblStatus,
                BorderLayout.SOUTH);

        btnMarkAttendance.addActionListener(e -> {

            try {

                String matricNo =
                        txtMatricNo.getText();

                String sessionID =
                        txtSessionID.getText();

                MarkAttendanceController controller =
                        new MarkAttendanceController();

                AttendanceRecord attendance =
                        controller.markAttendance(
                                matricNo,
                                sessionID);

                lblStatus.setText(
                        "Attendance Status: "
                                + attendance.getStatus());

                JOptionPane.showMessageDialog(
                        null,
                        "Attendance Recorded Successfully");

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        null,
                        "Failed to record attendance.");
            }
        });

        mainPanel.add(
                title,
                BorderLayout.NORTH);

        mainPanel.add(
                centerPanel,
                BorderLayout.CENTER);

        add(mainPanel);

        setVisible(true);
    }

    private void loadLatestQRCode() {

        try {

            Connection conn =
                    DatabaseConnection.getConnection();

            String sql =
                    "SELECT sessionID " +
                            "FROM QRCode " +
                            "ORDER BY createdDateTime DESC " +
                            "LIMIT 1";

            PreparedStatement ps =
                    conn.prepareStatement(sql);

            ResultSet rs =
                    ps.executeQuery();

            if (rs.next()) {

                String sessionID =
                        rs.getString("sessionID");

                txtSessionID.setText(sessionID);

                lblQRDisplay.setIcon(
                        generateQRImage(sessionID));
            }

            conn.close();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    private ImageIcon generateQRImage(
            String text) {

        try {

            QRCodeWriter qrWriter =
                    new QRCodeWriter();

            BitMatrix bitMatrix =
                    qrWriter.encode(
                            text,
                            BarcodeFormat.QR_CODE,
                            250,
                            250);

            BufferedImage image =
                    new BufferedImage(
                            250,
                            250,
                            BufferedImage.TYPE_INT_RGB);

            for (int x = 0; x < 250; x++) {

                for (int y = 0; y < 250; y++) {

                    image.setRGB(
                            x,
                            y,
                            bitMatrix.get(x, y)
                                    ? Color.BLACK.getRGB()
                                    : Color.WHITE.getRGB());
                }
            }

            return new ImageIcon(image);

        } catch (Exception e) {

            return null;
        }
    }
}