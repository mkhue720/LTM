//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
import java.sql.*;
public class Main {
    public static void main(String[] args) {
        //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
        // to see how IntelliJ IDEA suggests fixing it.
        String url = "jdbc:mysql://localhost:3306/k24dtcn139";
        String user = "root";
        String password = "";
        String query = "SELECT * FROM ltm";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            System.out.println("Connected to MySQL!");

            while (rs.next()) {
                String username = rs.getString("username");
                String pass = rs.getString("password");

                System.out.println("Username: " + username);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}