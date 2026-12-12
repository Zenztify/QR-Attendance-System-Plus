package UI;

import Controller.ManageAttendanceRecordsandUsersController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ManageAttendanceRecordsandUsersUI extends JFrame {

    private final Color plum = new Color(102, 51, 102);
    private final ManageAttendanceRecordsandUsersController controller;

    private DefaultTableModel studentsModel;
    private JTable studentsTable;

    private DefaultTableModel lecturersModel;
    private JTable lecturersTable;

    private DefaultTableModel attendanceModel;
    private JTable attendanceTable;

    public ManageAttendanceRecordsandUsersUI() {

        controller = new ManageAttendanceRecordsandUsersController();

        setTitle("Admin Management - Users & Attendance Records");
        setSize(980, 640);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("ADMIN MANAGEMENT", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(plum);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.addTab("Manage Students", buildStudentsTab());
        tabbedPane.addTab("Manage Lecturers", buildLecturersTab());
        tabbedPane.addTab("Manage Attendance Records", buildAttendanceTab());

        mainPanel.add(title, BorderLayout.NORTH);
        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        add(mainPanel);

        refreshStudents();
        refreshLecturers();
        refreshAttendance();

        setVisible(true);
    }

    private JPanel buildStudentsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        studentsModel = createReadOnlyModel(new String[]{"User ID", "Matric No", "Full Name", "Username", "Email"});
        studentsTable = new JTable(studentsModel);
        studentsTable.setRowHeight(24);
        studentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        btnPanel.setBackground(Color.WHITE);

        JButton btnAdd = createActionButton("Add Student");
        JButton btnDelete = createActionButton("Delete Selected");
        JButton btnRefresh = createActionButton("Refresh");

        btnAdd.addActionListener(e -> showAddUserDialog(true));
        btnDelete.addActionListener(e -> deleteSelectedUser(studentsTable, studentsModel, "student"));
        btnRefresh.addActionListener(e -> refreshStudents());

        btnPanel.add(btnAdd);
        btnPanel.add(btnDelete);
        btnPanel.add(btnRefresh);

        panel.add(new JScrollPane(studentsTable), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildLecturersTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        lecturersModel = createReadOnlyModel(new String[]{"User ID", "Lecturer ID", "Full Name", "Username", "Email"});
        lecturersTable = new JTable(lecturersModel);
        lecturersTable.setRowHeight(24);
        lecturersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        btnPanel.setBackground(Color.WHITE);

        JButton btnAdd = createActionButton("Add Lecturer");
        JButton btnDelete = createActionButton("Delete Selected");
        JButton btnRefresh = createActionButton("Refresh");

        btnAdd.addActionListener(e -> showAddUserDialog(false));
        btnDelete.addActionListener(e -> deleteSelectedUser(lecturersTable, lecturersModel, "lecturer"));
        btnRefresh.addActionListener(e -> refreshLecturers());

        btnPanel.add(btnAdd);
        btnPanel.add(btnDelete);
        btnPanel.add(btnRefresh);

        panel.add(new JScrollPane(lecturersTable), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildAttendanceTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        attendanceModel = createReadOnlyModel(new String[]{
                "Attendance ID", "Student Name", "Matric No", "Session ID", "Course", "Scan Time", "Status"
        });
        attendanceTable = new JTable(attendanceModel);
        attendanceTable.setRowHeight(24);
        attendanceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        actionPanel.setBackground(Color.WHITE);

        JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Present", "Absent", "Late"});
        JButton btnUpdateStatus = createActionButton("Update Status");
        JButton btnDelete = createActionButton("Delete Record");
        JButton btnRefresh = createActionButton("Refresh");

        btnUpdateStatus.addActionListener(e -> {
            int row = attendanceTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Please select an attendance record first.");
                return;
            }
            int attendanceID = (int) attendanceModel.getValueAt(row, 0);
            String newStatus = (String) cmbStatus.getSelectedItem();
            try {
                controller.updateAttendanceStatus(attendanceID, newStatus);
                refreshAttendance();
                JOptionPane.showMessageDialog(this, "Attendance record #" + attendanceID + " updated to " + newStatus + ".");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Update failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnDelete.addActionListener(e -> {
            int row = attendanceTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Please select an attendance record to delete.");
                return;
            }
            int attendanceID = (int) attendanceModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Delete attendance record #" + attendanceID + "?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    controller.deleteAttendanceRecord(attendanceID);
                    refreshAttendance();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Delete failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnRefresh.addActionListener(e -> refreshAttendance());

        actionPanel.add(new JLabel("New Status:"));
        actionPanel.add(cmbStatus);
        actionPanel.add(btnUpdateStatus);
        actionPanel.add(btnDelete);
        actionPanel.add(btnRefresh);

        panel.add(new JScrollPane(attendanceTable), BorderLayout.CENTER);
        panel.add(actionPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void showAddUserDialog(boolean isStudent) {
        JTextField txtId = new JTextField();
        JTextField txtName = new JTextField();
        JTextField txtUsername = new JTextField();
        JPasswordField txtPassword = new JPasswordField("1234");
        JTextField txtEmail = new JTextField();

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 8));
        form.add(new JLabel(isStudent ? "Matric No (e.g. 231999):" : "Lecturer ID (e.g. L002):"));
        form.add(txtId);
        form.add(new JLabel("Full Name:"));
        form.add(txtName);
        form.add(new JLabel("Login Username:"));
        form.add(txtUsername);
        form.add(new JLabel("Password:"));
        form.add(txtPassword);
        form.add(new JLabel("Email:"));
        form.add(txtEmail);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                isStudent ? "Add New Student" : "Add New Lecturer",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                if (isStudent) {
                    controller.addStudent(
                            txtId.getText(),
                            txtName.getText(),
                            txtUsername.getText(),
                            new String(txtPassword.getPassword()),
                            txtEmail.getText()
                    );
                    refreshStudents();
                    JOptionPane.showMessageDialog(this, "Student added successfully!");
                } else {
                    controller.addLecturer(
                            txtId.getText(),
                            txtName.getText(),
                            txtUsername.getText(),
                            new String(txtPassword.getPassword()),
                            txtEmail.getText()
                    );
                    refreshLecturers();
                    JOptionPane.showMessageDialog(this, "Lecturer added successfully!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to add user:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelectedUser(JTable table, DefaultTableModel model, String roleLabel) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a " + roleLabel + " to delete.");
            return;
        }
        int userID = (int) model.getValueAt(row, 0);
        String name = String.valueOf(model.getValueAt(row, 2));

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete " + roleLabel + " '" + name + "' (User ID " + userID + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                controller.deleteUser(userID);
                refreshStudents();
                refreshLecturers();
                refreshAttendance();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Delete failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void refreshStudents() {
        studentsModel.setRowCount(0);
        for (Object[] row : controller.getAllStudents()) {
            studentsModel.addRow(row);
        }
    }

    private void refreshLecturers() {
        lecturersModel.setRowCount(0);
        for (Object[] row : controller.getAllLecturers()) {
            lecturersModel.addRow(row);
        }
    }

    private void refreshAttendance() {
        attendanceModel.setRowCount(0);
        for (Object[] row : controller.getAllAttendanceRecords()) {
            attendanceModel.addRow(row);
        }
    }

    private DefaultTableModel createReadOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JButton createActionButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(plum);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }
}