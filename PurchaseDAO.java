import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class PurchaseDAO {

    Connection connection;
    private RawMaterialsDAO rawMaterialsDAO;

    public PurchaseDAO(Connection connection) {
        this.connection = connection;
        this.rawMaterialsDAO = new RawMaterialsDAO(connection);
    }

    public PurchaseDAO(Connection connection, RawMaterialsDAO rawMaterialsDAO) {
        this.connection = connection;
        this.rawMaterialsDAO = rawMaterialsDAO;
    }

    public boolean addPurchase(Purchase purchase) {
        if (!supplierExists(purchase.getSupplierID())) {
            return false;
        }

        if (!rawMaterialExists(purchase.getRawMaterialID())) {
            return false;
        }

        // Start transaction
        boolean autoCommit = false;
        try {
            autoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);

            // Insert purchase record
            String sql = "INSERT INTO Purchase (SupplierID, PurchaseDate, TotalAmount, RawMaterialID, Quantity, UnitPrice) VALUES (?, ?, ?, ?, ?, ?)";
            
            PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, purchase.getSupplierID());
            stmt.setDate(2, Date.valueOf(purchase.getPurchaseDate()));
            stmt.setBigDecimal(3, purchase.getTotalAmount());
            stmt.setInt(4, purchase.getRawMaterialID());
            stmt.setInt(5, purchase.getQuantity());
            stmt.setBigDecimal(6, purchase.getUnitPrice());

            int result = stmt.executeUpdate();

            if (result > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    purchase.setPurchaseID(generatedKeys.getInt(1));
                }

                // Update raw material quantity and cost
                if (updateRawMaterialAfterPurchase(purchase)) {
                    connection.commit();
                    return true;
                } else {
                    connection.rollback();
                    return false;
                }
            } else {
                connection.rollback();
                return false;
            }
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            return false;
        } finally {
            try {
                connection.setAutoCommit(autoCommit);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private boolean updateRawMaterialAfterPurchase(Purchase purchase) {
        try {
            // Get current raw material data
            RawMaterials currentMaterial = rawMaterialsDAO.getRawMaterialById(purchase.getRawMaterialID());
            if (currentMaterial == null) {
                return false;
            }

            // Calculate new quantity and weighted average cost
            int oldQuantity = currentMaterial.getQuantity();
            BigDecimal oldTotalCost = currentMaterial.getCost();
            int newQuantityAdded = purchase.getQuantity();
            BigDecimal newCostAdded = purchase.getUnitPrice().multiply(BigDecimal.valueOf(newQuantityAdded));

            int finalQuantity = oldQuantity + newQuantityAdded;
            BigDecimal finalTotalCost = oldTotalCost.add(newCostAdded);

            // Update the raw material
            String updateSql = "UPDATE RawMaterial SET Quantity = ?, Cost = ?, DateReceived = ? WHERE MaterialID = ?";
            PreparedStatement updateStmt = connection.prepareStatement(updateSql);
            updateStmt.setInt(1, finalQuantity);
            updateStmt.setBigDecimal(2, finalTotalCost);
            updateStmt.setDate(3, Date.valueOf(purchase.getPurchaseDate()));
            updateStmt.setInt(4, purchase.getRawMaterialID());

            return updateStmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updatePurchase(Purchase purchase) {
        if (!supplierExists(purchase.getSupplierID())) {
            return false;
        }

        if (!rawMaterialExists(purchase.getRawMaterialID())) {
            return false;
        }

        String sql = "UPDATE Purchase SET SupplierID = ?, PurchaseDate = ?, TotalAmount = ?, RawMaterialID = ?, Quantity = ?, UnitPrice = ? WHERE PurchaseID = ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, purchase.getSupplierID());
            stmt.setDate(2, Date.valueOf(purchase.getPurchaseDate()));
            stmt.setBigDecimal(3, purchase.getTotalAmount());
            stmt.setInt(4, purchase.getRawMaterialID());
            stmt.setInt(5, purchase.getQuantity());
            stmt.setBigDecimal(6, purchase.getUnitPrice());
            stmt.setInt(7, purchase.getPurchaseID());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean deletePurchase(int purchaseID) {
        String sql = "DELETE FROM Purchase WHERE PurchaseID = ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, purchaseID);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public List<Purchase> getAllPurchases() {
        List<Purchase> purchases = new ArrayList<>();
        String sql = "SELECT PurchaseID, SupplierID, PurchaseDate, TotalAmount, RawMaterialID, Quantity, UnitPrice FROM Purchase ORDER BY PurchaseDate DESC";

        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                try {
                    Purchase purchase = createPurchaseFromResultSet(rs);
                    purchases.add(purchase);
                } catch (Exception e) {
                    // Log error but continue processing
                }
            }
        } catch (SQLException e) {
            // Log error
        }

        return purchases;
    }

    public Purchase getPurchaseById(int purchaseID) {
        String sql = "SELECT PurchaseID, SupplierID, PurchaseDate, TotalAmount, RawMaterialID, Quantity, UnitPrice FROM Purchase WHERE PurchaseID = ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, purchaseID);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return createPurchaseFromResultSet(rs);
            }
        } catch (SQLException e) {
            // Log error
        }

        return null;
    }

    public List<Purchase> getPurchasesBySupplier(int supplierID) {
        List<Purchase> purchases = new ArrayList<>();
        String sql = "SELECT PurchaseID, SupplierID, PurchaseDate, TotalAmount, RawMaterialID, Quantity, UnitPrice FROM Purchase WHERE SupplierID = ? ORDER BY PurchaseDate DESC";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, supplierID);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                try {
                    Purchase purchase = createPurchaseFromResultSet(rs);
                    purchases.add(purchase);
                } catch (Exception e) {
                    // Log error but continue
                }
            }
        } catch (SQLException e) {
            // Log error
        }

        return purchases;
    }

    public List<Purchase> getPurchasesByRawMaterial(int rawMaterialID) {
        List<Purchase> purchases = new ArrayList<>();
        String sql = "SELECT PurchaseID, SupplierID, PurchaseDate, TotalAmount, RawMaterialID, Quantity, UnitPrice FROM Purchase WHERE RawMaterialID = ? ORDER BY PurchaseDate DESC";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, rawMaterialID);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                try {
                    Purchase purchase = createPurchaseFromResultSet(rs);
                    purchases.add(purchase);
                } catch (Exception e) {
                    // Log error but continue
                }
            }
        } catch (SQLException e) {
            // Log error
        }

        return purchases;
    }

    public List<Purchase> searchPurchases(String searchTerm) {
        List<Purchase> purchases = new ArrayList<>();
        String sql = "SELECT p.PurchaseID, p.SupplierID, p.PurchaseDate, p.TotalAmount, p.RawMaterialID, p.Quantity, p.UnitPrice " +
                     "FROM Purchase p " +
                     "JOIN Supplier s ON p.SupplierID = s.SupplierID " +
                     "LEFT JOIN RawMaterial rm ON p.RawMaterialID = rm.MaterialID " +
                     "WHERE p.SupplierID = ? " +
                     "OR s.SupplierName LIKE ? " +
                     "OR rm.Name LIKE ? " +
                     "OR p.RawMaterialID = ? " +
                     "ORDER BY p.PurchaseDate DESC";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            
            int searchId = 0;
            try {
                searchId = Integer.parseInt(searchTerm.trim());
            } catch (NumberFormatException e) {
                // Ignore, searchId remains 0
            }
            
            String searchPattern = "%" + searchTerm + "%";
            
            stmt.setInt(1, searchId);       
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            stmt.setInt(4, searchId);      
            
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                try {
                    Purchase purchase = createPurchaseFromResultSet(rs);
                    purchases.add(purchase);
                } catch (Exception e) {
                    // Log error but continue
                }
            }
        } catch (SQLException e) {
            // Log error
        }

        return purchases;
    }

    public List<Purchase> getPurchasesByDateRange(LocalDate startDate, LocalDate endDate) {
        List<Purchase> purchases = new ArrayList<>();
        String sql = "SELECT PurchaseID, SupplierID, PurchaseDate, TotalAmount, RawMaterialID, Quantity, UnitPrice FROM Purchase WHERE PurchaseDate BETWEEN ? AND ? ORDER BY PurchaseDate DESC";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setDate(1, Date.valueOf(startDate));
            stmt.setDate(2, Date.valueOf(endDate));
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                try {
                    Purchase purchase = createPurchaseFromResultSet(rs);
                    purchases.add(purchase);
                } catch (Exception e) {
                    // Log error but continue
                }
            }
        } catch (SQLException e) {
            // Log error
        }

        return purchases;
    }

    public BigDecimal getTotalPurchaseAmount() {
        String sql = "SELECT SUM(TotalAmount) FROM Purchase";

        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            if (rs.next()) {
                BigDecimal total = rs.getBigDecimal(1);
                return total != null ? total : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            // Log error
        }

        return BigDecimal.ZERO;
    }

    public int getPurchaseCount() {
        String sql = "SELECT COUNT(*) FROM Purchase";

        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            // Log error
        }

        return 0;
    }

    public boolean supplierExists(int supplierID) {
        String sql = "SELECT COUNT(*) FROM Supplier WHERE SupplierID = ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, supplierID);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean rawMaterialExists(int rawMaterialID) {
        String sql = "SELECT COUNT(*) FROM RawMaterial WHERE MaterialID = ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, rawMaterialID);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    private Purchase createPurchaseFromResultSet(ResultSet rs) throws SQLException {
        int purchaseID = rs.getInt("PurchaseID");
        int supplierID = rs.getInt("SupplierID");
        LocalDate purchaseDate = rs.getDate("PurchaseDate").toLocalDate();
        BigDecimal totalAmount = rs.getBigDecimal("TotalAmount");
        int rawMaterialID = rs.getInt("RawMaterialID");
        int quantity = rs.getInt("Quantity");
        BigDecimal unitPrice = rs.getBigDecimal("UnitPrice");

        return new Purchase(purchaseID, supplierID, purchaseDate, totalAmount, rawMaterialID, quantity, unitPrice);
    }
}