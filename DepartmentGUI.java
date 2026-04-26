import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.Optional;

public class DepartmentGUI extends VBox {

	private TableView<Department> tableView;
	private ObservableList<Department> departments;
	private DepartmentDAO departmentDAO;

	private TextField searchField;
	private TextField nameField;
	private TextField managerIdField;
	private TextField idField;

	private int nextDepartmentID = 1;

	public DepartmentGUI(DepartmentDAO departmentDAO) {
		this.departmentDAO = departmentDAO;
		this.departments = FXCollections.observableArrayList();

		setupGUI();
		loadDepartmentsFromDatabase();
	}

	private void setupGUI() {
		this.setSpacing(15);
		this.setPadding(new Insets(20));
		this.setAlignment(Pos.TOP_CENTER);

		
		Label titleLabel = new Label("Department Management");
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
		searchField.setPromptText("Search by name or ID...");
		searchField.setPrefWidth(200);

		Button clearSearchBtn = new Button("Clear");
		clearSearchBtn.setStyle(
				"-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		clearSearchBtn.setOnAction(e -> {
			searchField.clear();
			tableView.setItems(departments);
		});

		
		searchField.textProperty().addListener((obs, oldText, newText) -> {
			searchDepartments(newText);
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

		Label idLabel = new Label("ID:");
		idLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
		idField = new TextField();
		idField.setPromptText("Auto-generated ID");
		idField.setDisable(true);

		Label nameLabel = new Label("Department Name:");
		nameLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
		nameField = new TextField();
		nameField.setPromptText("Department name");

		Label managerLabel = new Label("Manager ID:");
		managerLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
		managerIdField = new TextField();
		managerIdField.setPromptText("Manager ID (optional)");

		inputGrid.add(idLabel, 0, 0);
		inputGrid.add(idField, 1, 0);
		inputGrid.add(nameLabel, 2, 0);
		inputGrid.add(nameField, 3, 0);
		inputGrid.add(managerLabel, 0, 1);
		inputGrid.add(managerIdField, 1, 1);

		inputSection.getChildren().add(inputGrid);
		return inputSection;
	}

	private HBox createButtonSection() {
		HBox buttonBox = new HBox();
		buttonBox.setSpacing(15);
		buttonBox.setAlignment(Pos.CENTER);

		Button addBtn = new Button("Add Department");
		addBtn.setStyle(
				"-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		addBtn.setOnAction(e -> addDepartment());

		Button updateBtn = new Button("Update Selected");
		updateBtn.setStyle(
				"-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		updateBtn.setOnAction(e -> updateDepartment());

		Button deleteBtn = new Button("Delete Selected");
		deleteBtn.setStyle(
				"-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		deleteBtn.setOnAction(e -> deleteDepartment());

		Button clearBtn = new Button("Refresh");
		clearBtn.setStyle(
				"-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		clearBtn.setOnAction(e -> loadDepartmentsFromDatabase());

		buttonBox.getChildren().addAll(addBtn, updateBtn, deleteBtn, clearBtn);
		return buttonBox;
	}

	private HBox createFilterSortSection() {
		HBox filterSortBox = new HBox();
		filterSortBox.setSpacing(15);
		filterSortBox.setAlignment(Pos.CENTER);
		filterSortBox.setPadding(new Insets(10, 0, 0, 0));

		Button sortByIdBtn = new Button("Sort by ID");
		sortByIdBtn.setStyle(
				"-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		sortByIdBtn.setOnAction(e -> sortById());

		Button sortByNameBtn = new Button("Sort by Name");
		sortByNameBtn.setStyle(
				"-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		sortByNameBtn.setOnAction(e -> sortByName());

		Button showAllBtn = new Button("Show All");
		showAllBtn.setStyle(
				"-fx-background-color: #16a085; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		showAllBtn.setOnAction(e -> showAll());

		Button totalBtn = new Button("Total Count");
		totalBtn.setStyle(
				"-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		totalBtn.setOnAction(e -> showTotalCount());

		filterSortBox.getChildren().addAll(sortByIdBtn, sortByNameBtn, new Separator(), showAllBtn, totalBtn);
		return filterSortBox;
	}

	private TableView<Department> createTable() {
		TableView<Department> table = new TableView<>();

		TableColumn<Department, Integer> idCol = new TableColumn<>("ID");
		idCol.setCellValueFactory(new PropertyValueFactory<>("departmentID"));
		idCol.setPrefWidth(80);

		TableColumn<Department, String> nameCol = new TableColumn<>("Department Name");
		nameCol.setCellValueFactory(new PropertyValueFactory<>("departmentName"));
		nameCol.setPrefWidth(200);

		TableColumn<Department, Integer> managerCol = new TableColumn<>("Manager ID");
		managerCol.setCellValueFactory(new PropertyValueFactory<>("managerID"));
		managerCol.setPrefWidth(120);

		table.getColumns().addAll(idCol, nameCol, managerCol);
		table.setItems(departments);

		table.setOnMouseClicked(e -> {
			Department selected = table.getSelectionModel().getSelectedItem();
			if (selected != null) {
				populateFields(selected);
			}
		});

		return table;
	}

	private void addDepartment() {
		try {
			String name = nameField.getText().trim();
			String managerIdText = managerIdField.getText().trim();

			System.out.println("Attempting to add department: " + name);

			if (name.equals("")) {
				showAlert("Error", "Department name is required!");
				return;
			}

			Integer managerId = null;
			if (!managerIdText.isEmpty()) {
				try {
					managerId = Integer.parseInt(managerIdText);
					System.out.println("Manager ID: " + managerId);

					
					if (!departmentDAO.employeeExists(managerId)) {
						showAlert("Error", "Manager ID " + managerId
								+ " does not exist in the system!\nPlease add the employee first or use an existing Employee ID as manager.");
						return;
					}
				} catch (NumberFormatException e) {
					showAlert("Error", "Please enter a valid number for Manager ID!");
					return;
				}
			}

			Department newDepartment = new Department(0, name, managerId);
			System.out.println("Created department object: " + newDepartment.getDepartmentName());

			if (departmentDAO.addDepartment(newDepartment)) {
				showAlert("Success", "Department added successfully!");
				loadDepartmentsFromDatabase();
				clearFields();
			} else {
				showAlert("Error", "Failed to add department! Check console for details.");
			}

		} catch (Exception e) {
			System.out.println("Exception in addDepartment: " + e.getMessage());
			e.printStackTrace();
			showAlert("Error", "An error occurred: " + e.getMessage());
		}
	}

	private void updateDepartment() {
		Department selected = tableView.getSelectionModel().getSelectedItem();
		if (selected == null) {
			showAlert("Error", "Please select a department to update!");
			return;
		}

		try {
			String name = nameField.getText().trim();
			String managerIdText = managerIdField.getText().trim();

			if (name.equals("")) {
				showAlert("Error", "Department name is required!");
				return;
			}

			Integer managerId = null;
			if (!managerIdText.isEmpty()) {
				try {
					managerId = Integer.parseInt(managerIdText);

					if (!departmentDAO.employeeExists(managerId)) {
						showAlert("Error", "Manager ID " + managerId
								+ " does not exist in the system!\nPlease add the employee first or use an existing Employee ID as manager.");
						return;
					}
				} catch (NumberFormatException e) {
					showAlert("Error", "Please enter a valid number for Manager ID!");
					return;
				}
			}

			selected.setDepartmentName(name);
			selected.setManagerID(managerId);

			if (departmentDAO.updateDepartment(selected)) {
				showAlert("Success", "Department updated successfully!");
				loadDepartmentsFromDatabase();
				clearFields();
			} else {
				showAlert("Error", "Failed to update department!");
			}

		} catch (Exception e) {
			showAlert("Error", e.getMessage());
		}
	}

	private void deleteDepartment() {
		Department selected = tableView.getSelectionModel().getSelectedItem();
		if (selected == null) {
			showAlert("Error", "Please select a department to delete!");
			return;
		}

		Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
		confirm.setTitle("Confirm Delete");
		confirm.setContentText("Are you sure you want to delete " + selected.getDepartmentName() + "?");

		Optional<ButtonType> result = confirm.showAndWait();
		if (result.isPresent() && result.get() == ButtonType.OK) {
			if (departmentDAO.deleteDepartment(selected.getDepartmentID())) {
				showAlert("Success", "Department deleted successfully!");
				loadDepartmentsFromDatabase();
				clearFields();
			} else {
				showAlert("Error", "Failed to delete department!");
			}
		}
	}

	private void sortById() {
		ObservableList<Department> sortedDepartments = FXCollections.observableArrayList(departments);
		sortedDepartments.sort((a, b) -> Integer.compare(a.getDepartmentID(), b.getDepartmentID()));
		tableView.setItems(sortedDepartments);
	}

	private void sortByName() {
		ObservableList<Department> sortedDepartments = FXCollections.observableArrayList(departments);
		sortedDepartments.sort((a, b) -> a.getDepartmentName().compareToIgnoreCase(b.getDepartmentName()));
		tableView.setItems(sortedDepartments);
	}

	private void showAll() {
		searchField.clear();
		tableView.setItems(departments);
	}

	private void showTotalCount() {
		int total = departments.size();
		showAlert("Information", "Total number of departments: " + total);
	}

	private void searchDepartments(String searchText) {
		if (searchText == null || searchText.trim().equals("")) {
			tableView.setItems(departments);
			return;
		}

		ObservableList<Department> filteredDepartments = FXCollections.observableArrayList();
		for (Department department : departments) {
			String idStr = String.valueOf(department.getDepartmentID());
			if (department.getDepartmentName().toLowerCase().contains(searchText.toLowerCase())
					|| idStr.contains(searchText)) {
				filteredDepartments.add(department);
			}
		}
		tableView.setItems(filteredDepartments);
	}

	private void populateFields(Department department) {
		idField.setText(String.valueOf(department.getDepartmentID()));
		nameField.setText(department.getDepartmentName());
		managerIdField.setText(department.getManagerID() != null ? String.valueOf(department.getManagerID()) : "");
	}

	private void clearFields() {
		idField.clear();
		nameField.clear();
		managerIdField.clear();
		tableView.getSelectionModel().clearSelection();
		updateNextDepartmentID();
	}

	private void updateNextDepartmentID() {
		nextDepartmentID = departmentDAO.getNextDepartmentId();
		idField.setText(String.valueOf(nextDepartmentID));
	}

	private void loadDepartmentsFromDatabase() {
		departments.clear();
		departments.addAll(departmentDAO.getAllDepartments());
		tableView.setItems(departments);
		updateNextDepartmentID();
	}

	private void showAlert(String title, String message) {
		Alert alert = new Alert(Alert.AlertType.INFORMATION);
		alert.setTitle(title);
		alert.setContentText(message);
		alert.showAndWait();
	}

	public ObservableList<Department> getDepartments() {
		return departments;
	}

	public Department getSelectedDepartment() {
		return tableView.getSelectionModel().getSelectedItem();
	}

	public int getDepartmentCount() {
		return departments.size();
	}
}