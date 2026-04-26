import java.time.LocalDate;

public class Promotion{
	private int promotionID;
	private int employeeID;
	private String oldPosition;
	private String newPosition;
	private LocalDate date;

	public Promotion() {
	}

	public Promotion(int employeeID, String oldPosition, String newPosition, LocalDate date) {
		this.employeeID = employeeID;
		setOldPosition(oldPosition);
		setNewPosition(newPosition);
		setDate(date);
	}

	public Promotion(int promotionID, int employeeID, String oldPosition, String newPosition, LocalDate date) {
		this.promotionID = promotionID;
		this.employeeID = employeeID;
		setOldPosition(oldPosition);
		setNewPosition(newPosition);
		setDate(date);
	}

	public int getPromotionID() {
		return promotionID;
	}

	public void setPromotionID(int promotionID) {
		this.promotionID = promotionID;
	}

	public int getEmployeeID() {
		return employeeID;
	}

	public void setEmployeeID(int employeeID) {
		this.employeeID = employeeID;
	}

	public String getOldPosition() {
		return oldPosition;
	}

	public void setOldPosition(String oldPosition) {
		if (oldPosition == null || oldPosition.trim().isEmpty()) {
			throw new CustomException("Old position cannot be null or empty");
		}
		this.oldPosition = oldPosition.trim();
	}

	public String getNewPosition() {
		return newPosition;
	}

	public void setNewPosition(String newPosition) {
		if (newPosition == null || newPosition.trim().isEmpty()) {
			throw new CustomException("New position cannot be null or empty");
		}
		this.newPosition = newPosition.trim();
	}

	public LocalDate getDate() {
		return date;
	}

	public void setDate(LocalDate date) {
		if (date == null) {
			throw new CustomException("Promotion date cannot be null");
		}
		this.date = date;
	}

	public boolean isLateralMove() {
		return oldPosition != null && newPosition != null && oldPosition.equalsIgnoreCase(newPosition);
	}

	public boolean isPromotion() {
		return !isLateralMove();
	}

	@Override
	public String toString() {
		return "Promotion " + promotionID + " for Employee " + employeeID + ": Old Position '"
				+ (oldPosition != null ? oldPosition : "N/A") + "'" + ", New Position '"
				+ (newPosition != null ? newPosition : "N/A") + "'" + ", Date " + (date != null ? date : "N/A");
	}

	

	
	
}