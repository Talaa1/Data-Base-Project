import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class ProductionDAO {
    
    private Connection connection;
    
    public ProductionDAO(Connection connection) {
        this.connection = connection;
    }

    public boolean addProductionWithMaterials(Production production, List<ProductionMaterial> materials) {
        String productionSql = "INSERT INTO Production (MachineID, ProductID, Date, Shift, UnitsProduced) VALUES (?, ?, ?, ?, ?)";
        String materialSql = "INSERT INTO ProductionMaterial (ProductionID, MaterialID, QuantityUsed) VALUES (?, ?, ?)";
        String updateRawMaterialSql = "UPDATE RawMaterial SET Quantity = Quantity - ? WHERE MaterialID = ? AND Quantity >= ?";
        
        try {
            connection.setAutoCommit(false); // Start transaction
            
            // First, validate that machine and product exist
            if (!machineExists(production.getMachineID())) {
                System.err.println("Machine with ID " + production.getMachineID() + " does not exist");
                connection.rollback();
                return false;
            }
            
            if (!productExists(production.getProductID())) {
                System.err.println("Product with ID " + production.getProductID() + " does not exist");
                connection.rollback();
                return false;
            }
            
            // Validate raw materials availability
            for (ProductionMaterial material : materials) {
                if (!validateRawMaterialAvailability(material.getMaterialID(), material.getQuantityUsed())) {
                    System.err.println("Insufficient raw material quantity for Material ID: " + material.getMaterialID() + 
                                     ". Required: " + material.getQuantityUsed());
                    connection.rollback();
                    return false;
                }
            }
            
            // Insert production record
            PreparedStatement prodStmt = connection.prepareStatement(productionSql, Statement.RETURN_GENERATED_KEYS);
            prodStmt.setInt(1, production.getMachineID());
            prodStmt.setInt(2, production.getProductID());
            prodStmt.setDate(3, Date.valueOf(production.getDate()));
            prodStmt.setString(4, production.getShift());
            prodStmt.setInt(5, production.getUnitsProduced());
            
            int result = prodStmt.executeUpdate();
            
            if (result > 0) {
                ResultSet generatedKeys = prodStmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    int productionID = generatedKeys.getInt(1);
                    production.setProductionID(productionID);
                    
                    // Insert production materials and update raw material quantities
                    PreparedStatement matStmt = connection.prepareStatement(materialSql);
                    PreparedStatement updateStmt = connection.prepareStatement(updateRawMaterialSql);
                    
                    for (ProductionMaterial material : materials) {
                        // Insert production material record
                        matStmt.setInt(1, productionID);
                        matStmt.setInt(2, material.getMaterialID());
                        matStmt.setBigDecimal(3, material.getQuantityUsed());
                        matStmt.addBatch();
                        
                        // Update raw material quantity
                        updateStmt.setBigDecimal(1, material.getQuantityUsed());
                        updateStmt.setInt(2, material.getMaterialID());
                        updateStmt.setBigDecimal(3, material.getQuantityUsed());
                        updateStmt.addBatch();
                    }
                    
                    matStmt.executeBatch();
                    int[] updateResults = updateStmt.executeBatch();
                    
                    // Check if all raw material updates were successful
                    for (int updateResult : updateResults) {
                        if (updateResult == 0) {
                            System.err.println("Failed to update raw material quantity");
                            connection.rollback();
                            return false;
                        }
                    }
                    
                    connection.commit();
                    return true;
                }
            }
            
            connection.rollback();
            return false;
            
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public boolean addProduction(Production production) {
        // Keep original method for backward compatibility
        if (!machineExists(production.getMachineID())) {
            System.err.println("Machine with ID " + production.getMachineID() + " does not exist");
            return false;
        }
        
        if (!productExists(production.getProductID())) {
            System.err.println("Product with ID " + production.getProductID() + " does not exist");
            return false;
        }
        
        String sql = "INSERT INTO Production (MachineID, ProductID, Date, Shift, UnitsProduced) VALUES (?, ?, ?, ?, ?)";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, production.getMachineID());
            stmt.setInt(2, production.getProductID());
            stmt.setDate(3, Date.valueOf(production.getDate()));
            stmt.setString(4, production.getShift());
            stmt.setInt(5, production.getUnitsProduced());
            
            int result = stmt.executeUpdate();
            
            if (result > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    production.setProductionID(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
        
        return false;
    }

    private boolean validateRawMaterialAvailability(int materialID, BigDecimal requiredQuantity) {
        String sql = "SELECT Quantity FROM RawMaterial WHERE MaterialID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, materialID);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                int availableQuantity = rs.getInt("Quantity");
                return requiredQuantity.compareTo(BigDecimal.valueOf(availableQuantity)) <= 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return false;
    }

    public List<RawMaterials> getAllRawMaterials() {
        List<RawMaterials> materials = new ArrayList<>();
        String sql = "SELECT MaterialID, Name, SupplierID, Quantity, Cost, DateReceived FROM RawMaterial ORDER BY Name";
        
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
            e.printStackTrace();
        }
        
        return materials;
    }

    public List<ProductionMaterial> getProductionMaterials(int productionID) {
        List<ProductionMaterial> materials = new ArrayList<>();
        String sql = "SELECT pm.MaterialID, pm.QuantityUsed, rm.Name " +
                     "FROM ProductionMaterial pm " +
                     "JOIN RawMaterial rm ON pm.MaterialID = rm.MaterialID " +
                     "WHERE pm.ProductionID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, productionID);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                ProductionMaterial material = new ProductionMaterial();
                material.setProductionID(productionID);
                material.setMaterialID(rs.getInt("MaterialID"));
                material.setQuantityUsed(rs.getBigDecimal("QuantityUsed"));
                material.setMaterialName(rs.getString("Name"));
                materials.add(material);
            }
        } catch (SQLException e) {
            e.printStackTrace();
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
            e.printStackTrace();
        }
        
        return null;
    }

    // Keep all existing methods from original ProductionDAO
    public boolean updateProduction(Production production) {
        if (!machineExists(production.getMachineID())) {
            return false;
        }
        
        if (!productExists(production.getProductID())) {
            return false;
        }
        
        String sql = "UPDATE Production SET MachineID = ?, ProductID = ?, Date = ?, Shift = ?, UnitsProduced = ? WHERE ProductionID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, production.getMachineID());
            stmt.setInt(2, production.getProductID());
            stmt.setDate(3, Date.valueOf(production.getDate()));
            stmt.setString(4, production.getShift());
            stmt.setInt(5, production.getUnitsProduced());
            stmt.setInt(6, production.getProductionID());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean deleteProduction(int productionID) {
        String sql = "DELETE FROM Production WHERE ProductionID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, productionID);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public List<Production> getAllProductions() {
        List<Production> productions = new ArrayList<>();
        String sql = "SELECT ProductionID, MachineID, ProductID, Date, Shift, UnitsProduced FROM Production ORDER BY Date DESC, Shift";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                try {
                    Production production = createProductionFromResultSet(rs);
                    productions.add(production);
                } catch (Exception e) {
                    // Skip invalid records
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return productions;
    }

    public Production getProductionById(int productionID) {
        String sql = "SELECT ProductionID, MachineID, ProductID, Date, Shift, UnitsProduced FROM Production WHERE ProductionID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, productionID);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return createProductionFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting production by ID: " + e.getMessage());
        }
        
        return null;
    }

    public boolean machineExists(int machineID) {
        String sql = "SELECT COUNT(*) FROM Machine WHERE MachineID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, machineID);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean productExists(int productID) {
        String sql = "SELECT COUNT(*) FROM Product WHERE ProductID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, productID);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public String getMachineName(int machineID) {
        String sql = "SELECT MachineName FROM Machine WHERE MachineID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, machineID);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getString("MachineName");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }

    public String getProductName(int productID) {
        String sql = "SELECT ProductName FROM Product WHERE ProductID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, productID);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getString("ProductName");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }

    private Production createProductionFromResultSet(ResultSet rs) throws SQLException {
        int productionID = rs.getInt("ProductionID");
        int machineID = rs.getInt("MachineID");
        int productID = rs.getInt("ProductID");
        LocalDate date = rs.getDate("Date").toLocalDate();
        String shift = rs.getString("Shift");
        int unitsProduced = rs.getInt("UnitsProduced");

        if (shift == null || shift.trim().isEmpty()) {
            shift = "Unknown";
        }

        return new Production(productionID, machineID, productID, date, shift.trim(), unitsProduced);
    }
}