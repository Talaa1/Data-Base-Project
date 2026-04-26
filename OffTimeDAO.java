import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OffTimeDAO {
    
    private Connection connection;
    
    public OffTimeDAO(Connection connection) {
        this.connection = connection;
    }

    public boolean addOffTime(OffTime offTime) {
        String sql = "INSERT INTO OffTime (EmployeeID, LeaveType, StartDate, EndDate) VALUES (?, ?, ?, ?)";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, offTime.getEmployeeID());
            stmt.setString(2, offTime.getLeaveType());
            stmt.setDate(3, Date.valueOf(offTime.getStartDate()));
            stmt.setDate(4, Date.valueOf(offTime.getEndDate()));
            
            int result = stmt.executeUpdate();
            
            if (result > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    offTime.setLeaveID(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            return false;
        }
        
        return false;
    }

    public boolean updateOffTime(OffTime offTime) {
        String sql = "UPDATE OffTime SET EmployeeID = ?, LeaveType = ?, StartDate = ?, EndDate = ? WHERE LeaveID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, offTime.getEmployeeID());
            stmt.setString(2, offTime.getLeaveType());
            stmt.setDate(3, Date.valueOf(offTime.getStartDate()));
            stmt.setDate(4, Date.valueOf(offTime.getEndDate()));
            stmt.setInt(5, offTime.getLeaveID());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean deleteOffTime(int leaveID) {
        String sql = "DELETE FROM OffTime WHERE LeaveID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, leaveID);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public List<OffTime> getAllOffTime() {
        List<OffTime> offTimeList = new ArrayList<>();
        String sql = "SELECT LeaveID, EmployeeID, LeaveType, StartDate, EndDate FROM OffTime ORDER BY StartDate DESC";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                try {
                    OffTime offTime = createOffTimeFromResultSet(rs);
                    offTimeList.add(offTime);
                } catch (Exception e) {
                }
            }
        } catch (SQLException e) {
        }
        
        return offTimeList;
    }

    public OffTime getOffTimeById(int leaveID) {
        String sql = "SELECT LeaveID, EmployeeID, LeaveType, StartDate, EndDate FROM OffTime WHERE LeaveID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, leaveID);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return createOffTimeFromResultSet(rs);
            }
        } catch (SQLException e) {
        }
        
        return null;
    }

    public List<OffTime> getOffTimeByEmployeeId(int employeeID) {
        List<OffTime> offTimeList = new ArrayList<>();
        String sql = "SELECT LeaveID, EmployeeID, LeaveType, StartDate, EndDate FROM OffTime WHERE EmployeeID = ? ORDER BY StartDate DESC";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, employeeID);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                try {
                    OffTime offTime = createOffTimeFromResultSet(rs);
                    offTimeList.add(offTime);
                } catch (Exception e) {
                }
            }
        } catch (SQLException e) {
        }
        
        return offTimeList;
    }

    public List<OffTime> getOffTimeByLeaveType(String leaveType) {
        List<OffTime> offTimeList = new ArrayList<>();
        String sql = "SELECT LeaveID, EmployeeID, LeaveType, StartDate, EndDate FROM OffTime WHERE LeaveType = ? ORDER BY StartDate DESC";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, leaveType);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                try {
                    OffTime offTime = createOffTimeFromResultSet(rs);
                    offTimeList.add(offTime);
                } catch (Exception e) {
                    System.err.println("Error creating off time from result: " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting off time by leave type: " + e.getMessage());
        }
        
        return offTimeList;
    }

    public List<OffTime> getActiveOffTime() {
        List<OffTime> offTimeList = new ArrayList<>();
        LocalDate today = LocalDate.now();
        String sql = "SELECT LeaveID, EmployeeID, LeaveType, StartDate, EndDate FROM OffTime WHERE ? BETWEEN StartDate AND EndDate ORDER BY StartDate";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setDate(1, Date.valueOf(today));
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                try {
                    OffTime offTime = createOffTimeFromResultSet(rs);
                    offTimeList.add(offTime);
                } catch (Exception e) {
                    System.err.println("Error creating off time from result: " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting active off time: " + e.getMessage());
        }
        
        return offTimeList;
    }

    public List<OffTime> getOffTimeInDateRange(LocalDate startDate, LocalDate endDate) {
        List<OffTime> offTimeList = new ArrayList<>();
        String sql = "SELECT LeaveID, EmployeeID, LeaveType, StartDate, EndDate FROM OffTime " +
                     "WHERE (StartDate BETWEEN ? AND ?) OR (EndDate BETWEEN ? AND ?) " +
                     "OR (StartDate <= ? AND EndDate >= ?) ORDER BY StartDate";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));
            stmt.setDate(3, Date.valueOf(startDate));
            stmt.setDate(4, Date.valueOf(endDate));
            stmt.setDate(5, Date.valueOf(startDate));
            stmt.setDate(6, Date.valueOf(endDate));
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                try {
                    OffTime offTime = createOffTimeFromResultSet(rs);
                    offTimeList.add(offTime);
                } catch (Exception e) {
                    System.err.println("Error creating off time from result: " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting off time in date range: " + e.getMessage());
        }
        
        return offTimeList;
    }

    public List<String> getAllLeaveTypes() {
        List<String> leaveTypes = new ArrayList<>();
        String sql = "SELECT DISTINCT LeaveType FROM OffTime ORDER BY LeaveType";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                leaveTypes.add(rs.getString("LeaveType"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting leave types: " + e.getMessage());
        }
        
        return leaveTypes;
    }

    public int getTotalOffTimeCount() {
        String sql = "SELECT COUNT(*) FROM OffTime";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting total off time count: " + e.getMessage());
        }
        
        return 0;
    }

    public int getOffTimeCountByEmployee(int employeeID) {
        String sql = "SELECT COUNT(*) FROM OffTime WHERE EmployeeID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, employeeID);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting off time count by employee: " + e.getMessage());
        }
        
        return 0;
    }

    public boolean offTimeExists(int leaveID) {
        String sql = "SELECT COUNT(*) FROM OffTime WHERE LeaveID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, leaveID);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean hasOverlappingLeave(int employeeID, LocalDate startDate, LocalDate endDate, int excludeLeaveID) {
        String sql = "SELECT COUNT(*) FROM OffTime WHERE EmployeeID = ? AND LeaveID != ? " +
                     "AND ((StartDate BETWEEN ? AND ?) OR (EndDate BETWEEN ? AND ?) " +
                     "OR (StartDate <= ? AND EndDate >= ?))";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, employeeID);
            stmt.setInt(2, excludeLeaveID);
            stmt.setDate(3, Date.valueOf(startDate));
            stmt.setDate(4, Date.valueOf(endDate));
            stmt.setDate(5, Date.valueOf(startDate));
            stmt.setDate(6, Date.valueOf(endDate));
            stmt.setDate(7, Date.valueOf(startDate));
            stmt.setDate(8, Date.valueOf(endDate));
            
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.err.println("Error checking overlapping leave: " + e.getMessage());
            return false;
        }
    }

    public List<OffTime> searchOffTime(String searchTerm) {
        List<OffTime> offTimeList = new ArrayList<>();
        String sql = "SELECT LeaveID, EmployeeID, LeaveType, StartDate, EndDate FROM OffTime " +
                     "WHERE CAST(EmployeeID AS VARCHAR) LIKE ? OR LeaveType LIKE ? ORDER BY StartDate DESC";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                try {
                    OffTime offTime = createOffTimeFromResultSet(rs);
                    offTimeList.add(offTime);
                } catch (Exception e) {
                    System.err.println("Error creating off time from result: " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching off time: " + e.getMessage());
        }
        
        return offTimeList;
    }

    private OffTime createOffTimeFromResultSet(ResultSet rs) throws SQLException {
        int leaveID = rs.getInt("LeaveID");
        int employeeID = rs.getInt("EmployeeID");
        String leaveType = rs.getString("LeaveType");
        LocalDate startDate = rs.getDate("StartDate").toLocalDate();
        LocalDate endDate = rs.getDate("EndDate").toLocalDate();

        if (leaveType == null || leaveType.trim().isEmpty()) {
            leaveType = "Unknown";
        }

        return new OffTime(leaveID, employeeID, leaveType.trim(), startDate, endDate);
    }
}