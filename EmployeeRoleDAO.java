import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeRoleDAO {
    
    private Connection connection;
    
    public EmployeeRoleDAO(Connection connection) {
        this.connection = connection;
    }

    public boolean addEmployeeRole(EmployeeRole employeeRole) {
        String sql = "INSERT INTO EmployeeRole (EmployeeID, Role) VALUES (?, ?)";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, employeeRole.getEmployeeID());
            stmt.setString(2, employeeRole.getRole());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean updateEmployeeRole(EmployeeRole oldRole, EmployeeRole newRole) {
        String sql = "UPDATE EmployeeRole SET EmployeeID = ?, Role = ? WHERE EmployeeID = ? AND Role = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, newRole.getEmployeeID());
            stmt.setString(2, newRole.getRole());
            stmt.setInt(3, oldRole.getEmployeeID());
            stmt.setString(4, oldRole.getRole());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean deleteEmployeeRole(int employeeId, String role) {
        String sql = "DELETE FROM EmployeeRole WHERE EmployeeID = ? AND Role = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, employeeId);
            stmt.setString(2, role);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public List<EmployeeRole> getAllEmployeeRoles() {
        List<EmployeeRole> employeeRoles = new ArrayList<>();
        String sql = "SELECT EmployeeID, Role FROM EmployeeRole ORDER BY EmployeeID, Role";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                EmployeeRole employeeRole = new EmployeeRole();
                employeeRole.setEmployeeID(rs.getInt("EmployeeID"));
                employeeRole.setRole(rs.getString("Role"));
                employeeRoles.add(employeeRole);
            }
        } catch (SQLException e) {
          
        }
        
        return employeeRoles;
    }

    public List<EmployeeRole> getEmployeeRolesByEmployeeId(int employeeId) {
        List<EmployeeRole> employeeRoles = new ArrayList<>();
        String sql = "SELECT EmployeeID, Role FROM EmployeeRole WHERE EmployeeID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, employeeId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                EmployeeRole employeeRole = new EmployeeRole();
                employeeRole.setEmployeeID(rs.getInt("EmployeeID"));
                employeeRole.setRole(rs.getString("Role"));
                employeeRoles.add(employeeRole);
            }
        } catch (SQLException e) {
        }
        
        return employeeRoles;
    }

    public List<EmployeeRole> searchEmployeeRoles(String searchTerm) {
        List<EmployeeRole> employeeRoles = new ArrayList<>();
        String sql = "SELECT EmployeeID, Role FROM EmployeeRole WHERE Role LIKE ? OR EmployeeID LIKE ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                EmployeeRole employeeRole = new EmployeeRole();
                employeeRole.setEmployeeID(rs.getInt("EmployeeID"));
                employeeRole.setRole(rs.getString("Role"));
                employeeRoles.add(employeeRole);
            }
        } catch (SQLException e) {
        }
        
        return employeeRoles;
    }

    public boolean employeeExists(int employeeId) {
        String sql = "SELECT COUNT(*) FROM Employee WHERE EmployeeID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, employeeId);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean roleExists(int employeeId, String role) {
        String sql = "SELECT COUNT(*) FROM EmployeeRole WHERE EmployeeID = ? AND Role = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, employeeId);
            stmt.setString(2, role);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public int getEmployeeRoleCount() {
        String sql = "SELECT COUNT(*) FROM EmployeeRole";
        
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