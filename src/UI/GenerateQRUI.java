package UI;

import Controller.GenerateQRController;
import Controller.QRWebServer;
import Model.CurrentSession;
import Model.QRCode;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URI;
import java.time.format.DateTimeFormatter;

public class GenerateQRUI extends JFrame {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Color plum = new Color(102, 51, 102);
    private final GenerateQRController controller;

    private final JComboBox<String> cmbSessionID;
    private final JTextField txtExpiryMinutes;
    private final JComboBox<String> cmbHostIp;
    private final JButton btnGenerate;
    private final JButton btnOpenBrowser;
    private final JLabel lblQRDisplay;
    private final JLabel lblSessionInfo;
    private final JTextField txtScanUrl;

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

        setTitle("Generate Scannable QR Code");
        setSize(620, 770);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(15, 25, 15, 25));

        JLabel title = new JLabel("GENERATE QR CODE", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(plum);

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 12, 10));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(10, 35, 10, 35));

        cmbSessionID = new JComboBox<>();
        for (String session : controller.getAvailableSessions()) {
            cmbSessionID.addItem(session);
        }

        txtExpiryMinutes = new JTextField("15");

        cmbHostIp = new JComboBox<>();
        cmbHostIp.setEditable(true);
        for (String ip : QRWebServer.getAvailableLanIps()) {
            cmbHostIp.addItem(ip);
        }

        formPanel.add(new JLabel("Class Session ID:"));
        formPanel.add(cmbSessionID);
        formPanel.add(new JLabel("Expiry (Minutes):"));
        formPanel.add(txtExpiryMinutes);
        formPanel.add(new JLabel("Laptop Wi-Fi / Hotspot IP:"));
        formPanel.add(cmbHostIp);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        btnPanel.setBackground(Color.WHITE);

        btnGenerate = new JButton("Generate QR");
        btnGenerate.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnGenerate.setBackground(plum);
        btnGenerate.setForeground(Color.WHITE);
        btnGenerate.setFocusPainted(false);

        btnOpenBrowser = new JButton("Open Check-In Link");
        btnOpenBrowser.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnOpenBrowser.setBackground(new Color(235, 225, 235));
        btnOpenBrowser.setForeground(plum);
        btnOpenBrowser.setFocusPainted(false);
        btnOpenBrowser.setEnabled(false);

        btnPanel.add(btnGenerate);
        btnPanel.add(btnOpenBrowser);

        JPanel topPanel = new JPanel(new BorderLayout(0, 6));
        topPanel.setBackground(Color.WHITE);
        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(btnPanel, BorderLayout.SOUTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 8));
        centerPanel.setBackground(Color.WHITE);

        JLabel lblQRTitle = new JLabel("Scan with Smartphone Camera (Same Wi-Fi / Hotspot)", SwingConstants.CENTER);
        lblQRTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblQRTitle.setForeground(plum);

        lblQRDisplay = new JLabel("Click 'Generate QR' to create a scannable QR code", SwingConstants.CENTER);
        lblQRDisplay.setPreferredSize(new Dimension(300, 300));
        lblQRDisplay.setBorder(BorderFactory.createLineBorder(plum, 2));

        JPanel qrWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        qrWrap.setBackground(Color.WHITE);
        qrWrap.add(lblQRDisplay);

        JPanel footerPanel = new JPanel(new GridLayout(2, 1, 0, 6));
        footerPanel.setBackground(Color.WHITE);

        lblSessionInfo = new JLabel("Server running on port " + QRWebServer.getActivePort(), SwingConstants.CENTER);
        lblSessionInfo.setFont(new Font("Segoe UI", Font.BOLD, 13));

        txtScanUrl = new JTextField();
        txtScanUrl.setEditable(false);
        txtScanUrl.setHorizontalAlignment(JTextField.CENTER);
        txtScanUrl.setFont(new Font("Consolas", Font.PLAIN, 12));

        footerPanel.add(lblSessionInfo);
        footerPanel.add(txtScanUrl);

        centerPanel.add(lblQRTitle, BorderLayout.NORTH);
        centerPanel.add(qrWrap, BorderLayout.CENTER);
        centerPanel.add(footerPanel, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        add(mainPanel);

        btnGenerate.addActionListener(e -> {
            try {
                String sessionID = (String) cmbSessionID.getSelectedItem();
                int expiryMinutes;
                try {
                    expiryMinutes = Integer.parseInt(txtExpiryMinutes.getText().trim());
                } catch (NumberFormatException nfe) {
                    throw new IllegalArgumentException("Expiry minutes must be a valid whole number.");
                }

                String hostIp = String.valueOf(cmbHostIp.getSelectedItem()).trim();
                String qrID = "QR" + System.currentTimeMillis();
                QRCode qrCode = controller.generateQRCode(qrID, sessionID, expiryMinutes);

                CurrentSession.currentSessionID = qrCode.getSessionID();
                lastScanUrl = QRWebServer.buildScanUrl(hostIp, qrCode.getSessionID(), qrCode.getQrID());

                lblQRDisplay.setText("");
                lblQRDisplay.setIcon(generateQRImage(lastScanUrl));
                txtScanUrl.setText(lastScanUrl);
                btnOpenBrowser.setEnabled(true);

                lblSessionInfo.setForeground(new Color(0, 128, 0));
                lblSessionInfo.setText(
                        "Session: " + qrCode.getSessionID()
                                + " | QR: " + qrCode.getQrID()
                                + " | Expires: " + qrCode.getExpiryDateandTime().format(TIME_FMT)
                );

                JOptionPane.showMessageDialog(
                        this,
                        "Scannable QR Generated Successfully!\nStudents on the same Wi-Fi/hotspot can scan this QR with their phone camera."
                );
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Could not generate QR code:\n" + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        btnOpenBrowser.addActionListener(e -> {
            if (lastScanUrl != null && !lastScanUrl.isEmpty()) {
                try {
                    Desktop.getDesktop().browse(new URI(lastScanUrl));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Copy & open this URL in your browser:\n" + lastScanUrl);
                }
            }
        });

        setVisible(true);
    }

    private ImageIcon generateQRImage(String text) throws Exception {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, 290, 290);

        BufferedImage image = new BufferedImage(290, 290, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < 290; x++) {
            for (int y = 0; y < 290; y++) {
                image.setRGB(x, y, bitMatrix.get(x, y) ? Color.BLACK.getRGB() : Color.WHITE.getRGB());
            }
        }
        return new ImageIcon(image);
    }
}