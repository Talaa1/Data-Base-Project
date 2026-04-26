import java.sql.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RawMaterialsDAO {
    
    private Connection connection;
    
    public RawMaterialsDAO(Connection connection) {
        this.connection = connection;
    }

    public boolean addRawMaterial(RawMaterials material) {
        String sql = "INSERT INTO RawMaterial (Name, SupplierID, Quantity, Cost, DateReceived) VALUES (?, ?, ?, ?, ?)";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, material.getName());
            stmt.setInt(2, material.getSupplierID());
            stmt.setInt(3, material.getQuantity());
            stmt.setBigDecimal(4, material.getCost());
            stmt.setDate(5, Date.valueOf(material.getDateReceived()));
            
            int result = stmt.executeUpdate();
            
            if (result > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    material.setMaterialID(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            return false;
        }
        
        return false;
    }

    public boolean supplierExists(int supplierId) {
        String sql = "SELECT COUNT(*) FROM Supplier WHERE SupplierID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, supplierId);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean rawMaterialExists(int materialId) {
        String sql = "SELECT COUNT(*) FROM RawMaterial WHERE MaterialID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, materialId);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean updateRawMaterial(RawMaterials material) {
        String sql = "UPDATE RawMaterial SET Name = ?, SupplierID = ?, Quantity = ?, Cost = ?, DateReceived = ? WHERE MaterialID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, material.getName());
            stmt.setInt(2, material.getSupplierID());
            stmt.setInt(3, material.getQuantity());
            stmt.setBigDecimal(4, material.getCost());
            stmt.setDate(5, Date.valueOf(material.getDateReceived()));
            stmt.setInt(6, material.getMaterialID());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean deleteRawMaterial(int materialID) {
        String sql = "DELETE FROM RawMaterial WHERE MaterialID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, materialID);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public List<RawMaterials> getAllRawMaterials() {
        List<RawMaterials> materials = new ArrayList<>();
        String sql = "SELECT MaterialID, Name, SupplierID, Quantity, Cost, DateReceived FROM RawMaterial ORDER BY MaterialID";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                RawMaterials material = new RawMaterials();
                material.setMaterialID(rs.getInt("MaterialID"));
                material.setName(rs.getString("Name"));
                material.setSupplierID(rs.getInt("SupplierID"));
                material.setQuantity(rs.getInt("Quantity"));
                material.setCost(rs.getBigDecimal("Cost"));
                
                Date dateReceived = rs.getDate("DateReceived");
                if (dateReceived != null) {
                    material.setDateReceived(dateReceived.toLocalDate());
                } else {
                    material.setDateReceived(LocalDate.now());
                }
                
                materials.add(material);
            }
            
        } catch (SQLException e) {
          
        }
        
        return materials;
    }

    public List<RawMaterials> getAllRawMaterialsWithSupplierDetails() {
        List<RawMaterials> materials = new ArrayList<>();
        String sql = "SELECT rm.MaterialID, rm.Name, rm.SupplierID, rm.Quantity, rm.Cost, rm.DateReceived, " +
                     "s.SupplierName, s.Phone " +
                     "FROM RawMaterial rm " +
                     "LEFT JOIN Supplier s ON rm.SupplierID = s.SupplierID " +
                     "ORDER BY rm.MaterialID";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                Date dateReceived = rs.getDate("DateReceived");
                LocalDate localDateReceived = (dateReceived != null) ? dateReceived.toLocalDate() : LocalDate.now();
                
             
                RawMaterials material = new RawMaterials(
                    rs.getInt("MaterialID"),
                    rs.getString("Name"),
                    rs.getInt("SupplierID"),
                    rs.getInt("Quantity"),
                    rs.getBigDecimal("Cost"),
                    localDateReceived
                );
                
                
                materials.add(material);
            }
            
        } catch (SQLException e) {
           
        }
        
        return materials;
    }

    public RawMaterials getRawMaterialById(int materialID) {
        String sql = "SELECT MaterialID, Name, SupplierID, Quantity, Cost, DateReceived FROM RawMaterial WHERE MaterialID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, materialID);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                RawMaterials material = new RawMaterials();
                material.setMaterialID(rs.getInt("MaterialID"));
                material.setName(rs.getString("Name"));
                material.setSupplierID(rs.getInt("SupplierID"));
                material.setQuantity(rs.getInt("Quantity"));
                material.setCost(rs.getBigDecimal("Cost"));
                material.setDateReceived(rs.getDate("DateReceived").toLocalDate());
                return material;
            }
            
        } catch (SQLException e) {
            return null;
        }
        
        return null;
    }

    public List<RawMaterials> searchRawMaterialsByName(String searchTerm) {
        List<RawMaterials> materials = new ArrayList<>();
        String sql = "SELECT MaterialID, Name, SupplierID, Quantity, Cost, DateReceived FROM RawMaterial " +
                     "WHERE Name LIKE ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                RawMaterials material = new RawMaterials();
                material.setMaterialID(rs.getInt("MaterialID"));
                material.setName(rs.getString("Name"));
                material.setSupplierID(rs.getInt("SupplierID"));
                material.setQuantity(rs.getInt("Quantity"));
                material.setCost(rs.getBigDecimal("Cost"));
                material.setDateReceived(rs.getDate("DateReceived").toLocalDate());
                materials.add(material);
            }
            
        } catch (SQLException e) {
          
        }
        
        return materials;
    }

    public List<RawMaterials> getRawMaterialsBySupplier(int supplierID) {
        List<RawMaterials> materials = new ArrayList<>();
        String sql = "SELECT MaterialID, Name, SupplierID, Quantity, Cost, DateReceived FROM RawMaterial WHERE SupplierID = ? ORDER BY MaterialID";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, supplierID);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                RawMaterials material = new RawMaterials();
                material.setMaterialID(rs.getInt("MaterialID"));
                material.setName(rs.getString("Name"));
                material.setSupplierID(rs.getInt("SupplierID"));
                material.setQuantity(rs.getInt("Quantity"));
                material.setCost(rs.getBigDecimal("Cost"));
                material.setDateReceived(rs.getDate("DateReceived").toLocalDate());
                materials.add(material);
            }
            
        } catch (SQLException e) {
          
        }
        
        return materials;
    }

    public List<RawMaterials> getLowStockRawMaterials(int threshold) {
        List<RawMaterials> materials = new ArrayList<>();
        String sql = "SELECT MaterialID, Name, SupplierID, Quantity, Cost, DateReceived FROM RawMaterial " +
                     "WHERE Quantity < ? ORDER BY Quantity ASC";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, threshold);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                RawMaterials material = new RawMaterials();
                material.setMaterialID(rs.getInt("MaterialID"));
                material.setName(rs.getString("Name"));
                material.setSupplierID(rs.getInt("SupplierID"));
                material.setQuantity(rs.getInt("Quantity"));
                material.setCost(rs.getBigDecimal("Cost"));
                material.setDateReceived(rs.getDate("DateReceived").toLocalDate());
                materials.add(material);
            }
            
        } catch (SQLException e) {
           
        }
        
        return materials;
    }

    public List<RawMaterials> getRecentlyReceivedMaterials(int days) {
        List<RawMaterials> materials = new ArrayList<>();
        String sql = "SELECT MaterialID, Name, SupplierID, Quantity, Cost, DateReceived FROM RawMaterial " +
                     "WHERE DateReceived >= ? ORDER BY DateReceived DESC";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            LocalDate cutoffDate = LocalDate.now().minusDays(days);
            stmt.setDate(1, Date.valueOf(cutoffDate));
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                RawMaterials material = new RawMaterials();
                material.setMaterialID(rs.getInt("MaterialID"));
                material.setName(rs.getString("Name"));
                material.setSupplierID(rs.getInt("SupplierID"));
                material.setQuantity(rs.getInt("Quantity"));
                material.setCost(rs.getBigDecimal("Cost"));
                material.setDateReceived(rs.getDate("DateReceived").toLocalDate());
                materials.add(material);
            }
            
        } catch (SQLException e) {
          
        }
        
        return materials;
    }

  
    public boolean consumeMaterial(int materialID, int quantity) {
        String sql = "UPDATE RawMaterial SET " +
                     "Quantity = Quantity - ?, " +
                     "Cost = ROUND(Cost * (Quantity - ?) / Quantity, 2) " +
                     "WHERE MaterialID = ? AND Quantity >= ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, quantity);
            stmt.setInt(2, quantity);
            stmt.setInt(3, materialID);
            stmt.setInt(4, quantity);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean addMaterialQuantity(int materialID, int quantity) {
        String sql = "UPDATE RawMaterial SET Quantity = Quantity + ? WHERE MaterialID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, quantity);
            stmt.setInt(2, materialID);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public BigDecimal getTotalRawMaterialsValue() {
        String sql = "SELECT SUM(Cost) FROM RawMaterial";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            if (rs.next()) {
                BigDecimal total = rs.getBigDecimal(1);
                return total != null ? total : BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            return BigDecimal.ZERO;
        }
        
        return BigDecimal.ZERO;
    }

    public int getTotalRawMaterialsQuantity() {
        String sql = "SELECT SUM(Quantity) FROM RawMaterial";
        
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

    public int getRawMaterialsCount() {
        String sql = "SELECT COUNT(*) FROM RawMaterial";
        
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