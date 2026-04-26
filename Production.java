import java.time.LocalDate;

public class Production{
	private int productionID;
	private int machineID;
	private int productID;
	private LocalDate date;
	private String shift;
	private int unitsProduced;

	public Production() {
	}

	public Production(int machineID, int productID, LocalDate date, String shift, int unitsProduced) {
		this.machineID = machineID;
		this.productID = productID;
		setDate(date);
		setShift(shift);
		setUnitsProduced(unitsProduced);
	}

	public Production(int productionID, int machineID, int productID, LocalDate date, String shift, int unitsProduced) {
		this.productionID = productionID;
		this.machineID = machineID;
		this.productID = productID;
		setDate(date);
		setShift(shift);
		setUnitsProduced(unitsProduced);
	}

	public int getProductionID() {
		return productionID;
	}

	public void setProductionID(int productionID) {
		this.productionID = productionID;
	}

	public int getMachineID() {
		return machineID;
	}

	public void setMachineID(int machineID) {
		this.machineID = machineID;
	}

	public int getProductID() {
		return productID;
	}

	public void setProductID(int productID) {
		this.productID = productID;
	}

	public LocalDate getDate() {
		return date;
	}

	public void setDate(LocalDate date) {
		if (date == null) {
			throw new CustomException("Production date cannot be null");
		}
		this.date = date;
	}

	public String getShift() {
		return shift;
	}

	public void setShift(String shift) {
		if (shift == null || shift.trim().isEmpty()) {
			throw new CustomException("Shift cannot be null or empty");
		}
		this.shift = shift.trim();
	}

	public int getUnitsProduced() {
		return unitsProduced;
	}

	public void setUnitsProduced(int unitsProduced) {
		if (unitsProduced < 0) {
			throw new CustomException("Units produced cannot be negative");
		}
		this.unitsProduced = unitsProduced;
	}

	@Override
	public String toString() {
		return "Production " + productionID + " on Machine " + machineID + ", Product " + productID + ", Date "
				+ (date != null ? date : "N/A") + ", Shift " + (shift != null ? shift : "N/A") + ", Units Produced "
				+ unitsProduced;
	}

	
}