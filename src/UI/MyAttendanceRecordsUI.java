package UI;

import Controller.ViewAttendanceRecordsController;
import Model.AttendanceRecord;
import Model.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class MyAttendanceRecordsUI extends JFrame {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public MyAttendanceRecordsUI() {

        Color plum = new Color(102, 51, 102);

        setTitle("My Attendance Records");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel(
                "MY ATTENDANCE RECORDS (" + (Session.currentMatricNo != null ? Session.currentMatricNo : "") + ")",
                SwingConstants.CENTER
        );
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(plum);

        String[] columns = {
                "Attendance ID",
                "Student Name",
                "Matric Number",
                "Session ID",
                "Course",
                "Timestamp",
                "Status"
        };

        ViewAttendanceRecordsController controller = new ViewAttendanceRecordsController();
        ArrayList<AttendanceRecord> records =
                controller.getAttendanceRecordsByMatricNo(Session.currentMatricNo);

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (AttendanceRecord record : records) {
            model.addRow(new Object[]{
                    record.getAttendanceID(),
                    record.getStudentName(),
                    record.getMatricNo(),
                    record.getSessionID(),
                    record.getCourseCode(),
                    record.getScanTime() != null ? record.getScanTime().format(TIME_FMT) : "-",
                    record.getStatus()
            });
        }

        JTable table = new JTable(model);
        table.setRowHeight(25);

        mainPanel.add(title, BorderLayout.NORTH);
        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        add(mainPanel);
        setVisible(true);
    }
}