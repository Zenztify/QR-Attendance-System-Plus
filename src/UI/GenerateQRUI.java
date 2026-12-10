package UI;

import Controller.GenerateQRController;
import Controller.GenerateQRController.SessionGeofence;
import Controller.QRWebServer;
import Model.CurrentSession;
import Model.QRCode;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.net.URI;
import java.time.format.DateTimeFormatter;

public class GenerateQRUI extends JFrame {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final Color plum = new Color(102, 51, 102);
    private final GenerateQRController controller;

    private final JComboBox<String> cmbSessionID;
    private final JComboBox<Integer> cmbRotationSeconds;
    private final JComboBox<String> cmbHostIp;
    private final JButton btnStartRotating;
    private final JButton btnStopSession;
    private final JButton btnOpenBrowser;
    private final JButton btnEditGeofence;

    private final JLabel lblQRDisplay;
    private final JLabel lblActiveToken;
    private final JLabel lblCountdown;
    private final JLabel lblPrevToken;
    private final JTextField txtScanUrl;
    private final JLabel lblGeofenceInfo;

    private Timer rotationTimer;
    private int secondsRemaining = 0;
    private int currentInterval = 15;
    private String activeSessionID = null;
    private String lastActiveToken = null;
    private String lastScanUrl = "";

    public GenerateQRUI() {

        controller = new GenerateQRController();
        try {
            QRWebServer.startIfNeeded();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Warning: Local phone-scan server could not start:\n" + ex.getMessage(),
                    "Server Warning",
                    JOptionPane.WARNING_MESSAGE
            );
        }

        setTitle("Generate Dynamic Rotating QR Code (Phone Scannable — Sprint 2)");
        setSize(720, 840);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(14, 24, 14, 24));

        JLabel title = new JLabel("DYNAMIC ROTATING QR CODE", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(plum);

        JPanel controlsPanel = new JPanel(new GridBagLayout());
        controlsPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbSessionID = new JComboBox<>();
        for (String session : controller.getAvailableSessions()) {
            cmbSessionID.addItem(session);
        }

        cmbRotationSeconds = new JComboBox<>(new Integer[]{10, 12, 15});
        cmbRotationSeconds.setSelectedItem(15);

        cmbHostIp = new JComboBox<>();
        cmbHostIp.setEditable(true);
        for (String ip : QRWebServer.getAvailableLanIps()) {
            cmbHostIp.addItem(ip);
        }

        btnStartRotating = createButton("Start Rotating QR", plum);
        btnStopSession = createButton("Stop Session", new Color(165, 42, 42));
        btnStopSession.setEnabled(false);
        btnOpenBrowser = createButton("Open Check-In Link", new Color(70, 110, 150));
        btnOpenBrowser.setEnabled(false);

        gbc.gridx = 0; gbc.gridy = 0;
        controlsPanel.add(new JLabel("Session ID:"), gbc);
        gbc.gridx = 1;
        controlsPanel.add(cmbSessionID, gbc);

        gbc.gridx = 2;
        controlsPanel.add(new JLabel("Refresh Interval (s):"), gbc);
        gbc.gridx = 3;
        controlsPanel.add(cmbRotationSeconds, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        controlsPanel.add(new JLabel("Laptop Wi-Fi / Hotspot IP:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        controlsPanel.add(cmbHostIp, gbc);
        gbc.gridwidth = 1;

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        buttonRow.setBackground(Color.WHITE);
        buttonRow.add(btnStartRotating);
        buttonRow.add(btnStopSession);
        buttonRow.add(btnOpenBrowser);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        controlsPanel.add(buttonRow, gbc);

        JPanel topPanel = new JPanel(new BorderLayout(0, 6));
        topPanel.setBackground(Color.WHITE);
        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(controlsPanel, BorderLayout.CENTER);

        JPanel qrPanel = new JPanel(new BorderLayout(0, 6));
        qrPanel.setBackground(Color.WHITE);

        lblActiveToken = new JLabel("Status: Idle (Click 'Start Rotating QR' — students scan with phone camera)", SwingConstants.CENTER);
        lblActiveToken.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblActiveToken.setForeground(plum);

        lblQRDisplay = new JLabel("Scannable Rotating QR Code Will Appear Here", SwingConstants.CENTER);
        lblQRDisplay.setPreferredSize(new Dimension(290, 290));
        lblQRDisplay.setBorder(BorderFactory.createLineBorder(plum, 2));

        JPanel qrWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        qrWrapper.setBackground(Color.WHITE);
        qrWrapper.add(lblQRDisplay);

        JPanel statusStack = new JPanel(new GridLayout(3, 1, 0, 4));
        statusStack.setBackground(Color.WHITE);

        lblCountdown = new JLabel("Server running on port " + QRWebServer.getActivePort() + " (same Wi-Fi / hotspot).", SwingConstants.CENTER);
        lblCountdown.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblCountdown.setForeground(new Color(0, 128, 0));

        lblPrevToken = new JLabel("Last Invalidated Token: (none yet)", SwingConstants.CENTER);
        lblPrevToken.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblPrevToken.setForeground(Color.GRAY);

        txtScanUrl = new JTextField();
        txtScanUrl.setEditable(false);
        txtScanUrl.setHorizontalAlignment(JTextField.CENTER);
        txtScanUrl.setFont(new Font("Consolas", Font.PLAIN, 12));

        statusStack.add(lblCountdown);
        statusStack.add(lblPrevToken);
        statusStack.add(txtScanUrl);

        qrPanel.add(lblActiveToken, BorderLayout.NORTH);
        qrPanel.add(qrWrapper, BorderLayout.CENTER);
        qrPanel.add(statusStack, BorderLayout.SOUTH);

        JPanel geofencePanel = new JPanel(new BorderLayout(10, 5));
        geofencePanel.setBackground(new Color(248, 244, 248));
        geofencePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(plum, 1),
                new EmptyBorder(10, 12, 10, 12)
        ));

        lblGeofenceInfo = new JLabel("", SwingConstants.LEFT);
        lblGeofenceInfo.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        btnEditGeofence = createButton("Configure Geofence / IP", plum);
        btnEditGeofence.setFont(new Font("Segoe UI", Font.BOLD, 12));

        geofencePanel.add(lblGeofenceInfo, BorderLayout.CENTER);
        geofencePanel.add(btnEditGeofence, BorderLayout.EAST);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(qrPanel, BorderLayout.CENTER);
        mainPanel.add(geofencePanel, BorderLayout.SOUTH);

        add(mainPanel);

        refreshGeofenceBanner();

        cmbSessionID.addActionListener(e -> refreshGeofenceBanner());
        btnEditGeofence.addActionListener(e -> showGeofenceDialog());
        btnStartRotating.addActionListener(e -> startRotation());
        btnStopSession.addActionListener(e -> stopRotation(true));
        btnOpenBrowser.addActionListener(e -> {
            if (lastScanUrl != null && !lastScanUrl.isEmpty()) {
                try {
                    Desktop.getDesktop().browse(new URI(lastScanUrl));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Copy & open this URL:\n" + lastScanUrl);
                }
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                stopRotation(false);
            }
        });

        setVisible(true);
    }

    private void startRotation() {
        activeSessionID = (String) cmbSessionID.getSelectedItem();
        Integer interval = (Integer) cmbRotationSeconds.getSelectedItem();
        currentInterval = (interval != null) ? interval : 15;

        if (!rotateNow()) {
            return;
        }

        cmbSessionID.setEnabled(false);
        cmbRotationSeconds.setEnabled(false);
        cmbHostIp.setEnabled(false);
        btnStartRotating.setEnabled(false);
        btnStopSession.setEnabled(true);
        btnOpenBrowser.setEnabled(true);

        if (rotationTimer != null && rotationTimer.isRunning()) {
            rotationTimer.stop();
        }

        rotationTimer = new Timer(1000, e -> {
            secondsRemaining--;
            if (secondsRemaining <= 0) {
                rotateNow();
            } else {
                updateCountdownLabel();
            }
        });
        rotationTimer.start();
    }

    private boolean rotateNow() {
        try {
            if (lastActiveToken != null) {
                lblPrevToken.setForeground(new Color(180, 30, 30));
                lblPrevToken.setText("Last Invalidated Token (Rejected if scanned): " + lastActiveToken);
            }

            QRCode qrCode = controller.generateRotatingQRCode(activeSessionID, currentInterval);
            CurrentSession.currentSessionID = qrCode.getSessionID();
            lastActiveToken = qrCode.getToken();
            secondsRemaining = currentInterval;

            String hostIp = String.valueOf(cmbHostIp.getSelectedItem()).trim();
            lastScanUrl = QRWebServer.buildRotatingScanUrl(hostIp, qrCode.getSessionID(), qrCode.getToken());

            lblQRDisplay.setText("");
            lblQRDisplay.setIcon(generateQRImage(lastScanUrl));
            txtScanUrl.setText(lastScanUrl);

            lblActiveToken.setText("Session: " + qrCode.getSessionID()
                    + "  |  Active Token: " + qrCode.getToken()
                    + "  |  Expires: " + qrCode.getExpiryDateandTime().format(TIME_FMT));

            updateCountdownLabel();
            return true;
        } catch (Exception ex) {
            stopRotation(false);
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to generate rotating QR code:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return false;
        }
    }

    private void updateCountdownLabel() {
        lblCountdown.setForeground(secondsRemaining <= 4 ? new Color(200, 100, 0) : new Color(0, 128, 0));
        lblCountdown.setText("Active — Phone-scannable QR rotating in " + secondsRemaining + "s...");
    }

    private void stopRotation(boolean showNotice) {
        if (rotationTimer != null) {
            rotationTimer.stop();
            rotationTimer = null;
        }
        if (activeSessionID != null) {
            controller.stopSessionQR(activeSessionID);
            if (lastActiveToken != null) {
                lblPrevToken.setForeground(new Color(180, 30, 30));
                lblPrevToken.setText("Last Invalidated Token (Session Stopped): " + lastActiveToken);
            }
        }

        cmbSessionID.setEnabled(true);
        cmbRotationSeconds.setEnabled(true);
        cmbHostIp.setEnabled(true);
        btnStartRotating.setEnabled(true);
        btnStopSession.setEnabled(false);

        lblCountdown.setForeground(Color.RED);
        lblCountdown.setText("Session Stopped — All QR tokens for this session are now invalidated.");

        if (showNotice) {
            JOptionPane.showMessageDialog(this, "QR session stopped. Previous QR tokens are immediately invalidated.");
        }
    }

    private void refreshGeofenceBanner() {
        String sessionID = (String) cmbSessionID.getSelectedItem();
        if (sessionID == null) {
            return;
        }
        SessionGeofence geo = controller.getSessionGeofence(sessionID);
        lblGeofenceInfo.setText(String.format(
                "<html><b>Geofence (%s):</b> Lat %.6f, Lng %.6f | Radius: %.0f m<br/><b>Campus IP Prefixes:</b> %s</html>",
                sessionID, geo.allowedLat, geo.allowedLng, geo.allowedRadiusMeters, geo.allowedIpPrefixes
        ));
    }

    private void showGeofenceDialog() {
        String sessionID = (String) cmbSessionID.getSelectedItem();
        if (sessionID == null) {
            return;
        }
        SessionGeofence geo = controller.getSessionGeofence(sessionID);

        JTextField txtLat = new JTextField(String.valueOf(geo.allowedLat));
        JTextField txtLng = new JTextField(String.valueOf(geo.allowedLng));
        JTextField txtRadius = new JTextField(String.valueOf(geo.allowedRadiusMeters));
        JTextField txtIps = new JTextField(geo.allowedIpPrefixes);

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 8));
        form.add(new JLabel("Lecture Hall Latitude:"));
        form.add(txtLat);
        form.add(new JLabel("Lecture Hall Longitude:"));
        form.add(txtLng);
        form.add(new JLabel("Allowed Radius (meters):"));
        form.add(txtRadius);
        form.add(new JLabel("Allowed Campus IP Prefixes (CSV):"));
        form.add(txtIps);

        int res = JOptionPane.showConfirmDialog(
                this,
                form,
                "Configure Geofence & Campus IP (" + sessionID + ")",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (res == JOptionPane.OK_OPTION) {
            try {
                controller.updateSessionGeofence(
                        sessionID,
                        Double.parseDouble(txtLat.getText().trim()),
                        Double.parseDouble(txtLng.getText().trim()),
                        Double.parseDouble(txtRadius.getText().trim()),
                        txtIps.getText().trim()
                );
                refreshGeofenceBanner();
                JOptionPane.showMessageDialog(this, "Geofence & Campus IP settings saved for " + sessionID + ".");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }

    private ImageIcon generateQRImage(String text) throws Exception {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, 280, 280);

        BufferedImage image = new BufferedImage(280, 280, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < 280; x++) {
            for (int y = 0; y < 280; y++) {
                image.setRGB(x, y, bitMatrix.get(x, y) ? Color.BLACK.getRGB() : Color.WHITE.getRGB());
            }
        }
        return new ImageIcon(image);
    }
}