import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.util.Optional;

public class ClientGUI extends VBox {

	private ObservableList<Client> clients;
	private TableView<Client> tableView;
	private ClientDAO clientDAO;

	private TextField nameField;
	private TextField phoneField;
	private TextField addressField;
	private TextField emailField;
	private DatePicker datePicker;
	private TextField searchField;
	private DatePicker filterDatePicker;

	public ClientGUI(ClientDAO clientDAO) {
		this.clientDAO = clientDAO;
		this.clients = FXCollections.observableArrayList();

		setupGUI();
		loadClientsFromDatabase();
	}

	private void setupGUI() {
		this.setSpacing(15);
		this.setPadding(new Insets(20));
		this.setAlignment(Pos.TOP_CENTER);

		Label titleLabel = new Label("Client Management");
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
		searchField.setPromptText("Search by name...");
		searchField.setPrefWidth(200);

		Button clearSearchBtn = new Button("Clear");
		clearSearchBtn.setStyle(
				"-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		clearSearchBtn.setOnAction(e -> {
			searchField.clear();
			tableView.setItems(clients);
		});

		searchField.textProperty().addListener((obs, oldText, newText) -> {
			searchClients(newText);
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

		Label nameLabel = new Label("Name:");
		nameLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
		nameField = new TextField();
		nameField.setPromptText("Client name");

		Label phoneLabel = new Label("Phone:");
		phoneLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
		phoneField = new TextField();
		phoneField.setPromptText("Phone number");

		Label addressLabel = new Label("Address:");
		addressLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
		addressField = new TextField();
		addressField.setPromptText("Address");

		Label emailLabel = new Label("Email:");
		emailLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
		emailField = new TextField();
		emailField.setPromptText("Email address");

		Label dateLabel = new Label("Date:");
		dateLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
		datePicker = new DatePicker();
		datePicker.setPromptText("Select date");
		datePicker.setValue(LocalDate.now());

		inputGrid.add(nameLabel, 0, 0);
		inputGrid.add(nameField, 1, 0);
		inputGrid.add(phoneLabel, 2, 0);
		inputGrid.add(phoneField, 3, 0);
		inputGrid.add(addressLabel, 0, 1);
		inputGrid.add(addressField, 1, 1);
		inputGrid.add(emailLabel, 2, 1);
		inputGrid.add(emailField, 3, 1);
		inputGrid.add(dateLabel, 0, 2);
		inputGrid.add(datePicker, 1, 2);

		inputSection.getChildren().add(inputGrid);
		return inputSection;
	}

	private HBox createButtonSection() {
		HBox buttonBox = new HBox();
		buttonBox.setSpacing(15);
		buttonBox.setAlignment(Pos.CENTER);

		Button addBtn = new Button("Add Client");
		addBtn.setStyle(
				"-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		addBtn.setOnAction(e -> addClient());

		Button updateBtn = new Button("Update Selected");
		updateBtn.setStyle(
				"-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		updateBtn.setOnAction(e -> updateClient());

		Button deleteBtn = new Button("Delete Selected");
		deleteBtn.setStyle(
				"-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		deleteBtn.setOnAction(e -> deleteClient());

		Button refreshBtn = new Button("Refresh");
		refreshBtn.setStyle(
				"-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		refreshBtn.setOnAction(e -> loadClientsFromDatabase());

		buttonBox.getChildren().addAll(addBtn, updateBtn, deleteBtn, refreshBtn);
		return buttonBox;
	}

	private HBox createFilterSortSection() {
		HBox filterSortBox = new HBox();
		filterSortBox.setSpacing(15);
		filterSortBox.setAlignment(Pos.CENTER);
		filterSortBox.setPadding(new Insets(10, 0, 0, 0));

		Label filterLabel = new Label("Filter by Date:");
		filterLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");

		filterDatePicker = new DatePicker();
		filterDatePicker.setPromptText("Select date to filter");
		filterDatePicker.setPrefWidth(150);

		Button filterByDateBtn = new Button("Filter by Date");
		filterByDateBtn.setStyle(
				"-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		filterByDateBtn.setOnAction(e -> filterByDate());

		Button sortByNameBtn = new Button("Sort by Name");
		sortByNameBtn.setStyle(
				"-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		sortByNameBtn.setOnAction(e -> sortByName());

		Button showAllBtn = new Button("Show All");
		showAllBtn.setStyle(
				"-fx-background-color: #16a085; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
		showAllBtn.setOnAction(e -> showAll());

		filterSortBox.getChildren().addAll(filterLabel, filterDatePicker, filterByDateBtn, new Separator(),
				sortByNameBtn, showAllBtn);
		return filterSortBox;
	}

	private TableView<Client> createTable() {
		TableView<Client> table = new TableView<>();

		TableColumn<Client, Integer> idCol = new TableColumn<>("ID");
		idCol.setCellValueFactory(new PropertyValueFactory<>("clientID"));
		idCol.setPrefWidth(60);

		TableColumn<Client, String> nameCol = new TableColumn<>("Name");
		nameCol.setCellValueFactory(new PropertyValueFactory<>("clientName"));
		nameCol.setPrefWidth(150);

		TableColumn<Client, String> phoneCol = new TableColumn<>("Phone");
		phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));
		phoneCol.setPrefWidth(120);

		TableColumn<Client, String> addressCol = new TableColumn<>("Address");
		addressCol.setCellValueFactory(new PropertyValueFactory<>("address"));
		addressCol.setPrefWidth(200);

		TableColumn<Client, String> emailCol = new TableColumn<>("Email");
		emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
		emailCol.setPrefWidth(150);

		TableColumn<Client, LocalDate> dateCol = new TableColumn<>("Date");
		dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
		dateCol.setPrefWidth(100);

		table.getColumns().addAll(idCol, nameCol, phoneCol, addressCol, emailCol, dateCol);
		table.setItems(clients);

		table.setOnMouseClicked(e -> {
			Client selected = table.getSelectionModel().getSelectedItem();
			if (selected != null) {
				populateFields(selected);
			}
		});

		return table;
	}

	private void addClient() {
		try {
			String name = nameField.getText().trim();
			String phone = phoneField.getText().trim();
			String address = addressField.getText().trim();
			String email = emailField.getText().trim();
			LocalDate date = datePicker.getValue();

			if (name.equals("") || address.equals("") || email.equals("")) {
				showAlert("Error", "Name, Address, and Email are required!");
				return;
			}

			if (date == null) {
				date = LocalDate.now();
			}

			Client newClient = new Client(0, name, phone, address, email, date);

			if (clientDAO.addClient(newClient)) {
				showAlert("Success", "Client added successfully!");
				loadClientsFromDatabase();
				clearFields();
			} else {
				showAlert("Error", "Failed to add client!");
			}

		} catch (Exception e) {
			showAlert("Error", e.getMessage());
		}
	}

	private void updateClient() {
		Client selected = tableView.getSelectionModel().getSelectedItem();
		if (selected == null) {
			showAlert("Error", "Please select a client to update!");
			return;
		}

		try {
			String name = nameField.getText().trim();
			String phone = phoneField.getText().trim();
			String address = addressField.getText().trim();
			String email = emailField.getText().trim();
			LocalDate date = datePicker.getValue();

			if (name.equals("") || address.equals("") || email.equals("")) {
				showAlert("Error", "Name, Address, and Email are required!");
				return;
			}

			if (date == null) {
				date = LocalDate.now();
			}

			selected.setClientName(name);
			selected.setPhone(phone);
			selected.setAddress(address);
			selected.setEmail(email);
			selected.setDate(date);

			if (clientDAO.updateClient(selected)) {
				showAlert("Success", "Client updated successfully!");
				loadClientsFromDatabase();
				clearFields();
			} else {
				showAlert("Error", "Failed to update client!");
			}

		} catch (Exception e) {
			showAlert("Error", e.getMessage());
		}
	}

	private void deleteClient() {
		Client selected = tableView.getSelectionModel().getSelectedItem();
		if (selected == null) {
			showAlert("Error", "Please select a client to delete!");
			return;
		}

		Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
		confirm.setTitle("Confirm Delete");
		confirm.setContentText("Are you sure you want to delete " + selected.getClientName() + "?");

		Optional<ButtonType> result = confirm.showAndWait();
		if (result.isPresent() && result.get() == ButtonType.OK) {
			if (clientDAO.deleteClient(selected.getClientID())) {
				showAlert("Success", "Client deleted successfully!");
				loadClientsFromDatabase();
				clearFields();
			} else {
				showAlert("Error", "Failed to delete client!");
			}
		}
	}

	private void filterByDate() {
		LocalDate selectedDate = filterDatePicker.getValue();
		if (selectedDate == null) {
			showAlert("Error", "Please select a date to filter by!");
			return;
		}

		ObservableList<Client> filteredClients = FXCollections.observableArrayList();
		for (Client client : clients) {
			if (client.getDate() != null && client.getDate().equals(selectedDate)) {
				filteredClients.add(client);
			}
		}

		if (filteredClients.isEmpty()) {
			showAlert("Information", "No clients found for the selected date: " + selectedDate);
		}

		tableView.setItems(filteredClients);
	}

	private void sortByName() {
		ObservableList<Client> sortedClients = FXCollections.observableArrayList(clients);
		sortedClients.sort((a, b) -> a.getClientName().compareToIgnoreCase(b.getClientName()));
		tableView.setItems(sortedClients);
	}

	private void showAll() {
		searchField.clear();
		filterDatePicker.setValue(null);
		tableView.setItems(clients);
	}

	private void searchClients(String searchText) {
		if (searchText == null || searchText.trim().equals("")) {
			tableView.setItems(clients);
			return;
		}

		ObservableList<Client> filteredClients = FXCollections.observableArrayList();
		for (Client client : clients) {
			if (client.getClientName().toLowerCase().contains(searchText.toLowerCase())
					|| client.getEmail().toLowerCase().contains(searchText.toLowerCase())) {
				filteredClients.add(client);
			}
		}
		tableView.setItems(filteredClients);
	}

	private void loadClientsFromDatabase() {
		clients.clear();
		clients.addAll(clientDAO.getAllClients());
		tableView.setItems(clients);
	}

	private void populateFields(Client client) {
		nameField.setText(client.getClientName());
		phoneField.setText(client.getPhone() != null ? client.getPhone() : "");
		addressField.setText(client.getAddress());
		emailField.setText(client.getEmail());
		datePicker.setValue(client.getDate());
	}

	private void clearFields() {
		nameField.clear();
		phoneField.clear();
		addressField.clear();
		emailField.clear();
		datePicker.setValue(LocalDate.now());
		tableView.getSelectionModel().clearSelection();
	}

	private void showAlert(String title, String message) {
		Alert alert = new Alert(Alert.AlertType.INFORMATION);
		alert.setTitle(title);
		alert.setContentText(message);
		alert.showAndWait();
	}

	public ObservableList<Client> getClients() {
		return clients;
	}

	public Client getSelectedClient() {
		return tableView.getSelectionModel().getSelectedItem();
	}
}