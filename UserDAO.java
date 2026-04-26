import java.sql.*;
import java.util.ArrayList;

public class UserDAO {
    
    private Connection connection;
    
    public UserDAO(Connection connection) {
        this.connection = connection;
    }
    
    public boolean validateLogin(String username, String password) {
        String sql = "SELECT * FROM Users WHERE Username = ? AND Password = ?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
           throw new CustomException("Login validation error: " + e.getMessage());
        }
    }
    
    public boolean addUser(String username, String password) {
        String sql = "INSERT INTO Users (Username, Password) VALUES (?, ?)";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
         
            return false;
        }
    }
    
    public boolean userExists(String username) {
        String sql = "SELECT Username FROM Users WHERE Username = ?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
           
            return false;
        }
    }
    
    public boolean deleteUser(String username) {
        String sql = "DELETE FROM Users WHERE Username = ?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, username);
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
           
            return false;
        }
    }
    
    public boolean changePassword(String username, String newPassword) {
        String sql = "UPDATE Users SET Password = ? WHERE Username = ?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, newPassword);
            stmt.setString(2, username);
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
      
            return false;
        }
    }
    
    public ArrayList<String> getAllUsernames() {
        ArrayList<String> usernames = new ArrayList<String>();
        String sql = "SELECT Username FROM Users";
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                usernames.add(rs.getString("Username"));
            }
        } catch (SQLException e) {
        }
        return usernames;
    }
    
    public int getUserCount() {
        String sql = "SELECT COUNT(*) FROM Users";
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
        }
        return 0;
    }
}