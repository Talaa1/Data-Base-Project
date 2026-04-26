import java.math.BigDecimal;
import java.time.LocalDate;

public class Payment  {
	private int paymentID;
	private int orderID;
	private BigDecimal amount;
	private LocalDate paymentDate;
	private String method;
	private String status;

	public Payment() {
		this.status = "Pending";
	}

	public Payment(int orderID, BigDecimal amount, LocalDate paymentDate, String method) {
		this.orderID = orderID;
		setAmount(amount);
		setPaymentDate(paymentDate);
		setMethod(method);
		this.status = "Pending";
	}

	public Payment(int paymentID, int orderID, BigDecimal amount, LocalDate paymentDate, String method, String status) {
		this.paymentID = paymentID;
		this.orderID = orderID;
		setAmount(amount);
		setPaymentDate(paymentDate);
		setMethod(method);
		setStatus(status);
	}

	public int getPaymentID() {
		return paymentID;
	}

	public void setPaymentID(int paymentID) {
		this.paymentID = paymentID;
	}

	public int getOrderID() {
		return orderID;
	}

	public void setOrderID(int orderID) {
		this.orderID = orderID;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new CustomException("Amount must be greater than 0");
		}
		this.amount = amount;
	}

	public LocalDate getPaymentDate() {
		return paymentDate;
	}

	public void setPaymentDate(LocalDate paymentDate) {
		if (paymentDate == null) {
			throw new CustomException("Payment date cannot be null");
		}
		this.paymentDate = paymentDate;
	}

	public String getMethod() {
		return method;
	}

	public void setMethod(String method) {
		if (method == null || method.trim().isEmpty()) {
			throw new CustomException("Payment method cannot be null or empty");
		}
		this.method = method.trim();
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		if (status == null || status.trim().isEmpty()) {
			throw new CustomException("Payment status cannot be null or empty");
		}
		this.status = status.trim();
	}

	@Override
	public String toString() {
		return "Payment ID " + paymentID + ", Order ID " + orderID + ", Amount " + amount + ", Date " + paymentDate
				+ ", Method " + method + ", Status " + status;
	}

	

}