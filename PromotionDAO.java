import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PromotionDAO {
    
    private Connection connection;
    
    public PromotionDAO(Connection connection) {
        this.connection = connection;
    }

    public boolean addPromotion(Promotion promotion) {
       
        if (!employeeExists(promotion.getEmployeeID())) {
       
            return false;
        }
        
        String sql = "INSERT INTO Promotion (EmployeeID, OldPosition, NewPosition, Date) VALUES (?, ?, ?, ?)";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, promotion.getEmployeeID());
            stmt.setString(2, promotion.getOldPosition());
            stmt.setString(3, promotion.getNewPosition());
            stmt.setDate(4, Date.valueOf(promotion.getDate()));
            
            int result = stmt.executeUpdate();
            
            if (result > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    promotion.setPromotionID(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
         
            return false;
        }
        
        return false;
    }

    public boolean updatePromotion(Promotion promotion) {
     
        if (!employeeExists(promotion.getEmployeeID())) {
            return false;
        }
        
        String sql = "UPDATE Promotion SET EmployeeID = ?, OldPosition = ?, NewPosition = ?, Date = ? WHERE PromotionID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, promotion.getEmployeeID());
            stmt.setString(2, promotion.getOldPosition());
            stmt.setString(3, promotion.getNewPosition());
            stmt.setDate(4, Date.valueOf(promotion.getDate()));
            stmt.setInt(5, promotion.getPromotionID());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean deletePromotion(int promotionID) {
        String sql = "DELETE FROM Promotion WHERE PromotionID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, promotionID);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public List<Promotion> getAllPromotions() {
        List<Promotion> promotions = new ArrayList<>();
        String sql = "SELECT PromotionID, EmployeeID, OldPosition, NewPosition, Date FROM Promotion ORDER BY Date DESC";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                try {
                    Promotion promotion = createPromotionFromResultSet(rs);
                    promotions.add(promotion);
                } catch (Exception e) {
                }
            }
        } catch (SQLException e) {
        }
        
        return promotions;
    }

    public Promotion getPromotionById(int promotionID) {
        String sql = "SELECT PromotionID, EmployeeID, OldPosition, NewPosition, Date FROM Promotion WHERE PromotionID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, promotionID);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return createPromotionFromResultSet(rs);
            }
        } catch (SQLException e) {
        }
        
        return null;
    }

    public List<Promotion> getPromotionsByEmployeeId(int employeeID) {
        List<Promotion> promotions = new ArrayList<>();
        String sql = "SELECT PromotionID, EmployeeID, OldPosition, NewPosition, Date FROM Promotion WHERE EmployeeID = ? ORDER BY Date DESC";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, employeeID);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                try {
                    Promotion promotion = createPromotionFromResultSet(rs);
                    promotions.add(promotion);
                } catch (Exception e) {
                }
            }
        } catch (SQLException e) {
        }
        
        return promotions;
    }

    public List<Promotion> searchPromotions(String searchTerm) {
        List<Promotion> promotions = new ArrayList<>();
        String sql = "SELECT p.PromotionID, p.EmployeeID, p.OldPosition, p.NewPosition, p.Date " +
                "FROM Promotion p " +
                "JOIN Employee e ON p.EmployeeID = e.EmployeeID " +
                "WHERE p.EmployeeID = ? " +
                "OR e.EmployeeName LIKE ? " +
                "OR p.OldPosition LIKE ? " +
                "OR p.NewPosition LIKE ? " +
                "ORDER BY p.Date DESC";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            stmt.setString(4, searchPattern);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                try {
                    Promotion promotion = createPromotionFromResultSet(rs);
                    promotions.add(promotion);
                } catch (Exception e) {
                }
            }
        } catch (SQLException e) {
        }
        
        return promotions;
    }

    public int getTotalPromotionCount() {
        String sql = "SELECT COUNT(*) FROM Promotion";
        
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

    public boolean employeeExists(int employeeID) {
        String sql = "SELECT COUNT(*) FROM Employee WHERE EmployeeID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, employeeID);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    private Promotion createPromotionFromResultSet(ResultSet rs) throws SQLException {
        int promotionID = rs.getInt("PromotionID");
        int employeeID = rs.getInt("EmployeeID");
        String oldPosition = rs.getString("OldPosition");
        String newPosition = rs.getString("NewPosition");
        LocalDate date = rs.getDate("Date").toLocalDate();

        if (oldPosition == null || oldPosition.trim().isEmpty()) {
            oldPosition = "Unknown";
        }
        if (newPosition == null || newPosition.trim().isEmpty()) {
            newPosition = "Unknown";
        }

        return new Promotion(promotionID, employeeID, oldPosition.trim(), newPosition.trim(), date);
    }
}