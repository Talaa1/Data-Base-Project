import java.time.LocalDate;

public class OffTime {
	private int leaveID;
	private int employeeID;
	private String leaveType;
	private LocalDate startDate;
	private LocalDate endDate;

	public OffTime() {
	}

	public OffTime(int employeeID, String leaveType, LocalDate startDate, LocalDate endDate) {
		this.employeeID = employeeID;
		setLeaveType(leaveType);
		setStartDate(startDate);
		setEndDate(endDate);
	}

	public OffTime(int leaveID, int employeeID, String leaveType, LocalDate startDate, LocalDate endDate) {
		this.leaveID = leaveID;
		this.employeeID = employeeID;
		setLeaveType(leaveType);
		setStartDate(startDate);
		setEndDate(endDate);
	}

	public int getLeaveID() {
		return leaveID;
	}

	public void setLeaveID(int leaveID) {
		this.leaveID = leaveID;
	}

	public int getEmployeeID() {
		return employeeID;
	}

	public void setEmployeeID(int employeeID) {
		this.employeeID = employeeID;
	}

	public String getLeaveType() {
		return leaveType;
	}

	public void setLeaveType(String leaveType) {
		if (leaveType == null || leaveType.trim().isEmpty()) {
			throw new CustomException("Leave type cannot be null or empty");
		}
		this.leaveType = leaveType.trim();
	}

	public LocalDate getStartDate() {
		return startDate;
	}

	public void setStartDate(LocalDate startDate) {
		if (startDate == null) {
			throw new CustomException("Start date cannot be null");
		}
		this.startDate = startDate;
		validateDates();
	}

	public LocalDate getEndDate() {
		return endDate;
	}

	public void setEndDate(LocalDate endDate) {
		if (endDate == null) {
			throw new CustomException("End date cannot be null");
		}
		this.endDate = endDate;
		validateDates();
	}

	private void validateDates() {
		if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
			throw new CustomException("End date cannot be before start date");
		}
	}

	public long getDurationInDays() {
		if (startDate != null && endDate != null) {
			return java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
		}
		return 0;
	}

	public boolean isActive() {
		LocalDate today = LocalDate.now();
		return startDate != null && endDate != null && !today.isBefore(startDate) && !today.isAfter(endDate);
	}

	@Override
	public String toString() {
		return leaveType + " leave (ID: " + leaveID + ") for Employee " + employeeID + ", from " + startDate + " to "
				+ endDate + " (" + getDurationInDays() + " days)";
	}

	
}