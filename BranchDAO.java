import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BranchDAO {
    
    private Connection connection;
    
    public BranchDAO(Connection connection) {
        this.connection = connection;
    }

    public boolean addBranch(Branch branch) {
        // Validate manager exists if provided
        if (branch.getManagerID() != null && !employeeExists(branch.getManagerID())) {
            System.err.println("Employee with ID " + branch.getManagerID() + " does not exist");
            return false;
        }
        
        String sql = "INSERT INTO Branch (BranchName, Location, PhoneNumber, ManagerID) VALUES (?, ?, ?, ?)";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, branch.getBranchName());
            stmt.setString(2, branch.getLocation());
            stmt.setString(3, branch.getPhoneNumber());
            if (branch.getManagerID() != null) {
                stmt.setInt(4, branch.getManagerID());
            } else {
                stmt.setNull(4, Types.INTEGER);
            }
            
            int result = stmt.executeUpdate();
            
            if (result > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    branch.setBranchID(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error adding branch: " + e.getMessage());
            return false;
        }
        
        return false;
    }

    public boolean updateBranch(Branch branch) {
        // Validate manager exists if provided
        if (branch.getManagerID() != null && !employeeExists(branch.getManagerID())) {
            System.err.println("Employee with ID " + branch.getManagerID() + " does not exist");
            return false;
        }
        
        String sql = "UPDATE Branch SET BranchName = ?, Location = ?, PhoneNumber = ?, ManagerID = ? WHERE BranchID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, branch.getBranchName());
            stmt.setString(2, branch.getLocation());
            stmt.setString(3, branch.getPhoneNumber());
            if (branch.getManagerID() != null) {
                stmt.setInt(4, branch.getManagerID());
            } else {
                stmt.setNull(4, Types.INTEGER);
            }
            stmt.setInt(5, branch.getBranchID());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating branch: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteBranch(int branchID) {
        String sql = "DELETE FROM Branch WHERE BranchID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, branchID);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting branch: " + e.getMessage());
            return false;
        }
    }

    public List<Branch> getAllBranches() {
        List<Branch> branches = new ArrayList<>();
        String sql = "SELECT BranchID, BranchName, Location, PhoneNumber, ManagerID FROM Branch ORDER BY BranchName";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                try {
                    Branch branch = createBranchFromResultSet(rs);
                    branches.add(branch);
                } catch (Exception e) {
                    System.err.println("Error creating branch from result: " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting all branches: " + e.getMessage());
        }
        
        return branches;
    }

    public Branch getBranchById(int branchID) {
        String sql = "SELECT BranchID, BranchName, Location, PhoneNumber, ManagerID FROM Branch WHERE BranchID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, branchID);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return createBranchFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting branch by ID: " + e.getMessage());
        }
        
        return null;
    }

    public List<Branch> searchBranches(String searchTerm) {
        List<Branch> branches = new ArrayList<>();
        String sql = "SELECT b.BranchID, b.BranchName, b.Location, b.PhoneNumber, b.ManagerID " +
                "FROM Branch b " +
                "LEFT JOIN Employee e ON b.ManagerID = e.EmployeeID " +
                "WHERE b.BranchID = ? " + 
                "OR b.BranchName LIKE ? " +
                "OR b.Location LIKE ? " +
                "OR b.PhoneNumber LIKE ? " +
                "OR e.EmployeeName LIKE ? " +
                "ORDER BY b.BranchName";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            stmt.setString(4, searchPattern);
            stmt.setString(5, searchPattern);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                try {
                    Branch branch = createBranchFromResultSet(rs);
                    branches.add(branch);
                } catch (Exception e) {
                    System.err.println("Error creating branch from result: " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching branches: " + e.getMessage());
        }
        
        return branches;
    }

    public List<Branch> getBranchesByManager(int managerID) {
        List<Branch> branches = new ArrayList<>();
        String sql = "SELECT BranchID, BranchName, Location, PhoneNumber, ManagerID FROM Branch WHERE ManagerID = ? ORDER BY BranchName";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, managerID);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                try {
                    Branch branch = createBranchFromResultSet(rs);
                    branches.add(branch);
                } catch (Exception e) {
                    System.err.println("Error creating branch from result: " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting branches by manager: " + e.getMessage());
        }
        
        return branches;
    }

    public List<Branch> getBranchesWithoutManager() {
        List<Branch> branches = new ArrayList<>();
        String sql = "SELECT BranchID, BranchName, Location, PhoneNumber, ManagerID FROM Branch WHERE ManagerID IS NULL ORDER BY BranchName";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                try {
                    Branch branch = createBranchFromResultSet(rs);
                    branches.add(branch);
                } catch (Exception e) {
                    System.err.println("Error creating branch from result: " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting branches without manager: " + e.getMessage());
        }
        
        return branches;
    }

    public int getTotalBranchCount() {
        String sql = "SELECT COUNT(*) FROM Branch";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting total branch count: " + e.getMessage());
        }
        
        return 0;
    }

    public boolean employeeExists(int employeeID) {
        String sql = "SELECT COUNT(*) FROM Employee WHERE EmployeeID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, employeeID);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.err.println("Error checking if employee exists: " + e.getMessage());
            return false;
        }
    }

    public String getEmployeeName(int employeeID) {
        String sql = "SELECT EmployeeName FROM Employee WHERE EmployeeID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, employeeID);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getString("EmployeeName");
            }
        } catch (SQLException e) {
            System.err.println("Error getting employee name: " + e.getMessage());
        }
        
        return null;
    }

    public boolean branchExists(int branchID) {
        String sql = "SELECT COUNT(*) FROM Branch WHERE BranchID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, branchID);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.err.println("Error checking if branch exists: " + e.getMessage());
            return false;
        }
    }

    private Branch createBranchFromResultSet(ResultSet rs) throws SQLException {
        int branchID = rs.getInt("BranchID");
        String branchName = rs.getString("BranchName");
        String location = rs.getString("Location");
        String phoneNumber = rs.getString("PhoneNumber");
        Integer managerID = rs.getObject("ManagerID", Integer.class);

        if (branchName == null || branchName.trim().isEmpty()) {
            branchName = "Unknown";
        }
        if (location == null || location.trim().isEmpty()) {
            location = "Unknown";
        }

        return new Branch(branchID, branchName.trim(), location.trim(), phoneNumber, managerID);
    }
}