import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MachineDAO {

	private Connection connection;

	public MachineDAO(Connection connection) {
		this.connection = connection;
	}

	public boolean addMachine(Machine machine) {
		String sql = "INSERT INTO Machine (MachineName, Type, PurchaseDate, Status, ReplacementDate, BranchID) VALUES (?, ?, ?, ?, ?, ?)";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
			stmt.setString(1, machine.getMachineName());
			stmt.setString(2, machine.getType());
			stmt.setDate(3, Date.valueOf(machine.getPurchaseDate()));
			stmt.setString(4, machine.getStatus());
			if (machine.getReplacementDate() != null) {
				stmt.setDate(5, Date.valueOf(machine.getReplacementDate()));
			} else {
				stmt.setNull(5, Types.DATE);
			}
			if (machine.getBranchID() != null) {
				stmt.setInt(6, machine.getBranchID());
			} else {
				stmt.setNull(6, Types.INTEGER);
			}

			int result = stmt.executeUpdate();

			if (result > 0) {
				ResultSet generatedKeys = stmt.getGeneratedKeys();
				if (generatedKeys.next()) {
					// Could set the generated ID back to the machine object if needed
				}
				return true;
			}
		} catch (SQLException e) {
			System.err.println("Error adding machine: " + e.getMessage());
			return false;
		}

		return false;
	}

	public boolean updateMachine(Machine machine) {
		String sql = "UPDATE Machine SET MachineName = ?, Type = ?, PurchaseDate = ?, Status = ?, ReplacementDate = ?, BranchID = ? WHERE MachineID = ?";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setString(1, machine.getMachineName());
			stmt.setString(2, machine.getType());
			stmt.setDate(3, Date.valueOf(machine.getPurchaseDate()));
			stmt.setString(4, machine.getStatus());
			if (machine.getReplacementDate() != null) {
				stmt.setDate(5, Date.valueOf(machine.getReplacementDate()));
			} else {
				stmt.setNull(5, Types.DATE);
			}
			if (machine.getBranchID() != null) {
				stmt.setInt(6, machine.getBranchID());
			} else {
				stmt.setNull(6, Types.INTEGER);
			}
			stmt.setInt(7, machine.getMachineID());

			return stmt.executeUpdate() > 0;
		} catch (SQLException e) {
			System.err.println("Error updating machine: " + e.getMessage());
			return false;
		}
	}

	public boolean deleteMachine(int machineID) {
		String sql = "DELETE FROM Machine WHERE MachineID = ?";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setInt(1, machineID);
			return stmt.executeUpdate() > 0;
		} catch (SQLException e) {
			return false;
		}
	}

	public List<Machine> getAllMachines() {
		List<Machine> machines = new ArrayList<>();
		String sql = "SELECT MachineID, MachineName, Type, PurchaseDate, Status, ReplacementDate, BranchID FROM Machine ORDER BY MachineName";

		try {
			Statement stmt = connection.createStatement();
			ResultSet rs = stmt.executeQuery(sql);

			while (rs.next()) {
				try {
					Machine machine = createMachineFromResultSet(rs);
					machines.add(machine);
				} catch (Exception e) {
					System.err.println("Error creating machine from result set: " + e.getMessage());
				}
			}
		} catch (SQLException e) {
			System.err.println("Error getting all machines: " + e.getMessage());
		}

		return machines;
	}

	public Machine getMachineById(int machineID) {
		String sql = "SELECT MachineID, MachineName, Type, PurchaseDate, Status, ReplacementDate, BranchID FROM Machine WHERE MachineID = ?";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setInt(1, machineID);
			ResultSet rs = stmt.executeQuery();

			if (rs.next()) {
				return createMachineFromResultSet(rs);
			}
		} catch (SQLException e) {
			System.err.println("Error getting machine by ID: " + e.getMessage());
		}

		return null;
	}

	public List<Machine> searchMachines(String searchTerm) {
		List<Machine> machines = new ArrayList<>();
		String sql = "SELECT MachineID, MachineName, Type, PurchaseDate, Status, ReplacementDate, BranchID " + 
				"FROM Machine " +
				"WHERE MachineID = ? " + 
				"OR MachineName LIKE ? " + 
				"OR Type LIKE ? " + 
				"OR Status LIKE ? " +
				"ORDER BY MachineName";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			String searchPattern = "%" + searchTerm + "%";
			stmt.setString(1, searchPattern);
			stmt.setString(2, searchPattern);
			stmt.setString(3, searchPattern);
			stmt.setString(4, searchPattern);
			ResultSet rs = stmt.executeQuery();

			while (rs.next()) {
				try {
					Machine machine = createMachineFromResultSet(rs);
					machines.add(machine);
				} catch (Exception e) {
					System.err.println("Error creating machine from search result: " + e.getMessage());
				}
			}
		} catch (SQLException e) {
			System.err.println("Error searching machines: " + e.getMessage());
		}

		return machines;
	}

	public List<Machine> getMachinesByStatus(String status) {
		List<Machine> machines = new ArrayList<>();
		String sql = "SELECT MachineID, MachineName, Type, PurchaseDate, Status, ReplacementDate, BranchID FROM Machine WHERE Status = ? ORDER BY MachineName";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setString(1, status);
			ResultSet rs = stmt.executeQuery();

			while (rs.next()) {
				try {
					Machine machine = createMachineFromResultSet(rs);
					machines.add(machine);
				} catch (Exception e) {
					System.err.println("Error creating machine from status result: " + e.getMessage());
				}
			}
		} catch (SQLException e) {
			System.err.println("Error getting machines by status: " + e.getMessage());
		}

		return machines;
	}

	public List<Machine> getMachinesByType(String type) {
		List<Machine> machines = new ArrayList<>();
		String sql = "SELECT MachineID, MachineName, Type, PurchaseDate, Status, ReplacementDate, BranchID FROM Machine WHERE Type = ? ORDER BY MachineName";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setString(1, type);
			ResultSet rs = stmt.executeQuery();

			while (rs.next()) {
				try {
					Machine machine = createMachineFromResultSet(rs);
					machines.add(machine);
				} catch (Exception e) {
					System.err.println("Error creating machine from type result: " + e.getMessage());
				}
			}
		} catch (SQLException e) {
			System.err.println("Error getting machines by type: " + e.getMessage());
		}

		return machines;
	}

	public List<Machine> getMachinesByBranch(int branchID) {
		List<Machine> machines = new ArrayList<>();
		String sql = "SELECT MachineID, MachineName, Type, PurchaseDate, Status, ReplacementDate, BranchID FROM Machine WHERE BranchID = ? ORDER BY MachineName";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setInt(1, branchID);
			ResultSet rs = stmt.executeQuery();

			while (rs.next()) {
				try {
					Machine machine = createMachineFromResultSet(rs);
					machines.add(machine);
				} catch (Exception e) {
					System.err.println("Error creating machine from branch result: " + e.getMessage());
				}
			}
		} catch (SQLException e) {
			System.err.println("Error getting machines by branch: " + e.getMessage());
		}

		return machines;
	}

	public List<Machine> getMachinesNeedingReplacement() {
		List<Machine> machines = new ArrayList<>();
		String sql = "SELECT MachineID, MachineName, Type, PurchaseDate, Status, ReplacementDate, BranchID " + 
				"FROM Machine " +
				"WHERE ReplacementDate IS NOT NULL AND ReplacementDate <= CURDATE() " +
				"ORDER BY ReplacementDate ASC";

		try {
			Statement stmt = connection.createStatement();
			ResultSet rs = stmt.executeQuery(sql);

			while (rs.next()) {
				try {
					Machine machine = createMachineFromResultSet(rs);
					machines.add(machine);
				} catch (Exception e) {
					System.err.println("Error creating machine from replacement result: " + e.getMessage());
				}
			}
		} catch (SQLException e) {
			System.err.println("Error getting machines needing replacement: " + e.getMessage());
		}

		return machines;
	}

	public List<Machine> getOldMachines(int yearsOld) {
		List<Machine> machines = new ArrayList<>();
		String sql = "SELECT MachineID, MachineName, Type, PurchaseDate, Status, ReplacementDate, BranchID " + 
				"FROM Machine " +
				"WHERE PurchaseDate <= DATE_SUB(CURDATE(), INTERVAL ? YEAR) " + 
				"ORDER BY PurchaseDate ASC";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setInt(1, yearsOld);
			ResultSet rs = stmt.executeQuery();

			while (rs.next()) {
				try {
					Machine machine = createMachineFromResultSet(rs);
					machines.add(machine);
				} catch (Exception e) {
					System.err.println("Error creating machine from old machines result: " + e.getMessage());
				}
			}
		} catch (SQLException e) {
			System.err.println("Error getting old machines: " + e.getMessage());
		}

		return machines;
	}

	public int getTotalMachineCount() {
		String sql = "SELECT COUNT(*) FROM Machine";

		try {
			Statement stmt = connection.createStatement();
			ResultSet rs = stmt.executeQuery(sql);

			if (rs.next()) {
				return rs.getInt(1);
			}
		} catch (SQLException e) {
			System.err.println("Error getting total machine count: " + e.getMessage());
		}

		return 0;
	}

	public int getMachineCountByStatus(String status) {
		String sql = "SELECT COUNT(*) FROM Machine WHERE Status = ?";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setString(1, status);
			ResultSet rs = stmt.executeQuery();

			if (rs.next()) {
				return rs.getInt(1);
			}
		} catch (SQLException e) {
			System.err.println("Error getting machine count by status: " + e.getMessage());
		}

		return 0;
	}

	public int getMachineCountByBranch(int branchID) {
		String sql = "SELECT COUNT(*) FROM Machine WHERE BranchID = ?";

		try {
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setInt(1, branchID);
			ResultSet rs = stmt.executeQuery();

			if (rs.next()) {
				return rs.getInt(1);
			}
		} catch (SQLException e) {
			System.err.println("Error getting machine count by branch: " + e.getMessage());
		}

		return 0;
	}

	public List<String> getDistinctMachineTypes() {
		List<String> types = new ArrayList<>();
		String sql = "SELECT DISTINCT Type FROM Machine ORDER BY Type";

		try {
			Statement stmt = connection.createStatement();
			ResultSet rs = stmt.executeQuery(sql);

			while (rs.next()) {
				types.add(rs.getString("Type"));
			}
		} catch (SQLException e) {
			System.err.println("Error getting distinct machine types: " + e.getMessage());
		}

		return types;
	}

	public List<String> getDistinctMachineStatuses() {
		List<String> statuses = new ArrayList<>();
		String sql = "SELECT DISTINCT Status FROM Machine ORDER BY Status";

		try {
			Statement stmt = connection.createStatement();
			ResultSet rs = stmt.executeQuery(sql);

			while (rs.next()) {
				statuses.add(rs.getString("Status"));
			}
		} catch (SQLException e) {
			System.err.println("Error getting distinct machine statuses: " + e.getMessage());
		}

		return statuses;
	}

	private Machine createMachineFromResultSet(ResultSet rs) throws SQLException {
		int machineID = rs.getInt("MachineID");
		String machineName = rs.getString("MachineName");
		String type = rs.getString("Type");
		LocalDate purchaseDate = rs.getDate("PurchaseDate").toLocalDate();
		String status = rs.getString("Status");
		Date replacementDateSql = rs.getDate("ReplacementDate");
		LocalDate replacementDate = replacementDateSql != null ? replacementDateSql.toLocalDate() : null;
		
		// Handle BranchID (can be null)
		Integer branchID = null;
		int branchIDValue = rs.getInt("BranchID");
		if (!rs.wasNull()) {
			branchID = branchIDValue;
		}

		if (machineName == null || machineName.trim().isEmpty()) {
			machineName = "Unknown";
		}
		if (type == null || type.trim().isEmpty()) {
			type = "Unknown";
		}
		if (status == null || status.trim().isEmpty()) {
			status = "Unknown";
		}

		Machine machine = new Machine(machineID, machineName.trim(), type.trim(), purchaseDate, status.trim(), replacementDate, branchID);
		return machine;
	}
}