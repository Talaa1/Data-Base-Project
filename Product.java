import java.math.BigDecimal;

public class Product{
	private int productID;
	private String productName;
	private String type;
	private BigDecimal unitPrice;
	private int minStockLevel;

	public Product() {
	}

	public Product(String productName, String type, BigDecimal unitPrice, int minStockLevel) {
		setProductName(productName);
		setType(type);
		setUnitPrice(unitPrice);
		setMinStockLevel(minStockLevel);
	}

	public Product(int productID, String productName, String type, BigDecimal unitPrice, int minStockLevel) {
		this.productID = productID;
		setProductName(productName);
		setType(type);
		setUnitPrice(unitPrice);
		setMinStockLevel(minStockLevel);
	}

	public int getProductID() {
		return productID;
	}

	public void setProductID(int productID) {
		this.productID = productID;
	}

	public String getProductName() {
		return productName;
	}

	public void setProductName(String productName) {
		if (productName == null || productName.trim().isEmpty()) {
			throw new CustomException("Product name cannot be null or empty");
		}
		this.productName = productName.trim();
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		if (type == null || type.trim().isEmpty()) {
			throw new CustomException("Product type cannot be null or empty");
		}
		this.type = type.trim();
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

	public int getMinStockLevel() {
		return minStockLevel;
	}

	public void setMinStockLevel(int minStockLevel) {
		if (minStockLevel < 0) {
			throw new CustomException("Minimum stock level cannot be negative");
		}
		this.minStockLevel = minStockLevel;
	}

	@Override
	public String toString() {
		return "Product ID " + productID + ", Name '" + productName + "'" + ", Type '" + type + "'" + ", Price "
				+ unitPrice + ", MinStock " + minStockLevel;
	}

}