package UI;

import Controller.ViewAttendanceReportsController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ViewAttendanceReportsUI extends JFrame {

    private final ViewAttendanceReportsController controller;
    private final String studentMatricNo;
    private final JComboBox<String> cmbCourse;
    private final JLabel lblTotalVal;
    private final JLabel lblPresentVal;
    private final JLabel lblAbsentVal;
    private final JLabel lblRateVal;
    private final DefaultTableModel tableModel;

    public ViewAttendanceReportsUI() {
        this(null);
    }

    public ViewAttendanceReportsUI(String studentMatricNo) {

        this.controller = new ViewAttendanceReportsController();
        this.studentMatricNo = studentMatricNo;

        Color plum = new Color(102, 51, 102);
        boolean isStudentView = (studentMatricNo != null && !studentMatricNo.isEmpty());

        setTitle(isStudentView ? "My Attendance Report (" + studentMatricNo + ")" : "Course Attendance Reports");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(15, 25, 20, 25));

        JPanel headerPanel = new JPanel(new BorderLayout(0, 10));
        headerPanel.setBackground(Color.WHITE);

        JLabel title = new JLabel(
                isStudentView ? "MY ATTENDANCE REPORT" : "ATTENDANCE REPORTS",
                SwingConstants.CENTER
        );
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(plum);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));
        topPanel.setBackground(Color.WHITE);

        cmbCourse = new JComboBox<>();
        for (String course : controller.getCourseCodes()) {
            cmbCourse.addItem(course);
        }

        JButton btnGenerate = new JButton("Generate Report");
        btnGenerate.setBackground(plum);
        btnGenerate.setForeground(Color.WHITE);
        btnGenerate.setFocusPainted(false);
        btnGenerate.setPreferredSize(new Dimension(150, 32));

        topPanel.add(new JLabel("Course:"));
        topPanel.add(cmbCourse);
        topPanel.add(btnGenerate);

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(topPanel, BorderLayout.SOUTH);

        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 18, 18));
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setPreferredSize(new Dimension(0, 140));

        lblTotalVal = createValueLabel(plum);
        lblPresentVal = createValueLabel(new Color(0, 128, 0));
        lblAbsentVal = createValueLabel(new Color(180, 30, 30));
        lblRateVal = createValueLabel(plum);

        statsPanel.add(createCard("Total Records", lblTotalVal, plum));
        statsPanel.add(createCard("Present", lblPresentVal, plum));
        statsPanel.add(createCard("Absent", lblAbsentVal, plum));
        statsPanel.add(createCard("Attendance Rate", lblRateVal, plum));

        String[] columns = isStudentView
                ? new String[]{"Course Code", "Course Name", "Total", "Present", "Absent", "Attendance Rate"}
                : new String[]{"Matric No", "Student Name", "Course", "Total", "Present", "Absent", "Attendance Rate"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(table);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 18));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(statsPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        btnGenerate.addActionListener(e -> loadReport());

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);
        loadReport();
        setVisible(true);
    }

    private void loadReport() {
        String selectedCourse = (String) cmbCourse.getSelectedItem();
        int[] stats = controller.getReportStats(selectedCourse, studentMatricNo);

        int total = stats[0];
        int present = stats[1];
        int absent = stats[2];
        double rate = total == 0 ? 0.0 : (present * 100.0) / total;

        lblTotalVal.setText(String.valueOf(total));
        lblPresentVal.setText(String.valueOf(present));
        lblAbsentVal.setText(String.valueOf(absent));
        lblRateVal.setText(String.format("%.1f%%", rate));

        tableModel.setRowCount(0);
        List<Object[]> rows = (studentMatricNo != null && !studentMatricNo.isEmpty())
                ? controller.getStudentBreakdown(studentMatricNo, selectedCourse)
                : controller.getLecturerBreakdown(selectedCourse);

        for (Object[] row : rows) {
            tableModel.addRow(row);
        }
    }

    private JLabel createValueLabel(Color color) {
        JLabel lblValue = new JLabel("0", SwingConstants.CENTER);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 34));
        lblValue.setForeground(color);
        return lblValue;
    }

    private JPanel createCard(String title, JLabel lblValue, Color plum) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(248, 244, 248));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(plum, 2),
                new EmptyBorder(10, 8, 10, 8)
        ));

        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);
        return card;
    }
}