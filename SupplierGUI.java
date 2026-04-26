import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.List;
import java.util.Optional;
public class SupplierGUI extends VBox {
	private final ObservableList<Supplier> suppliersList = FXCollections.observableArrayList();
	private final TableView<Supplier> tableView = new TableView<>();	
	private final TextField nameField = new TextField();
	private final TextField phoneField = new TextField();
	private final TextField emailField = new TextField();
	private final TextField addressField = new TextField();
	private final TextField searchField = new TextField();
	private final Label totalSuppliersLabel = new Label("👥 Total Suppliers: 0");
	private final Label selectedSupplierLabel = new Label("📋 No supplier selected");
	private final SupplierDAO supplierDAO;
	public SupplierGUI(SupplierDAO supplierDAO) {
		this.supplierDAO = supplierDAO;
		setupGUI();
		loadSuppliersFromDatabase();
		updateStatistics();
	}

	private void setupGUI() {
		this.setSpacing(20);
		this.setPadding(new Insets(20));


		Label titleLabel = new Label("Supplier Management");
		titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
		HBox searchBox = createSearchSection();
		GridPane inputForm = createInputForm();
		HBox buttonBox = createButtonSection();
		HBox statsBox = createStatisticsSection();
		createTable();
		this.getChildren().addAll(titleLabel, searchBox, inputForm, buttonBox, statsBox, tableView);
		VBox.setVgrow(tableView, Priority.ALWAYS);
		setupEventHandlers();
	}

	private HBox createSearchSection() {
		HBox searchBox = new HBox();
		searchBox.setSpacing(10);
		searchBox.setAlignment(Pos.CENTER_LEFT);

		Label searchLabel = new Label("Search:");
		searchLabel.setStyle("-fx-font-weight: bold;");

		searchField.setPromptText("Search by supplier name or email...");
		searchField.setPrefWidth(250);

		Button clearBtn = new Button("Clear");
		clearBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");
		clearBtn.setOnAction(e -> {
			searchField.clear();
			loadSuppliersFromDatabase();
		});

		Button showAllBtn = new Button("Show All");
		showAllBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
		showAllBtn.setOnAction(e -> loadSuppliersFromDatabase());

		searchBox.getChildren().addAll(searchLabel, searchField, clearBtn, showAllBtn);
		return searchBox;
	}

	private GridPane createInputForm() {
		GridPane grid = new GridPane();
		grid.setHgap(15);
		grid.setVgap(15);
		grid.setAlignment(Pos.CENTER);


		Label nameLabel = new Label("Supplier Name:");
		nameLabel.setStyle("-fx-font-weight: bold;");
		nameField.setPromptText("Enter supplier name");


		Label phoneLabel = new Label("Phone:");
		phoneLabel.setStyle("-fx-font-weight: bold;");
		phoneField.setPromptText("Enter phone number");


		Label emailLabel = new Label("Email:");
		emailLabel.setStyle("-fx-font-weight: bold;");
		emailField.setPromptText("Enter email address");


		Label addressLabel = new Label("Address:");
		addressLabel.setStyle("-fx-font-weight: bold;");
		addressField.setPromptText("Enter address");



		grid.add(nameLabel, 0, 0);
		grid.add(nameField, 1, 0);
		grid.add(phoneLabel, 2, 0);
		grid.add(phoneField, 3, 0);

		grid.add(emailLabel, 0, 1);
		grid.add(emailField, 1, 1);
		grid.add(addressLabel, 2, 1);
		grid.add(addressField, 3, 1);

		return grid;
	}

	private HBox createButtonSection() {
		HBox buttonBox = new HBox();
		buttonBox.setSpacing(15);
		buttonBox.setAlignment(Pos.CENTER);

		Button addBtn = new Button("Add Supplier");
		addBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-padding: 10px;");
		addBtn.setOnAction(e -> addSupplier());

		Button updateBtn = new Button("Update Selected");
		updateBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-padding: 10px;");
		updateBtn.setOnAction(e -> updateSupplier());

		Button deleteBtn = new Button("Delete Selected");
		deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-padding: 10px;");
		deleteBtn.setOnAction(e -> deleteSupplier());

		Button clearBtn = new Button("Clear All Fields");
		clearBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-padding: 10px;");
		clearBtn.setOnAction(e -> clearForm());

		Button refreshBtn = new Button("Refresh");
		refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 10px;");
		refreshBtn.setOnAction(e -> {
			loadSuppliersFromDatabase();
			updateStatistics();
		});

		buttonBox.getChildren().addAll(addBtn, updateBtn, deleteBtn, clearBtn, refreshBtn);
		return buttonBox;
	}

	private HBox createStatisticsSection() {
		HBox statsBox = new HBox();
		statsBox.setSpacing(30);
		statsBox.setAlignment(Pos.CENTER);
		statsBox.setPadding(new Insets(10));
		statsBox.setStyle("-fx-background-color: #f8f9fa; -fx-border-radius: 8px;");

		totalSuppliersLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
		selectedSupplierLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #27ae60;");

		statsBox.getChildren().addAll(totalSuppliersLabel, selectedSupplierLabel);
		return statsBox;
	}

	private void createTable() {
		TableColumn<Supplier, Integer> idCol = new TableColumn<>("Supplier ID");
		idCol.setCellValueFactory(new PropertyValueFactory<>("supplierID"));
		idCol.setPrefWidth(100);

		TableColumn<Supplier, String> nameCol = new TableColumn<>("Supplier Name");
		nameCol.setCellValueFactory(new PropertyValueFactory<>("supplierName"));
		nameCol.setPrefWidth(180);

		TableColumn<Supplier, String> phoneCol = new TableColumn<>("Phone");
		phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));
		phoneCol.setPrefWidth(150);

		TableColumn<Supplier, String> emailCol = new TableColumn<>("Email");
		emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
		emailCol.setPrefWidth(200);

		TableColumn<Supplier, String> addressCol = new TableColumn<>("Address");
		addressCol.setCellValueFactory(new PropertyValueFactory<>("address"));
		addressCol.setPrefWidth(250);

		tableView.getColumns().addAll(idCol, nameCol, phoneCol, emailCol, addressCol);
		tableView.setItems(suppliersList);

		tableView.setOnMouseClicked(e -> {
			Supplier selected = tableView.getSelectionModel().getSelectedItem();
			if (selected != null) {
				fillFormWithSelectedItem(selected);
				selectedSupplierLabel.setText("📋 Selected: " + selected.getSupplierName());
			}
		});
	}

	private void setupEventHandlers() {

		searchField.textProperty().addListener((observable, oldValue, newValue) -> {
			searchSuppliers(newValue);
		});
	}

	private void loadSuppliersFromDatabase() {
		try {
			suppliersList.clear();
			List<Supplier> suppliersFromDB = supplierDAO.getAllSuppliers();
			suppliersList.addAll(suppliersFromDB);
			updateStatistics();
		} catch (Exception e) {
			showAlert("Error", "Failed to load suppliers: " + e.getMessage());
			e.printStackTrace();
		}
	}

	private void addSupplier() {
		try {
			String name = nameField.getText().trim();
			String phone = phoneField.getText().trim();
			String email = emailField.getText().trim();
			String address = addressField.getText().trim();

			if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || address.isEmpty()) {
				showAlert("Error", "Please fill in all fields!");
				return;
			}

			if (!isValidEmail(email)) {
				showAlert("Error", "Please enter a valid email address!");
				return;
			}

			Supplier newSupplier = new Supplier();
			newSupplier.setSupplierName(name);
			newSupplier.setPhone(phone);
			newSupplier.setEmail(email);
			newSupplier.setAddress(address);

			if (supplierDAO.addSupplier(newSupplier)) {
				loadSuppliersFromDatabase();
				clearForm();
				showAlert("Success", "Supplier added successfully!\n" + "Supplier ID: " + newSupplier.getSupplierID()
						+ "\n" + "Name: " + newSupplier.getSupplierName());
			} else {
				showAlert("Error", "Failed to add supplier to database!");
			}

		} catch (Exception e) {
			showAlert("Error", "Error adding supplier: " + e.getMessage());
		}
	}

	private void updateSupplier() {
		Supplier selected = tableView.getSelectionModel().getSelectedItem();
		if (selected == null) {
			showAlert("Error", "Please select a supplier to update!");
			return;
		}

		try {
			String name = nameField.getText().trim();
			String phone = phoneField.getText().trim();
			String email = emailField.getText().trim();
			String address = addressField.getText().trim();

			if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || address.isEmpty()) {
				showAlert("Error", "Please fill in all fields!");
				return;
			}

			if (!isValidEmail(email)) {
				showAlert("Error", "Please enter a valid email address!");
				return;
			}

			selected.setSupplierName(name);
			selected.setPhone(phone);
			selected.setEmail(email);
			selected.setAddress(address);

			if (supplierDAO.updateSupplier(selected)) {
				loadSuppliersFromDatabase();
				clearForm();
				showAlert("Success", "Supplier updated successfully!");
			} else {
				showAlert("Error", "Failed to update supplier in database!");
			}

		} catch (Exception e) {
			showAlert("Error", "Error updating supplier: " + e.getMessage());
		}
	}

	private void deleteSupplier() {
		Supplier selected = tableView.getSelectionModel().getSelectedItem();
		if (selected == null) {
			showAlert("Error", "Please select a supplier to delete!");
			return;
		}

		Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
		confirm.setTitle("Confirm Delete");
		confirm.setContentText("Are you sure you want to delete supplier: " + selected.getSupplierName() + "?");

		Optional<ButtonType> result = confirm.showAndWait();
		if (result.isPresent() && result.get() == ButtonType.OK) {
			if (supplierDAO.deleteSupplier(selected.getSupplierID())) {
				loadSuppliersFromDatabase();
				clearForm();
				showAlert("Success", "Supplier deleted successfully!");
			} else {
				showAlert("Error", "Failed to delete supplier from database!");
			}
		}
	}

	private void searchSuppliers(String searchText) {
		if (searchText == null || searchText.trim().isEmpty()) {
			loadSuppliersFromDatabase();
			return;
		}

		try {
			List<Supplier> searchResults = supplierDAO.searchSuppliers(searchText);
			suppliersList.clear();
			suppliersList.addAll(searchResults);
			updateStatistics();
		} catch (Exception e) {
			showAlert("Error", "Error searching suppliers: " + e.getMessage());
		}
	}

	private void updateStatistics() {
		try {
			int totalSuppliers = suppliersList.size();
			totalSuppliersLabel.setText("👥 Total Suppliers: " + totalSuppliers);

		} catch (Exception e) {
		
		}
	}

	private void fillFormWithSelectedItem(Supplier supplier) {
		nameField.setText(supplier.getSupplierName());
		phoneField.setText(supplier.getPhone());
		emailField.setText(supplier.getEmail());
		addressField.setText(supplier.getAddress());
	}

	private void clearForm() {
		nameField.clear();
		phoneField.clear();
		emailField.clear();
		addressField.clear();
		tableView.getSelectionModel().clearSelection();
		selectedSupplierLabel.setText("📋 No supplier selected");
	}

	private boolean isValidEmail(String email) {
		return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
	}

	private void showAlert(String title, String message) {
		Alert alert = new Alert(Alert.AlertType.INFORMATION);
		alert.setTitle(title);
		alert.setContentText(message);
		alert.showAndWait();
	}

	public ObservableList<Supplier> getSuppliersList() {
		return suppliersList;
	}

	public Supplier getSelectedSupplier() {
		return tableView.getSelectionModel().getSelectedItem();
	}

	public int getSuppliersCount() {
		return suppliersList.size();
	}

	public static void openFromMain() {
		Platform.runLater(() -> {
			Stage stage = new Stage();
			SupplierGUI supplierGUI = new SupplierGUI(null);
			stage.setScene(new Scene(supplierGUI, 1200, 800));
			stage.setTitle("Supplier Management");
			stage.show();
		});
	}
}