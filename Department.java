public class Department {
	private int departmentID;
	private String departmentName;
	private Integer managerID;

	public Department() {
	}

	public Department(int departmentID, String departmentName) {
		this.departmentID = departmentID;
		setDepartmentName(departmentName);
	}

	public Department(int departmentID, String departmentName, Integer managerID) {
		this.departmentID = departmentID;
		setDepartmentName(departmentName);
		this.managerID = managerID;
	}

	public int getDepartmentID() {
		return departmentID;
	}

	public void setDepartmentID(int departmentID) {
		this.departmentID = departmentID;
	}

	public String getDepartmentName() {
		return departmentName;
	}

	public void setDepartmentName(String departmentName) {
		if (departmentName == null || departmentName.trim().isEmpty()) {
			throw new CustomException("Department name cannot be null or empty");
		}
		if (departmentName.length() > 100) {
		    throw new CustomException("Department name must be 100 characters or fewer");
		}
		this.departmentName = departmentName.trim();
	}

	public Integer getManagerID() {
		return managerID;
	}

	public void setManagerID(Integer managerID) {
		this.managerID = managerID;
	}

	@Override
	public String toString() {
		return departmentName + " (ID: " + departmentID + ")"
				+ (managerID != null ? ", Managed by ID: " + managerID : "");
	}

	
}