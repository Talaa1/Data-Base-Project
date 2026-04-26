import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    private Connection connection;

    public EmployeeDAO(Connection connection) {
        this.connection = connection;
    }

    public boolean addEmployee(Employee employee) {
        String sql = "INSERT INTO Employee (EmployeeName, Position, Salary, DepartmentID, JoinDate) VALUES (?, ?, ?, ?, ?)";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, employee.getEmployeeName());
            stmt.setString(2, employee.getPosition());
            stmt.setInt(3, employee.getSalary());
            stmt.setInt(4, employee.getDepartmentID());
            stmt.setString(5, employee.getJoinDate().toString());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean departmentExists(int departmentId) {
        String sql = "SELECT COUNT(*) FROM Department WHERE DepartmentID = ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, departmentId);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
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
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean updateEmployee(Employee employee) {
        String sql = "UPDATE Employee SET EmployeeName = ?, Position = ?, Salary = ?, DepartmentID = ?, JoinDate = ? WHERE EmployeeID = ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, employee.getEmployeeName());
            stmt.setString(2, employee.getPosition());
            stmt.setInt(3, employee.getSalary());
            stmt.setInt(4, employee.getDepartmentID());
            stmt.setString(5, employee.getJoinDate().toString());
            stmt.setInt(6, employee.getEmployeeID());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean deleteEmployee(int employeeId) {
        String sql = "DELETE FROM Employee WHERE EmployeeID = ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, employeeId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public List<Employee> getAllEmployees() {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT EmployeeID, EmployeeName, Position, Salary, DepartmentID, JoinDate FROM Employee ORDER BY EmployeeID";

        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Employee employee = new Employee();
                employee.setEmployeeID(rs.getInt("EmployeeID"));
                employee.setEmployeeName(rs.getString("EmployeeName"));
                employee.setPosition(rs.getString("Position"));
                employee.setSalary(rs.getInt("Salary"));
                employee.setDepartmentID(rs.getInt("DepartmentID"));

                String joinDateStr = rs.getString("JoinDate");
                if (joinDateStr != null && !joinDateStr.trim().isEmpty()) {
                    try {
                        employee.setJoinDate(LocalDate.parse(joinDateStr));
                    } catch (Exception e) {
                        employee.setJoinDate(LocalDate.now());
                    }
                } else {
                    employee.setJoinDate(LocalDate.now());
                }

                employees.add(employee);
            }

        } catch (SQLException e) {
         
        }

        return employees;
    }

    public Employee getEmployeeById(int employeeId) {
        String sql = "SELECT EmployeeID, EmployeeName, Position, Salary, DepartmentID, JoinDate FROM Employee WHERE EmployeeID = ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, employeeId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Employee employee = new Employee();
                employee.setEmployeeID(rs.getInt("EmployeeID"));
                employee.setEmployeeName(rs.getString("EmployeeName"));
                employee.setPosition(rs.getString("Position"));
                employee.setSalary(rs.getInt("Salary"));
                employee.setDepartmentID(rs.getInt("DepartmentID"));
                employee.setJoinDate(LocalDate.parse(rs.getString("JoinDate")));
                return employee;
            }

        } catch (SQLException e) {
            return null;
        }

        return null;
    }

    public List<Employee> searchEmployees(String searchTerm) {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT EmployeeID, EmployeeName, Position, Salary, DepartmentID, JoinDate FROM Employee " +
                     "WHERE EmployeeName LIKE ? OR Position LIKE ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Employee employee = new Employee();
                employee.setEmployeeID(rs.getInt("EmployeeID"));
                employee.setEmployeeName(rs.getString("EmployeeName"));
                employee.setPosition(rs.getString("Position"));
                employee.setSalary(rs.getInt("Salary"));
                employee.setDepartmentID(rs.getInt("DepartmentID"));
                employee.setJoinDate(LocalDate.parse(rs.getString("JoinDate")));
                employees.add(employee);
            }

        } catch (SQLException e) {
         
        }

        return employees;
    }

    public int getEmployeeCount() {
        String sql = "SELECT COUNT(*) FROM Employee";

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
    
}