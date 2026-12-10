package UI;

import javax.swing.*;
import java.awt.*;

public class AdminDashboardUI extends JFrame {

    public AdminDashboardUI() {

        Color plum = new Color(102, 51, 102);

        setTitle("Administrator Dashboard");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(Color.WHITE);

        JLabel title = new JLabel("WELCOME ADMINISTRATOR", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(plum);

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 20, 20));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(50, 150, 50, 150));

        JButton btnManage = new JButton("Manage Attendance Records and Users");
        JButton btnLogout = new JButton("Logout");

        Font buttonFont = new Font("Segoe UI", Font.BOLD, 16);

        btnManage.setFont(buttonFont);
        btnLogout.setFont(buttonFont);

        btnManage.setBackground(plum);
        btnManage.setForeground(Color.WHITE);

        btnLogout.setBackground(plum);
        btnLogout.setForeground(Color.WHITE);

        btnManage.addActionListener(e -> new ManageAttendanceRecordsandUsersUI());

        btnLogout.addActionListener(e -> {
            dispose();
            new LoginUI();
        });

        centerPanel.add(btnManage);
        centerPanel.add(btnLogout);

        mainPanel.add(title, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);

        setVisible(true);
    }
}