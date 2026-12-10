package Controller;

import Database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ViewAttendanceReportsController {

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

    public int[] getReportStats(String courseCode, String matricNo) {
        int total = 0;
        int present = 0;

        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) AS total, " +
                "       COALESCE(SUM(CASE WHEN status = 'Present' THEN 1 ELSE 0 END), 0) AS presentCount " +
                "FROM AttendanceRecord WHERE 1=1 "
        );
        List<String> params = new ArrayList<>();
        if (courseCode != null && !courseCode.isEmpty() && !"All Courses".equals(courseCode)) {
            sql.append("AND courseCode = ? ");
            params.add(courseCode);
        }
        if (matricNo != null && !matricNo.isEmpty()) {
            sql.append("AND matricNo = ? ");
            params.add(matricNo);
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null) {
                try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                    for (int i = 0; i < params.size(); i++) {
                        ps.setString(i + 1, params.get(i));
                    }
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            total = rs.getInt("total");
                            present = rs.getInt("presentCount");
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        int absent = total - present;
        return new int[]{total, present, absent};
    }

    public List<Object[]> getLecturerBreakdown(String courseCode) {
        List<Object[]> rows = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT s.matricNo, su.name, ar.courseCode, " +
                "       COUNT(*) AS total, " +
                "       SUM(CASE WHEN ar.status = 'Present' THEN 1 ELSE 0 END) AS presentCount, " +
                "       SUM(CASE WHEN ar.status <> 'Present' THEN 1 ELSE 0 END) AS absentCount " +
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
        sql.append("GROUP BY s.matricNo, su.name, ar.courseCode ORDER BY absentCount DESC, s.matricNo");

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null) {
                try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                    for (int i = 0; i < params.size(); i++) {
                        ps.setString(i + 1, params.get(i));
                    }
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            int total = rs.getInt("total");
                            int present = rs.getInt("presentCount");
                            int absent = rs.getInt("absentCount");
                            double rate = total == 0 ? 0.0 : (present * 100.0) / total;
                            rows.add(new Object[]{
                                    rs.getString("matricNo"),
                                    rs.getString("name"),
                                    rs.getString("courseCode"),
                                    total,
                                    present,
                                    absent,
                                    String.format("%.1f%%", rate)
                            });
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return rows;
    }

    public List<Object[]> getStudentBreakdown(String matricNo, String courseCode) {
        List<Object[]> rows = new ArrayList<>();
        if (matricNo == null || matricNo.isEmpty()) {
            return rows;
        }

        StringBuilder sql = new StringBuilder(
                "SELECT ar.courseCode, c.courseName, " +
                "       COUNT(*) AS total, " +
                "       SUM(CASE WHEN ar.status = 'Present' THEN 1 ELSE 0 END) AS presentCount, " +
                "       SUM(CASE WHEN ar.status <> 'Present' THEN 1 ELSE 0 END) AS absentCount " +
                "FROM AttendanceRecord ar " +
                "JOIN Course c ON ar.courseCode = c.courseCode " +
                "WHERE ar.matricNo = ? "
        );
        List<String> params = new ArrayList<>();
        params.add(matricNo);
        if (courseCode != null && !courseCode.isEmpty() && !"All Courses".equals(courseCode)) {
            sql.append("AND ar.courseCode = ? ");
            params.add(courseCode);
        }
        sql.append("GROUP BY ar.courseCode, c.courseName ORDER BY ar.courseCode");

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null) {
                try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                    for (int i = 0; i < params.size(); i++) {
                        ps.setString(i + 1, params.get(i));
                    }
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            int total = rs.getInt("total");
                            int present = rs.getInt("presentCount");
                            int absent = rs.getInt("absentCount");
                            double rate = total == 0 ? 0.0 : (present * 100.0) / total;
                            rows.add(new Object[]{
                                    rs.getString("courseCode"),
                                    rs.getString("courseName"),
                                    total,
                                    present,
                                    absent,
                                    String.format("%.1f%%", rate)
                            });
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return rows;
    }

    public int getTotalAttendance() {
        return getReportStats("All Courses", null)[0];
    }

    public int getPresentCount() {
        return getReportStats("All Courses", null)[1];
    }

    public int getAbsentCount() {
        return getReportStats("All Courses", null)[2];
    }

    public double getAttendanceRate() {
        int[] stats = getReportStats("All Courses", null);
        return stats[0] == 0 ? 0.0 : (stats[1] * 100.0) / stats[0];
    }
}