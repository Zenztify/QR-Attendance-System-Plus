package Controller;

import Database.DatabaseConnection;
import Model.Administrator;
import Model.Lecturer;
import Model.Student;
import Model.SystemUser;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginController {

    public SystemUser login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        String identifier = username.trim();
        if (identifier.isEmpty() || password.isEmpty()) {
            return null;
        }

        String sql =
                "SELECT su.userID, su.name, su.email, " +
                "       a.adminID, l.lecturerID, s.matricNo " +
                "FROM SystemUser su " +
                "LEFT JOIN Administrator a ON su.userID = a.userID " +
                "LEFT JOIN Lecturer l ON su.userID = l.userID " +
                "LEFT JOIN Student s ON su.userID = s.userID " +
                "WHERE (su.username = ? OR su.email = ?) AND su.password = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                return null;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, identifier);
                ps.setString(2, identifier);
                ps.setString(3, password);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int userID = rs.getInt("userID");
                        String name = rs.getString("name");
                        String email = rs.getString("email");
                        String adminID = rs.getString("adminID");
                        String lecturerID = rs.getString("lecturerID");
                        String matricNo = rs.getString("matricNo");

                        if (adminID != null) {
                            Administrator admin = new Administrator();
                            admin.setUserID(userID);
                            admin.setName(name);
                            admin.setEmail(email);
                            admin.setAdminID(adminID);
                            return admin;
                        }
                        if (lecturerID != null) {
                            Lecturer lecturer = new Lecturer();
                            lecturer.setUserID(userID);
                            lecturer.setName(name);
                            lecturer.setEmail(email);
                            lecturer.setLecturerID(lecturerID);
                            return lecturer;
                        }
                        if (matricNo != null) {
                            Student student = new Student();
                            student.setUserID(userID);
                            student.setName(name);
                            student.setEmail(email);
                            student.setMatricNo(matricNo);
                            return student;
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}