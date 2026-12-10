package UI;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import Controller.ViewAttendanceRecordsController;
import Model.AttendanceRecord;
import java.util.ArrayList;

public class ViewAttendanceRecordsUI extends JFrame {
    public ViewAttendanceRecordsUI() {

        Color plum = new Color(102,51,102);

        setTitle("Attendance Records");
        setSize(900,600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(15,15));
        mainPanel.setBackground(Color.WHITE);

        JLabel title =
                new JLabel(
                        "ATTENDANCE RECORDS",
                        SwingConstants.CENTER);

        title.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        28));

        title.setForeground(plum);

        JPanel topPanel = new JPanel();
        topPanel.setBackground(Color.WHITE);

        JLabel lblCourse =
                new JLabel("Course:");

        JComboBox<String> cmbCourse =
                new JComboBox<>();

        cmbCourse.addItem("SSW3302");
        cmbCourse.addItem("SSW3201");

        JButton btnView =
                new JButton("View Records");

        btnView.setBackground(plum);
        btnView.setForeground(Color.WHITE);

        topPanel.add(lblCourse);
        topPanel.add(cmbCourse);
        topPanel.add(btnView);

        String[] columns = {
                "Attendance ID",
                "Student Name",
                "Matric Number",
                "Session ID",
                "Course",
                "Timestamp",
                "Status"
        };

        ViewAttendanceRecordsController controller =
                new ViewAttendanceRecordsController();

        ArrayList<AttendanceRecord> records =
                controller.getAttendanceRecords();

        Object[][] data = new Object[records.size()][7];

        for (int i = 0; i < records.size(); i++) {

            AttendanceRecord record = records.get(i);

            data[i][0] = record.getAttendanceID();
            data[i][1] = record.getStudentName();
            data[i][2] = record.getMatricNo();
            data[i][3] = record.getSessionID();
            data[i][4] = record.getCourseCode();
            data[i][5] = record.getScanTime();
            data[i][6] = record.getStatus();
        }

        JTable table =
                new JTable(
                        new DefaultTableModel(
                                data,
                                columns));

        table.setRowHeight(25);

        JScrollPane scrollPane =
                new JScrollPane(table);

        mainPanel.add(title,
                BorderLayout.NORTH);

        mainPanel.add(topPanel,
                BorderLayout.CENTER);

        mainPanel.add(scrollPane,
                BorderLayout.SOUTH);

        add(mainPanel);

        setVisible(true);
    }
}
