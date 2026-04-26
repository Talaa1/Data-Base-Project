import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import java.util.Optional;

public class BranchGUI extends VBox {

    private ObservableList<Branch> branches;
    private TableView<Branch> tableView;
    private BranchDAO branchDAO;

    private TextField branchIdField;
    private TextField branchNameField;
    private TextField locationField;
    private TextField phoneNumberField;
    private TextField managerIdField;
    private TextField searchField;

    public BranchGUI(BranchDAO branchDAO) {
        this.branchDAO = branchDAO;
        this.branches = FXCollections.observableArrayList();

        setupGUI();
        loadBranchesFromDatabase();
    }

    private void setupGUI() {
        this.setSpacing(15);
        this.setPadding(new Insets(20));
        this.setAlignment(Pos.TOP_CENTER);
        this.setFillWidth(true);

        Label titleLabel = new Label("Branch Management");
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
        searchField.setPromptText("Search by name, location, phone, or manager...");
        searchField.setPrefWidth(250);

        Button clearSearchBtn = new Button("Clear");
        clearSearchBtn.setStyle(
                "-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        clearSearchBtn.setOnAction(e -> {
            searchField.clear();
            tableView.setItems(branches);
        });

        searchField.textProperty().addListener((obs, oldText, newText) -> {
            searchBranches(newText);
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

       
        Label branchIdLabel = new Label("Branch ID:");
        branchIdLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        branchIdField = new TextField();
        branchIdField.setPromptText("Auto-generated");
        branchIdField.setEditable(false);
        branchIdField.setStyle("-fx-background-color: #f0f0f0;");

        Label branchNameLabel = new Label("Branch Name:");
        branchNameLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        branchNameField = new TextField();
        branchNameField.setPromptText("Branch name");

        Label locationLabel = new Label("Location:");
        locationLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        locationField = new TextField();
        locationField.setPromptText("Branch location");

        Label phoneLabel = new Label("Phone Number:");
        phoneLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        phoneNumberField = new TextField();
        phoneNumberField.setPromptText("Phone number (optional)");

        Label managerIdLabel = new Label("Manager ID:");
        managerIdLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        managerIdField = new TextField();
        managerIdField.setPromptText("Manager Employee ID (optional)");

        inputGrid.add(branchIdLabel, 0, 0);
        inputGrid.add(branchIdField, 1, 0);
        inputGrid.add(branchNameLabel, 2, 0);
        inputGrid.add(branchNameField, 3, 0);
        inputGrid.add(locationLabel, 0, 1);
        inputGrid.add(locationField, 1, 1);
        inputGrid.add(phoneLabel, 2, 1);
        inputGrid.add(phoneNumberField, 3, 1);
        inputGrid.add(managerIdLabel, 0, 2);
        inputGrid.add(managerIdField, 1, 2);

        inputSection.getChildren().add(inputGrid);
        return inputSection;
    }

    private HBox createButtonSection() {
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button addBtn = new Button("Add Branch");
        addBtn.setStyle(
                "-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        addBtn.setOnAction(e -> addBranch());

        Button updateBtn = new Button("Update Selected");
        updateBtn.setStyle(
                "-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        updateBtn.setOnAction(e -> updateBranch());

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setStyle(
                "-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        deleteBtn.setOnAction(e -> deleteBranch());

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle(
                "-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        refreshBtn.setOnAction(e -> loadBranchesFromDatabase());

        Button clearBtn = new Button("Clear Fields");
        clearBtn.setStyle(
                "-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        clearBtn.setOnAction(e -> clearFields());

        Button validateManagerBtn = new Button("Validate Manager");
        validateManagerBtn.setStyle(
                "-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        validateManagerBtn.setOnAction(e -> validateManager());

        buttonBox.getChildren().addAll(addBtn, updateBtn, deleteBtn, refreshBtn, clearBtn, validateManagerBtn);
        return buttonBox;
    }

    private HBox createFilterSortSection() {
        HBox filterSortBox = new HBox();
        filterSortBox.setSpacing(15);
        filterSortBox.setAlignment(Pos.CENTER);
        filterSortBox.setPadding(new Insets(10, 0, 0, 0));

        Button showManagedBtn = new Button("Show Managed Branches");
        showManagedBtn.setStyle(
                "-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        showManagedBtn.setOnAction(e -> showManagedBranches());

        Button showUnmanagedBtn = new Button("Show Unmanaged Branches");
        showUnmanagedBtn.setStyle(
                "-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        showUnmanagedBtn.setOnAction(e -> showUnmanagedBranches());

        Button sortByNameBtn = new Button("Sort by Name");
        sortByNameBtn.setStyle(
                "-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        sortByNameBtn.setOnAction(e -> sortByName());

        Button sortByLocationBtn = new Button("Sort by Location");
        sortByLocationBtn.setStyle(
                "-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        sortByLocationBtn.setOnAction(e -> sortByLocation());

        Button showAllBtn = new Button("Show All");
        showAllBtn.setStyle(
                "-fx-background-color: #16a085; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        showAllBtn.setOnAction(e -> showAll());

        filterSortBox.getChildren().addAll(showManagedBtn, showUnmanagedBtn, new Separator(),
                sortByNameBtn, sortByLocationBtn, showAllBtn);
        return filterSortBox;
    }

    private TableView<Branch> createTable() {
        TableView<Branch> table = new TableView<>();
        table.setPrefHeight(400);
        table.setMinHeight(300);

        TableColumn<Branch, Integer> idCol = new TableColumn<>("Branch ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("branchID"));
        idCol.setPrefWidth(80);

        TableColumn<Branch, String> nameCol = new TableColumn<>("Branch Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("branchName"));
        nameCol.setPrefWidth(150);

        TableColumn<Branch, String> locationCol = new TableColumn<>("Location");
        locationCol.setCellValueFactory(new PropertyValueFactory<>("location"));
        locationCol.setPrefWidth(200);

        TableColumn<Branch, String> phoneCol = new TableColumn<>("Phone Number");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
        phoneCol.setPrefWidth(150);

        TableColumn<Branch, Integer> managerCol = new TableColumn<>("Manager ID");
        managerCol.setCellValueFactory(new PropertyValueFactory<>("managerID"));
        managerCol.setPrefWidth(100);

      
        TableColumn<Branch, String> managerNameCol = new TableColumn<>("Manager Name");
        managerNameCol.setCellValueFactory(cellData -> {
            Branch branch = cellData.getValue();
            if (branch.getManagerID() != null) {
                String managerName = branchDAO.getEmployeeName(branch.getManagerID());
                return new javafx.beans.property.SimpleStringProperty(managerName != null ? managerName : "Unknown");
            }
            return new javafx.beans.property.SimpleStringProperty("No Manager");
        });
        managerNameCol.setPrefWidth(150);

        table.getColumns().addAll(idCol, nameCol, locationCol, phoneCol, managerCol, managerNameCol);
        table.setItems(branches);

        table.setOnMouseClicked(e -> {
            Branch selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                populateFields(selected);
            }
        });

        return table;
    }

    private void addBranch() {
        try {
            String branchName = branchNameField.getText().trim();
            String location = locationField.getText().trim();
            String phoneNumber = phoneNumberField.getText().trim();
            String managerIdText = managerIdField.getText().trim();

            if (branchName.equals("") || location.equals("")) {
                showAlert("Error", "Branch name and location are required!");
                return;
            }

            Integer managerID = null;
            if (!managerIdText.equals("")) {
                try {
                    managerID = Integer.parseInt(managerIdText);
                    if (!branchDAO.employeeExists(managerID)) {
                        showAlert("Error", "Manager ID " + managerID + " does not exist in the system. Please enter a valid employee ID.");
                        return;
                    }
                } catch (NumberFormatException e) {
                    showAlert("Error", "Please enter a valid number for Manager ID!");
                    return;
                }
            }

            if (phoneNumber.equals("")) {
                phoneNumber = null;
            }

            Branch newBranch = new Branch(0, branchName, location, phoneNumber, managerID);

            if (branchDAO.addBranch(newBranch)) {
                showAlert("Success", "Branch added successfully!");
                loadBranchesFromDatabase();
                clearFields();
            } else {
                showAlert("Error", "Failed to add branch! Please check if the manager ID exists.");
            }

        } catch (Exception e) {
            showAlert("Error", e.getMessage());
        }
    }

    private void updateBranch() {
        Branch selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select a branch to update!");
            return;
        }

        try {
            String branchName = branchNameField.getText().trim();
            String location = locationField.getText().trim();
            String phoneNumber = phoneNumberField.getText().trim();
            String managerIdText = managerIdField.getText().trim();

            if (branchName.equals("") || location.equals("")) {
                showAlert("Error", "Branch name and location are required!");
                return;
            }

            Integer managerID = null;
            if (!managerIdText.equals("")) {
                try {
                    managerID = Integer.parseInt(managerIdText);
                    if (!branchDAO.employeeExists(managerID)) {
                        showAlert("Error", "Manager ID " + managerID + " does not exist in the system. Please enter a valid employee ID.");
                        return;
                    }
                } catch (NumberFormatException e) {
                    showAlert("Error", "Please enter a valid number for Manager ID!");
                    return;
                }
            }

            if (phoneNumber.equals("")) {
                phoneNumber = null;
            }

            selected.setBranchName(branchName);
            selected.setLocation(location);
            selected.setPhoneNumber(phoneNumber);
            selected.setManagerID(managerID);

            if (branchDAO.updateBranch(selected)) {
                showAlert("Success", "Branch updated successfully!");
                loadBranchesFromDatabase();
                clearFields();
            } else {
                showAlert("Error", "Failed to update branch! Please check if the manager ID exists.");
            }

        } catch (Exception e) {
            showAlert("Error", e.getMessage());
        }
    }

    private void deleteBranch() {
        Branch selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select a branch to delete!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setContentText("Are you sure you want to delete " + selected.getBranchName() + "?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (branchDAO.deleteBranch(selected.getBranchID())) {
                showAlert("Success", "Branch deleted successfully!");
                loadBranchesFromDatabase();
                clearFields();
            } else {
                showAlert("Error", "Failed to delete branch!");
            }
        }
    }

    private void validateManager() {
        String managerIdText = managerIdField.getText().trim();
        if (managerIdText.equals("")) {
            showAlert("Information", "Please enter a Manager ID to validate.");
            return;
        }

        try {
            int managerID = Integer.parseInt(managerIdText);
            if (branchDAO.employeeExists(managerID)) {
                String managerName = branchDAO.getEmployeeName(managerID);
                showAlert("Valid Manager", "Manager ID " + managerID + " is valid.\nEmployee Name: " + 
                         (managerName != null ? managerName : "Unknown"));
            } else {
                showAlert("Invalid Manager", "Manager ID " + managerID + " does not exist in the system.");
            }
        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid number for Manager ID!");
        }
    }

    private void showManagedBranches() {
        ObservableList<Branch> managedBranches = FXCollections.observableArrayList();
        for (Branch branch : branches) {
            if (branch.getManagerID() != null) {
                managedBranches.add(branch);
            }
        }
        tableView.setItems(managedBranches);
        
        if (managedBranches.isEmpty()) {
            showAlert("Information", "No managed branches found.");
        }
    }

    private void showUnmanagedBranches() {
        ObservableList<Branch> unmanagedBranches = FXCollections.observableArrayList();
        for (Branch branch : branches) {
            if (branch.getManagerID() == null) {
                unmanagedBranches.add(branch);
            }
        }
        tableView.setItems(unmanagedBranches);
        
        if (unmanagedBranches.isEmpty()) {
            showAlert("Information", "No unmanaged branches found.");
        }
    }

    private void sortByName() {
        ObservableList<Branch> sortedBranches = FXCollections.observableArrayList(branches);
        sortedBranches.sort((a, b) -> a.getBranchName().compareToIgnoreCase(b.getBranchName()));
        tableView.setItems(sortedBranches);
    }

    private void sortByLocation() {
        ObservableList<Branch> sortedBranches = FXCollections.observableArrayList(branches);
        sortedBranches.sort((a, b) -> a.getLocation().compareToIgnoreCase(b.getLocation()));
        tableView.setItems(sortedBranches);
    }

    private void showAll() {
        searchField.clear();
        tableView.setItems(branches);
    }

    private void searchBranches(String searchText) {
        if (searchText == null || searchText.trim().equals("")) {
            tableView.setItems(branches);
            return;
        }

        ObservableList<Branch> filteredBranches = FXCollections.observableArrayList();
        for (Branch branch : branches) {
            if (branch.getBranchName().toLowerCase().contains(searchText.toLowerCase()) ||
                branch.getLocation().toLowerCase().contains(searchText.toLowerCase()) ||
                (branch.getPhoneNumber() != null && branch.getPhoneNumber().contains(searchText)) ||
                (branch.getManagerID() != null && String.valueOf(branch.getManagerID()).contains(searchText))) {
                filteredBranches.add(branch);
            }
        }
        tableView.setItems(filteredBranches);
    }

    private void loadBranchesFromDatabase() {
        branches.clear();
        branches.addAll(branchDAO.getAllBranches());
        tableView.setItems(branches);
    }

    private void populateFields(Branch branch) {
        branchIdField.setText(String.valueOf(branch.getBranchID()));
        branchNameField.setText(branch.getBranchName());
        locationField.setText(branch.getLocation());
        phoneNumberField.setText(branch.getPhoneNumber() != null ? branch.getPhoneNumber() : "");
        managerIdField.setText(branch.getManagerID() != null ? String.valueOf(branch.getManagerID()) : "");
    }

    private void clearFields() {
        branchIdField.clear();
        branchNameField.clear();
        locationField.clear();
        phoneNumberField.clear();
        managerIdField.clear();
        tableView.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public ObservableList<Branch> getBranches() {
        return branches;
    }

    public Branch getSelectedBranch() {
        return tableView.getSelectionModel().getSelectedItem();
    }
}