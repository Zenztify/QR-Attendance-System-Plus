package UI;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

import Controller.ViewAttendanceRecordsController;
import Model.AttendanceRecord;
import Model.Session;

public class MyAttendanceRecordsUI extends JFrame {

    public MyAttendanceRecordsUI() {

        Color plum = new Color(102,51,102);

        setTitle("My Attendance Records");
        setSize(900,600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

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
                controller.getAttendanceRecordsByMatricNo(
                        Session.currentMatricNo);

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

        add(new JScrollPane(table));

        setVisible(true);
    }
}