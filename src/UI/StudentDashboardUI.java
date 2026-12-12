package UI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class StudentDashboardUI extends JFrame {
    public StudentDashboardUI(String studentName) {

        Color plum = new Color(102, 51, 102);

        setTitle("Student Dashboard");
        setSize(900,600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        JLabel title = new JLabel(
                "QR ATTENDANCE SYSTEM",
                SwingConstants.CENTER);

        title.setFont(new Font(
                "Segoe UI",
                Font.BOLD,
                28));

        title.setForeground(plum);
        title.setBorder(new EmptyBorder(20,0,20,0));

        JPanel centerPanel = new JPanel();
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setLayout(new GridLayout(5,1,20,20));
        centerPanel.setBorder(
                new EmptyBorder(30,150,30,150));

        JLabel welcome =
                new JLabel(
                        "Welcome " + studentName,
                        SwingConstants.CENTER);

        welcome.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        20));

        JButton btnAttendance =
                new JButton("Mark Attendance");

        JButton btnRecords =
                new JButton("View Attendance Records");

        JButton btnReports =
                new JButton("View Attendance Reports");

        JButton btnLogout =
                new JButton("Logout");

        JButton[] buttons = {
                btnAttendance,
                btnRecords,
                btnReports,
                btnLogout
        };

        for (JButton btn : buttons) {

            btn.setFont(
                    new Font(
                            "Segoe UI",
                            Font.BOLD,
                            16));

            btn.setBackground(plum);
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
        }

        btnAttendance.addActionListener(e ->
                new MarkAttendanceUI());

        btnRecords.addActionListener(e ->
                new MyAttendanceRecordsUI());

        btnReports.addActionListener(e ->
                new ViewAttendanceReportsUI(Model.Session.currentMatricNo));

        btnLogout.addActionListener(e -> {
            dispose();
            new LoginUI();
        });

        centerPanel.add(welcome);
        centerPanel.add(btnAttendance);
        centerPanel.add(btnRecords);
        centerPanel.add(btnReports);
        centerPanel.add(btnLogout);

        mainPanel.add(title, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);

        setVisible(true);
    }

    public static void main(String[] args) {
        new StudentDashboardUI("Aisha Bah");
    }
}
