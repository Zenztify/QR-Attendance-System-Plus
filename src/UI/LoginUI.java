package UI;

import Controller.LoginController;
import Model.Administrator;
import UI.AdminDashboardUI;
import Model.Lecturer;
import Model.Student;
import Model.SystemUser;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import Model.Session;

public class LoginUI extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private LoginController controller;

    public LoginUI() {

        controller = new LoginController();

        setTitle("QR Attendance System - Login");
        setSize(350, 200);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel lblUsername = new JLabel("Username:");
        lblUsername.setBounds(30, 30, 100, 25);
        add(lblUsername);

        txtUsername = new JTextField();
        txtUsername.setBounds(130, 30, 150, 25);
        add(txtUsername);

        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setBounds(30, 70, 100, 25);
        add(lblPassword);

        txtPassword = new JPasswordField();
        txtPassword.setBounds(130, 70, 150, 25);
        add(txtPassword);

        btnLogin = new JButton("Login");
        btnLogin.setBounds(130, 110, 100, 30);
        add(btnLogin);

        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                String username = txtUsername.getText();
                String password = new String(txtPassword.getPassword());

                SystemUser user = controller.login(username, password);

                if (user != null) {

                    JOptionPane.showMessageDialog(null,
                            "Login Successful!");

                    dispose();

                    if (user instanceof Lecturer) {

                        new LecturerDashboardUI(user.getName());

                    }
                    else if (user instanceof Student) {

                        Session.currentUserName = user.getName();

                        Session.currentMatricNo =
                                ((Student) user).getMatricNo();

                        new StudentDashboardUI(user.getName());

                    }
                    else if (user instanceof Administrator) {

                        new AdminDashboardUI();

                    }
                } else {

                    JOptionPane.showMessageDialog(null,
                            "Invalid Username or Password!");
                }
            }
        });

        setVisible(true);
    }

    public static void main(String[] args) {
        new LoginUI();
    }
}