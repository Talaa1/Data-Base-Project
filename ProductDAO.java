import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {
    
    private Connection connection;
    
    public ProductDAO(Connection connection) {
        this.connection = connection;
    }

   
    public boolean addProduct(Product product) {
        String sql = "INSERT INTO Product (ProductName, Type, UnitPrice, MinStockLevel) VALUES (?, ?, ?, ?)";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, product.getProductName());
            stmt.setString(2, product.getType());
            stmt.setBigDecimal(3, product.getUnitPrice());
            stmt.setInt(4, product.getMinStockLevel());
            
            int result = stmt.executeUpdate();
            
            if (result > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    product.setProductID(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
           
            return false;
        }
        
        return false;
    }

  
    public boolean updateProduct(Product product) {
        String sql = "UPDATE Product SET ProductName = ?, Type = ?, UnitPrice = ?, MinStockLevel = ? WHERE ProductID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, product.getProductName());
            stmt.setString(2, product.getType());
            stmt.setBigDecimal(3, product.getUnitPrice());
            stmt.setInt(4, product.getMinStockLevel());
            stmt.setInt(5, product.getProductID());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating product: " + e.getMessage());
            return false;
        }
    }

 
    public boolean deleteProduct(int productID) {
        String sql = "DELETE FROM Product WHERE ProductID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, productID);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting product: " + e.getMessage());
            return false;
        }
    }

  
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT ProductID, ProductName, Type, UnitPrice, MinStockLevel FROM Product ORDER BY ProductName";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                try {
                    Product product = createProductFromResultSet(rs);
                    products.add(product);
                } catch (Exception e) {
                }
            }
        } catch (SQLException e) {
           
        }
        
        return products;
    }

   
    public List<Product> getProductsByType(String type) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT ProductID, ProductName, Type, UnitPrice, MinStockLevel FROM Product WHERE Type = ? ORDER BY ProductName";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, type);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                try {
                    products.add(createProductFromResultSet(rs));
                } catch (Exception e) {
                  
                }
            }
        } catch (SQLException e) {
       
        }
        
        return products;
    }

  
    public List<Product> searchProductsByName(String searchTerm) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT ProductID, ProductName, Type, UnitPrice, MinStockLevel FROM Product " +
                     "WHERE ProductName LIKE ? ORDER BY ProductName";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                try {
                    products.add(createProductFromResultSet(rs));
                } catch (Exception e) {
                  
                }
            }
        } catch (SQLException e) {
           
        }
        
        return products;
    }

   
    public List<Product> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT ProductID, ProductName, Type, UnitPrice, MinStockLevel FROM Product " +
                     "WHERE UnitPrice BETWEEN ? AND ? ORDER BY UnitPrice";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setBigDecimal(1, minPrice);
            stmt.setBigDecimal(2, maxPrice);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                try {
                    products.add(createProductFromResultSet(rs));
                } catch (Exception e) {
                 
                }
            }
        } catch (SQLException e) {
          
        }
        
        return products;
    }

  
    public List<Product> getLowStockProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT p.ProductID, p.ProductName, p.Type, p.UnitPrice, p.MinStockLevel " +
                     "FROM Product p " +
                     "LEFT JOIN Inventory i ON p.ProductID = i.ProductID " +
                     "WHERE COALESCE(i.StockQuantity, 0) < p.MinStockLevel " +
                     "ORDER BY p.ProductName";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                try {
                    products.add(createProductFromResultSet(rs));
                } catch (Exception e) {
                   
                }
            }
        } catch (SQLException e) {
          
        }
        
        return products;
    }


    public List<String> getAllProductTypes() {
        List<String> types = new ArrayList<>();
        String sql = "SELECT DISTINCT Type FROM Product ORDER BY Type";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                types.add(rs.getString("Type"));
            }
        } catch (SQLException e) {
           
        }
        
        return types;
    }


    public int getProductCountByType(String type) {
        String sql = "SELECT COUNT(*) FROM Product WHERE Type = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, type);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
         
        }
        
        return 0;
    }


    public int getTotalProductCount() {
        String sql = "SELECT COUNT(*) FROM Product";
        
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


    public boolean productNameExists(String productName) {
        String sql = "SELECT COUNT(*) FROM Product WHERE ProductName = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, productName);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }


    public Product getProductById(int productID) {
        String sql = "SELECT ProductID, ProductName, Type, UnitPrice, MinStockLevel FROM Product WHERE ProductID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, productID);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return createProductFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting product by ID: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error creating product: " + e.getMessage());
        }
        
        return null;
    }


    public BigDecimal getAveragePriceByType(String type) {
        String sql = "SELECT AVG(UnitPrice) FROM Product WHERE Type = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, type);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                BigDecimal avg = rs.getBigDecimal(1);
                return avg != null ? avg : BigDecimal.ZERO;
            }
        } catch (SQLException e) {

        }
        
        return BigDecimal.ZERO;
    }


    public Product getMostExpensiveProduct() {
        String sql = "SELECT ProductID, ProductName, Type, UnitPrice, MinStockLevel FROM Product " +
                     "WHERE UnitPrice = (SELECT MAX(UnitPrice) FROM Product) LIMIT 1";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            if (rs.next()) {
                return createProductFromResultSet(rs);
            }
        } catch (SQLException e) {

        } catch (Exception e) {

        }
        
        return null;
    }


    public Product getCheapestProduct() {
        String sql = "SELECT ProductID, ProductName, Type, UnitPrice, MinStockLevel FROM Product " +
                     "WHERE UnitPrice = (SELECT MIN(UnitPrice) FROM Product) LIMIT 1";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            if (rs.next()) {
                return createProductFromResultSet(rs);
            }
        } catch (SQLException e) {

        } catch (Exception e) {

        }
        
        return null;
    }


    public boolean updateProductPrice(int productID, BigDecimal newPrice) {
        String sql = "UPDATE Product SET UnitPrice = ? WHERE ProductID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setBigDecimal(1, newPrice);
            stmt.setInt(2, productID);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {

            return false;
        }
    }
    


    private Product createProductFromResultSet(ResultSet rs) throws SQLException {
        int productID = rs.getInt("ProductID");
        String productName = rs.getString("ProductName");
        String type = rs.getString("Type");
        BigDecimal unitPrice = rs.getBigDecimal("UnitPrice");
        int minStockLevel = rs.getInt("MinStockLevel");


        if (productName == null || productName.trim().isEmpty()) {
            productName = "Unknown Product";
        }
        
        if (type == null || type.trim().isEmpty()) {
            type = "Unknown Type";
        }
        
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            unitPrice = BigDecimal.ONE;
        }
        
        if (minStockLevel < 0) {
            minStockLevel = 0;
        }

        return new Product(productID, productName, type, unitPrice, minStockLevel);
    }
    
}