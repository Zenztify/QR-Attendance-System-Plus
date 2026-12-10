package UI;

import Controller.LoginController;
import Model.Administrator;
import Model.Lecturer;
import Model.Session;
import Model.Student;
import Model.SystemUser;

import javax.swing.*;

public class LoginUI extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private LoginController controller;

    public LoginUI() {

        controller = new LoginController();
        Session.clear();

        setTitle("QR Attendance System - Login");
        setSize(380, 210);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel lblUsername = new JLabel("Username:");
        lblUsername.setBounds(30, 30, 100, 25);
        add(lblUsername);

        txtUsername = new JTextField();
        txtUsername.setBounds(130, 30, 190, 25);
        add(txtUsername);

        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setBounds(30, 70, 100, 25);
        add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(130, 70, 190, 25);
        add(txtPassword);

        btnLogin = new JButton("Login");
        btnLogin.setBounds(130, 115, 110, 30);
        add(btnLogin);

        getRootPane().setDefaultButton(btnLogin);

        btnLogin.addActionListener(e -> {
            String username = txtUsername.getText().trim();
            String password = new String(txtPassword.getPassword());

            SystemUser user = controller.login(username, password);

            if (user != null) {
                JOptionPane.showMessageDialog(this, "Login Successful!");
                dispose();

                if (user instanceof Lecturer lecturer) {
                    Session.currentUserName = lecturer.getName();
                    Session.currentLecturerID = lecturer.getLecturerID();
                    Session.currentRole = "Lecturer";
                    new LecturerDashboardUI(lecturer.getName());
                } else if (user instanceof Student student) {
                    Session.currentUserName = student.getName();
                    Session.currentMatricNo = student.getMatricNo();
                    Session.currentRole = "Student";
                    new StudentDashboardUI(student.getName());
                } else if (user instanceof Administrator admin) {
                    Session.currentUserName = admin.getName();
                    Session.currentAdminID = admin.getAdminID();
                    Session.currentRole = "Administrator";
                    new AdminDashboardUI();
                }
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Invalid Username or Password!",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginUI::new);
    }
}