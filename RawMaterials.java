import java.math.BigDecimal;
import java.time.LocalDate;

public class RawMaterials{
	private int materialID;
	private String name;
	private int supplierID;
	private int quantity;
	private BigDecimal cost;
	private LocalDate dateReceived;

	
	public RawMaterials() {
	}

	public RawMaterials(String name, int supplierID, int quantity, BigDecimal cost, LocalDate dateReceived) {
		setName(name);
		this.supplierID = supplierID;
		setQuantity(quantity);
		setCost(cost);
		setDateReceived(dateReceived);
	}

	public RawMaterials(int materialID, String name, int supplierID, int quantity, BigDecimal cost,
			LocalDate dateReceived) {
		this.materialID = materialID;
		setName(name);
		this.supplierID = supplierID;
		setQuantity(quantity);
		setCost(cost);
		setDateReceived(dateReceived);
	}

	public int getMaterialID() {
		return materialID;
	}

	public void setMaterialID(int materialID) {
		this.materialID = materialID;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		if (name == null || name.trim().isEmpty()) {
			throw new IllegalArgumentException("Material name cannot be null or empty");
		}
		this.name = name.trim();
	}

	public int getSupplierID() {
		return supplierID;
	}

	public void setSupplierID(int supplierID) {
		this.supplierID = supplierID;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		if (quantity < 0) {
			throw new CustomException("Quantity cannot be negative");
		}
		this.quantity = quantity;
	}

	public BigDecimal getCost() {
		return cost;
	}

	public void setCost(BigDecimal cost) {
		if (cost == null || cost.compareTo(BigDecimal.ZERO) < 0) {
			throw new CustomException("Cost cannot be null or negative");
		}
		this.cost = cost;
	}

	public LocalDate getDateReceived() {
		return dateReceived;
	}

	public void setDateReceived(LocalDate dateReceived) {
		if (dateReceived == null) {
			throw new CustomException("Date received cannot be null");
		}
		this.dateReceived = dateReceived;
	}


	public BigDecimal getUnitCost() {
		if (quantity == 0) {
			return BigDecimal.ZERO;
		}
		return cost.divide(BigDecimal.valueOf(quantity), 2, java.math.RoundingMode.HALF_UP);
	}

	public boolean isAvailable() {
		return quantity > 0;
	}

	public boolean isRecentlyReceived() {
		return dateReceived != null && dateReceived.isAfter(LocalDate.now().minusDays(7));
	}

	public void consumeMaterial(int usedQuantity) {
		if (usedQuantity <= 0) {
			throw new IllegalArgumentException("Used quantity must be positive");
		}
		if (usedQuantity > this.quantity) {
			throw new CustomException("Cannot use more material than available");
		}
		this.quantity -= usedQuantity;
	}

	@Override
	public String toString() {
		return "Raw Material " + materialID + ": Name '" + (name != null ? name : "N/A") + "', Supplier " + supplierID
				+ ", Quantity " + quantity + ", Cost " + (cost != null ? cost : "N/A") + ", Date Received "
				+ (dateReceived != null ? dateReceived : "N/A");
	}

	
}