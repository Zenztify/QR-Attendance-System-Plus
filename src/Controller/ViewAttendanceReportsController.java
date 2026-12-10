package Controller;

import Database.DatabaseConnection;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class ViewAttendanceReportsController {

    public int getTotalAttendance() {

        try {

            Connection conn =
                    DatabaseConnection.getConnection();

            Statement stmt =
                    conn.createStatement();

            ResultSet rs =
                    stmt.executeQuery(
                            "SELECT COUNT(*) AS total FROM AttendanceRecord");

            if (rs.next()) {

                return rs.getInt("total");
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        return 0;
    }

    public int getPresentCount() {

        try {

            Connection conn =
                    DatabaseConnection.getConnection();

            Statement stmt =
                    conn.createStatement();

            ResultSet rs =
                    stmt.executeQuery(
                            "SELECT COUNT(*) AS presentCount " +
                                    "FROM AttendanceRecord " +
                                    "WHERE status='Present'");

            if (rs.next()) {

                return rs.getInt("presentCount");
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        return 0;
    }

    public int getAbsentCount() {

        return getTotalAttendance()
                - getPresentCount();
    }

    public double getAttendanceRate() {

        int total =
                getTotalAttendance();

        int present =
                getPresentCount();

        if (total == 0) {

            return 0;
        }

        return (present * 100.0) / total;
    }
}