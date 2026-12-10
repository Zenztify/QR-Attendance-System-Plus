package UI;

import Controller.GenerateQRController;
import Model.CurrentSession;
import Model.QRCode;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

public class GenerateQRUI extends JFrame {

    private JComboBox<String> cmbSessionID;
    private JTextField txtExpiryMinutes;
    private JButton btnGenerate;
    private JLabel lblQRDisplay;
    private JLabel lblSessionInfo;

    public GenerateQRUI() {

        Color plum = new Color(102, 51, 102);

        setTitle("Generate QR Code");
        setSize(550, 700);
        setLayout(null);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Color.WHITE);

        JLabel title = new JLabel("GENERATE QR CODE", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(plum);
        title.setBounds(0, 20, 550, 40);
        add(title);

        JLabel lblSessionID = new JLabel("Session ID:");
        lblSessionID.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblSessionID.setBounds(70, 100, 100, 30);
        add(lblSessionID);

        cmbSessionID = new JComboBox<>();
        cmbSessionID.addItem("SESS001");
        cmbSessionID.addItem("SESS002");
        cmbSessionID.addItem("SESS003");
        cmbSessionID.setBounds(200, 100, 200, 35);
        add(cmbSessionID);

        JLabel lblExpiry = new JLabel("Expiry (Minutes):");
        lblExpiry.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblExpiry.setBounds(70, 160, 120, 30);
        add(lblExpiry);

        txtExpiryMinutes = new JTextField("120");
        txtExpiryMinutes.setBounds(200, 160, 200, 35);
        add(txtExpiryMinutes);

        btnGenerate = new JButton("Generate QR");
        btnGenerate.setBounds(180, 230, 170, 40);
        btnGenerate.setBackground(plum);
        btnGenerate.setForeground(Color.WHITE);
        btnGenerate.setFocusPainted(false);
        add(btnGenerate);

        JLabel lblQRTitle =
                new JLabel("Generated QR Code", SwingConstants.CENTER);

        lblQRTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblQRTitle.setForeground(plum);
        lblQRTitle.setBounds(125, 300, 300, 25);
        add(lblQRTitle);

        lblQRDisplay = new JLabel("", SwingConstants.CENTER);
        lblQRDisplay.setBounds(125, 340, 300, 300);
        lblQRDisplay.setBorder(BorderFactory.createLineBorder(plum, 2));
        add(lblQRDisplay);

        lblSessionInfo = new JLabel("", SwingConstants.CENTER);
        lblSessionInfo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSessionInfo.setBounds(75, 650, 400, 25);
        add(lblSessionInfo);

        btnGenerate.addActionListener(e -> {

            try {

                String sessionID =
                        (String) cmbSessionID.getSelectedItem();

                int expiryMinutes =
                        Integer.parseInt(txtExpiryMinutes.getText());

                String qrID =
                        "QR" + System.currentTimeMillis();

                GenerateQRController controller =
                        new GenerateQRController();

                QRCode qrCode =
                        controller.generateQRCode(
                                qrID,
                                sessionID,
                                expiryMinutes);

                CurrentSession.currentSessionID =
                        qrCode.getSessionID();

                lblQRDisplay.setIcon(
                        generateQRImage(qrCode.getSessionID()));

                lblSessionInfo.setText(
                        "Session: " +
                                qrCode.getSessionID() +
                                " | Expiry: " +
                                expiryMinutes +
                                " minutes");

                JOptionPane.showMessageDialog(
                        this,
                        "QR Generated Successfully");

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter valid data.\n\n"
                                + ex.getMessage());
            }
        });

        setVisible(true);
    }

    private ImageIcon generateQRImage(String text) throws Exception {

        QRCodeWriter qrCodeWriter = new QRCodeWriter();

        BitMatrix bitMatrix =
                qrCodeWriter.encode(
                        text,
                        BarcodeFormat.QR_CODE,
                        300,
                        300);

        BufferedImage image =
                new BufferedImage(
                        300,
                        300,
                        BufferedImage.TYPE_INT_RGB);

        for (int x = 0; x < 300; x++) {

            for (int y = 0; y < 300; y++) {

                image.setRGB(
                        x,
                        y,
                        bitMatrix.get(x, y)
                                ? Color.BLACK.getRGB()
                                : Color.WHITE.getRGB());
            }
        }

        return new ImageIcon(image);
    }
}