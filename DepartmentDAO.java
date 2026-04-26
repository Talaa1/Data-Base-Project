import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DepartmentDAO {

    private Connection connection;

    public DepartmentDAO(Connection connection) {
        this.connection = connection;
    }

    public boolean addDepartment(Department department) {
        String sql = "INSERT INTO Department (DepartmentName, ManagerID) VALUES (?, ?)";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, department.getDepartmentName());

            if (department.getManagerID() != null) {
                stmt.setInt(2, department.getManagerID());
            } else {
                stmt.setNull(2, Types.INTEGER);
            }

            int rows = stmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            return false;
        }
    }

    public boolean employeeExists(int employeeId) {
        String sql = "SELECT COUNT(*) FROM Employee WHERE EmployeeID = ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, employeeId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            return false;
        }

        return false;
    }

    public boolean updateDepartment(Department department) {
        String sql = "UPDATE Department SET DepartmentName = ?, ManagerID = ? WHERE DepartmentID = ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, department.getDepartmentName());

            if (department.getManagerID() != null) {
                stmt.setInt(2, department.getManagerID());
            } else {
                stmt.setNull(2, Types.INTEGER);
            }

            stmt.setInt(3, department.getDepartmentID());

            int rows = stmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            return false;
        }
    }

    public boolean deleteDepartment(int departmentId) {
        String sql = "DELETE FROM Department WHERE DepartmentID = ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, departmentId);

            int rows = stmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            return false;
        }
    }

    public List<Department> getAllDepartments() {
        List<Department> departments = new ArrayList<>();
        String sql = "SELECT DepartmentID, DepartmentName, ManagerID FROM Department ORDER BY DepartmentID";

        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Department department = new Department();
                department.setDepartmentID(rs.getInt("DepartmentID"));
                department.setDepartmentName(rs.getString("DepartmentName"));

                int managerId = rs.getInt("ManagerID");
                if (rs.wasNull()) {
                    department.setManagerID(null);
                } else {
                    department.setManagerID(managerId);
                }

                departments.add(department);
            }

        } catch (SQLException e) {
            return departments;
        }

        return departments;
    }

    public Department getDepartmentById(int departmentId) {
        String sql = "SELECT DepartmentID, DepartmentName, ManagerID FROM Department WHERE DepartmentID = ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, departmentId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Department department = new Department();
                department.setDepartmentID(rs.getInt("DepartmentID"));
                department.setDepartmentName(rs.getString("DepartmentName"));

                int managerId = rs.getInt("ManagerID");
                if (rs.wasNull()) {
                    department.setManagerID(null);
                } else {
                    department.setManagerID(managerId);
                }

                return department;
            }

        } catch (SQLException e) {
            return null;
        }

        return null;
    }

    public List<Department> searchDepartments(String searchTerm) {
        List<Department> departments = new ArrayList<>();
        String sql = "SELECT DepartmentID, DepartmentName, ManagerID FROM Department " +
                "WHERE DepartmentName LIKE ? OR DepartmentID = ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Department department = new Department();
                department.setDepartmentID(rs.getInt("DepartmentID"));
                department.setDepartmentName(rs.getString("DepartmentName"));

                int managerId = rs.getInt("ManagerID");
                if (rs.wasNull()) {
                    department.setManagerID(null);
                } else {
                    department.setManagerID(managerId);
                }

                departments.add(department);
            }

        } catch (SQLException e) {
            return departments;
        }

        return departments;
    }

    public int getDepartmentCount() {
        String sql = "SELECT COUNT(*) FROM Department";

        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            return 0;
        }

        return 0;
    }

    public int getNextDepartmentId() {
        String sql = "SELECT MAX(DepartmentID) FROM Department";

        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            if (rs.next()) {
                int maxId = rs.getInt(1);
                return rs.wasNull() ? 1 : maxId + 1;
            }

        } catch (SQLException e) {
            return 1;
        }

        return 1;
    }
}