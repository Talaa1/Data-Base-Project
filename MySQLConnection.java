import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySQLConnection {
    public static void main(String[] args) {
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/Project","root", "12345678");
            
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}