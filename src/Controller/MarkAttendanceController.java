package Controller;

import Database.DatabaseConnection;
import Model.AttendanceRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;

public class MarkAttendanceController {

    public AttendanceRecord markAttendance(String matricNo, String sessionID) {

        AttendanceRecord attendance = new AttendanceRecord();

        attendance.setMatricNo(matricNo);
        attendance.setSessionID(sessionID);
        attendance.setScanTime(LocalDateTime.now());
        attendance.setStatus("Present");

        try {

            Connection conn = DatabaseConnection.getConnection();

            // Get course code from session
            String courseCode = null;

            String courseSql =
                    "SELECT courseCode " +
                            "FROM ClassSession " +
                            "WHERE sessionID = ?";

            PreparedStatement coursePs =
                    conn.prepareStatement(courseSql);

            coursePs.setString(1, sessionID);

            ResultSet rs =
                    coursePs.executeQuery();

            if (rs.next()) {

                courseCode =
                        rs.getString("courseCode");

                attendance.setCourseCode(courseCode);
            } else {

                throw new Exception(
                        "Session not found.");
            }

            // Save attendance
            String insertSql =
                    "INSERT INTO AttendanceRecord " +
                            "(matricNo, sessionID, courseCode, scanTime, status) " +
                            "VALUES (?, ?, ?, ?, ?)";

            PreparedStatement insertPs =
                    conn.prepareStatement(insertSql);

            insertPs.setString(
                    1,
                    attendance.getMatricNo());

            insertPs.setString(
                    2,
                    attendance.getSessionID());

            insertPs.setString(
                    3,
                    attendance.getCourseCode());

            insertPs.setTimestamp(
                    4,
                    java.sql.Timestamp.valueOf(
                            attendance.getScanTime()));

            insertPs.setString(
                    5,
                    attendance.getStatus());

            insertPs.executeUpdate();

            conn.close();

        } catch (Exception e) {

            e.printStackTrace();
        }

        return attendance;
    }
}