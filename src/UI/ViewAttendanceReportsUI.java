package UI;

import Controller.ViewAttendanceReportsController;

import javax.swing.*;
import java.awt.*;

public class ViewAttendanceReportsUI extends JFrame {

    public ViewAttendanceReportsUI() {

        Color plum = new Color(102, 51, 102);

        ViewAttendanceReportsController controller = new ViewAttendanceReportsController();

        int total = controller.getTotalAttendance();
        int present = controller.getPresentCount();
        int absent = controller.getAbsentCount();
        double rate = controller.getAttendanceRate();

        setTitle("Attendance Reports");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(Color.WHITE);

        JLabel title = new JLabel("ATTENDANCE REPORTS", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(plum);

        JPanel topPanel = new JPanel();
        topPanel.setBackground(Color.WHITE);

        JLabel lblCourse = new JLabel("Course:");

        JComboBox<String> cmbCourse = new JComboBox<>();
        cmbCourse.addItem("SSW3302");
        cmbCourse.addItem("SSW3201");

        JButton btnGenerate = new JButton("Generate Report");
        btnGenerate.setBackground(plum);
        btnGenerate.setForeground(Color.WHITE);
        btnGenerate.setFocusPainted(false);
        btnGenerate.setPreferredSize(new Dimension(140, 35));

        topPanel.add(lblCourse);
        topPanel.add(cmbCourse);
        topPanel.add(btnGenerate);

        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 20, 20));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(40, 30, 40, 30));

        statsPanel.add(createCard("Total Records", String.valueOf(total), plum));
        statsPanel.add(createCard("Present", String.valueOf(present), plum));
        statsPanel.add(createCard("Absent", String.valueOf(absent), plum));
        statsPanel.add(createCard("Attendance Rate", String.format("%.1f%%", rate), plum));

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);

        centerPanel.add(topPanel, BorderLayout.NORTH);
        centerPanel.add(statsPanel, BorderLayout.CENTER);

        mainPanel.add(title, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);

        setVisible(true);
    }

    private JPanel createCard(String title, String value, Color plum) {

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(248, 244, 248));
        card.setBorder(BorderFactory.createLineBorder(plum, 2));

        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JLabel lblValue = new JLabel(value, SwingConstants.CENTER);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblValue.setForeground(plum);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);

        return card;
    }
}