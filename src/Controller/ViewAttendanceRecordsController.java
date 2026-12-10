package Controller;

import Database.DatabaseConnection;
import Model.AttendanceRecord;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.util.ArrayList;

public class ViewAttendanceRecordsController {

    public ArrayList<AttendanceRecord> getAttendanceRecords() {

        ArrayList<AttendanceRecord> records =
                new ArrayList<>();

        try {

            Connection conn =
                    DatabaseConnection.getConnection();

            String sql =
                    "SELECT ar.*, su.name " +
                            "FROM AttendanceRecord ar " +
                            "JOIN Student s ON ar.matricNo = s.matricNo " +
                            "JOIN SystemUser su ON s.userID = su.userID";

            Statement stmt =
                    conn.createStatement();

            ResultSet rs =
                    stmt.executeQuery(sql);

            while (rs.next()) {

                AttendanceRecord record =
                        new AttendanceRecord();

                record.setStudentName(
                        rs.getString("name"));

                record.setAttendanceID(
                        rs.getInt("attendanceID"));

                record.setMatricNo(
                        rs.getString("matricNo"));

                record.setSessionID(
                        rs.getString("sessionID"));

                record.setCourseCode(
                        rs.getString("courseCode"));

                record.setScanTime(
                        rs.getTimestamp("scanTime")
                                .toLocalDateTime());

                record.setStatus(
                        rs.getString("status"));

                records.add(record);
            }

            conn.close();

        } catch (Exception e) {

            e.printStackTrace();
        }

        return records;
    }

    public ArrayList<AttendanceRecord> getAttendanceRecordsByMatricNo(
            String matricNo) {

        ArrayList<AttendanceRecord> records =
                new ArrayList<>();

        try {

            Connection conn =
                    DatabaseConnection.getConnection();

            String sql =
                    "SELECT ar.*, su.name " +
                            "FROM AttendanceRecord ar " +
                            "JOIN Student s ON ar.matricNo = s.matricNo " +
                            "JOIN SystemUser su ON s.userID = su.userID " +
                            "WHERE ar.matricNo = ?";

            PreparedStatement ps =
                    conn.prepareStatement(sql);

            ps.setString(1, matricNo);

            ResultSet rs =
                    ps.executeQuery();

            while (rs.next()) {

                AttendanceRecord record =
                        new AttendanceRecord();

                record.setStudentName(
                        rs.getString("name"));

                record.setAttendanceID(
                        rs.getInt("attendanceID"));

                record.setMatricNo(
                        rs.getString("matricNo"));

                record.setSessionID(
                        rs.getString("sessionID"));

                record.setCourseCode(
                        rs.getString("courseCode"));

                record.setScanTime(
                        rs.getTimestamp("scanTime")
                                .toLocalDateTime());

                record.setStatus(
                        rs.getString("status"));

                records.add(record);
            }

            conn.close();

        } catch (Exception e) {

            e.printStackTrace();
        }

        return records;
    }
}