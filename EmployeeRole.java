public class EmployeeRole {
    private int employeeID;
    private String role;

    
    public EmployeeRole() {}

  
    public EmployeeRole(int employeeID, String role) {
        this.employeeID = employeeID;
        setRole(role);
    }

    
    public int getEmployeeID() {
        return employeeID;
    }

  
    public void setEmployeeID(int employeeID) {
        this.employeeID = employeeID;
    }

    
    public String getRole() {
        return role;
    }

   
    public void setRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("Role cannot be null or empty");
        }
        this.role = role.trim();
    }

    @Override
    public String toString() {
        return "EmployeeID: " + employeeID + " - Role: " + role;
    }

    
}