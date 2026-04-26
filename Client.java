import java.time.LocalDate;

public class Client {
	private int clientID;
	private String clientName;
	private String phone;
	private String address;
	private String email;
	private LocalDate date;

	public Client() {
	}

	public Client(String clientName, String address, String email) {
		setClientName(clientName);
		setAddress(address);
		setEmail(email);
	}

	public Client(int clientID, String clientName, String phone, String address, String email, LocalDate date) {
		this.clientID = clientID;
		setClientName(clientName);
		setPhone(phone);
		setAddress(address);
		setEmail(email);
		this.date = date;
	}

	public LocalDate getDate() {
		return date;
	}

	public void setDate(LocalDate date) {
		this.date = date;
	}

	public int getClientID() {
		return clientID;
	}

	public void setClientID(int clientID) {
		this.clientID = clientID;
	}

	public String getClientName() {
		return clientName;
	}

	public void setClientName(String clientName) {
		if (clientName == null || clientName.trim().isEmpty()) {
			throw new CustomException("Client name cannot be null or empty");
		}
		if (clientName.length() > 100) {
			throw new CustomException("Client name must be 100 characters or fewer");
		}
		this.clientName = clientName.trim();
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
	    if (phone != null) {
	        String trimmedPhone = phone.trim();
	        if (trimmedPhone.length() > 40) {  
	            throw new CustomException("Phone number must be 40 characters or fewer");
	        }

	        
	        String phonePattern = "^\\+?[0-9\\s\\-]+$";
	        if (!trimmedPhone.matches(phonePattern)) {
	            throw new CustomException("Phone must contain only digits, spaces, hyphens, or a leading '+'");
	        }

	        this.phone = trimmedPhone;
	    } else {
	        this.phone = null;
	    }
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		if (address == null || address.trim().isEmpty()) {
			throw new CustomException("Address cannot be null or empty");
		}
		if (address.length() > 150) {
			throw new CustomException("Address must be 150 characters or fewer");
		}
		this.address = address.trim();
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		if (email == null || email.trim().isEmpty()) {
			throw new CustomException("Email cannot be null or empty");
		}

		email = email.trim().toLowerCase();

		if (email.length() > 60) {
			throw new CustomException("Email must be 60 characters or fewer");
		}

		String[] parts = email.split("@");
		if (parts.length != 2) {
			throw new CustomException("Email must contain exactly one '@' symbol");
		}

		String localPart = parts[0];
		if (!Character.isLetter(localPart.charAt(0))) {
			throw new CustomException("Email must start with a letter");
		}

		for (char c : localPart.toCharArray()) {
			if (!Character.isLetterOrDigit(c)) {
				throw new CustomException("Local part must contain only letters or digits");
			}
		}

		String[] domainParts = parts[1].split("\\.");
		if (domainParts.length != 2) {
			throw new CustomException("Domain must contain exactly one '.'");
		}

		for (char c : domainParts[0].toCharArray()) {
			if (!Character.isLetter(c)) {
				throw new CustomException("Domain name must contain only letters");
			}
		}

		for (char c : domainParts[1].toCharArray()) {
			if (!Character.isLetter(c)) {
				throw new CustomException("Top-level domain must contain only letters");
			}
		}

		this.email = email;
	}

	@Override
	public String toString() {
		return clientName + " (ID: " + clientID + ") - " + "Address: " + address
				+ (phone != null && !phone.isBlank() ? ", Phone: " + phone : "")
				+ (email != null && !email.isBlank() ? ", Email: " + email : "");
	}

	
}
