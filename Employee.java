import java.time.LocalDate;

public class Employee {
	private int employeeID;
	private String employeeName;
	private String position;
	private int salary;
	private int departmentID;
	private LocalDate joinDate;

	public Employee() {
	}

	public Employee(int employeeID, String employeeName, String position, int salary, int departmentID,
			LocalDate joinDate) {
		this.employeeID = employeeID;
		setEmployeeName(employeeName);
		setPosition(position);
		setSalary(salary);
		setDepartmentID(departmentID);
		setJoinDate(joinDate);
	}

	public int getEmployeeID() {
		return employeeID;
	}

	public void setEmployeeID(int employeeID) {
		this.employeeID = employeeID;
	}

	public String getEmployeeName() {
		return employeeName;
	}

	public void setEmployeeName(String employeeName) {
		if (employeeName == null || employeeName.trim().isEmpty()) {
			throw new CustomException("Employee name cannot be null or empty");
		}
		this.employeeName = employeeName.trim();
	}

	public String getPosition() {
		return position;
	}

	public void setPosition(String position) {
		if (position == null || position.trim().isEmpty()) {
			throw new CustomException("Position cannot be null or empty");
		}
		this.position = position.trim();
	}

	public int getSalary() {
		return salary;
	}

	public void setSalary(int salary) {
		if (salary <= 0) {
			throw new CustomException("Salary must be greater than 0");
		}
		this.salary = salary;
	}

	public int getDepartmentID() {
		return departmentID;
	}

	public void setDepartmentID(int departmentID) {
		if (departmentID < 0) {
			throw new CustomException("Department ID cannot be negative");
		}
		this.departmentID = departmentID;
	}

	public LocalDate getJoinDate() {
		return joinDate;
	}

	public void setJoinDate(LocalDate joinDate) {
		if (joinDate == null) {
			throw new CustomException("Join date cannot be null");
		}
		if (joinDate.isAfter(LocalDate.now())) {
			throw new CustomException("Join date cannot be in the future");
		}
		this.joinDate = joinDate;
	}

	@Override
	public String toString() {
		return employeeName + " (ID: " + employeeID + ") - Position: " + position + ", Salary: " + salary + ", DeptID: "
				+ departmentID + ", Joined: " + joinDate;
	}

	
}