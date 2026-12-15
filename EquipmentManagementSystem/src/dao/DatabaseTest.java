
package dao;

import java.sql.Connection;

public class DatabaseTest {

    public static void main(String[] args) {

        Connection connection = DatabaseConnection.getConnection();

        if (connection != null) {
            System.out.println("STATUS: SUCCESS");

            try {
                connection.close();
                System.out.println("Connection closed.");
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }

        } else {
            System.out.println("STATUS: FAILED");
        }
    }
}
