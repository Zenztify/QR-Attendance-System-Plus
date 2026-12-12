package Controller;

import Database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ManageAttendanceRecordsandUsersController {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public String getManagementSummary() {
        return """
                Manage Attendance Records and Users

                Functions Available:
                - Manage Attendance Records
                - Manage Students
                - Manage Lecturers
                - Manage Administrators
                """;
    }

    public List<Object[]> getAllStudents() {
        List<Object[]> rows = new ArrayList<>();
        String sql =
                "SELECT su.userID, s.matricNo, su.name, su.username, su.email " +
                "FROM Student s " +
                "JOIN SystemUser su ON s.userID = su.userID " +
                "ORDER BY s.matricNo";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null) {
                try (PreparedStatement ps = conn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        rows.add(new Object[]{
                                rs.getInt("userID"),
                                rs.getString("matricNo"),
                                rs.getString("name"),
                                rs.getString("username"),
                                rs.getString("email")
                        });
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return rows;
    }

    public void addStudent(String matricNo, String name, String username, String password, String email) throws Exception {
        validateUserFields(matricNo, "Matric No", name, username, password, email);

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                throw new Exception("Unable to connect to the database.");
            }
            conn.setAutoCommit(false);
            try {
                int userID = insertSystemUser(conn, username.trim(), name.trim(), password, email.trim());
                try (PreparedStatement ps = conn.prepareStatement("INSERT INTO Student (matricNo, userID) VALUES (?, ?)")) {
                    ps.setString(1, matricNo.trim());
                    ps.setInt(2, userID);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    public List<Object[]> getAllLecturers() {
        List<Object[]> rows = new ArrayList<>();
        String sql =
                "SELECT su.userID, l.lecturerID, su.name, su.username, su.email " +
                "FROM Lecturer l " +
                "JOIN SystemUser su ON l.userID = su.userID " +
                "ORDER BY l.lecturerID";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null) {
                try (PreparedStatement ps = conn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        rows.add(new Object[]{
                                rs.getInt("userID"),
                                rs.getString("lecturerID"),
                                rs.getString("name"),
                                rs.getString("username"),
                                rs.getString("email")
                        });
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return rows;
    }

    public void addLecturer(String lecturerID, String name, String username, String password, String email) throws Exception {
        validateUserFields(lecturerID, "Lecturer ID", name, username, password, email);

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                throw new Exception("Unable to connect to the database.");
            }
            conn.setAutoCommit(false);
            try {
                int userID = insertSystemUser(conn, username.trim(), name.trim(), password, email.trim());
                try (PreparedStatement ps = conn.prepareStatement("INSERT INTO Lecturer (lecturerID, userID) VALUES (?, ?)")) {
                    ps.setString(1, lecturerID.trim());
                    ps.setInt(2, userID);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    public void deleteUser(int userID) throws Exception {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                throw new Exception("Unable to connect to the database.");
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM SystemUser WHERE userID = ?")) {
                ps.setInt(1, userID);
                ps.executeUpdate();
            }
        }
    }

    public List<Object[]> getAllAttendanceRecords() {
        List<Object[]> rows = new ArrayList<>();
        String sql =
                "SELECT ar.attendanceID, su.name, ar.matricNo, ar.sessionID, ar.courseCode, ar.scanTime, ar.status " +
                "FROM AttendanceRecord ar " +
                "JOIN Student s ON ar.matricNo = s.matricNo " +
                "JOIN SystemUser su ON s.userID = su.userID " +
                "ORDER BY ar.scanTime DESC, ar.attendanceID DESC";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null) {
                try (PreparedStatement ps = conn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Timestamp ts = rs.getTimestamp("scanTime");
                        rows.add(new Object[]{
                                rs.getInt("attendanceID"),
                                rs.getString("name"),
                                rs.getString("matricNo"),
                                rs.getString("sessionID"),
                                rs.getString("courseCode"),
                                ts != null ? ts.toLocalDateTime().format(TIME_FMT) : "-",
                                rs.getString("status")
                        });
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return rows;
    }

    public void updateAttendanceStatus(int attendanceID, String newStatus) throws Exception {
        if (newStatus == null || newStatus.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be empty.");
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                throw new Exception("Unable to connect to the database.");
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE AttendanceRecord SET status = ? WHERE attendanceID = ?")) {
                ps.setString(1, newStatus.trim());
                ps.setInt(2, attendanceID);
                ps.executeUpdate();
            }
        }
    }

    public void deleteAttendanceRecord(int attendanceID) throws Exception {
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                throw new Exception("Unable to connect to the database.");
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM AttendanceRecord WHERE attendanceID = ?")) {
                ps.setInt(1, attendanceID);
                ps.executeUpdate();
            }
        }
    }

    private void validateUserFields(String id, String idLabel, String name, String username, String password, String email) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException(idLabel + " is required.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Full Name is required.");
        }
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password is required.");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required.");
        }
    }

    private int insertSystemUser(Connection conn, String username, String name, String password, String email) throws Exception {
        String sql = "INSERT INTO SystemUser (username, name, password, email) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username);
            ps.setString(2, name);
            ps.setString(3, password);
            ps.setString(4, email);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new Exception("Failed to retrieve generated userID.");
    }
}