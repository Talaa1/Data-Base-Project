import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class Purchase {
	private int purchaseID;
	private int supplierID;
	private LocalDate purchaseDate;
	private BigDecimal totalAmount;
	private int rawMaterialID;
	private int quantity;
	private BigDecimal unitPrice;

	public Purchase() {
	}

	public Purchase(int purchaseID, int supplierID, LocalDate purchaseDate, BigDecimal totalAmount, int rawMaterialID,
			int quantity, BigDecimal unitPrice) {
		setPurchaseID(purchaseID);
		setSupplierID(supplierID);
		setPurchaseDate(purchaseDate);
		setTotalAmount(totalAmount);
		setRawMaterialID(rawMaterialID);
		setQuantity(quantity);
		setUnitPrice(unitPrice);
	}

	
	public Purchase(int supplierID, LocalDate purchaseDate, BigDecimal totalAmount, int rawMaterialID, int quantity,
			BigDecimal unitPrice) {
		setSupplierID(supplierID);
		setPurchaseDate(purchaseDate);
		setTotalAmount(totalAmount);
		setRawMaterialID(rawMaterialID);
		setQuantity(quantity);
		setUnitPrice(unitPrice);
	}

	public int getPurchaseID() {
		return purchaseID;
	}

	public void setPurchaseID(int purchaseID) {
		if (purchaseID < 0)
			throw new CustomException("Purchase ID cannot be negative");
		this.purchaseID = purchaseID;
	}

	public int getSupplierID() {
		return supplierID;
	}

	public void setSupplierID(int supplierID) {
		if (supplierID < 0)
			throw new CustomException("Supplier ID cannot be negative");
		this.supplierID = supplierID;
	}

	public LocalDate getPurchaseDate() {
		return purchaseDate;
	}

	public void setPurchaseDate(LocalDate purchaseDate) {
		if (purchaseDate == null)
			throw new CustomException("Purchase date cannot be null");
		this.purchaseDate = purchaseDate;
	}

	public BigDecimal getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(BigDecimal totalAmount) {
		if (totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) < 0)
			throw new CustomException("Total amount cannot be null or negative");
		this.totalAmount = totalAmount;
	}

	public int getRawMaterialID() {
		return rawMaterialID;
	}

	public void setRawMaterialID(int rawMaterialID) {
		if (rawMaterialID <= 0)
			throw new CustomException("Raw Material ID must be positive");
		this.rawMaterialID = rawMaterialID;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		if (quantity <= 0)
			throw new CustomException("Quantity must be greater than 0");
		this.quantity = quantity;
	}

	public BigDecimal getUnitPrice() {
		return unitPrice;
	}

	public void setUnitPrice(BigDecimal unitPrice) {
		if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0)
			throw new CustomException("Unit price must be greater than 0");
		this.unitPrice = unitPrice;
	}

	public boolean isLargePurchase() {
		return totalAmount != null && totalAmount.compareTo(new BigDecimal("10000")) >= 0;
	}

	public boolean isRecent() {
		return purchaseDate != null && purchaseDate.isAfter(LocalDate.now().minusDays(30));
	}

	public int getDaysOld() {
		return purchaseDate == null ? 0 : (int) Math.abs(LocalDate.now().toEpochDay() - purchaseDate.toEpochDay());
	}

	public BigDecimal getLineTotal() {
		return (unitPrice == null) ? BigDecimal.ZERO
				: unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
	}

	public BigDecimal getLineTotalWithTax(BigDecimal taxRate) {
		if (taxRate == null || taxRate.compareTo(BigDecimal.ZERO) < 0)
			throw new CustomException("Tax rate cannot be null or negative");

		return getLineTotal().add(getLineTotal().multiply(taxRate).setScale(2, RoundingMode.HALF_UP));
	}

	public BigDecimal getDiscountedLineTotal(BigDecimal discountRate) {
		if (discountRate == null || discountRate.compareTo(BigDecimal.ZERO) < 0
				|| discountRate.compareTo(BigDecimal.ONE) > 0)
			throw new CustomException("Discount rate must be between 0 and 1");

		return getLineTotal().subtract(getLineTotal().multiply(discountRate).setScale(2, RoundingMode.HALF_UP));
	}

	public boolean isValid() {
		return purchaseID >= 0 && supplierID > 0 && rawMaterialID > 0 && quantity > 0 && unitPrice != null
				&& unitPrice.compareTo(BigDecimal.ZERO) > 0;
	}

	@Override
	public String toString() {
		return "Purchase " + purchaseID + " from Supplier " + supplierID + ": Date "
				+ (purchaseDate != null ? purchaseDate : "N/A") + ", Total Amount $"
				+ (totalAmount != null ? totalAmount : "N/A") + ", Raw Material ID " + rawMaterialID + ", Quantity "
				+ quantity + ", Unit Price $" + (unitPrice != null ? unitPrice : "N/A") + ", Line Total $"
				+ getLineTotal();
	}
}