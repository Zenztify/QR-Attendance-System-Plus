package UI;

import Controller.ViewAttendanceRecordsController;
import Model.AttendanceRecord;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class ViewAttendanceRecordsUI extends JFrame {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String[] COLUMNS = {
            "Attendance ID",
            "Student Name",
            "Matric Number",
            "Session ID",
            "Course",
            "Timestamp",
            "Status"
    };

    private final ViewAttendanceRecordsController controller;
    private final DefaultTableModel tableModel;
    private final JComboBox<String> cmbCourse;
    private final JComboBox<String> cmbSession;
    private final JLabel lblCount;

    public ViewAttendanceRecordsUI() {

        controller = new ViewAttendanceRecordsController();
        Color plum = new Color(102, 51, 102);

        setTitle("Attendance Records");
        setSize(950, 620);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel headerPanel = new JPanel(new BorderLayout(0, 10));
        headerPanel.setBackground(Color.WHITE);

        JLabel title = new JLabel("ATTENDANCE RECORDS", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(plum);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));
        filterPanel.setBackground(Color.WHITE);

        cmbCourse = new JComboBox<>();
        for (String course : controller.getCourseCodes()) {
            cmbCourse.addItem(course);
        }

        cmbSession = new JComboBox<>();
        for (String session : controller.getSessionIDs()) {
            cmbSession.addItem(session);
        }

        JButton btnView = new JButton("View Records");
        btnView.setBackground(plum);
        btnView.setForeground(Color.WHITE);
        btnView.setFocusPainted(false);

        filterPanel.add(new JLabel("Course:"));
        filterPanel.add(cmbCourse);
        filterPanel.add(new JLabel("Session:"));
        filterPanel.add(cmbSession);
        filterPanel.add(btnView);

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(filterPanel, BorderLayout.SOUTH);

        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(table);

        lblCount = new JLabel("Showing 0 record(s)");
        lblCount.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        btnView.addActionListener(e -> loadRecords());

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(lblCount, BorderLayout.SOUTH);

        add(mainPanel);
        loadRecords();
        setVisible(true);
    }

    private void loadRecords() {
        String selectedCourse = (String) cmbCourse.getSelectedItem();
        String selectedSession = (String) cmbSession.getSelectedItem();

        ArrayList<AttendanceRecord> records =
                controller.getAttendanceRecordsFiltered(selectedCourse, selectedSession);

        tableModel.setRowCount(0);
        for (AttendanceRecord record : records) {
            tableModel.addRow(new Object[]{
                    record.getAttendanceID(),
                    record.getStudentName(),
                    record.getMatricNo(),
                    record.getSessionID(),
                    record.getCourseCode(),
                    record.getScanTime() != null ? record.getScanTime().format(TIME_FMT) : "-",
                    record.getStatus()
            });
        }

        lblCount.setText(records.isEmpty()
                ? "No attendance records available"
                : "Showing " + records.size() + " record(s)");
    }
}
