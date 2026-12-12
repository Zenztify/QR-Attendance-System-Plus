package UI;

import Controller.LocationValidator;
import Controller.MarkAttendanceController;
import Model.AttendanceRecord;
import Model.QRCode;
import Model.Session;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MarkAttendanceUI extends JFrame {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Color plum = new Color(102, 51, 102);
    private final MarkAttendanceController controller;

    private final JTextField txtMatricNo;
    private final JTextField txtSessionID;
    private final JTextField txtToken;

    private final JComboBox<String> cmbLocationPreset;
    private final JTextField txtClientIP;
    private final JTextField txtClientLat;
    private final JTextField txtClientLng;

    private final JButton btnRefreshQR;
    private final JButton btnMarkAttendance;
    private final JLabel lblStatus;
    private final JLabel lblQRDisplay;
    private final JLabel lblQRInfo;

    public MarkAttendanceUI() {

        controller = new MarkAttendanceController();

        setTitle("Mark Attendance (Sprint 2 Anti-Proxy Verification)");
        setSize(900, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(12, 30, 16, 30));

        JLabel title = new JLabel("MARK ATTENDANCE", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(plum);

        // Top: QR preview
        JPanel qrPanel = new JPanel(new BorderLayout(0, 6));
        qrPanel.setBackground(Color.WHITE);

        lblQRDisplay = new JLabel("", SwingConstants.CENTER);
        lblQRDisplay.setPreferredSize(new Dimension(210, 210));
        lblQRDisplay.setBorder(BorderFactory.createLineBorder(plum, 2));

        JPanel qrWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        qrWrap.setBackground(Color.WHITE);
        qrWrap.add(lblQRDisplay);

        lblQRInfo = new JLabel("Loading latest active QR code...", SwingConstants.CENTER);
        lblQRInfo.setFont(new Font("Segoe UI", Font.BOLD, 13));

        qrPanel.add(qrWrap, BorderLayout.CENTER);
        qrPanel.add(lblQRInfo, BorderLayout.SOUTH);

        // Middle: Scan form + Location/IP Fencing simulator (D2-A)
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 12, 8));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(plum),
                "1. QR Token & Student Details (US-S2-01 & US-S2-03)",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13),
                plum
        ));

        txtMatricNo = new JTextField(Session.currentMatricNo != null ? Session.currentMatricNo : "");
        txtSessionID = new JTextField();
        txtSessionID.setEditable(false);
        txtToken = new JTextField();

        formPanel.add(new JLabel("Matric Number:"));
        formPanel.add(txtMatricNo);
        formPanel.add(new JLabel("Session ID:"));
        formPanel.add(txtSessionID);
        formPanel.add(new JLabel("Scanned QR Token (editable to test stale token):"));
        formPanel.add(txtToken);

        JPanel locationPanel = new JPanel(new GridLayout(4, 2, 12, 8));
        locationPanel.setBackground(new Color(250, 247, 250));
        locationPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(plum),
                "2. Geolocation & Campus IP Verification (US-S2-02)",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13),
                plum
        ));

        cmbLocationPreset = new JComboBox<>(new String[]{
                "Inside FSKTM Lecture Hall (UPM Campus - Valid)",
                "Off-Campus Hostel / Home (~2.7 km away - Blocked)",
                "External Public Network IP (Off-Campus IP - Blocked)",
                "Custom Coordinates / IP"
        });

        String detectedIp = LocationValidator.detectLocalIPAddress();
        txtClientIP = new JTextField(detectedIp);
        txtClientLat = new JTextField("2.999950");
        txtClientLng = new JTextField("101.707750");

        locationPanel.add(new JLabel("Location / Network Mode:"));
        locationPanel.add(cmbLocationPreset);
        locationPanel.add(new JLabel("Student Device IP Address:"));
        locationPanel.add(txtClientIP);
        locationPanel.add(new JLabel("Student GPS Latitude:"));
        locationPanel.add(txtClientLat);
        locationPanel.add(new JLabel("Student GPS Longitude:"));
        locationPanel.add(txtClientLng);

        cmbLocationPreset.addActionListener(e -> applyLocationPreset());

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 8));
        actionRow.setBackground(Color.WHITE);

        btnRefreshQR = new JButton("Refresh Active QR");
        btnRefreshQR.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnRefreshQR.setBackground(new Color(235, 225, 235));
        btnRefreshQR.setForeground(plum);
        btnRefreshQR.setFocusPainted(false);

        btnMarkAttendance = new JButton("Verify & Mark Attendance");
        btnMarkAttendance.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnMarkAttendance.setBackground(plum);
        btnMarkAttendance.setForeground(Color.WHITE);
        btnMarkAttendance.setFocusPainted(false);

        actionRow.add(btnRefreshQR);
        actionRow.add(btnMarkAttendance);

        JPanel formsStack = new JPanel();
        formsStack.setLayout(new BoxLayout(formsStack, BoxLayout.Y_AXIS));
        formsStack.setBackground(Color.WHITE);
        formsStack.add(formPanel);
        formsStack.add(Box.createVerticalStrut(10));
        formsStack.add(locationPanel);
        formsStack.add(actionRow);

        lblStatus = new JLabel("Attendance Status Will Appear Here", SwingConstants.CENTER);
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblStatus.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(plum, 2),
                new EmptyBorder(10, 12, 10, 12)
        ));

        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(qrPanel, BorderLayout.NORTH);
        centerPanel.add(formsStack, BorderLayout.CENTER);
        centerPanel.add(lblStatus, BorderLayout.SOUTH);

        mainPanel.add(title, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);

        loadLatestQRCode();

        btnRefreshQR.addActionListener(e -> loadLatestQRCode());

        btnMarkAttendance.addActionListener(e -> {
            try {
                String matricNo = txtMatricNo.getText().trim();
                String sessionID = txtSessionID.getText().trim();
                String token = txtToken.getText().trim();
                String clientIp = txtClientIP.getText().trim();
                double lat = Double.parseDouble(txtClientLat.getText().trim());
                double lng = Double.parseDouble(txtClientLng.getText().trim());

                AttendanceRecord attendance = controller.markAttendanceSecure(
                        matricNo, sessionID, token, clientIp, lat, lng
                );

                lblStatus.setForeground(new Color(0, 128, 0));
                lblStatus.setText("VERIFIED & RECORDED: " + attendance.getStatus()
                        + " (" + attendance.getCourseCode() + " | " + attendance.getSessionID() + ")");

                JOptionPane.showMessageDialog(
                        this,
                        "Attendance Recorded Successfully!\nCourse: " + attendance.getCourseCode()
                                + "\nSession: " + attendance.getSessionID()
                                + "\nToken & Location Verified.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch (NumberFormatException nfe) {
                lblStatus.setForeground(Color.RED);
                lblStatus.setText("Invalid latitude/longitude format.");
                JOptionPane.showMessageDialog(this, "Please enter valid decimal numbers for Latitude and Longitude.", "Invalid Coordinates", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                lblStatus.setForeground(Color.RED);
                lblStatus.setText("BLOCKED: " + ex.getMessage());
                JOptionPane.showMessageDialog(
                        this,
                        ex.getMessage(),
                        "Attendance Blocked (Anti-Proxy Check)",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        setVisible(true);
    }

    private void applyLocationPreset() {
        int idx = cmbLocationPreset.getSelectedIndex();
        String detectedIp = LocationValidator.detectLocalIPAddress();
        switch (idx) {
            case 0 -> { // Inside FSKTM Lecture Hall
                txtClientIP.setText(detectedIp);
                txtClientLat.setText("2.999950");
                txtClientLng.setText("101.707750");
            }
            case 1 -> { // Off-Campus (~2.7km away)
                txtClientIP.setText(detectedIp);
                txtClientLat.setText("3.021000");
                txtClientLng.setText("101.720000");
            }
            case 2 -> { // External Off-Campus IP
                txtClientIP.setText("49.245.88.12");
                txtClientLat.setText("2.999950");
                txtClientLng.setText("101.707750");
            }
            default -> {
                // Custom — leave fields editable as-is
            }
        }
    }

    private void loadLatestQRCode() {
        QRCode qr = controller.getLatestQRCode();
        if (qr == null) {
            txtSessionID.setText("");
            txtToken.setText("");
            lblQRDisplay.setIcon(null);
            lblQRDisplay.setText("No Active QR Code");
            lblQRInfo.setForeground(Color.RED);
            lblQRInfo.setText("Ask your lecturer to start a rotating QR session first.");
            return;
        }

        txtSessionID.setText(qr.getSessionID());
        txtToken.setText(qr.getToken() != null ? qr.getToken() : "");
        lblQRDisplay.setText("");
        lblQRDisplay.setIcon(generateQRImage(qr.getQrID() + "|" + qr.getSessionID() + "|" + qr.getToken()));

        boolean expired = !qr.isActive()
                || (qr.getExpiryDateandTime() != null && LocalDateTime.now().isAfter(qr.getExpiryDateandTime()));

        if (expired) {
            lblQRInfo.setForeground(Color.RED);
            lblQRInfo.setText("EXPIRED / ROTATED Token (" + qr.getToken() + ") — Click 'Refresh Active QR'!");
        } else {
            lblQRInfo.setForeground(new Color(0, 128, 0));
            String expStr = qr.getExpiryDateandTime() != null ? qr.getExpiryDateandTime().format(TIME_FMT) : "Active";
            lblQRInfo.setText("ACTIVE Token: " + qr.getToken() + " | Valid until " + expStr);
        }
    }

    private ImageIcon generateQRImage(String text) {
        try {
            QRCodeWriter qrWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrWriter.encode(text, BarcodeFormat.QR_CODE, 200, 200);

            BufferedImage image = new BufferedImage(200, 200, BufferedImage.TYPE_INT_RGB);
            for (int x = 0; x < 200; x++) {
                for (int y = 0; y < 200; y++) {
                    image.setRGB(x, y, bitMatrix.get(x, y) ? Color.BLACK.getRGB() : Color.WHITE.getRGB());
                }
            }
            return new ImageIcon(image);
        } catch (Exception e) {
            return null;
        }
    }
}