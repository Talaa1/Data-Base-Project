import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import java.util.Optional;

public class EmployeeRoleGUI extends VBox {

	private TableView<EmployeeRole> tableView;
	private ObservableList<EmployeeRole> employeeRoles;
	private EmployeeRoleDAO employeeRoleDAO;

	private TextField searchField;
	private TextField employeeIdField;
	private TextField roleField;

	
	private EmployeeRole originalSelection;

	public EmployeeRoleGUI(EmployeeRoleDAO employeeRoleDAO) {
		this.employeeRoleDAO = employeeRoleDAO;
		this.employeeRoles = FXCollections.observableArrayList();

		setupGUI();
		loadEmployeeRolesFromDatabase();
	}

	private void setupGUI() {
		this.setSpacing(15);
		this.setPadding(new Insets(20));
		this.setAlignment(Pos.TOP_CENTER);

		Label titleLabel = new Label("Employee Role Management");
		titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

		HBox searchBox = createSearchSection();

		VBox inputSection = createInputSection();

		HBox buttonSection = createButtonSection();

		HBox filterSortSection = createFilterSortSection();

		tableView = createTable();

		this.getChildren().addAll(titleLabel, searchBox, inputSection, buttonSection, filterSortSection, tableView);
		VBox.setVgrow(tableView, Priority.ALWAYS);
	}

	private HBox createSearchSection() {
		HBox searchBox = new HBox();
		searchBox.setSpacing(10);
		searchBox.setAlignment(Pos.CENTER_LEFT);

		Label searchLabel = new Label("Search:");
		searchLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

		searchField = new TextField();
		searchField.setPromptText("Search by employee ID or role...");
		searchField.setPrefWidth(200);

		Button clearSearchBtn = new Button("Clear");
		clearSearchBtn.setStyle(
				"-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		clearSearchBtn.setOnAction(e -> {
			searchField.clear();
			tableView.setItems(employeeRoles);
		});

		
		searchField.textProperty().addListener((obs, oldText, newText) -> {
			searchEmployeeRoles(newText);
		});

		searchBox.getChildren().addAll(searchLabel, searchField, clearSearchBtn);
		return searchBox;
	}

	private VBox createInputSection() {
		VBox inputSection = new VBox();
		inputSection.setSpacing(10);
		inputSection.setAlignment(Pos.CENTER);

		GridPane inputGrid = new GridPane();
		inputGrid.setHgap(15);
		inputGrid.setVgap(10);
		inputGrid.setAlignment(Pos.CENTER);

		
		Label employeeIdLabel = new Label("Employee ID:");
		employeeIdLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
		employeeIdField = new TextField();
		employeeIdField.setPromptText("Employee ID");

		Label roleLabel = new Label("Role:");
		roleLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
		roleField = new TextField();
		roleField.setPromptText("Role name");

		inputGrid.add(employeeIdLabel, 0, 0);
		inputGrid.add(employeeIdField, 1, 0);
		inputGrid.add(roleLabel, 2, 0);
		inputGrid.add(roleField, 3, 0);

		inputSection.getChildren().add(inputGrid);
		return inputSection;
	}

	private HBox createButtonSection() {
		HBox buttonBox = new HBox();
		buttonBox.setSpacing(15);
		buttonBox.setAlignment(Pos.CENTER);

		Button addBtn = new Button("Add Role");
		addBtn.setStyle(
				"-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		addBtn.setOnAction(e -> addEmployeeRole());

		Button updateBtn = new Button("Update Selected");
		updateBtn.setStyle(
				"-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		updateBtn.setOnAction(e -> updateEmployeeRole());

		Button deleteBtn = new Button("Delete Selected");
		deleteBtn.setStyle(
				"-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		deleteBtn.setOnAction(e -> deleteEmployeeRole());

		Button refreshBtn = new Button("Refresh");
		refreshBtn.setStyle(
				"-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		refreshBtn.setOnAction(e -> loadEmployeeRolesFromDatabase());

		buttonBox.getChildren().addAll(addBtn, updateBtn, deleteBtn, refreshBtn);
		return buttonBox;
	}

	private HBox createFilterSortSection() {
		HBox filterSortBox = new HBox();
		filterSortBox.setSpacing(15);
		filterSortBox.setAlignment(Pos.CENTER);
		filterSortBox.setPadding(new Insets(10, 0, 0, 0));

		Button sortByEmployeeIdBtn = new Button("Sort by Employee ID");
		sortByEmployeeIdBtn.setStyle(
				"-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		sortByEmployeeIdBtn.setOnAction(e -> sortByEmployeeId());

		Button sortByRoleBtn = new Button("Sort by Role");
		sortByRoleBtn.setStyle(
				"-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		sortByRoleBtn.setOnAction(e -> sortByRole());

		Button showAllBtn = new Button("Show All");
		showAllBtn.setStyle(
				"-fx-background-color: #16a085; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		showAllBtn.setOnAction(e -> showAll());

		Button totalBtn = new Button("Total Count");
		totalBtn.setStyle(
				"-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		totalBtn.setOnAction(e -> showTotalCount());

		filterSortBox.getChildren().addAll(sortByEmployeeIdBtn, sortByRoleBtn, new Separator(), showAllBtn, totalBtn);
		return filterSortBox;
	}

	private TableView<EmployeeRole> createTable() {
		TableView<EmployeeRole> table = new TableView<>();

		TableColumn<EmployeeRole, Integer> employeeIdCol = new TableColumn<>("Employee ID");
		employeeIdCol.setCellValueFactory(new PropertyValueFactory<>("employeeID"));
		employeeIdCol.setPrefWidth(150);

		TableColumn<EmployeeRole, String> roleCol = new TableColumn<>("Role");
		roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
		roleCol.setPrefWidth(200);

		table.getColumns().addAll(employeeIdCol, roleCol);
		table.setItems(employeeRoles);

		table.setOnMouseClicked(e -> {
			EmployeeRole selected = table.getSelectionModel().getSelectedItem();
			if (selected != null) {
				originalSelection = new EmployeeRole(selected.getEmployeeID(), selected.getRole());
				populateFields(selected);
			}
		});

		return table;
	}

	private void addEmployeeRole() {
		try {
			String employeeIdText = employeeIdField.getText().trim();
			String role = roleField.getText().trim();

			if (employeeIdText.isEmpty() || role.isEmpty()) {
				showAlert("Error", "Employee ID and Role are required!");
				return;
			}

			int employeeId;
			try {
				employeeId = Integer.parseInt(employeeIdText);
			} catch (NumberFormatException e) {
				showAlert("Error", "Please enter a valid number for Employee ID!");
				return;
			}

			if (!employeeRoleDAO.employeeExists(employeeId)) {
				showAlert("Error", "Employee ID " + employeeId
						+ " does not exist in the system!\nPlease add the employee first or use an existing Employee ID.");
				return;
			}


			if (employeeRoleDAO.roleExists(employeeId, role)) {
				showAlert("Error", "Role '" + role + "' already exists for Employee ID " + employeeId + "!");
				return;
			}

			EmployeeRole newEmployeeRole = new EmployeeRole(employeeId, role);

			if (employeeRoleDAO.addEmployeeRole(newEmployeeRole)) {
				showAlert("Success", "Employee role added successfully!");
				loadEmployeeRolesFromDatabase();
				clearFields();
			} else {
				showAlert("Error", "Failed to add employee role!");
			}

		} catch (Exception e) {
			showAlert("Error", "An error occurred: " + e.getMessage());
			e.printStackTrace();
		}
	}

	private void updateEmployeeRole() {
		EmployeeRole selected = tableView.getSelectionModel().getSelectedItem();
		if (selected == null || originalSelection == null) {
			showAlert("Error", "Please select an employee role to update!");
			return;
		}

		try {
			String employeeIdText = employeeIdField.getText().trim();
			String role = roleField.getText().trim();

			if (employeeIdText.isEmpty() || role.isEmpty()) {
				showAlert("Error", "Employee ID and Role are required!");
				return;
			}

			int employeeId;
			try {
				employeeId = Integer.parseInt(employeeIdText);
			} catch (NumberFormatException e) {
				showAlert("Error", "Please enter a valid number for Employee ID!");
				return;
			}


			if (!employeeRoleDAO.employeeExists(employeeId)) {
				showAlert("Error", "Employee ID " + employeeId
						+ " does not exist in the system!\nPlease add the employee first or use an existing Employee ID.");
				return;
			}

		
			if ((employeeId != originalSelection.getEmployeeID() || !role.equals(originalSelection.getRole()))
					&& employeeRoleDAO.roleExists(employeeId, role)) {
				showAlert("Error", "Role '" + role + "' already exists for Employee ID " + employeeId + "!");
				return;
			}

			EmployeeRole newEmployeeRole = new EmployeeRole(employeeId, role);

			if (employeeRoleDAO.updateEmployeeRole(originalSelection, newEmployeeRole)) {
				showAlert("Success", "Employee role updated successfully!");
				loadEmployeeRolesFromDatabase();
				clearFields();
			} else {
				showAlert("Error", "Failed to update employee role!");
			}

		} catch (Exception e) {
			showAlert("Error", "An error occurred: " + e.getMessage());
			e.printStackTrace();
		}
	}

	private void deleteEmployeeRole() {
		EmployeeRole selected = tableView.getSelectionModel().getSelectedItem();
		if (selected == null) {
			showAlert("Error", "Please select an employee role to delete!");
			return;
		}

		Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
		confirm.setTitle("Confirm Delete");
		confirm.setContentText("Are you sure you want to delete the role '" + selected.getRole() + "' for Employee ID "
				+ selected.getEmployeeID() + "?");

		Optional<ButtonType> result = confirm.showAndWait();
		if (result.isPresent() && result.get() == ButtonType.OK) {
			if (employeeRoleDAO.deleteEmployeeRole(selected.getEmployeeID(), selected.getRole())) {
				showAlert("Success", "Employee role deleted successfully!");
				loadEmployeeRolesFromDatabase();
				clearFields();
			} else {
				showAlert("Error", "Failed to delete employee role!");
			}
		}
	}

	private void sortByEmployeeId() {
		ObservableList<EmployeeRole> sortedRoles = FXCollections.observableArrayList(employeeRoles);
		sortedRoles.sort((a, b) -> Integer.compare(a.getEmployeeID(), b.getEmployeeID()));
		tableView.setItems(sortedRoles);
	}

	private void sortByRole() {
		ObservableList<EmployeeRole> sortedRoles = FXCollections.observableArrayList(employeeRoles);
		sortedRoles.sort((a, b) -> a.getRole().compareToIgnoreCase(b.getRole()));
		tableView.setItems(sortedRoles);
	}

	private void showAll() {
		searchField.clear();
		tableView.setItems(employeeRoles);
	}

	private void showTotalCount() {
		int total = employeeRoles.size();
		showAlert("Information", "Total number of employee roles: " + total);
	}

	private void searchEmployeeRoles(String searchText) {
		if (searchText == null || searchText.trim().isEmpty()) {
			tableView.setItems(employeeRoles);
			return;
		}

		ObservableList<EmployeeRole> filteredRoles = FXCollections.observableArrayList();
		for (EmployeeRole employeeRole : employeeRoles) {
			String employeeIdStr = String.valueOf(employeeRole.getEmployeeID());
			if (employeeRole.getRole().toLowerCase().contains(searchText.toLowerCase())
					|| employeeIdStr.contains(searchText)) {
				filteredRoles.add(employeeRole);
			}
		}
		tableView.setItems(filteredRoles);
	}

	private void loadEmployeeRolesFromDatabase() {
		try {
			employeeRoles.clear();
			employeeRoles.addAll(employeeRoleDAO.getAllEmployeeRoles());
			tableView.setItems(employeeRoles);
			System.out.println("Loaded " + employeeRoles.size() + " employee roles into table");
		} catch (Exception e) {
			showAlert("Error", "Failed to load employee roles: " + e.getMessage());
			e.printStackTrace();
		}
	}

	private void populateFields(EmployeeRole employeeRole) {
		employeeIdField.setText(String.valueOf(employeeRole.getEmployeeID()));
		roleField.setText(employeeRole.getRole());
	}

	private void clearFields() {
		employeeIdField.clear();
		roleField.clear();
		tableView.getSelectionModel().clearSelection();
		originalSelection = null;
	}

	private void showAlert(String title, String message) {
		Alert alert = new Alert(Alert.AlertType.INFORMATION);
		alert.setTitle(title);
		alert.setContentText(message);
		alert.showAndWait();
	}


	public ObservableList<EmployeeRole> getEmployeeRoles() {
		return employeeRoles;
	}

	public EmployeeRole getSelectedEmployeeRole() {
		return tableView.getSelectionModel().getSelectedItem();
	}

	public int getEmployeeRoleCount() {
		return employeeRoles.size();
	}
}