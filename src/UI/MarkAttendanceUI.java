package UI;

import Controller.MarkAttendanceController;
import Model.AttendanceRecord;
import Model.QRCode;
import Model.Session;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MarkAttendanceUI extends JFrame {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private JTextField txtMatricNo;
    private JTextField txtSessionID;
    private JButton btnMarkAttendance;
    private JButton btnRefreshQR;
    private JLabel lblStatus;
    private JLabel lblQRDisplay;
    private JLabel lblQRInfo;
    private MarkAttendanceController controller;

    public MarkAttendanceUI() {

        controller = new MarkAttendanceController();
        Color plum = new Color(102, 51, 102);

        setTitle("Mark Attendance");
        setSize(860, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        JLabel title = new JLabel("MARK ATTENDANCE", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(plum);
        title.setBorder(new EmptyBorder(15, 0, 10, 0));

        JPanel qrPanel = new JPanel(new BorderLayout(0, 8));
        qrPanel.setBackground(Color.WHITE);

        lblQRDisplay = new JLabel("", SwingConstants.CENTER);
        lblQRDisplay.setPreferredSize(new Dimension(240, 240));
        lblQRDisplay.setBorder(BorderFactory.createLineBorder(plum, 2));

        lblQRInfo = new JLabel("Loading latest QR code...", SwingConstants.CENTER);
        lblQRInfo.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        qrPanel.add(lblQRDisplay, BorderLayout.CENTER);
        qrPanel.add(lblQRInfo, BorderLayout.SOUTH);

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 15, 12));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(20, 80, 20, 80));

        formPanel.add(new JLabel("Matric Number:"));
        txtMatricNo = new JTextField(Session.currentMatricNo != null ? Session.currentMatricNo : "");
        formPanel.add(txtMatricNo);

        formPanel.add(new JLabel("Active Session ID:"));
        txtSessionID = new JTextField();
        txtSessionID.setEditable(false);
        formPanel.add(txtSessionID);

        btnRefreshQR = new JButton("Refresh QR");
        btnRefreshQR.setBackground(new Color(235, 225, 235));
        btnRefreshQR.setForeground(plum);
        btnRefreshQR.setFocusPainted(false);

        btnMarkAttendance = new JButton("Mark Attendance");
        btnMarkAttendance.setBackground(plum);
        btnMarkAttendance.setForeground(Color.WHITE);
        btnMarkAttendance.setFocusPainted(false);

        formPanel.add(btnRefreshQR);
        formPanel.add(btnMarkAttendance);

        lblStatus = new JLabel("Attendance Status Will Appear Here", SwingConstants.CENTER);
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblStatus.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(plum, 2),
                new EmptyBorder(10, 10, 10, 10)
        ));

        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(new EmptyBorder(10, 40, 25, 40));

        centerPanel.add(qrPanel, BorderLayout.NORTH);
        centerPanel.add(formPanel, BorderLayout.CENTER);
        centerPanel.add(lblStatus, BorderLayout.SOUTH);

        loadLatestQRCode();

        btnRefreshQR.addActionListener(e -> loadLatestQRCode());

        btnMarkAttendance.addActionListener(e -> {
            try {
                String matricNo = txtMatricNo.getText().trim();
                String sessionID = txtSessionID.getText().trim();

                AttendanceRecord attendance = controller.markAttendance(matricNo, sessionID);

                lblStatus.setForeground(new Color(0, 128, 0));
                lblStatus.setText("Attendance Status: " + attendance.getStatus()
                        + " (" + attendance.getCourseCode() + " - " + attendance.getSessionID() + ")");

                JOptionPane.showMessageDialog(this, "Attendance Recorded Successfully!");
            } catch (Exception ex) {
                lblStatus.setForeground(Color.RED);
                lblStatus.setText("Failed: " + ex.getMessage());
                JOptionPane.showMessageDialog(
                        this,
                        ex.getMessage(),
                        "Cannot Mark Attendance",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        });

        mainPanel.add(title, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);
        setVisible(true);
    }

    private void loadLatestQRCode() {
        QRCode qr = controller.getLatestQRCode();
        if (qr == null) {
            txtSessionID.setText("");
            lblQRDisplay.setIcon(null);
            lblQRDisplay.setText("No QR Code Available");
            lblQRInfo.setForeground(Color.RED);
            lblQRInfo.setText("Ask your lecturer to generate a QR code first.");
            return;
        }

        txtSessionID.setText(qr.getSessionID());
        lblQRDisplay.setText("");
        lblQRDisplay.setIcon(generateQRImage(qr.getQrID() + "|" + qr.getSessionID()));

        if (qr.getExpiryDateandTime() != null) {
            boolean expired = LocalDateTime.now().isAfter(qr.getExpiryDateandTime());
            lblQRInfo.setForeground(expired ? Color.RED : new Color(0, 128, 0));
            lblQRInfo.setText((expired ? "EXPIRED at " : "Active until ")
                    + qr.getExpiryDateandTime().format(TIME_FMT)
                    + " (QR: " + qr.getQrID() + ")");
        } else {
            lblQRInfo.setForeground(Color.DARK_GRAY);
            lblQRInfo.setText("QR: " + qr.getQrID());
        }
    }

    private ImageIcon generateQRImage(String text) {
        try {
            QRCodeWriter qrWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrWriter.encode(text, BarcodeFormat.QR_CODE, 220, 220);

            BufferedImage image = new BufferedImage(220, 220, BufferedImage.TYPE_INT_RGB);
            for (int x = 0; x < 220; x++) {
                for (int y = 0; y < 220; y++) {
                    image.setRGB(x, y, bitMatrix.get(x, y) ? Color.BLACK.getRGB() : Color.WHITE.getRGB());
                }
            }
            return new ImageIcon(image);
        } catch (Exception e) {
            return null;
        }
    }
}