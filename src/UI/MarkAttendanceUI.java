package UI;

import Controller.MarkAttendanceController;
import Controller.QRWebServer;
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
import java.net.URI;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MarkAttendanceUI extends JFrame {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final JTextField txtMatricNo;
    private final JTextField txtSessionID;
    private final JButton btnMarkAttendance;
    private final JButton btnRefreshQR;
    private final JButton btnOpenMobile;
    private final JLabel lblStatus;
    private final JLabel lblQRDisplay;
    private final JLabel lblQRInfo;
    private final MarkAttendanceController controller;

    private String latestQrID = null;
    private String latestScanUrl = null;

    public MarkAttendanceUI() {

        controller = new MarkAttendanceController();
        try {
            QRWebServer.startIfNeeded();
        } catch (Exception ignored) {
        }

        Color plum = new Color(102, 51, 102);

        setTitle("Mark Attendance");
        setSize(860, 700);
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
        lblQRDisplay.setPreferredSize(new Dimension(230, 230));
        lblQRDisplay.setBorder(BorderFactory.createLineBorder(plum, 2));

        JPanel qrWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        qrWrap.setBackground(Color.WHITE);
        qrWrap.add(lblQRDisplay);

        lblQRInfo = new JLabel("Loading latest QR code...", SwingConstants.CENTER);
        lblQRInfo.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        qrPanel.add(qrWrap, BorderLayout.CENTER);
        qrPanel.add(lblQRInfo, BorderLayout.SOUTH);

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 15, 12));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(16, 80, 10, 80));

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

        btnMarkAttendance = new JButton("Mark Attendance (Desktop)");
        btnMarkAttendance.setBackground(plum);
        btnMarkAttendance.setForeground(Color.WHITE);
        btnMarkAttendance.setFocusPainted(false);

        formPanel.add(btnRefreshQR);
        formPanel.add(btnMarkAttendance);

        btnOpenMobile = new JButton("Open Mobile Check-In Page in Browser");
        btnOpenMobile.setBackground(new Color(70, 110, 150));
        btnOpenMobile.setForeground(Color.WHITE);
        btnOpenMobile.setFocusPainted(false);

        JPanel mobileRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        mobileRow.setBackground(Color.WHITE);
        mobileRow.add(btnOpenMobile);

        JPanel formContainer = new JPanel(new BorderLayout());
        formContainer.setBackground(Color.WHITE);
        formContainer.add(formPanel, BorderLayout.CENTER);
        formContainer.add(mobileRow, BorderLayout.SOUTH);

        lblStatus = new JLabel("Scan the QR with your phone camera OR click Mark Attendance above", SwingConstants.CENTER);
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblStatus.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(plum, 2),
                new EmptyBorder(10, 10, 10, 10)
        ));

        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(new EmptyBorder(10, 40, 20, 40));

        centerPanel.add(qrPanel, BorderLayout.NORTH);
        centerPanel.add(formContainer, BorderLayout.CENTER);
        centerPanel.add(lblStatus, BorderLayout.SOUTH);

        loadLatestQRCode();

        btnRefreshQR.addActionListener(e -> loadLatestQRCode());

        btnOpenMobile.addActionListener(e -> {
            if (latestScanUrl != null && !latestScanUrl.isEmpty()) {
                try {
                    Desktop.getDesktop().browse(new URI(latestScanUrl));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Open this URL:\n" + latestScanUrl);
                }
            }
        });

        btnMarkAttendance.addActionListener(e -> {
            try {
                String matricNo = txtMatricNo.getText().trim();
                String sessionID = txtSessionID.getText().trim();

                AttendanceRecord attendance = controller.markAttendanceByQR(matricNo, sessionID, latestQrID);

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
            latestQrID = null;
            latestScanUrl = null;
            txtSessionID.setText("");
            lblQRDisplay.setIcon(null);
            lblQRDisplay.setText("No QR Code Available");
            lblQRInfo.setForeground(Color.RED);
            lblQRInfo.setText("Ask your lecturer to generate a QR code first.");
            btnOpenMobile.setEnabled(false);
            return;
        }

        latestQrID = qr.getQrID();
        latestScanUrl = QRWebServer.buildScanUrl(QRWebServer.getPreferredLanIp(), qr.getSessionID(), qr.getQrID());
        btnOpenMobile.setEnabled(true);

        txtSessionID.setText(qr.getSessionID());
        lblQRDisplay.setText("");
        lblQRDisplay.setIcon(generateQRImage(latestScanUrl));

        if (qr.getExpiryDateandTime() != null) {
            boolean expired = LocalDateTime.now().isAfter(qr.getExpiryDateandTime());
            lblQRInfo.setForeground(expired ? Color.RED : new Color(0, 128, 0));
            lblQRInfo.setText((expired ? "EXPIRED at " : "Active until ")
                    + qr.getExpiryDateandTime().format(TIME_FMT)
                    + " | URL: " + latestScanUrl);
        } else {
            lblQRInfo.setForeground(Color.DARK_GRAY);
            lblQRInfo.setText("URL: " + latestScanUrl);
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