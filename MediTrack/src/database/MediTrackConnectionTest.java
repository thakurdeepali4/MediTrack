import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MediTrackConnectionTest {

    public static void main(String[] args) {

        String serverURL = "jdbc:mysql://localhost:3306/";
        String databaseURL =
            "jdbc:mysql://localhost:3306/meditrack_db";

        String username = "root";
        String password = "";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            System.out.println("MySQL Driver Loaded!");

            Connection serverConnection =
                DriverManager.getConnection(
                    serverURL, username, password
                );

            System.out.println("XAMPP MySQL Connected!");

            Statement stmt = serverConnection.createStatement();

            stmt.executeUpdate(
                "CREATE DATABASE IF NOT EXISTS meditrack_db"
            );

            System.out.println("Database Created/Verified!");

            stmt.close();
            serverConnection.close();

            Connection con =
                DriverManager.getConnection(
                    databaseURL, username, password
                );

            System.out.println(
                "MediTrack Database Connected Successfully!"
            );

            Statement statement = con.createStatement();

            ResultSet rs = statement.executeQuery(
                "SELECT DATABASE()"
            );

            if (rs.next()) {
                System.out.println(
                    "Current Database: " + rs.getString(1)
                );
            }

            rs.close();
            statement.close();
            con.close();

            System.out.println("Connection Closed!");
            System.out.println("----------------------------");
            System.out.println("MEDTRACK IS READY!");

        } catch (ClassNotFoundException e) {

            System.out.println("ERROR: MySQL Driver Not Found!");
            e.printStackTrace();

        } catch (SQLException e) {

            System.out.println("ERROR: Database Connection Failed!");
            e.printStackTrace();
        }
    }
}
