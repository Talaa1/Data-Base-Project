import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import java.time.LocalDate;
import java.util.Optional;

public class MachineGUI extends VBox {

    private ObservableList<Machine> machines;
    private TableView<Machine> tableView;
    private MachineDAO machineDAO;
    private BranchDAO branchDAO; // Add BranchDAO

    private TextField machineIdField;
    private TextField machineNameField;
    private ComboBox<String> typeComboBox;
    private DatePicker purchaseDatePicker;
    private ComboBox<String> statusComboBox;
    private DatePicker replacementDatePicker;
    private TextField searchField;
    private ComboBox<Branch> branchComboBox; // Branch combo box

    public MachineGUI(MachineDAO machineDAO, BranchDAO branchDAO) {
        this.machineDAO = machineDAO;
        this.branchDAO = branchDAO;
        this.machines = FXCollections.observableArrayList();

        setupGUI();
        loadMachinesFromDatabase();
        populateComboBoxes();
        checkAndUpdateExpiredMachines(); // Auto-update expired machines
    }

    // Alternative constructor for backward compatibility
    public MachineGUI(MachineDAO machineDAO) {
        this(machineDAO, null);
    }

    private void setupGUI() {
        this.setSpacing(15);
        this.setPadding(new Insets(20));
        this.setAlignment(Pos.TOP_CENTER);
        this.setFillWidth(true);

        Label titleLabel = new Label("Machine Management");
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
        searchField.setPromptText("Search by name, type, status, or branch...");
        searchField.setPrefWidth(300);

        Button clearSearchBtn = new Button("Clear");
        clearSearchBtn.setStyle(
                "-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        clearSearchBtn.setOnAction(e -> {
            searchField.clear();
            tableView.setItems(machines);
        });

        searchField.textProperty().addListener((obs, oldText, newText) -> {
            searchMachines(newText);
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

        // Input fields
        Label machineIdLabel = new Label("Machine ID:");
        machineIdLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        machineIdField = new TextField();
        machineIdField.setPromptText("Auto-generated");
        machineIdField.setEditable(false);
        machineIdField.setStyle("-fx-background-color: #f0f0f0;");

        Label machineNameLabel = new Label("Machine Name:");
        machineNameLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        machineNameField = new TextField();
        machineNameField.setPromptText("Machine name");

        Label typeLabel = new Label("Type:");
        typeLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        typeComboBox = new ComboBox<>();
        typeComboBox.setEditable(true);
        typeComboBox.setPromptText("Select or enter type");
        typeComboBox.setPrefWidth(200);

        Label purchaseDateLabel = new Label("Purchase Date:");
        purchaseDateLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        purchaseDatePicker = new DatePicker();
        purchaseDatePicker.setPromptText("Select purchase date");
        purchaseDatePicker.setValue(LocalDate.now());

        Label statusLabel = new Label("Status:");
        statusLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        statusComboBox = new ComboBox<>();
        statusComboBox.setEditable(true);
        statusComboBox.setPromptText("Select or enter status");
        statusComboBox.setPrefWidth(200);

        Label replacementDateLabel = new Label("Replacement Date:");
        replacementDateLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        replacementDatePicker = new DatePicker();
        replacementDatePicker.setPromptText("Select replacement date (optional)");

        // Branch selection
        Label branchLabel = new Label("Branch:");
        branchLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        branchComboBox = new ComboBox<>();
        branchComboBox.setPromptText("Select branch (optional)");
        branchComboBox.setPrefWidth(200);

        // Auto-update status when replacement date changes
        replacementDatePicker.valueProperty().addListener((obs, oldDate, newDate) -> {
            if (newDate != null && newDate.isBefore(LocalDate.now())) {
                statusComboBox.setValue("Inactive");
                showAlert("Auto Status Update", "Status automatically set to 'Inactive' because replacement date is in the past.");
            }
        });

        // Layout in grid
        inputGrid.add(machineIdLabel, 0, 0);
        inputGrid.add(machineIdField, 1, 0);
        inputGrid.add(machineNameLabel, 2, 0);
        inputGrid.add(machineNameField, 3, 0);
        
        inputGrid.add(typeLabel, 0, 1);
        inputGrid.add(typeComboBox, 1, 1);
        inputGrid.add(purchaseDateLabel, 2, 1);
        inputGrid.add(purchaseDatePicker, 3, 1);
        
        inputGrid.add(statusLabel, 0, 2);
        inputGrid.add(statusComboBox, 1, 2);
        inputGrid.add(replacementDateLabel, 2, 2);
        inputGrid.add(replacementDatePicker, 3, 2);
        
        inputGrid.add(branchLabel, 0, 3);
        inputGrid.add(branchComboBox, 1, 3);

        inputSection.getChildren().add(inputGrid);
        return inputSection;
    }

    private HBox createButtonSection() {
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button addBtn = new Button("Add Machine");
        addBtn.setStyle(
                "-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        addBtn.setOnAction(e -> addMachine());

        Button updateBtn = new Button("Update Selected");
        updateBtn.setStyle(
                "-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        updateBtn.setOnAction(e -> updateMachine());

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setStyle(
                "-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        deleteBtn.setOnAction(e -> deleteMachine());

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle(
                "-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        refreshBtn.setOnAction(e -> {
            loadMachinesFromDatabase();
            checkAndUpdateExpiredMachines();
        });

        Button clearBtn = new Button("Clear Fields");
        clearBtn.setStyle(
                "-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        clearBtn.setOnAction(e -> clearFields());

        Button maintenanceBtn = new Button("Maintenance Report");
        maintenanceBtn.setStyle(
                "-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        maintenanceBtn.setOnAction(e -> showMaintenanceReport());

        Button checkExpiredBtn = new Button("Check Expired");
        checkExpiredBtn.setStyle(
                "-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        checkExpiredBtn.setOnAction(e -> checkAndUpdateExpiredMachines());

        buttonBox.getChildren().addAll(addBtn, updateBtn, deleteBtn, refreshBtn, clearBtn, maintenanceBtn, checkExpiredBtn);
        return buttonBox;
    }

    private HBox createFilterSortSection() {
        HBox filterSortBox = new HBox();
        filterSortBox.setSpacing(15);
        filterSortBox.setAlignment(Pos.CENTER);
        filterSortBox.setPadding(new Insets(10, 0, 0, 0));

        Button activeBtn = new Button("Show Active");
        activeBtn.setStyle(
                "-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        activeBtn.setOnAction(e -> filterByStatus("Active"));

        Button inactiveBtn = new Button("Show Inactive");
        inactiveBtn.setStyle(
                "-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        inactiveBtn.setOnAction(e -> filterByStatus("Inactive"));

        Button maintenanceBtn = new Button("Show Maintenance");
        maintenanceBtn.setStyle(
                "-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        maintenanceBtn.setOnAction(e -> filterByStatus("Maintenance"));

        Button needReplacementBtn = new Button("Need Replacement");
        needReplacementBtn.setStyle(
                "-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        needReplacementBtn.setOnAction(e -> showMachinesNeedingReplacement());

        Button sortByDateBtn = new Button("Sort by Purchase Date");
        sortByDateBtn.setStyle(
                "-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        sortByDateBtn.setOnAction(e -> sortByPurchaseDate());

        Button sortByNameBtn = new Button("Sort by Name");
        sortByNameBtn.setStyle(
                "-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        sortByNameBtn.setOnAction(e -> sortByName());

        Button sortByBranchBtn = new Button("Sort by Branch");
        sortByBranchBtn.setStyle(
                "-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        sortByBranchBtn.setOnAction(e -> sortByBranch());

        Button showAllBtn = new Button("Show All");
        showAllBtn.setStyle(
                "-fx-background-color: #16a085; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        showAllBtn.setOnAction(e -> showAll());

        filterSortBox.getChildren().addAll(activeBtn, inactiveBtn, maintenanceBtn, needReplacementBtn, 
                new Separator(), sortByDateBtn, sortByNameBtn, sortByBranchBtn, showAllBtn);
        return filterSortBox;
    }

    private TableView<Machine> createTable() {
        TableView<Machine> table = new TableView<>();
        table.setPrefHeight(400);
        table.setMinHeight(300);

        TableColumn<Machine, Integer> idCol = new TableColumn<>("Machine ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("machineID"));
        idCol.setPrefWidth(80);

        TableColumn<Machine, String> nameCol = new TableColumn<>("Machine Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("machineName"));
        nameCol.setPrefWidth(180);

        TableColumn<Machine, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        typeCol.setPrefWidth(130);

        TableColumn<Machine, LocalDate> purchaseDateCol = new TableColumn<>("Purchase Date");
        purchaseDateCol.setCellValueFactory(new PropertyValueFactory<>("purchaseDate"));
        purchaseDateCol.setPrefWidth(110);

        TableColumn<Machine, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(90);
        
        // Status column with colors
        statusCol.setCellFactory(column -> new TableCell<Machine, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    switch (item.toLowerCase()) {
                        case "active":
                            setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                            break;
                        case "inactive":
                            setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                            break;
                        case "maintenance":
                            setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
                            break;
                        default:
                            setStyle("-fx-text-fill: black;");
                            break;
                    }
                }
            }
        });

        TableColumn<Machine, LocalDate> replacementDateCol = new TableColumn<>("Replacement Date");
        replacementDateCol.setCellValueFactory(new PropertyValueFactory<>("replacementDate"));
        replacementDateCol.setPrefWidth(120);

        // Age column
        TableColumn<Machine, String> ageCol = new TableColumn<>("Age (Years)");
        ageCol.setCellValueFactory(cellData -> {
            Machine machine = cellData.getValue();
            if (machine.getPurchaseDate() != null) {
                long years = java.time.temporal.ChronoUnit.YEARS.between(machine.getPurchaseDate(), LocalDate.now());
                return new javafx.beans.property.SimpleStringProperty(String.valueOf(years));
            }
            return new javafx.beans.property.SimpleStringProperty("N/A");
        });
        ageCol.setPrefWidth(80);
        
        // Branch column - displays branch name instead of ID
        TableColumn<Machine, String> branchCol = new TableColumn<>("Branch");
        branchCol.setCellValueFactory(cellData -> {
            Machine machine = cellData.getValue();
            if (machine.getBranchID() != null && branchDAO != null) {
                Branch branch = branchDAO.getBranchById(machine.getBranchID());
                if (branch != null) {
                    return new javafx.beans.property.SimpleStringProperty(branch.getBranchName());
                }
                return new javafx.beans.property.SimpleStringProperty("ID: " + machine.getBranchID());
            }
            return new javafx.beans.property.SimpleStringProperty("Unassigned");
        });
        branchCol.setPrefWidth(120);

        table.getColumns().addAll(idCol, nameCol, typeCol, purchaseDateCol, statusCol, replacementDateCol, ageCol, branchCol);
        table.setItems(machines);

        table.setOnMouseClicked(e -> {
            Machine selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                populateFields(selected);
            }
        });

        return table;
    }

    private void populateComboBoxes() {
        // Populate machine types
        typeComboBox.getItems().addAll(
            "Production Line", "CNC Machine", "Conveyor Belt", "Assembly Robot",
            "Quality Control", "Packaging Machine", "Welding Equipment", "Hydraulic Press",
            "3D Printer", "Lathe Machine", "Milling Machine", "Drilling Machine",
            "Grinding Machine", "Cutting Machine", "Stamping Press", "Injection Molding"
        );

        // Populate status options
        statusComboBox.getItems().addAll("Active", "Inactive", "Maintenance", "Retired", "Under Repair");
        statusComboBox.setValue("Active");
        
        // Populate branch options from database
        loadBranches();
    }

    private void loadBranches() {
        if (branchDAO != null) {
            try {
                branchComboBox.getItems().clear();
                branchComboBox.getItems().addAll(branchDAO.getAllBranches());
                
                // Custom cell factory to display branch name
                branchComboBox.setCellFactory(listView -> new ListCell<Branch>() {
                    @Override
                    protected void updateItem(Branch branch, boolean empty) {
                        super.updateItem(branch, empty);
                        if (empty || branch == null) {
                            setText(null);
                        } else {
                            setText(branch.getBranchName() + " (" + branch.getLocation() + ")");
                        }
                    }
                });
                
                // Custom button cell to display selected branch name
                branchComboBox.setButtonCell(new ListCell<Branch>() {
                    @Override
                    protected void updateItem(Branch branch, boolean empty) {
                        super.updateItem(branch, empty);
                        if (empty || branch == null) {
                            setText("Select branch (optional)");
                        } else {
                            setText(branch.getBranchName());
                        }
                    }
                });
            } catch (Exception e) {
                showAlert("Error", "Failed to load branches: " + e.getMessage());
            }
        }
    }

    private void checkAndUpdateExpiredMachines() {
        try {
            LocalDate today = LocalDate.now();
            int updatedCount = 0;
            
            for (Machine machine : machines) {
                if (machine.getReplacementDate() != null && 
                    machine.getReplacementDate().isBefore(today) && 
                    !machine.getStatus().equalsIgnoreCase("Inactive")) {
                    
                    machine.setStatus("Inactive");
                    if (machineDAO.updateMachine(machine)) {
                        updatedCount++;
                    }
                }
            }
            
            if (updatedCount > 0) {
                showAlert("Auto Status Update", updatedCount + " machine(s) automatically set to 'Inactive' due to expired replacement dates.");
                loadMachinesFromDatabase(); // Refresh the display
            }
        } catch (Exception e) {
            showAlert("Error", "Failed to check expired machines: " + e.getMessage());
        }
    }

    private void addMachine() {
        try {
            String machineName = machineNameField.getText().trim();
            String type = typeComboBox.getValue();
            LocalDate purchaseDate = purchaseDatePicker.getValue();
            String status = statusComboBox.getValue();
            LocalDate replacementDate = replacementDatePicker.getValue();
            Branch selectedBranch = branchComboBox.getValue();

            if (machineName.equals("") || type == null || type.trim().equals("") || 
                purchaseDate == null || status == null || status.trim().equals("")) {
                showAlert("Error", "Machine name, type, purchase date, and status are required!");
                return;
            }

            // Validate replacement date
            if (replacementDate != null && replacementDate.isBefore(purchaseDate)) {
                showAlert("Error", "Replacement date cannot be before purchase date!");
                return;
            }

            // Auto-set status to inactive if replacement date is in the past
            if (replacementDate != null && replacementDate.isBefore(LocalDate.now()) && 
                !status.equalsIgnoreCase("Inactive")) {
                status = "Inactive";
                statusComboBox.setValue("Inactive");
                showAlert("Auto Status Update", "Status automatically set to 'Inactive' because replacement date is in the past.");
            }

            Integer branchID = selectedBranch != null ? selectedBranch.getBranchID() : null;
            Machine newMachine = new Machine(0, machineName, type.trim(), purchaseDate, status.trim(), replacementDate, branchID);

            if (machineDAO.addMachine(newMachine)) {
                showAlert("Success", "Machine added successfully!");
                loadMachinesFromDatabase();
                clearFields();
            } else {
                showAlert("Error", "Failed to add machine!");
            }

        } catch (Exception e) {
            showAlert("Error", e.getMessage());
        }
    }

    private void updateMachine() {
        Machine selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select a machine to update!");
            return;
        }

        try {
            String machineName = machineNameField.getText().trim();
            String type = typeComboBox.getValue();
            LocalDate purchaseDate = purchaseDatePicker.getValue();
            String status = statusComboBox.getValue();
            LocalDate replacementDate = replacementDatePicker.getValue();
            Branch selectedBranch = branchComboBox.getValue();

            if (machineName.equals("") || type == null || type.trim().equals("") || 
                purchaseDate == null || status == null || status.trim().equals("")) {
                showAlert("Error", "Machine name, type, purchase date, and status are required!");
                return;
            }

            // Validate replacement date
            if (replacementDate != null && replacementDate.isBefore(purchaseDate)) {
                showAlert("Error", "Replacement date cannot be before purchase date!");
                return;
            }

            // Auto-set status to inactive if replacement date is in the past
            if (replacementDate != null && replacementDate.isBefore(LocalDate.now()) && 
                !status.equalsIgnoreCase("Inactive")) {
                status = "Inactive";
                statusComboBox.setValue("Inactive");
                showAlert("Auto Status Update", "Status automatically set to 'Inactive' because replacement date is in the past.");
            }

            selected.setMachineName(machineName);
            selected.setType(type.trim());
            selected.setPurchaseDate(purchaseDate);
            selected.setStatus(status.trim());
            selected.setReplacementDate(replacementDate);
            selected.setBranchID(selectedBranch != null ? selectedBranch.getBranchID() : null);

            if (machineDAO.updateMachine(selected)) {
                showAlert("Success", "Machine updated successfully!");
                loadMachinesFromDatabase();
                clearFields();
            } else {
                showAlert("Error", "Failed to update machine!");
            }

        } catch (Exception e) {
            showAlert("Error", e.getMessage());
        }
    }

    private void deleteMachine() {
        Machine selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select a machine to delete!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setContentText("Are you sure you want to delete " + selected.getMachineName() + "?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (machineDAO.deleteMachine(selected.getMachineID())) {
                showAlert("Success", "Machine deleted successfully!");
                loadMachinesFromDatabase();
                clearFields();
            } else {
                showAlert("Error", "Failed to delete machine!");
            }
        }
    }

    private void filterByStatus(String status) {
        ObservableList<Machine> filteredMachines = FXCollections.observableArrayList();
        for (Machine machine : machines) {
            if (machine.getStatus().equalsIgnoreCase(status)) {
                filteredMachines.add(machine);
            }
        }
        tableView.setItems(filteredMachines);
        
        if (filteredMachines.isEmpty()) {
            showAlert("Information", "No machines found with status: " + status);
        }
    }

    private void showMachinesNeedingReplacement() {
        ObservableList<Machine> needingReplacement = FXCollections.observableArrayList();
        LocalDate today = LocalDate.now();
        
        for (Machine machine : machines) {
            if (machine.getReplacementDate() != null && 
                (machine.getReplacementDate().isBefore(today) || machine.getReplacementDate().isEqual(today))) {
                needingReplacement.add(machine);
            }
        }
        tableView.setItems(needingReplacement);
        
        if (needingReplacement.isEmpty()) {
            showAlert("Information", "No machines currently need replacement.");
        } else {
            showAlert("Maintenance Alert", needingReplacement.size() + " machine(s) need replacement!");
        }
    }

    private void sortByPurchaseDate() {
        ObservableList<Machine> sortedMachines = FXCollections.observableArrayList(machines);
        sortedMachines.sort((a, b) -> a.getPurchaseDate().compareTo(b.getPurchaseDate()));
        tableView.setItems(sortedMachines);
    }

    private void sortByName() {
        ObservableList<Machine> sortedMachines = FXCollections.observableArrayList(machines);
        sortedMachines.sort((a, b) -> a.getMachineName().compareToIgnoreCase(b.getMachineName()));
        tableView.setItems(sortedMachines);
    }

    private void sortByBranch() {
        ObservableList<Machine> sortedMachines = FXCollections.observableArrayList(machines);
        sortedMachines.sort((a, b) -> {
            if (a.getBranchID() == null && b.getBranchID() == null) return 0;
            if (a.getBranchID() == null) return 1;
            if (b.getBranchID() == null) return -1;
            return a.getBranchID().compareTo(b.getBranchID());
        });
        tableView.setItems(sortedMachines);
    }

    private void showAll() {
        searchField.clear();
        tableView.setItems(machines);
    }

    private void searchMachines(String searchText) {
        if (searchText == null || searchText.trim().equals("")) {
            tableView.setItems(machines);
            return;
        }

        ObservableList<Machine> filteredMachines = FXCollections.observableArrayList();
        for (Machine machine : machines) {
            boolean matches = machine.getMachineName().toLowerCase().contains(searchText.toLowerCase()) ||
                machine.getType().toLowerCase().contains(searchText.toLowerCase()) ||
                machine.getStatus().toLowerCase().contains(searchText.toLowerCase()) ||
                String.valueOf(machine.getMachineID()).contains(searchText);
            
            // Search by branch name if branchDAO is available
            if (!matches && machine.getBranchID() != null && branchDAO != null) {
                Branch branch = branchDAO.getBranchById(machine.getBranchID());
                if (branch != null && branch.getBranchName().toLowerCase().contains(searchText.toLowerCase())) {
                    matches = true;
                }
            }
            
            if (matches) {
                filteredMachines.add(machine);
            }
        }
        tableView.setItems(filteredMachines);
    }

    private void showMaintenanceReport() {
        StringBuilder report = new StringBuilder("Machine Maintenance Report:\n\n");
        
        int activeCount = 0, inactiveCount = 0, maintenanceCount = 0, needReplacementCount = 0;
        LocalDate today = LocalDate.now();
        
        for (Machine machine : machines) {
            switch (machine.getStatus().toLowerCase()) {
                case "active":
                    activeCount++;
                    break;
                case "inactive":
                    inactiveCount++;
                    break;
                case "maintenance":
                    maintenanceCount++;
                    break;
            }
            
            if (machine.getReplacementDate() != null && 
                (machine.getReplacementDate().isBefore(today) || machine.getReplacementDate().isEqual(today))) {
                needReplacementCount++;
            }
        }
        
        report.append("Status Summary:\n");
        report.append(" Active Machines: ").append(activeCount).append("\n");
        report.append(" Inactive Machines: ").append(inactiveCount).append("\n");
        report.append(" Machines in Maintenance: ").append(maintenanceCount).append("\n");
        report.append(" Machines Needing Replacement: ").append(needReplacementCount).append("\n\n");
        
        report.append("Total Machines: ").append(machines.size()).append("\n");
        
        if (needReplacementCount > 0) {
            report.append("\n⚠️ URGENT: ").append(needReplacementCount).append(" machine(s) need immediate replacement!");
        }
        
        showAlert("Maintenance Report", report.toString());
    }

    private void loadMachinesFromDatabase() {
        machines.clear();
        machines.addAll(machineDAO.getAllMachines());
        tableView.setItems(machines);
    }

    private void populateFields(Machine machine) {
        machineIdField.setText(String.valueOf(machine.getMachineID()));
        machineNameField.setText(machine.getMachineName());
        typeComboBox.setValue(machine.getType());
        purchaseDatePicker.setValue(machine.getPurchaseDate());
        statusComboBox.setValue(machine.getStatus());
        replacementDatePicker.setValue(machine.getReplacementDate());
        
        // Set branch selection
        if (machine.getBranchID() != null && branchDAO != null) {
            Branch machineBranch = branchDAO.getBranchById(machine.getBranchID());
            branchComboBox.setValue(machineBranch);
        } else {
            branchComboBox.setValue(null);
        }
    }

    private void clearFields() {
        machineIdField.clear();
        machineNameField.clear();
        typeComboBox.setValue(null);
        purchaseDatePicker.setValue(LocalDate.now());
        statusComboBox.setValue("Active");
        replacementDatePicker.setValue(null);
        branchComboBox.setValue(null);
        tableView.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public ObservableList<Machine> getMachines() {
        return machines;
    }

    public Machine getSelectedMachine() {
        return tableView.getSelectionModel().getSelectedItem();
    }
}