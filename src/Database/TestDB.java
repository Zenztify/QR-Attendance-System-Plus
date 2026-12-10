package Database;

import java.sql.Connection;
import java.sql.DriverManager;

public class TestDB {

    public static void main(String[] args) {

        try {

            Connection conn =
                    DriverManager.getConnection(
                            "jdbc:mysql://127.0.0.1:3306/qr_attendance",
                            "root",
                            "");

            System.out.println("CONNECTED");

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}