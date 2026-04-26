import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class OrderDetailsDAO {

	private Connection connection;

	public OrderDetailsDAO(Connection connection) {
		this.connection = connection;
	}

	public boolean addOrderDetail(OrderDetails orderDetail) {
		String sql = "INSERT INTO OrderDetails (OrderID, ProductID, Quantity, UnitPrice) VALUES (?, ?, ?, ?)";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setInt(1, orderDetail.getOrderID());
			stmt.setInt(2, orderDetail.getProductID());
			stmt.setInt(3, orderDetail.getQuantity());
			stmt.setBigDecimal(4, orderDetail.getUnitPrice());

			int result = stmt.executeUpdate();
			return result > 0;

		} catch (SQLException e) {
			return false;
		}
	}

	public boolean updateOrderDetail(OrderDetails orderDetail) {
		String sql = "UPDATE OrderDetails SET Quantity = ?, UnitPrice = ? WHERE OrderID = ? AND ProductID = ?";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setInt(1, orderDetail.getQuantity());
			stmt.setBigDecimal(2, orderDetail.getUnitPrice());
			stmt.setInt(3, orderDetail.getOrderID());
			stmt.setInt(4, orderDetail.getProductID());

			int result = stmt.executeUpdate();
			return result > 0;

		} catch (SQLException e) {

			return false;
		}
	}

	public boolean deleteOrderDetail(int orderID, int productID) {
		String sql = "DELETE FROM OrderDetails WHERE OrderID = ? AND ProductID = ?";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setInt(1, orderID);
			stmt.setInt(2, productID);

			int result = stmt.executeUpdate();
			return result > 0;

		} catch (SQLException e) {

			return false;
		}
	}

	public List<OrderDetails> getAllOrderDetails() {
		List<OrderDetails> orderDetailsList = new ArrayList<>();
		String sql = "SELECT OrderID, ProductID, Quantity, UnitPrice FROM OrderDetails ORDER BY OrderID, ProductID";

		try {
			Statement stmt = connection.createStatement();
			ResultSet rs = stmt.executeQuery(sql);

			while (rs.next()) {
				OrderDetails orderDetail = createOrderDetailFromResultSet(rs);
				orderDetailsList.add(orderDetail);
			}

		} catch (SQLException e) {

		}

		return orderDetailsList;
	}

	public List<OrderDetails> getOrderDetailsByOrderID(int orderID) {
		List<OrderDetails> orderDetailsList = new ArrayList<>();
		String sql = "SELECT OrderID, ProductID, Quantity, UnitPrice FROM OrderDetails WHERE OrderID = ? ORDER BY ProductID";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setInt(1, orderID);
			ResultSet rs = stmt.executeQuery();

			while (rs.next()) {
				OrderDetails orderDetail = createOrderDetailFromResultSet(rs);
				orderDetailsList.add(orderDetail);
			}

		} catch (SQLException e) {

		}

		return orderDetailsList;
	}

	public List<OrderDetails> getOrderDetailsByProductID(int productID) {
		List<OrderDetails> orderDetailsList = new ArrayList<>();
		String sql = "SELECT OrderID, ProductID, Quantity, UnitPrice FROM OrderDetails WHERE ProductID = ? ORDER BY OrderID";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setInt(1, productID);
			ResultSet rs = stmt.executeQuery();

			while (rs.next()) {
				OrderDetails orderDetail = createOrderDetailFromResultSet(rs);
				orderDetailsList.add(orderDetail);
			}

		} catch (SQLException e) {

		}

		return orderDetailsList;
	}

	public int getOrderDetailsCountByOrder(int orderID) {
		String sql = "SELECT COUNT(*) FROM OrderDetails WHERE OrderID = ?";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setInt(1, orderID);
			ResultSet rs = stmt.executeQuery();

			if (rs.next()) {
				return rs.getInt(1);
			}

		} catch (SQLException e) {

		}

		return 0;
	}


	public BigDecimal getTotalValueByOrder(int orderID) {
		String sql = "SELECT SUM(Quantity * UnitPrice) FROM OrderDetails WHERE OrderID = ?";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setInt(1, orderID);
			ResultSet rs = stmt.executeQuery();

			if (rs.next()) {
				BigDecimal total = rs.getBigDecimal(1);
				return total != null ? total : BigDecimal.ZERO;
			}

		} catch (SQLException e) {
			System.err.println("Error getting total value: " + e.getMessage());
		}

		return BigDecimal.ZERO;
	}


	public boolean orderDetailExists(int orderID, int productID) {
		String sql = "SELECT COUNT(*) FROM OrderDetails WHERE OrderID = ? AND ProductID = ?";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setInt(1, orderID);
			stmt.setInt(2, productID);
			ResultSet rs = stmt.executeQuery();

			if (rs.next()) {
				return rs.getInt(1) > 0;
			}

		} catch (SQLException e) {

		}

		return false;
	}


	public OrderDetails getOrderDetailById(int orderID, int productID) {
		String sql = "SELECT OrderID, ProductID, Quantity, UnitPrice FROM OrderDetails WHERE OrderID = ? AND ProductID = ?";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setInt(1, orderID);
			stmt.setInt(2, productID);
			ResultSet rs = stmt.executeQuery();

			if (rs.next()) {
				return createOrderDetailFromResultSet(rs);
			}

		} catch (SQLException e) {

		}

		return null;
	}


	public boolean deleteAllOrderDetails(int orderID) {
		String sql = "DELETE FROM OrderDetails WHERE OrderID = ?";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setInt(1, orderID);

			int result = stmt.executeUpdate();
			return result > 0;

		} catch (SQLException e) {

			return false;
		}
	}


	private OrderDetails createOrderDetailFromResultSet(ResultSet rs) throws SQLException {
		int orderID = rs.getInt("OrderID");
		int productID = rs.getInt("ProductID");
		int quantity = rs.getInt("Quantity");
		BigDecimal unitPrice = rs.getBigDecimal("UnitPrice");


		if (quantity <= 0) {
			quantity = 1;
		}

		if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
			unitPrice = BigDecimal.ONE;
		}

		return new OrderDetails(orderID, productID, quantity, unitPrice);
	}
}