package Database;

import java.sql.Connection;

public class TestDB {

    public static void main(String[] args) {

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null) {
                System.out.println("CONNECTED");
            } else {
                System.err.println("CONNECTION FAILED");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}