import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventoryDAO {
    
    private Connection connection;
    
    public InventoryDAO(Connection connection) {
        this.connection = connection;
    }

    public boolean addInventory(Inventory inventory) {
        String sql = "INSERT INTO Inventory (ProductID, QuantityAvailable) VALUES (?, ?)";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, inventory.getProductID());
            stmt.setInt(2, inventory.getQuantityAvailable());
            
            int result = stmt.executeUpdate();
            
            if (result > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                 

                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error adding inventory: " + e.getMessage());
            return false;
        }
        
        return false;
    }

    public boolean updateInventory(Inventory inventory) {
        String sql = "UPDATE Inventory SET QuantityAvailable = ? WHERE InventoryID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, inventory.getQuantityAvailable());
            stmt.setInt(2, inventory.getInventoryID());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {

            return false;
        }
    }

    public boolean deleteInventory(int inventoryID) {
        String sql = "DELETE FROM Inventory WHERE InventoryID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, inventoryID);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {

            return false;
        }
    }

    public boolean deleteInventoryByProductId(int productId) {
        String sql = "DELETE FROM Inventory WHERE ProductID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, productId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {

            return false;
        }
    }

    public List<Inventory> getAllInventory() {
        List<Inventory> inventoryList = new ArrayList<>();
        String sql = "SELECT InventoryID, ProductID, QuantityAvailable FROM Inventory ORDER BY InventoryID";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                try {
                    Inventory inventory = createInventoryFromResultSet(rs);
                    inventoryList.add(inventory);
                } catch (Exception e) {

                }
            }
        } catch (SQLException e) {

        }
        
        return inventoryList;
    }

    public List<InventoryWithProduct> getAllInventoryWithProductDetails() {
        List<InventoryWithProduct> inventoryList = new ArrayList<>();
        String sql = "SELECT i.InventoryID, i.ProductID, i.QuantityAvailable, " +
                     "p.ProductName, p.Type, p.UnitPrice, p.MinStockLevel " +
                     "FROM Inventory i " +
                     "JOIN Product p ON i.ProductID = p.ProductID " +
                     "ORDER BY i.InventoryID";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                try {
                    InventoryWithProduct item = new InventoryWithProduct(
                        rs.getInt("InventoryID"),
                        rs.getInt("ProductID"),
                        rs.getInt("QuantityAvailable"),
                        rs.getString("ProductName"),
                        rs.getString("Type"),
                        rs.getBigDecimal("UnitPrice"),
                        rs.getInt("MinStockLevel")
                    );
                    inventoryList.add(item);
                } catch (Exception e) {

                }
            }
        } catch (SQLException e) {

        }
        
        return inventoryList;
    }

    public Inventory getInventoryByProductID(int productID) {
        String sql = "SELECT InventoryID, ProductID, QuantityAvailable FROM Inventory WHERE ProductID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, productID);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return createInventoryFromResultSet(rs);
            }
        } catch (SQLException e) {

        } catch (Exception e) {

        }
        
        return null;
    }

    public Inventory getInventoryById(int inventoryID) {
        String sql = "SELECT InventoryID, ProductID, QuantityAvailable FROM Inventory WHERE InventoryID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, inventoryID);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return createInventoryFromResultSet(rs);
            }
        } catch (SQLException e) {

        } catch (Exception e) {

        }
        
        return null;
    }

    public List<InventoryWithProduct> getLowStockItems() {
        List<InventoryWithProduct> lowStockList = new ArrayList<>();
        String sql = "SELECT i.InventoryID, i.ProductID, i.QuantityAvailable, " +
                     "p.ProductName, p.Type, p.UnitPrice, p.MinStockLevel " +
                     "FROM Inventory i " +
                     "JOIN Product p ON i.ProductID = p.ProductID " +
                     "WHERE i.QuantityAvailable < p.MinStockLevel " +
                     "ORDER BY p.ProductName";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                try {
                    InventoryWithProduct item = new InventoryWithProduct(
                        rs.getInt("InventoryID"),
                        rs.getInt("ProductID"),
                        rs.getInt("QuantityAvailable"),
                        rs.getString("ProductName"),
                        rs.getString("Type"),
                        rs.getBigDecimal("UnitPrice"),
                        rs.getInt("MinStockLevel")
                    );
                    lowStockList.add(item);
                } catch (Exception e) {

                }
            }
        } catch (SQLException e) {

        }
        
        return lowStockList;
    }

    public List<InventoryWithProduct> getOutOfStockItems() {
        List<InventoryWithProduct> outOfStockList = new ArrayList<>();
        String sql = "SELECT i.InventoryID, i.ProductID, i.QuantityAvailable, " +
                     "p.ProductName, p.Type, p.UnitPrice, p.MinStockLevel " +
                     "FROM Inventory i " +
                     "JOIN Product p ON i.ProductID = p.ProductID " +
                     "WHERE i.QuantityAvailable = 0 " +
                     "ORDER BY p.ProductName";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                try {
                    InventoryWithProduct item = new InventoryWithProduct(
                        rs.getInt("InventoryID"),
                        rs.getInt("ProductID"),
                        rs.getInt("QuantityAvailable"),
                        rs.getString("ProductName"),
                        rs.getString("Type"),
                        rs.getBigDecimal("UnitPrice"),
                        rs.getInt("MinStockLevel")
                    );
                    outOfStockList.add(item);
                } catch (Exception e) {

                }
            }
        } catch (SQLException e) {
        }
        
        return outOfStockList;
    }

    public boolean addStock(int inventoryID, int quantity) {
        String sql = "UPDATE Inventory SET QuantityAvailable = QuantityAvailable + ? WHERE InventoryID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, quantity);
            stmt.setInt(2, inventoryID);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean removeStock(int inventoryID, int quantity) {
        String checkSql = "SELECT QuantityAvailable FROM Inventory WHERE InventoryID = ?";
        String updateSql = "UPDATE Inventory SET QuantityAvailable = QuantityAvailable - ? WHERE InventoryID = ?";
        
        try {
            PreparedStatement checkStmt = connection.prepareStatement(checkSql);
            checkStmt.setInt(1, inventoryID);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next()) {
                int currentQuantity = rs.getInt("QuantityAvailable");
                if (currentQuantity < quantity) {
                    System.err.println("Cannot remove more stock than available");
                    return false;
                }
                
                PreparedStatement updateStmt = connection.prepareStatement(updateSql);
                updateStmt.setInt(1, quantity);
                updateStmt.setInt(2, inventoryID);
                return updateStmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {

        }
        
        return false;
    }

    public List<InventoryWithProduct> searchInventoryByProductName(String searchTerm) {
        List<InventoryWithProduct> inventoryList = new ArrayList<>();
        String sql = "SELECT i.InventoryID, i.ProductID, i.QuantityAvailable, " +
                     "p.ProductName, p.Type, p.UnitPrice, p.MinStockLevel " +
                     "FROM Inventory i " +
                     "JOIN Product p ON i.ProductID = p.ProductID " +
                     "WHERE p.ProductName LIKE ? " +
                     "ORDER BY p.ProductName";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                try {
                    InventoryWithProduct item = new InventoryWithProduct(
                        rs.getInt("InventoryID"),
                        rs.getInt("ProductID"),
                        rs.getInt("QuantityAvailable"),
                        rs.getString("ProductName"),
                        rs.getString("Type"),
                        rs.getBigDecimal("UnitPrice"),
                        rs.getInt("MinStockLevel")
                    );
                    inventoryList.add(item);
                } catch (Exception e) {

                }
            }
        } catch (SQLException e) {

        }
        
        return inventoryList;
    }

    public int getTotalInventoryCount() {
        String sql = "SELECT COUNT(*) FROM Inventory";
        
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

    public double getTotalStockValue() {
        String sql = "SELECT SUM(i.QuantityAvailable * p.UnitPrice) " +
                     "FROM Inventory i " +
                     "JOIN Product p ON i.ProductID = p.ProductID";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {

        }
        
        return 0.0;
    }

    public boolean inventoryExistsForProduct(int productID) {
        String sql = "SELECT COUNT(*) FROM Inventory WHERE ProductID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, productID);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean inventoryExists(int inventoryID) {
        String sql = "SELECT COUNT(*) FROM Inventory WHERE InventoryID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, inventoryID);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    private Inventory createInventoryFromResultSet(ResultSet rs) throws SQLException {
        int inventoryID = rs.getInt("InventoryID");
        int productID = rs.getInt("ProductID");
        int quantityAvailable = rs.getInt("QuantityAvailable");

        if (quantityAvailable < 0) {
            quantityAvailable = 0;
        }

        return new Inventory(inventoryID, productID, quantityAvailable);
    }
}