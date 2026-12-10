package Controller;

import Database.DatabaseConnection;
import Model.AttendanceRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ViewAttendanceRecordsController {

    public List<String> getCourseCodes() {
        List<String> courses = new ArrayList<>();
        courses.add("All Courses");
        String sql = "SELECT courseCode FROM Course ORDER BY courseCode";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null) {
                try (PreparedStatement ps = conn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        courses.add(rs.getString("courseCode"));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return courses;
    }

    public List<String> getSessionIDs() {
        List<String> sessions = new ArrayList<>();
        sessions.add("All Sessions");
        String sql = "SELECT sessionID FROM ClassSession ORDER BY sessionID";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null) {
                try (PreparedStatement ps = conn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        sessions.add(rs.getString("sessionID"));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sessions;
    }

    public ArrayList<AttendanceRecord> getAttendanceRecords() {
        return getAttendanceRecordsFiltered("All Courses", "All Sessions");
    }

    public ArrayList<AttendanceRecord> getAttendanceRecordsFiltered(String courseCode, String sessionID) {
        ArrayList<AttendanceRecord> records = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT ar.*, su.name " +
                "FROM AttendanceRecord ar " +
                "JOIN Student s ON ar.matricNo = s.matricNo " +
                "JOIN SystemUser su ON s.userID = su.userID " +
                "WHERE 1=1 "
        );

        List<String> params = new ArrayList<>();
        if (courseCode != null && !courseCode.isEmpty() && !"All Courses".equals(courseCode)) {
            sql.append("AND ar.courseCode = ? ");
            params.add(courseCode);
        }
        if (sessionID != null && !sessionID.isEmpty() && !"All Sessions".equals(sessionID)) {
            sql.append("AND ar.sessionID = ? ");
            params.add(sessionID);
        }
        sql.append("ORDER BY ar.scanTime DESC, ar.attendanceID DESC");

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                return records;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    ps.setString(i + 1, params.get(i));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        records.add(mapRow(rs));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return records;
    }

    public ArrayList<AttendanceRecord> getAttendanceRecordsByMatricNo(String matricNo) {
        ArrayList<AttendanceRecord> records = new ArrayList<>();
        if (matricNo == null || matricNo.trim().isEmpty()) {
            return records;
        }

        String sql =
                "SELECT ar.*, su.name " +
                "FROM AttendanceRecord ar " +
                "JOIN Student s ON ar.matricNo = s.matricNo " +
                "JOIN SystemUser su ON s.userID = su.userID " +
                "WHERE ar.matricNo = ? " +
                "ORDER BY ar.scanTime DESC, ar.attendanceID DESC";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                return records;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, matricNo.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        records.add(mapRow(rs));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return records;
    }

    private AttendanceRecord mapRow(ResultSet rs) throws Exception {
        AttendanceRecord record = new AttendanceRecord();
        record.setStudentName(rs.getString("name"));
        record.setAttendanceID(rs.getInt("attendanceID"));
        record.setMatricNo(rs.getString("matricNo"));
        record.setSessionID(rs.getString("sessionID"));
        record.setCourseCode(rs.getString("courseCode"));
        Timestamp ts = rs.getTimestamp("scanTime");
        if (ts != null) {
            record.setScanTime(ts.toLocalDateTime());
        }
        record.setStatus(rs.getString("status"));
        return record;
    }
}