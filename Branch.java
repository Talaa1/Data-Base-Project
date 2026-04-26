public class Branch {
	private int branchID;
	private String branchName;
	private String location;
	private String phoneNumber;
	private Integer managerID;

	public Branch() {
	}

	public Branch(int branchID, String branchName, String location) {
		this.branchID = branchID;
		setBranchName(branchName);
		setLocation(location);
	}

	public Branch(int branchID, String branchName, String location, String phoneNumber, Integer managerID) {
		this.branchID = branchID;
		setBranchName(branchName);
		setLocation(location);
		setPhoneNumber(phoneNumber);
		this.managerID = managerID;
	}

	public int getBranchID() {
		return branchID;
	}

	public void setBranchID(int branchID) {
		this.branchID = branchID;
	}

	public String getBranchName() {
		return branchName;
	}

	public void setBranchName(String branchName) {
		if (branchName == null || branchName.trim().isEmpty()) {
			throw new CustomException("Branch name cannot be null or empty");
		}
		this.branchName = branchName.trim();
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		if (location == null || location.trim().isEmpty()) {
			throw new CustomException("Location cannot be null or empty");
		}
		this.location = location.trim();
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
	    if (phoneNumber != null) {
	        String trimmedPhone = phoneNumber.trim();
	        if (trimmedPhone.length() > 40) {  
	            throw new CustomException("Phone number must be 40 characters or fewer");
	        }

	        
	        String phonePattern = "^\\+?[0-9\\s\\-]+$";
	        if (!trimmedPhone.matches(phonePattern)) {
	            throw new CustomException("Phone must contain only digits, spaces, hyphens, or a leading '+'");
	        }

	        this.phoneNumber = trimmedPhone;
	    } else {
	        this.phoneNumber = null;
	    }
	}

	public Integer getManagerID() {
		return managerID;
	}

	public void setManagerID(Integer managerID) {
		this.managerID = managerID;
	}

	@Override
	public String toString() {
		return branchName + " (ID: " + branchID + ") - " + "Located in " + location
				+ (phoneNumber != null && !phoneNumber.isBlank() ? ", Phone: " + phoneNumber : "")
				+ (managerID != null ? ", Managed by ID: " + managerID : "");
	}

}