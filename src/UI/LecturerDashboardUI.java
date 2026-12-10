package UI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LecturerDashboardUI extends JFrame {

    public LecturerDashboardUI(String lecturerName) {

        setTitle("Lecturer Dashboard");
        setSize(900,600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        Color plum = new Color(102,51,102);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        JLabel title = new JLabel("QR ATTENDANCE SYSTEM", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(plum);
        title.setBorder(new EmptyBorder(20,0,20,0));

        JPanel centerPanel = new JPanel();
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setLayout(new GridLayout(5,1,20,20));
        centerPanel.setBorder(new EmptyBorder(30,150,30,150));

        JLabel welcome = new JLabel("Welcome " + lecturerName, SwingConstants.CENTER);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JButton btnGenerateQR = new JButton("Generate QR Code");
        JButton btnViewRecords = new JButton("View Attendance Records");
        JButton btnViewReports = new JButton("View Attendance Reports");
        JButton btnLogout = new JButton("Logout");

        JButton[] buttons = {
                btnGenerateQR,
                btnViewRecords,
                btnViewReports,
                btnLogout
        };

        for(JButton btn : buttons){
            btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
            btn.setBackground(plum);
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
        }

        btnGenerateQR.addActionListener(e ->
                new GenerateQRUI());

        btnViewRecords.addActionListener(e ->
                new ViewAttendanceRecordsUI());

        btnViewReports.addActionListener(e ->
                new ViewAttendanceReportsUI());

        btnLogout.addActionListener(e -> {
            dispose();
            new LoginUI();
        });

        centerPanel.add(welcome);
        centerPanel.add(btnGenerateQR);
        centerPanel.add(btnViewRecords);
        centerPanel.add(btnViewReports);
        centerPanel.add(btnLogout);

        mainPanel.add(title, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);

        setVisible(true);
    }
}