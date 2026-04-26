import javafx.scene.control.Alert;

public class Supplier  {
	private static int idCounter = 1;

	private int supplierID;
	private String supplierName;
	private String phone;
	private String email;
	private String address;

	public Supplier() {
		this.supplierID = idCounter++;
		this.supplierName = "";
		this.phone = "";
		this.email = "";
		this.address = "";
	}

	public Supplier(String supplierName, String phone, String email, String address) {
		this.supplierID = idCounter++;
		this.supplierName = "";
		this.phone = "";
		this.email = "";
		this.address = "";
		setSupplierName(supplierName);
		setPhone(phone);
		setEmail(email);
		setAddress(address);
	}

	public Supplier(int supplierID, String supplierName, String phone, String email, String address) {
		this.supplierID = supplierID;
		this.supplierName = "";
		this.phone = "";
		this.email = "";
		this.address = "";
		setSupplierName(supplierName);
		setPhone(phone);
		setEmail(email);
		setAddress(address);
	}

	public int getSupplierID() {
		return supplierID;
	}

	public void setSupplierID(int supplierID) {
		this.supplierID = supplierID;
	}

	public String getSupplierName() {
		return supplierName == null ? "" : supplierName;
	}

	public void setSupplierName(String supplierName) {
		if (supplierName == null || supplierName.trim().isEmpty()) {
			AlertHelper.showAlert(Alert.AlertType.ERROR, "Invalid Supplier Name", "Supplier name cannot be empty.");
			return;
		}
		if (supplierName.length() > 100) {
			AlertHelper.showAlert(Alert.AlertType.ERROR, "Invalid Supplier Name",
					"Supplier name must be 100 characters or less.");
			return;
		}
		this.supplierName = supplierName.trim();
	}

	public String getPhone() {
		return phone == null ? "" : phone;
	}

	public void setPhone(String phone) {
		if (phone == null) {
			this.phone = null;
			return;
		}

		String trimmedPhone = phone.trim();
		if (trimmedPhone.length() > 25) {
			AlertHelper.showAlert(Alert.AlertType.ERROR, "Invalid Phone Number",
					"Phone number must be 25 characters or fewer.");
			return;
		}

		String phonePattern = "^\\+?[0-9\\s\\-]+$";
		if (!trimmedPhone.matches(phonePattern)) {
			AlertHelper.showAlert(Alert.AlertType.ERROR, "Invalid Phone Number",
					"Phone must contain only digits, spaces, hyphens, or a leading '+'.");
			return;
		}

		this.phone = trimmedPhone;
	}

	public String getEmail() {
		return email == null ? "" : email;
	}

	public void setEmail(String email) {
		if (email == null || email.isEmpty()) {
			AlertHelper.showAlert(Alert.AlertType.ERROR, "Invalid Email", "Email is empty.");
			return;
		}

		if (email.length() > 60) {
			AlertHelper.showAlert(Alert.AlertType.ERROR, "Invalid Email", "Email must be 60 characters or less.");
			return;
		}

		String[] parts = email.split("@");
		if (parts.length != 2) {
			AlertHelper.showAlert(Alert.AlertType.ERROR, "Invalid Email", "Email must contain exactly one '@' symbol.");
			return;
		}

		String firstPart = parts[0];
		if (firstPart.isEmpty() || !Character.isLetter(firstPart.charAt(0))) {
			AlertHelper.showAlert(Alert.AlertType.ERROR, "Invalid Email", "Email must start with a letter.");
			return;
		}

		for (int i = 0; i < firstPart.length(); i++) {
			if (!Character.isLetterOrDigit(firstPart.charAt(i))) {
				AlertHelper.showAlert(Alert.AlertType.ERROR, "Invalid Email",
						"Local part must contain only letters or digits.");
				return;
			}
		}

		String[] domainParts = parts[1].split("\\.");
		if (domainParts.length != 2) {
			AlertHelper.showAlert(Alert.AlertType.ERROR, "Invalid Email",
					"Domain part must contain exactly one '.' symbol.");
			return;
		}

		for (int i = 0; i < domainParts[0].length(); i++) {
			if (!Character.isLetter(domainParts[0].charAt(i))) {
				AlertHelper.showAlert(Alert.AlertType.ERROR, "Invalid Email", "Domain name must contain only letters.");
				return;
			}
		}

		for (int i = 0; i < domainParts[1].length(); i++) {
			if (!Character.isLetter(domainParts[1].charAt(i))) {
				AlertHelper.showAlert(Alert.AlertType.ERROR, "Invalid Email",
						"Top-level domain must contain only letters.");
				return;
			}
		}

		this.email = email;
	}

	public String getAddress() {
		return address == null ? "" : address;
	}

	public void setAddress(String address) {
		if (address == null || address.length() > 150) {
			AlertHelper.showAlert(Alert.AlertType.ERROR, "Invalid Address", "Address must be 150 characters or less.");
			return;
		}
		this.address = address;
	}


}