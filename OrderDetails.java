import java.math.BigDecimal;

public class OrderDetails {
	private int orderID;
	private int productID;
	private int quantity;
	private BigDecimal unitPrice;

	public OrderDetails() {
	}

	public OrderDetails(int orderID, int productID, int quantity, BigDecimal unitPrice) {
		this.orderID = orderID;
		this.productID = productID;
		setQuantity(quantity);
		setUnitPrice(unitPrice);
	}

	public int getOrderID() {
		return orderID;
	}

	public void setOrderID(int orderID) {
		this.orderID = orderID;
	}

	public int getProductID() {
		return productID;
	}

	public void setProductID(int productID) {
		this.productID = productID;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		if (quantity <= 0) {
			throw new CustomException("Quantity must be greater than 0");
		}
		this.quantity = quantity;
	}

	public BigDecimal getUnitPrice() {
		return unitPrice;
	}

	public void setUnitPrice(BigDecimal unitPrice) {
		if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
			throw new CustomException("Unit price must be greater than 0");
		}
		this.unitPrice = unitPrice;
	}

	public BigDecimal getLineTotal() {
		if (unitPrice == null) {
			return BigDecimal.ZERO;
		}
		return unitPrice.multiply(BigDecimal.valueOf(quantity));
	}

	public boolean isLargeOrder() {
		return quantity >= 10;
	}

	public boolean isHighValue() {
		return getLineTotal().compareTo(new BigDecimal("1000")) >= 0;
	}

	@Override
	public String toString() {
		return "OrderDetails for Order " + orderID + ", Product " + productID + ": Quantity = " + quantity
				+ ", Unit Price = " + unitPrice + ", Line Total = " + getLineTotal();
	}

	
}