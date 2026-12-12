package UI;

import Controller.GenerateQRController;
import Model.CurrentSession;
import Model.QRCode;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.time.format.DateTimeFormatter;

public class GenerateQRUI extends JFrame {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private JComboBox<String> cmbSessionID;
    private JTextField txtExpiryMinutes;
    private JButton btnGenerate;
    private JLabel lblQRDisplay;
    private JLabel lblSessionInfo;
    private GenerateQRController controller;

    public GenerateQRUI() {

        controller = new GenerateQRController();
        Color plum = new Color(102, 51, 102);

        setTitle("Generate QR Code");
        setSize(560, 720);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Color.WHITE);

        JLabel title = new JLabel("GENERATE QR CODE", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(plum);
        title.setBounds(0, 20, 560, 40);
        add(title);

        JLabel lblSessionID = new JLabel("Session ID:");
        lblSessionID.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblSessionID.setBounds(70, 95, 120, 30);
        add(lblSessionID);

        cmbSessionID = new JComboBox<>();
        for (String session : controller.getAvailableSessions()) {
            cmbSessionID.addItem(session);
        }
        cmbSessionID.setBounds(210, 95, 220, 35);
        add(cmbSessionID);

        JLabel lblExpiry = new JLabel("Expiry (Minutes):");
        lblExpiry.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblExpiry.setBounds(70, 150, 130, 30);
        add(lblExpiry);

        txtExpiryMinutes = new JTextField("15");
        txtExpiryMinutes.setBounds(210, 150, 220, 35);
        add(txtExpiryMinutes);

        btnGenerate = new JButton("Generate QR");
        btnGenerate.setBounds(190, 210, 180, 40);
        btnGenerate.setBackground(plum);
        btnGenerate.setForeground(Color.WHITE);
        btnGenerate.setFocusPainted(false);
        add(btnGenerate);

        JLabel lblQRTitle = new JLabel("Generated QR Code", SwingConstants.CENTER);
        lblQRTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblQRTitle.setForeground(plum);
        lblQRTitle.setBounds(130, 275, 300, 25);
        add(lblQRTitle);

        lblQRDisplay = new JLabel("", SwingConstants.CENTER);
        lblQRDisplay.setBounds(130, 310, 300, 300);
        lblQRDisplay.setBorder(BorderFactory.createLineBorder(plum, 2));
        add(lblQRDisplay);

        lblSessionInfo = new JLabel("", SwingConstants.CENTER);
        lblSessionInfo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSessionInfo.setBounds(30, 625, 500, 35);
        add(lblSessionInfo);

        btnGenerate.addActionListener(e -> {
            try {
                String sessionID = (String) cmbSessionID.getSelectedItem();
                int expiryMinutes;
                try {
                    expiryMinutes = Integer.parseInt(txtExpiryMinutes.getText().trim());
                } catch (NumberFormatException nfe) {
                    throw new IllegalArgumentException("Expiry minutes must be a valid whole number.");
                }

                String qrID = "QR" + System.currentTimeMillis();
                QRCode qrCode = controller.generateQRCode(qrID, sessionID, expiryMinutes);

                CurrentSession.currentSessionID = qrCode.getSessionID();

                String qrPayload = qrCode.getQrID() + "|" + qrCode.getSessionID();
                lblQRDisplay.setIcon(generateQRImage(qrPayload));

                lblSessionInfo.setText(
                        "Session: " + qrCode.getSessionID()
                                + " | QR: " + qrCode.getQrID()
                                + " | Expires: " + qrCode.getExpiryDateandTime().format(TIME_FMT)
                );

                JOptionPane.showMessageDialog(this, "QR Generated Successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Could not generate QR code:\n" + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        setVisible(true);
    }

    private ImageIcon generateQRImage(String text) throws Exception {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, 300, 300);

        BufferedImage image = new BufferedImage(300, 300, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < 300; x++) {
            for (int y = 0; y < 300; y++) {
                image.setRGB(x, y, bitMatrix.get(x, y) ? Color.BLACK.getRGB() : Color.WHITE.getRGB());
            }
        }
        return new ImageIcon(image);
    }
}