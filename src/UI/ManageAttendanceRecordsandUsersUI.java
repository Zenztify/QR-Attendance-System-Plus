package UI;

import javax.swing.*;
import java.awt.*;

public class ManageAttendanceRecordsandUsersUI extends JFrame {

    public ManageAttendanceRecordsandUsersUI() {

        Color plum = new Color(102, 51, 102);

        setTitle("Admin Management");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(Color.WHITE);

        JLabel title = new JLabel("ADMIN MANAGEMENT", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(plum);

        JPanel buttonPanel = new JPanel(new GridLayout(3, 1, 20, 20));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(40, 120, 40, 120));

        JButton btnStudents = new JButton("Manage Students");
        JButton btnLecturers = new JButton("Manage Lecturers");
        JButton btnAttendance = new JButton("Manage Attendance Records");

        Font buttonFont = new Font("Segoe UI", Font.BOLD, 16);

        btnStudents.setFont(buttonFont);
        btnLecturers.setFont(buttonFont);
        btnAttendance.setFont(buttonFont);

        btnStudents.setBackground(plum);
        btnStudents.setForeground(Color.WHITE);

        btnLecturers.setBackground(plum);
        btnLecturers.setForeground(Color.WHITE);

        btnAttendance.setBackground(plum);
        btnAttendance.setForeground(Color.WHITE);

        btnStudents.addActionListener(e ->
                JOptionPane.showMessageDialog(this, "Student Management Module"));

        btnLecturers.addActionListener(e ->
                JOptionPane.showMessageDialog(this, "Lecturer Management Module"));

        btnAttendance.addActionListener(e ->
                JOptionPane.showMessageDialog(this, "Attendance Records Management Module"));

        buttonPanel.add(btnStudents);
        buttonPanel.add(btnLecturers);
        buttonPanel.add(btnAttendance);

        mainPanel.add(title, BorderLayout.NORTH);
        mainPanel.add(buttonPanel, BorderLayout.CENTER);

        add(mainPanel);

        setVisible(true);
    }
}