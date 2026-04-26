import java.time.LocalDate;

public class Order {
	private int orderID;
	private int clientID;
	private LocalDate orderDate;
	private LocalDate deliveryDate;
	private String status;

	public Order() {
		this.status = "Pending";
	}

	public Order(int clientID, LocalDate orderDate) {
		this.clientID = clientID;
		setOrderDate(orderDate);
		this.status = "Pending";
	}

	public Order(int orderID, int clientID, LocalDate orderDate, LocalDate deliveryDate, String status) {
		this.orderID = orderID;
		this.clientID = clientID;
		setOrderDate(orderDate);
		setDeliveryDate(deliveryDate);
		setStatus(status);
	}

	public int getOrderID() {
		return orderID;
	}

	public void setOrderID(int orderID) {
		this.orderID = orderID;
	}

	public int getClientID() {
		return clientID;
	}

	public void setClientID(int clientID) {
		this.clientID = clientID;
	}

	public LocalDate getOrderDate() {
		return orderDate;
	}

	public void setOrderDate(LocalDate orderDate) {
		if (orderDate == null) {
			throw new CustomException("Order date cannot be null");
		}
		this.orderDate = orderDate;
	}

	public LocalDate getDeliveryDate() {
		return deliveryDate;
	}

	public void setDeliveryDate(LocalDate deliveryDate) {
		if (deliveryDate != null && orderDate != null && deliveryDate.isBefore(orderDate)) {
			throw new CustomException("Delivery date cannot be before order date");
		}
		this.deliveryDate = deliveryDate;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		if (status == null || status.trim().isEmpty()) {
			throw new CustomException("Status cannot be null or empty");
		}
		String trimmed = status.trim();
		switch (trimmed) {
		case "Pending":
		case "Shipped":
		case "Delivered":
		case "Cancelled":
			this.status = trimmed;
			break;
		default:
			throw new CustomException("Invalid status: " + trimmed);
		}
	}

	public boolean isOverdue() {
		return deliveryDate != null && deliveryDate.isBefore(LocalDate.now()) && !"Delivered".equalsIgnoreCase(status);
	}

	

	@Override
	public String toString() {
		return "Order " + orderID + " for Client " + clientID + ": Ordered on " + orderDate
				+ (deliveryDate != null ? ", Delivery on " + deliveryDate : "") + ", Status: " + status;
	}

}