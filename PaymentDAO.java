import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDate;

public class PaymentDAO {

	private Connection connection;

	public PaymentDAO(Connection connection) {
		this.connection = connection;
	}

	public boolean addPayment(Payment payment) {
		String sql = "INSERT INTO Payment (PaymentID, OrderID, Amount, PaymentDate, Method, Status) VALUES (?, ?, ?, ?, ?, ?)";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
			stmt.setInt(1, payment.getPaymentID());
			stmt.setInt(2, payment.getOrderID());
			stmt.setBigDecimal(3, payment.getAmount());
			stmt.setDate(4, Date.valueOf(payment.getPaymentDate()));
			stmt.setString(5, payment.getMethod());
			stmt.setString(6, payment.getStatus());

			int result = stmt.executeUpdate();

			if (result > 0) {
				ResultSet generatedKeys = stmt.getGeneratedKeys();
				if (generatedKeys.next()) {
					payment.setPaymentID(generatedKeys.getInt(1));
				}
				return true;
			}
		} catch (SQLException e) {
			return false;
		}

		return false;
	}

	public boolean paymentExists(int paymentId) {
		String sql = "SELECT COUNT(*) FROM Payment WHERE PaymentID = ?";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setInt(1, paymentId);
			ResultSet rs = stmt.executeQuery();
			return rs.next() && rs.getInt(1) > 0;
		} catch (SQLException e) {
			return false;
		}
	}

	public boolean updatePayment(Payment payment) {
		String sql = "UPDATE Payment SET OrderID = ?, Amount = ?, PaymentDate = ?, Method = ?, Status = ? WHERE PaymentID = ?";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setInt(1, payment.getOrderID());
			stmt.setBigDecimal(2, payment.getAmount());
			stmt.setDate(3, Date.valueOf(payment.getPaymentDate()));
			stmt.setString(4, payment.getMethod());
			stmt.setString(5, payment.getStatus());
			stmt.setInt(6, payment.getPaymentID());

			return stmt.executeUpdate() > 0;
		} catch (SQLException e) {
			return false;
		}
	}

	public boolean deletePayment(int paymentID) {
		String sql = "DELETE FROM Payment WHERE PaymentID = ?";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setInt(1, paymentID);
			return stmt.executeUpdate() > 0;
		} catch (SQLException e) {
			return false;
		}
	}

	public List<Payment> getAllPayments() {
		List<Payment> payments = new ArrayList<>();
		String sql = "SELECT PaymentID, OrderID, Amount, PaymentDate, Method, Status FROM Payment ORDER BY PaymentID";

		try {
			Statement stmt = connection.createStatement();
			ResultSet rs = stmt.executeQuery(sql);

			while (rs.next()) {
				Payment payment = new Payment();
				payment.setPaymentID(rs.getInt("PaymentID"));
				payment.setOrderID(rs.getInt("OrderID"));
				payment.setAmount(rs.getBigDecimal("Amount"));
				payment.setPaymentDate(rs.getDate("PaymentDate").toLocalDate());
				payment.setMethod(rs.getString("Method"));
				payment.setStatus(rs.getString("Status"));
				payments.add(payment);
			}

		} catch (SQLException e) {

		}

		return payments;
	}

	public Payment getPaymentById(int paymentID) {
		String sql = "SELECT PaymentID, OrderID, Amount, PaymentDate, Method, Status FROM Payment WHERE PaymentID = ?";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setInt(1, paymentID);
			ResultSet rs = stmt.executeQuery();

			if (rs.next()) {
				Payment payment = new Payment();
				payment.setPaymentID(rs.getInt("PaymentID"));
				payment.setOrderID(rs.getInt("OrderID"));
				payment.setAmount(rs.getBigDecimal("Amount"));
				payment.setPaymentDate(rs.getDate("PaymentDate").toLocalDate());
				payment.setMethod(rs.getString("Method"));
				payment.setStatus(rs.getString("Status"));
				return payment;
			}

		} catch (SQLException e) {
			return null;
		}

		return null;
	}

	public List<Payment> searchPayments(String searchTerm) {
		List<Payment> payments = new ArrayList<>();
		String sql = "SELECT PaymentID, OrderID, Amount, PaymentDate, Method, Status FROM Payment "
				+ "WHERE OrderID = ? OR Status LIKE ? OR Method LIKE ?";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			String searchPattern = "%" + searchTerm + "%";
			stmt.setString(1, searchPattern);
			stmt.setString(2, searchPattern);
			stmt.setString(3, searchPattern);

			ResultSet rs = stmt.executeQuery();

			while (rs.next()) {
				Payment payment = new Payment();
				payment.setPaymentID(rs.getInt("PaymentID"));
				payment.setOrderID(rs.getInt("OrderID"));
				payment.setAmount(rs.getBigDecimal("Amount"));
				payment.setPaymentDate(rs.getDate("PaymentDate").toLocalDate());
				payment.setMethod(rs.getString("Method"));
				payment.setStatus(rs.getString("Status"));
				payments.add(payment);
			}

		} catch (SQLException e) {

		}

		return payments;
	}

	public int getPaymentsCount() {
		String sql = "SELECT COUNT(*) FROM Payment";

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

	public BigDecimal getTotalPaymentAmount() {
		String sql = "SELECT SUM(Amount) FROM Payment";

		try {
			Statement stmt = connection.createStatement();
			ResultSet rs = stmt.executeQuery(sql);

			if (rs.next()) {
				return rs.getBigDecimal(1);
			}
		} catch (SQLException e) {
			return BigDecimal.ZERO;
		}

		return BigDecimal.ZERO;
	}

	public List<Payment> getPaymentsByStatus(String status) {
		List<Payment> payments = new ArrayList<>();
		String sql = "SELECT PaymentID, OrderID, Amount, PaymentDate, Method, Status FROM Payment WHERE Status = ?";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setString(1, status);
			ResultSet rs = stmt.executeQuery();

			while (rs.next()) {
				Payment payment = new Payment();
				payment.setPaymentID(rs.getInt("PaymentID"));
				payment.setOrderID(rs.getInt("OrderID"));
				payment.setAmount(rs.getBigDecimal("Amount"));
				payment.setPaymentDate(rs.getDate("PaymentDate").toLocalDate());
				payment.setMethod(rs.getString("Method"));
				payment.setStatus(rs.getString("Status"));
				payments.add(payment);
			}

		} catch (SQLException e) {

		}

		return payments;
	}

	public List<Payment> getPaymentsByOrderId(int orderId) {
		List<Payment> payments = new ArrayList<>();
		String sql = "SELECT PaymentID, OrderID, Amount, PaymentDate, Method, Status FROM Payment WHERE OrderID = ?";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setInt(1, orderId);
			ResultSet rs = stmt.executeQuery();

			while (rs.next()) {
				Payment payment = new Payment();
				payment.setPaymentID(rs.getInt("PaymentID"));
				payment.setOrderID(rs.getInt("OrderID"));
				payment.setAmount(rs.getBigDecimal("Amount"));
				payment.setPaymentDate(rs.getDate("PaymentDate").toLocalDate());
				payment.setMethod(rs.getString("Method"));
				payment.setStatus(rs.getString("Status"));
				payments.add(payment);
			}

		} catch (SQLException e) {

		}

		return payments;
	}
}