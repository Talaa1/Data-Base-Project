import java.time.LocalDate;

public class Machine {
    private final int machineID;
    private String machineName;
    private String type;
    private LocalDate purchaseDate;
    private String status;
    private LocalDate replacementDate;
    private Integer branchID;

    public Machine() {
        this(0, "Unknown", "Unknown", LocalDate.now(), "Active");
    }

    public Machine(String machineName, String type, LocalDate purchaseDate) {
        this(0, machineName, type, purchaseDate, "Active");
    }

    public Machine(int machineID, String machineName, String type, LocalDate purchaseDate, String status) {
        this.machineID = machineID;
        setMachineName(machineName);
        setType(type);
        setPurchaseDate(purchaseDate);
        setStatus(status);
    }

  
    public Machine(int machineID, String machineName, String type, LocalDate purchaseDate, 
                   String status, LocalDate replacementDate, Integer branchID) {
        this.machineID = machineID;
        setMachineName(machineName);
        setType(type);
        setPurchaseDate(purchaseDate);
        setStatus(status);
        setReplacementDate(replacementDate);
        this.branchID = branchID;
    }

    public int getMachineID() {
        return machineID;
    }

    public String getMachineName() {
        return machineName;
    }

    public void setMachineName(String machineName) {
        if (machineName == null || machineName.trim().isEmpty()) {
            throw new CustomException("Machine name cannot be null or empty");
        }
        this.machineName = machineName.trim();
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        if (type == null || type.trim().isEmpty()) {
            throw new CustomException("Machine type cannot be null or empty");
        }
        this.type = type.trim();
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDate purchaseDate) {
        if (purchaseDate == null) {
            throw new CustomException("Purchase date cannot be null");
        }
        if (purchaseDate.isAfter(LocalDate.now())) {
            throw new CustomException("Purchase date cannot be in the future");
        }
        this.purchaseDate = purchaseDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new CustomException("Status cannot be null or empty");
        }
        this.status = status.trim();
    }

    public LocalDate getReplacementDate() {
        return replacementDate;
    }

    public void setReplacementDate(LocalDate replacementDate) {
        if (replacementDate != null && purchaseDate != null && replacementDate.isBefore(purchaseDate)) {
            throw new CustomException("Replacement date cannot be before purchase date");
        }
        this.replacementDate = replacementDate;
    }

   
    public Integer getBranchID() {
        return branchID;
    }

    public void setBranchID(Integer branchID) {
        this.branchID = branchID;
    }

    @Override
    public String toString() {
        return machineName + " (ID: " + machineID + ") - Type: " + type + ", Purchased on: " + purchaseDate
                + ", Status: " + status 
                + (replacementDate != null ? ", Replacement Date: " + replacementDate : "")
                + (branchID != null ? ", Branch ID: " + branchID : "");
    }
}