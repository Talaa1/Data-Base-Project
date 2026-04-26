import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public class ProductionGUI extends VBox {

    private ObservableList<Production> productions;
    private TableView<Production> tableView;
    private ProductionDAO productionDAO;
    private InventoryDAO inventoryDAO;
    private RawMaterialsDAO rawMaterialsDAO;

    // Form fields
    private TextField productionIdField;
    private TextField machineIdField;
    private TextField productIdField;
    private DatePicker datePicker;
    private ComboBox<String> shiftComboBox;
    private TextField unitsProducedField;
    private TextField searchField;
    private DatePicker startDatePicker;
    private DatePicker endDatePicker;

    // Raw materials for production
    private ObservableList<ProductionMaterial> selectedMaterials;
    private TableView<ProductionMaterial> materialsTableView;

    public ProductionGUI(ProductionDAO productionDAO, InventoryDAO inventoryDAO, RawMaterialsDAO rawMaterialsDAO) {
        this.productionDAO = productionDAO;
        this.inventoryDAO = inventoryDAO;
        this.rawMaterialsDAO = rawMaterialsDAO;
        this.productions = FXCollections.observableArrayList();
        this.selectedMaterials = FXCollections.observableArrayList();

        setupGUI();
        loadProductionsFromDatabase();
        populateComboBoxes();
    }

    // Backward compatibility constructor
    public ProductionGUI(ProductionDAO productionDAO, InventoryDAO inventoryDAO) {
        this(productionDAO, inventoryDAO, null);
    }

    public ProductionGUI(ProductionDAO productionDAO) {
        this(productionDAO, null, null);
    }

    private void setupGUI() {
        this.setSpacing(15);
        this.setPadding(new Insets(20));
        this.setAlignment(Pos.TOP_CENTER);
        this.setFillWidth(true);

        Label titleLabel = new Label("Production Management");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        HBox searchBox = createSearchSection();
        VBox inputSection = createInputSection();
        VBox materialsSection = createMaterialsSection();
        HBox buttonSection = createButtonSection();
        HBox filterSortSection = createFilterSortSection();

        tableView = createTable();

        this.getChildren().addAll(titleLabel, searchBox, inputSection, materialsSection, 
                                 buttonSection, filterSortSection, tableView);
        
        VBox.setVgrow(tableView, Priority.ALWAYS);
    }

    private HBox createSearchSection() {
        HBox searchBox = new HBox();
        searchBox.setSpacing(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        Label searchLabel = new Label("Search:");
        searchLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        searchField = new TextField();
        searchField.setPromptText("Search by machine, product, or shift...");
        searchField.setPrefWidth(250);

        Button clearSearchBtn = new Button("Clear");
        clearSearchBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        clearSearchBtn.setOnAction(e -> {
            searchField.clear();
            tableView.setItems(productions);
        });

        searchField.textProperty().addListener((obs, oldText, newText) -> {
            searchProductions(newText);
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

        // Production fields
        Label productionIdLabel = new Label("Production ID:");
        productionIdLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        productionIdField = new TextField();
        productionIdField.setPromptText("Auto-generated");
        productionIdField.setEditable(false);
        productionIdField.setStyle("-fx-background-color: #f0f0f0;");

        Label machineIdLabel = new Label("Machine ID:");
        machineIdLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        machineIdField = new TextField();
        machineIdField.setPromptText("Machine ID");

        Label productIdLabel = new Label("Product ID:");
        productIdLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        productIdField = new TextField();
        productIdField.setPromptText("Product ID");

        Label dateLabel = new Label("Production Date:");
        dateLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        datePicker = new DatePicker();
        datePicker.setPromptText("Select production date");
        datePicker.setValue(LocalDate.now());

        Label shiftLabel = new Label("Shift:");
        shiftLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        shiftComboBox = new ComboBox<>();
        shiftComboBox.setEditable(true);
        shiftComboBox.setPromptText("Select or enter shift");
        shiftComboBox.setPrefWidth(200);

        Label unitsLabel = new Label("Units Produced:");
        unitsLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        unitsProducedField = new TextField();
        unitsProducedField.setPromptText("Units produced");

        inputGrid.add(productionIdLabel, 0, 0);
        inputGrid.add(productionIdField, 1, 0);
        inputGrid.add(machineIdLabel, 2, 0);
        inputGrid.add(machineIdField, 3, 0);
        inputGrid.add(productIdLabel, 0, 1);
        inputGrid.add(productIdField, 1, 1);
        inputGrid.add(dateLabel, 2, 1);
        inputGrid.add(datePicker, 3, 1);
        inputGrid.add(shiftLabel, 0, 2);
        inputGrid.add(shiftComboBox, 1, 2);
        inputGrid.add(unitsLabel, 2, 2);
        inputGrid.add(unitsProducedField, 3, 2);

        inputSection.getChildren().add(inputGrid);
        return inputSection;
    }

    private VBox createMaterialsSection() {
        VBox materialsSection = new VBox();
        materialsSection.setSpacing(10);
        materialsSection.setPadding(new Insets(10));
        materialsSection.setStyle("-fx-border-color: #cccccc; -fx-border-width: 1; -fx-border-radius: 5;");

        Label materialsLabel = new Label("Raw Materials Used in Production:");
        materialsLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        // Create materials table
        materialsTableView = new TableView<>();
        materialsTableView.setPrefHeight(150);
        materialsTableView.setItems(selectedMaterials);

        TableColumn<ProductionMaterial, Integer> matIdCol = new TableColumn<>("Material ID");
        matIdCol.setCellValueFactory(new PropertyValueFactory<>("materialID"));
        matIdCol.setPrefWidth(80);

        TableColumn<ProductionMaterial, String> matNameCol = new TableColumn<>("Material Name");
        matNameCol.setCellValueFactory(new PropertyValueFactory<>("materialName"));
        matNameCol.setPrefWidth(200);

        TableColumn<ProductionMaterial, BigDecimal> quantityCol = new TableColumn<>("Quantity Used");
        quantityCol.setCellValueFactory(new PropertyValueFactory<>("quantityUsed"));
        quantityCol.setPrefWidth(100);

        materialsTableView.getColumns().addAll(matIdCol, matNameCol, quantityCol);

        HBox materialsButtonBox = new HBox();
        materialsButtonBox.setSpacing(10);
        materialsButtonBox.setAlignment(Pos.CENTER);

        Button addMaterialBtn = new Button("Add Material");
        addMaterialBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 12px;");
        addMaterialBtn.setOnAction(e -> showAddMaterialDialog());

        Button removeMaterialBtn = new Button("Remove Selected");
        removeMaterialBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 12px;");
        removeMaterialBtn.setOnAction(e -> removeSelectedMaterial());

        Button clearMaterialsBtn = new Button("Clear All");
        clearMaterialsBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 12px;");
        clearMaterialsBtn.setOnAction(e -> selectedMaterials.clear());

        materialsButtonBox.getChildren().addAll(addMaterialBtn, removeMaterialBtn, clearMaterialsBtn);

        materialsSection.getChildren().addAll(materialsLabel, materialsTableView, materialsButtonBox);
        return materialsSection;
    }

    private void showAddMaterialDialog() {
        if (rawMaterialsDAO == null) {
            showAlert("Error", "Raw Materials DAO is not available. Cannot add materials.");
            return;
        }

        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Add Raw Material");

        VBox dialogBox = new VBox();
        dialogBox.setSpacing(15);
        dialogBox.setPadding(new Insets(20));
        dialogBox.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("Select Raw Material and Quantity");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // Material selection
        ComboBox<RawMaterials> materialComboBox = new ComboBox<>();
        materialComboBox.setPromptText("Select raw material");
        materialComboBox.setPrefWidth(300);

        // Load raw materials
        List<RawMaterials> rawMaterials = rawMaterialsDAO.getAllRawMaterials();
        for (RawMaterials material : rawMaterials) {
            materialComboBox.getItems().add(material);
        }

        materialComboBox.setCellFactory(lv -> new ListCell<RawMaterials>() {
            @Override
            protected void updateItem(RawMaterials item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName() + " (ID: " + item.getMaterialID() + 
                           ", Available: " + item.getQuantity() + ")");
                }
            }
        });

        materialComboBox.setButtonCell(new ListCell<RawMaterials>() {
            @Override
            protected void updateItem(RawMaterials item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getName() + " (Available: " + item.getQuantity() + ")");
                }
            }
        });

        TextField quantityField = new TextField();
        quantityField.setPromptText("Enter quantity to use");
        quantityField.setPrefWidth(200);

        Label availableLabel = new Label("Available Quantity: ");
        availableLabel.setStyle("-fx-font-size: 12px;");

        materialComboBox.setOnAction(e -> {
            RawMaterials selected = materialComboBox.getValue();
            if (selected != null) {
                availableLabel.setText("Available Quantity: " + selected.getQuantity());
            }
        });

        HBox buttonBox = new HBox();
        buttonBox.setSpacing(10);
        buttonBox.setAlignment(Pos.CENTER);

        Button addBtn = new Button("Add");
        addBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        addBtn.setOnAction(e -> {
            RawMaterials selectedMaterial = materialComboBox.getValue();
            String quantityText = quantityField.getText().trim();

            if (selectedMaterial == null) {
                showAlert("Error", "Please select a raw material.");
                return;
            }

            if (quantityText.isEmpty()) {
                showAlert("Error", "Please enter quantity to use.");
                return;
            }

            try {
                BigDecimal quantity = new BigDecimal(quantityText);
                if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
                    showAlert("Error", "Quantity must be positive.");
                    return;
                }

                if (quantity.compareTo(BigDecimal.valueOf(selectedMaterial.getQuantity())) > 0) {
                    showAlert("Error", "Quantity cannot exceed available amount (" + 
                             selectedMaterial.getQuantity() + ").");
                    return;
                }

                // Check if material already exists in list
                for (ProductionMaterial existing : selectedMaterials) {
                    if (existing.getMaterialID() == selectedMaterial.getMaterialID()) {
                        showAlert("Error", "This material is already added. Remove it first if you want to change the quantity.");
                        return;
                    }
                }

                ProductionMaterial prodMaterial = new ProductionMaterial(
                    selectedMaterial.getMaterialID(), quantity);
                prodMaterial.setMaterialName(selectedMaterial.getName());
                selectedMaterials.add(prodMaterial);

                dialog.close();
            } catch (NumberFormatException ex) {
                showAlert("Error", "Please enter a valid number for quantity.");
            }
        });

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");
        cancelBtn.setOnAction(e -> dialog.close());

        buttonBox.getChildren().addAll(addBtn, cancelBtn);

        dialogBox.getChildren().addAll(titleLabel, materialComboBox, availableLabel, quantityField, buttonBox);

        Scene dialogScene = new Scene(dialogBox, 400, 250);
        dialog.setScene(dialogScene);
        dialog.showAndWait();
    }

    private void removeSelectedMaterial() {
        ProductionMaterial selected = materialsTableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            selectedMaterials.remove(selected);
        } else {
            showAlert("Error", "Please select a material to remove.");
        }
    }

    private HBox createButtonSection() {
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button addBtn = new Button("Add Production");
        addBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        addBtn.setOnAction(e -> addProduction());

        Button updateBtn = new Button("Update Selected");
        updateBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        updateBtn.setOnAction(e -> updateProduction());

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        deleteBtn.setOnAction(e -> deleteProduction());

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        refreshBtn.setOnAction(e -> loadProductionsFromDatabase());

        Button clearBtn = new Button("Clear Fields");
        clearBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        clearBtn.setOnAction(e -> clearFields());

        Button validateBtn = new Button("Validate IDs");
        validateBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        validateBtn.setOnAction(e -> validateIds());

        buttonBox.getChildren().addAll(addBtn, updateBtn, deleteBtn, refreshBtn, clearBtn, validateBtn);
        return buttonBox;
    }

    private HBox createFilterSortSection() {
        HBox filterSortBox = new HBox();
        filterSortBox.setSpacing(15);
        filterSortBox.setAlignment(Pos.CENTER);
        filterSortBox.setPadding(new Insets(10, 0, 0, 0));

        Label startDateLabel = new Label("Start Date:");
        startDateLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        startDatePicker = new DatePicker();
        startDatePicker.setPromptText("Start date");
        startDatePicker.setPrefWidth(130);

        Label endDateLabel = new Label("End Date:");
        endDateLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        endDatePicker = new DatePicker();
        endDatePicker.setPromptText("End date");
        endDatePicker.setPrefWidth(130);

        Button filterByDateBtn = new Button("Filter by Date Range");
        filterByDateBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        filterByDateBtn.setOnAction(e -> filterByDateRange());

        Button sortByDateBtn = new Button("Sort by Date");
        sortByDateBtn.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        sortByDateBtn.setOnAction(e -> sortByDate());

        Button sortByUnitsBtn = new Button("Sort by Units");
        sortByUnitsBtn.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        sortByUnitsBtn.setOnAction(e -> sortByUnits());

        Button showAllBtn = new Button("Show All");
        showAllBtn.setStyle("-fx-background-color: #16a085; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        showAllBtn.setOnAction(e -> showAll());

        filterSortBox.getChildren().addAll(startDateLabel, startDatePicker, endDateLabel, endDatePicker, 
                filterByDateBtn, new Separator(), sortByDateBtn, sortByUnitsBtn, showAllBtn);
        return filterSortBox;
    }

    private TableView<Production> createTable() {
        TableView<Production> table = new TableView<>();
        table.setPrefHeight(400);
        table.setMinHeight(300);

        TableColumn<Production, Integer> idCol = new TableColumn<>("Production ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("productionID"));
        idCol.setPrefWidth(100);

        TableColumn<Production, Integer> machineIdCol = new TableColumn<>("Machine ID");
        machineIdCol.setCellValueFactory(new PropertyValueFactory<>("machineID"));
        machineIdCol.setPrefWidth(90);

        TableColumn<Production, String> machineNameCol = new TableColumn<>("Machine Name");
        machineNameCol.setCellValueFactory(cellData -> {
            Production production = cellData.getValue();
            String machineName = productionDAO.getMachineName(production.getMachineID());
            return new javafx.beans.property.SimpleStringProperty(machineName != null ? machineName : "Unknown");
        });
        machineNameCol.setPrefWidth(150);

        TableColumn<Production, Integer> productIdCol = new TableColumn<>("Product ID");
        productIdCol.setCellValueFactory(new PropertyValueFactory<>("productID"));
        productIdCol.setPrefWidth(90);

        TableColumn<Production, String> productNameCol = new TableColumn<>("Product Name");
        productNameCol.setCellValueFactory(cellData -> {
            Production production = cellData.getValue();
            String productName = productionDAO.getProductName(production.getProductID());
            return new javafx.beans.property.SimpleStringProperty(productName != null ? productName : "Unknown");
        });
        productNameCol.setPrefWidth(150);

        TableColumn<Production, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateCol.setPrefWidth(100);

        TableColumn<Production, String> shiftCol = new TableColumn<>("Shift");
        shiftCol.setCellValueFactory(new PropertyValueFactory<>("shift"));
        shiftCol.setPrefWidth(80);

        TableColumn<Production, Integer> unitsCol = new TableColumn<>("Units Produced");
        unitsCol.setCellValueFactory(new PropertyValueFactory<>("unitsProduced"));
        unitsCol.setPrefWidth(120);

        table.getColumns().addAll(idCol, machineIdCol, machineNameCol, productIdCol, productNameCol, dateCol, shiftCol, unitsCol);
        table.setItems(productions);

        table.setOnMouseClicked(e -> {
            Production selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                populateFields(selected);
                loadProductionMaterials(selected.getProductionID());
            }
        });

        return table;
    }

    private void loadProductionMaterials(int productionID) {
        selectedMaterials.clear();
        List<ProductionMaterial> materials = productionDAO.getProductionMaterials(productionID);
        selectedMaterials.addAll(materials);
    }

    private void populateComboBoxes() {
        shiftComboBox.getItems().addAll("Day", "Morning", "Evening", "Night", "Overtime");
        shiftComboBox.setValue("Day");
    }

    private void addProduction() {
        try {
            String machineIdText = machineIdField.getText().trim();
            String productIdText = productIdField.getText().trim();
            LocalDate date = datePicker.getValue();
            String shift = shiftComboBox.getValue();
            String unitsText = unitsProducedField.getText().trim();

            if (machineIdText.equals("") || productIdText.equals("") || date == null || 
                shift == null || shift.trim().equals("") || unitsText.equals("")) {
                showAlert("Error", "All fields are required!");
                return;
            }

            int machineID = Integer.parseInt(machineIdText);
            int productID = Integer.parseInt(productIdText);
            int unitsProduced = Integer.parseInt(unitsText);

            if (!productionDAO.machineExists(machineID)) {
                showAlert("Error", "Machine ID " + machineID + " does not exist in the system. Please enter a valid machine ID.");
                return;
            }

            if (!productionDAO.productExists(productID)) {
                showAlert("Error", "Product ID " + productID + " does not exist in the system. Please enter a valid product ID.");
                return;
            }

            if (unitsProduced < 0) {
                showAlert("Error", "Units produced cannot be negative!");
                return;
            }

            Production newProduction = new Production(machineID, productID, date, shift.trim(), unitsProduced);

            // Check if we have materials selected and raw materials DAO is available
            if (rawMaterialsDAO != null && !selectedMaterials.isEmpty()) {
                List<ProductionMaterial> materials = new ArrayList<>(selectedMaterials);
                
                if (productionDAO.addProductionWithMaterials(newProduction, materials)) {
                    // Update inventory if InventoryDAO is available
                    if (inventoryDAO != null) {
                        updateInventoryAfterProduction(productID, unitsProduced);
                    }
                    
                    showAlert("Success", "Production record added successfully with materials!\n" +
                             "Production ID: " + newProduction.getProductionID() + "\n" +
                             "Materials consumed: " + materials.size() + " different types" +
                             (inventoryDAO != null ? "\nInventory updated with " + unitsProduced + " units." : ""));
                    loadProductionsFromDatabase();
                    clearFields();
                } else {
                    showAlert("Error", "Failed to add production record! Check if sufficient raw materials are available.");
                }
            } else {
                // Use original method if no materials or DAO not available
                if (productionDAO.addProduction(newProduction)) {
                    if (inventoryDAO != null) {
                        updateInventoryAfterProduction(productID, unitsProduced);
                    }
                    
                    showAlert("Success", "Production record added successfully!" + 
                             (inventoryDAO != null ? " Inventory updated with " + unitsProduced + " units." : ""));
                    loadProductionsFromDatabase();
                    clearFields();
                } else {
                    showAlert("Error", "Failed to add production record!");
                }
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter valid numbers for Machine ID, Product ID, and Units Produced!");
        } catch (Exception e) {
            showAlert("Error", e.getMessage());
        }
    }

    private void updateInventoryAfterProduction(int productID, int unitsProduced) {
        try {
            if (inventoryDAO.inventoryExistsForProduct(productID)) {
                Inventory inventory = inventoryDAO.getInventoryByProductID(productID);
                if (inventory != null) {
                    inventoryDAO.addStock(inventory.getInventoryID(), unitsProduced);
                }
            } else {
                Inventory newInventory = new Inventory(productID, unitsProduced);
                inventoryDAO.addInventory(newInventory);
            }
        } catch (Exception e) {
            // Log error but don't fail the production
        }
    }

    private void updateProduction() {
        Production selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select a production record to update!");
            return;
        }

        try {
            String machineIdText = machineIdField.getText().trim();
            String productIdText = productIdField.getText().trim();
            LocalDate date = datePicker.getValue();
            String shift = shiftComboBox.getValue();
            String unitsText = unitsProducedField.getText().trim();

            if (machineIdText.equals("") || productIdText.equals("") || date == null || 
                shift == null || shift.trim().equals("") || unitsText.equals("")) {
                showAlert("Error", "All fields are required!");
                return;
            }

            int machineID = Integer.parseInt(machineIdText);
            int productID = Integer.parseInt(productIdText);
            int unitsProduced = Integer.parseInt(unitsText);

            if (!productionDAO.machineExists(machineID)) {
                showAlert("Error", "Machine ID " + machineID + " does not exist in the system. Please enter a valid machine ID.");
                return;
            }

            if (!productionDAO.productExists(productID)) {
                showAlert("Error", "Product ID " + productID + " does not exist in the system. Please enter a valid product ID.");
                return;
            }

            if (unitsProduced < 0) {
                showAlert("Error", "Units produced cannot be negative!");
                return;
            }

            selected.setMachineID(machineID);
            selected.setProductID(productID);
            selected.setDate(date);
            selected.setShift(shift.trim());
            selected.setUnitsProduced(unitsProduced);

            if (productionDAO.updateProduction(selected)) {
                showAlert("Success", "Production record updated successfully!");
                loadProductionsFromDatabase();
                clearFields();
            } else {
                showAlert("Error", "Failed to update production record!");
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter valid numbers for Machine ID, Product ID, and Units Produced!");
        } catch (Exception e) {
            showAlert("Error", e.getMessage());
        }
    }

    private void deleteProduction() {
        Production selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select a production record to delete!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setContentText("Are you sure you want to delete Production ID " + selected.getProductionID() + "?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (productionDAO.deleteProduction(selected.getProductionID())) {
                showAlert("Success", "Production record deleted successfully!");
                loadProductionsFromDatabase();
                clearFields();
            } else {
                showAlert("Error", "Failed to delete production record!");
            }
        }
    }

    private void validateIds() {
        String machineIdText = machineIdField.getText().trim();
        String productIdText = productIdField.getText().trim();

        if (machineIdText.equals("") && productIdText.equals("")) {
            showAlert("Information", "Please enter Machine ID and/or Product ID to validate.");
            return;
        }

        StringBuilder result = new StringBuilder("Validation Results:\n\n");

        if (!machineIdText.equals("")) {
            try {
                int machineID = Integer.parseInt(machineIdText);
                if (productionDAO.machineExists(machineID)) {
                    String machineName = productionDAO.getMachineName(machineID);
                    result.append("✓ Machine ID ").append(machineID).append(" is valid\n");
                    result.append("  Machine Name: ").append(machineName != null ? machineName : "Unknown").append("\n\n");
                } else {
                    result.append("✗ Machine ID ").append(machineID).append(" does NOT exist\n\n");
                }
            } catch (NumberFormatException e) {
                result.append("✗ Invalid Machine ID format\n\n");
            }
        }

        if (!productIdText.equals("")) {
            try {
                int productID = Integer.parseInt(productIdText);
                if (productionDAO.productExists(productID)) {
                    String productName = productionDAO.getProductName(productID);
                    result.append("✓ Product ID ").append(productID).append(" is valid\n");
                    result.append("  Product Name: ").append(productName != null ? productName : "Unknown").append("\n");
                } else {
                    result.append("✗ Product ID ").append(productID).append(" does NOT exist\n");
                }
            } catch (NumberFormatException e) {
                result.append("✗ Invalid Product ID format\n");
            }
        }

        showAlert("ID Validation", result.toString());
    }

    private void filterByDateRange() {
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();

        if (startDate == null || endDate == null) {
            showAlert("Error", "Please select both start and end dates!");
            return;
        }

        if (startDate.isAfter(endDate)) {
            showAlert("Error", "Start date cannot be after end date!");
            return;
        }

        ObservableList<Production> filteredProductions = FXCollections.observableArrayList();
        for (Production production : productions) {
            LocalDate prodDate = production.getDate();
            if (prodDate != null && 
                (prodDate.isEqual(startDate) || prodDate.isAfter(startDate)) &&
                (prodDate.isEqual(endDate) || prodDate.isBefore(endDate))) {
                filteredProductions.add(production);
            }
        }

        tableView.setItems(filteredProductions);
        
        if (filteredProductions.isEmpty()) {
            showAlert("Information", "No production records found for the selected date range.");
        }
    }

    private void sortByDate() {
        ObservableList<Production> sortedProductions = FXCollections.observableArrayList(productions);
        sortedProductions.sort((a, b) -> a.getDate().compareTo(b.getDate()));
        tableView.setItems(sortedProductions);
    }

    private void sortByUnits() {
        ObservableList<Production> sortedProductions = FXCollections.observableArrayList(productions);
        sortedProductions.sort((a, b) -> Integer.compare(b.getUnitsProduced(), a.getUnitsProduced()));
        tableView.setItems(sortedProductions);
    }

    private void showAll() {
        searchField.clear();
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        tableView.setItems(productions);
    }

    private void searchProductions(String searchText) {
        if (searchText == null || searchText.trim().equals("")) {
            tableView.setItems(productions);
            return;
        }

        ObservableList<Production> filteredProductions = FXCollections.observableArrayList();
        for (Production production : productions) {
            if (String.valueOf(production.getMachineID()).contains(searchText) ||
                String.valueOf(production.getProductID()).contains(searchText) ||
                production.getShift().toLowerCase().contains(searchText.toLowerCase()) ||
                String.valueOf(production.getProductionID()).contains(searchText)) {
                filteredProductions.add(production);
            }
        }
        tableView.setItems(filteredProductions);
    }

    private void loadProductionsFromDatabase() {
        productions.clear();
        productions.addAll(productionDAO.getAllProductions());
        tableView.setItems(productions);
    }

    private void populateFields(Production production) {
        productionIdField.setText(String.valueOf(production.getProductionID()));
        machineIdField.setText(String.valueOf(production.getMachineID()));
        productIdField.setText(String.valueOf(production.getProductID()));
        datePicker.setValue(production.getDate());
        shiftComboBox.setValue(production.getShift());
        unitsProducedField.setText(String.valueOf(production.getUnitsProduced()));
    }

    private void clearFields() {
        productionIdField.clear();
        machineIdField.clear();
        productIdField.clear();
        datePicker.setValue(LocalDate.now());
        shiftComboBox.setValue("Day");
        unitsProducedField.clear();
        selectedMaterials.clear();
        tableView.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public ObservableList<Production> getProductions() {
        return productions;
    }

    public Production getSelectedProduction() {
        return tableView.getSelectionModel().getSelectedItem();
    }
}