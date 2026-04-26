import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {
    
    private Connection connection;
    
    public OrderDAO(Connection connection) {
        this.connection = connection;
    }

    public boolean addOrder(Order order) {
        String sql = "INSERT INTO `Order` (ClientID, OrderDate, DeliveryDate, Status) VALUES (?, ?, ?, ?)";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, order.getClientID());
            stmt.setString(2, order.getOrderDate().toString());
            
            if (order.getDeliveryDate() != null) {
                stmt.setString(3, order.getDeliveryDate().toString());
            } else {
                stmt.setNull(3, Types.VARCHAR);
            }
            
            stmt.setString(4, order.getStatus());
            
            int result = stmt.executeUpdate();
            
            if (result > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    order.setOrderID(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            return false;
        }
        
        return false;
    }

    public boolean updateOrder(Order order) {
        String sql = "UPDATE `Order` SET ClientID = ?, OrderDate = ?, DeliveryDate = ?, Status = ? WHERE OrderID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, order.getClientID());
            stmt.setString(2, order.getOrderDate().toString());
            
            if (order.getDeliveryDate() != null) {
                stmt.setString(3, order.getDeliveryDate().toString());
            } else {
                stmt.setNull(3, Types.VARCHAR);
            }
            
            stmt.setString(4, order.getStatus());
            stmt.setInt(5, order.getOrderID());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean deleteOrder(int orderID) {
        String sql = "DELETE FROM `Order` WHERE OrderID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, orderID);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT OrderID, ClientID, OrderDate, DeliveryDate, Status FROM `Order` ORDER BY OrderDate DESC";
        
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                try {
                    Order order = createOrderFromResultSet(rs);
                    orders.add(order);
                } catch (Exception e) {
                }
            }
        } catch (SQLException e) {
        }
        
        return orders;
    }

    public List<Order> getOrdersByClientID(int clientID) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT OrderID, ClientID, OrderDate, DeliveryDate, Status FROM `Order` WHERE ClientID = ? ORDER BY OrderDate DESC";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, clientID);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                try {
                    orders.add(createOrderFromResultSet(rs));
                } catch (Exception e) {
                }
            }
        } catch (SQLException e) {
        }
        
        return orders;
    }

    public List<Order> getOrdersByStatus(String status) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT OrderID, ClientID, OrderDate, DeliveryDate, Status FROM `Order` WHERE Status = ? ORDER BY OrderDate DESC";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, status);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                try {
                    orders.add(createOrderFromResultSet(rs));
                } catch (Exception e) {
                }
            }
        } catch (SQLException e) {
        }
        
        return orders;
    }

    public List<Order> getOrdersByDate(LocalDate orderDate) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT OrderID, ClientID, OrderDate, DeliveryDate, Status FROM `Order` WHERE OrderDate = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, orderDate.toString());
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                try {
                    orders.add(createOrderFromResultSet(rs));
                } catch (Exception e) {
                }
            }
        } catch (SQLException e) {
        }
        
        return orders;
    }

    public List<Order> searchOrders(String searchTerm) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT OrderID, ClientID, OrderDate, DeliveryDate, Status FROM `Order` " +
                "WHERE ClientID = ? OR Status LIKE ? ORDER BY OrderDate DESC";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                try {
                    orders.add(createOrderFromResultSet(rs));
                } catch (Exception e) {
                }
            }
        } catch (SQLException e) {
        }
        
        return orders;
    }

    public int getOrderCountByClient(int clientID) {
        String sql = "SELECT COUNT(*) FROM `Order` WHERE ClientID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, clientID);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                int count = rs.getInt(1);
                return count;
            }
        } catch (SQLException e) {
        }
        
        return 0;
    }

    public int getTotalOrderCount() {
        String sql = "SELECT COUNT(*) FROM `Order`";
        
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

    public boolean clientExists(int clientID) {
        String sql = "SELECT COUNT(*) FROM Client WHERE ClientID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, clientID);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return true;
        }
    }

    public boolean orderExists(int orderID) {
        String sql = "SELECT COUNT(*) FROM `Order` WHERE OrderID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, orderID);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public Order getOrderById(int orderID) {
        String sql = "SELECT OrderID, ClientID, OrderDate, DeliveryDate, Status FROM `Order` WHERE OrderID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, orderID);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return createOrderFromResultSet(rs);
            }
        } catch (SQLException e) {
        } catch (Exception e) {
        }
        
        return null;
    }

    public boolean updateOrderStatus(int orderID, String newStatus) {
        String sql = "UPDATE `Order` SET Status = ? WHERE OrderID = ?";
        
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, newStatus);
            stmt.setInt(2, orderID);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {

            return false;
        }
    }

    private Order createOrderFromResultSet(ResultSet rs) throws SQLException {
        int orderID = rs.getInt("OrderID");
        int clientID = rs.getInt("ClientID");
        String orderDateStr = rs.getString("OrderDate");
        String deliveryDateStr = rs.getString("DeliveryDate");
        String status = rs.getString("Status");


        LocalDate orderDate = LocalDate.parse(orderDateStr);
        LocalDate deliveryDate = null;
        if (deliveryDateStr != null && !deliveryDateStr.trim().isEmpty()) {
            deliveryDate = LocalDate.parse(deliveryDateStr);
        }

        if (status == null || status.trim().isEmpty()) {
            status = "Pending";
        }


        Order order = new Order(orderID, clientID, orderDate, deliveryDate, status);
        return order;
    }
}