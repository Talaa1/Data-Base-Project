import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class RawMaterialsGUI extends VBox {

   
    private final ObservableList<RawMaterials> materialsList = FXCollections.observableArrayList();
    private final TableView<RawMaterials> tableView = new TableView<>();

  
    private final TextField nameField = new TextField();
    private final TextField supplierIdField = new TextField();
    private final TextField quantityField = new TextField();
    private final TextField costField = new TextField();
    private final DatePicker dateReceivedPicker = new DatePicker();
    private final TextField searchField = new TextField();

  
    private final TextField consumeQuantityField = new TextField();
    private final TextField addQuantityField = new TextField();


    private final Label totalMaterialsLabel = new Label("📦 Total Materials: 0");
    private final Label totalValueLabel = new Label("💰 Total Value: $0.00");

    private final RawMaterialsDAO rawMaterialsDAO;


    public RawMaterialsGUI(RawMaterialsDAO rawMaterialsDAO) {
        this.rawMaterialsDAO = rawMaterialsDAO;
        setupGUI();
        loadMaterialsFromDatabase();
        updateStatistics();
    }

    private void setupGUI() {

        this.setSpacing(20);
        this.setPadding(new Insets(20));
        Label titleLabel = new Label("Raw Materials Management");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        HBox searchBox = createSearchSection();

        GridPane inputForm = createInputForm();

        HBox buttonBox = createButtonSection();

        HBox managementBox = createManagementSection();

        HBox statsBox = createStatisticsSection();

        createTable();


        this.getChildren().addAll(titleLabel, searchBox, inputForm, buttonBox, 
                                 managementBox, statsBox, tableView);
        VBox.setVgrow(tableView, Priority.ALWAYS);

        setupEventHandlers();
    }

    private HBox createSearchSection() {
        HBox searchBox = new HBox();
        searchBox.setSpacing(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        Label searchLabel = new Label("Search:");
        searchLabel.setStyle("-fx-font-weight: bold;");

        searchField.setPromptText("Search by material name...");
        searchField.setPrefWidth(200);

        Button clearBtn = new Button("Clear");
        clearBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");
        clearBtn.setOnAction(e -> {
            searchField.clear();
            loadMaterialsFromDatabase();
        });

        Button showAllBtn = new Button("Show All");
        showAllBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        showAllBtn.setOnAction(e -> loadMaterialsFromDatabase());

        searchBox.getChildren().addAll(searchLabel, searchField, clearBtn, showAllBtn);
        return searchBox;
    }

    private GridPane createInputForm() {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setAlignment(Pos.CENTER);

        Label nameLabel = new Label("Material Name:");
        nameLabel.setStyle("-fx-font-weight: bold;");
        nameField.setPromptText("Enter material name");

        Label supplierLabel = new Label("Supplier ID:");
        supplierLabel.setStyle("-fx-font-weight: bold;");
        supplierIdField.setPromptText("Enter supplier ID");

        Label quantityLabel = new Label("Quantity:");
        quantityLabel.setStyle("-fx-font-weight: bold;");
        quantityField.setPromptText("Enter quantity");

        Label costLabel = new Label("Unit Price:");
        costLabel.setStyle("-fx-font-weight: bold;");
        costField.setPromptText("Enter price per unit");

        Label dateLabel = new Label("Date Received:");
        dateLabel.setStyle("-fx-font-weight: bold;");
        dateReceivedPicker.setValue(LocalDate.now());

        grid.add(nameLabel, 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(supplierLabel, 2, 0);
        grid.add(supplierIdField, 3, 0);

        grid.add(quantityLabel, 0, 1);
        grid.add(quantityField, 1, 1);
        grid.add(costLabel, 2, 1);
        grid.add(costField, 3, 1);

        grid.add(dateLabel, 0, 2);
        grid.add(dateReceivedPicker, 1, 2);

        return grid;
    }

    private HBox createButtonSection() {
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button addBtn = new Button("Add Material");
        addBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-padding: 10px;");
        addBtn.setOnAction(e -> addRawMaterial());

        Button updateBtn = new Button("Update Selected");
        updateBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-padding: 10px;");
        updateBtn.setOnAction(e -> updateRawMaterial());

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-padding: 10px;");
        deleteBtn.setOnAction(e -> deleteRawMaterial());

        Button clearBtn = new Button("Clear All Fields");
        clearBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-padding: 10px;");
        clearBtn.setOnAction(e -> clearForm());

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 10px;");
        refreshBtn.setOnAction(e -> {
            loadMaterialsFromDatabase();
            updateStatistics();
        });

        buttonBox.getChildren().addAll(addBtn, updateBtn, deleteBtn, clearBtn, refreshBtn);
        return buttonBox;
    }

    private HBox createManagementSection() {
        HBox managementBox = new HBox();
        managementBox.setSpacing(15);
        managementBox.setAlignment(Pos.CENTER);
        managementBox.setPadding(new Insets(10));
        managementBox.setStyle("-fx-background-color: #ecf0f1; -fx-border-radius: 8px;");

        Label managementLabel = new Label("Stock Management:");
        managementLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        consumeQuantityField.setPromptText("Consume quantity");
        consumeQuantityField.setPrefWidth(120);

        Button consumeBtn = new Button("Consume Material");
        consumeBtn.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white;");
        consumeBtn.setOnAction(e -> consumeMaterial());

        addQuantityField.setPromptText("Add quantity");
        addQuantityField.setPrefWidth(120);

        Button addStockBtn = new Button("Add Stock");
        addStockBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
        addStockBtn.setOnAction(e -> addMaterialStock());

        managementBox.getChildren().addAll(managementLabel, 
                                         consumeQuantityField, consumeBtn,
                                         new Separator(), 
                                         addQuantityField, addStockBtn);
        return managementBox;
    }

    private HBox createStatisticsSection() {
        HBox statsBox = new HBox();
        statsBox.setSpacing(30);
        statsBox.setAlignment(Pos.CENTER);
        statsBox.setPadding(new Insets(10));
        statsBox.setStyle("-fx-background-color: #f8f9fa; -fx-border-radius: 8px;");

        totalMaterialsLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        totalValueLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #27ae60;");

        statsBox.getChildren().addAll(totalMaterialsLabel, totalValueLabel);
        return statsBox;
    }

    private void createTable() {
        TableColumn<RawMaterials, Integer> idCol = new TableColumn<>("Material ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("materialID"));
        idCol.setPrefWidth(80);

        TableColumn<RawMaterials, String> nameCol = new TableColumn<>("Material Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(150);

        TableColumn<RawMaterials, Integer> supplierIdCol = new TableColumn<>("Supplier ID");
        supplierIdCol.setCellValueFactory(new PropertyValueFactory<>("supplierID"));
        supplierIdCol.setPrefWidth(80);

        TableColumn<RawMaterials, Integer> quantityCol = new TableColumn<>("Quantity");
        quantityCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        quantityCol.setPrefWidth(80);

        TableColumn<RawMaterials, String> unitCostCol = new TableColumn<>("Unit Price");
        unitCostCol.setCellValueFactory(cellData -> {
            BigDecimal unitCost = cellData.getValue().getUnitCost();
            return new javafx.beans.property.SimpleStringProperty("$" + unitCost.toString());
        });
        unitCostCol.setPrefWidth(90);

        TableColumn<RawMaterials, String> costCol = new TableColumn<>("Total Cost");
        costCol.setCellValueFactory(cellData -> {
            BigDecimal cost = cellData.getValue().getCost();
            return new javafx.beans.property.SimpleStringProperty("$" + cost.toString());
        });
        costCol.setPrefWidth(90);

        TableColumn<RawMaterials, LocalDate> dateCol = new TableColumn<>("Date Received");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("dateReceived"));
        dateCol.setPrefWidth(120);

        tableView.getColumns().addAll(idCol, nameCol, supplierIdCol, quantityCol, unitCostCol, costCol, dateCol);
        tableView.setItems(materialsList);

        tableView.setOnMouseClicked(e -> {
            RawMaterials selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                fillFormWithSelectedItem(selected);
            }
        });
    }

    private void setupEventHandlers() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            searchMaterials(newValue);
        });
    }

    private void loadMaterialsFromDatabase() {
        try {
            materialsList.clear();
            List<RawMaterials> materialsFromDB = rawMaterialsDAO.getAllRawMaterialsWithSupplierDetails();
            materialsList.addAll(materialsFromDB);
            updateStatistics();
            System.out.println("Loaded " + materialsFromDB.size() + " raw materials from database");
        } catch (Exception e) {
            showAlert("Error", "Failed to load raw materials: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void addRawMaterial() {
        try {
            String name = nameField.getText().trim();
            String supplierIdText = supplierIdField.getText().trim();
            String quantityText = quantityField.getText().trim();
            String unitPriceText = costField.getText().trim();
            LocalDate dateReceived = dateReceivedPicker.getValue();

            if (name.isEmpty() || supplierIdText.isEmpty() || quantityText.isEmpty() || unitPriceText.isEmpty() || dateReceived == null) {
                showAlert("Error", "Please fill in all fields!");
                return;
            }

            int supplierId = Integer.parseInt(supplierIdText);
            int quantity = Integer.parseInt(quantityText);
            BigDecimal unitPrice = new BigDecimal(unitPriceText);

            if (quantity < 0) {
                showAlert("Error", "Quantity cannot be negative!");
                return;
            }

            if (unitPrice.compareTo(BigDecimal.ZERO) < 0) {
                showAlert("Error", "Unit price cannot be negative!");
                return;
            }

            BigDecimal totalCost = unitPrice.multiply(BigDecimal.valueOf(quantity));

            RawMaterials newMaterial = new RawMaterials(name, supplierId, quantity, totalCost, dateReceived);

            if (rawMaterialsDAO.addRawMaterial(newMaterial)) {
                loadMaterialsFromDatabase();
                clearForm();
                showAlert("Success", "Raw material added successfully!\n" +
                         "Material ID: " + newMaterial.getMaterialID() + "\n" +
                         "Unit Price: $" + unitPrice + "\n" +
                         "Total Cost: $" + totalCost);
            } else {
                showAlert("Error", "Failed to add raw material to database!");
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter valid numbers for Supplier ID, Quantity, and Unit Price!");
        } catch (Exception e) {
            showAlert("Error", "Error adding raw material: " + e.getMessage());
        }
    }

    private void updateRawMaterial() {
        RawMaterials selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select a raw material to update!");
            return;
        }

        try {
            String name = nameField.getText().trim();
            String supplierIdText = supplierIdField.getText().trim();
            String quantityText = quantityField.getText().trim();
            String unitPriceText = costField.getText().trim();
            LocalDate dateReceived = dateReceivedPicker.getValue();

            if (name.isEmpty() || supplierIdText.isEmpty() || quantityText.isEmpty() || unitPriceText.isEmpty() || dateReceived == null) {
                showAlert("Error", "Please fill in all fields!");
                return;
            }

            int supplierId = Integer.parseInt(supplierIdText);
            int quantity = Integer.parseInt(quantityText);
            BigDecimal unitPrice = new BigDecimal(unitPriceText);

            if (quantity < 0) {
                showAlert("Error", "Quantity cannot be negative!");
                return;
            }

            if (unitPrice.compareTo(BigDecimal.ZERO) < 0) {
                showAlert("Error", "Unit price cannot be negative!");
                return;
            }

            BigDecimal totalCost = unitPrice.multiply(BigDecimal.valueOf(quantity));

            RawMaterials updatedMaterial = new RawMaterials(selected.getMaterialID(), name, supplierId, quantity, totalCost, dateReceived);

            if (rawMaterialsDAO.updateRawMaterial(updatedMaterial)) {
                loadMaterialsFromDatabase();
                clearForm();
                showAlert("Success", "Raw material updated successfully!\n" +
                         "Unit Price: $" + unitPrice + "\n" +
                         "Total Cost: $" + totalCost);
            } else {
                showAlert("Error", "Failed to update raw material in database!");
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter valid numbers for Supplier ID, Quantity, and Unit Price!");
        } catch (Exception e) {
            showAlert("Error", "Error updating raw material: " + e.getMessage());
        }
    }

    private void deleteRawMaterial() {
        RawMaterials selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select a raw material to delete!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setContentText("Are you sure you want to delete raw material: " + selected.getName() + "?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (rawMaterialsDAO.deleteRawMaterial(selected.getMaterialID())) {
                loadMaterialsFromDatabase();
                clearForm();
                showAlert("Success", "Raw material deleted successfully!");
            } else {
                showAlert("Error", "Failed to delete raw material from database!");
            }
        }
    }

    private void consumeMaterial() {
        RawMaterials selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select a raw material to consume!");
            return;
        }

        try {
            String consumeText = consumeQuantityField.getText().trim();
            if (consumeText.isEmpty()) {
                showAlert("Error", "Please enter quantity to consume!");
                return;
            }

            int consumeQuantity = Integer.parseInt(consumeText);
            if (consumeQuantity <= 0) {
                showAlert("Error", "Consume quantity must be positive!");
                return;
            }

            if (consumeQuantity > selected.getQuantity()) {
                showAlert("Error", "Cannot consume more than available! Available: " + selected.getQuantity());
                return;
            }

            BigDecimal unitCost = selected.getUnitCost();
            BigDecimal totalCostImpact = unitCost.multiply(BigDecimal.valueOf(consumeQuantity));
            
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Confirm Material Consumption");
            confirm.setHeaderText("Consume " + consumeQuantity + " units of " + selected.getName() + "?");
            confirm.setContentText("This will reduce inventory value by $" + totalCostImpact.toString());

            Optional<ButtonType> result = confirm.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                if (rawMaterialsDAO.consumeMaterial(selected.getMaterialID(), consumeQuantity)) {
                    loadMaterialsFromDatabase();
                    consumeQuantityField.clear();
                    showAlert("Success", "Material consumed successfully!\n" +
                             "Consumed: " + consumeQuantity + " units\n" +
                             "Value reduced by: $" + totalCostImpact.toString());
                } else {
                    showAlert("Error", "Failed to consume material!");
                }
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid number!");
        } catch (Exception e) {
            showAlert("Error", "Error consuming material: " + e.getMessage());
        }
    }

    private void addMaterialStock() {
        RawMaterials selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select a raw material to add stock!");
            return;
        }

        try {
            String addText = addQuantityField.getText().trim();
            if (addText.isEmpty()) {
                showAlert("Error", "Please enter quantity to add!");
                return;
            }

            int addQuantity = Integer.parseInt(addText);
            if (addQuantity <= 0) {
                showAlert("Error", "Add quantity must be positive!");
                return;
            }

            if (rawMaterialsDAO.addMaterialQuantity(selected.getMaterialID(), addQuantity)) {
                loadMaterialsFromDatabase();
                addQuantityField.clear();
                showAlert("Success", "Stock added successfully! Added " + addQuantity + " units.");
            } else {
                showAlert("Error", "Failed to add stock!");
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid number!");
        } catch (Exception e) {
            showAlert("Error", "Error adding stock: " + e.getMessage());
        }
    }

    private void searchMaterials(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            loadMaterialsFromDatabase();
            return;
        }

        try {
            List<RawMaterials> searchResults = rawMaterialsDAO.searchRawMaterialsByName(searchText);
            materialsList.clear();
            materialsList.addAll(searchResults);
            updateStatistics();
        } catch (Exception e) {
            showAlert("Error", "Error searching raw materials: " + e.getMessage());
        }
    }

    private void updateStatistics() {
        try {
            int totalMaterials = materialsList.size();
            totalMaterialsLabel.setText("📦 Total Materials: " + totalMaterials);

            if (totalMaterials > 0) {
                BigDecimal totalValue = BigDecimal.ZERO;
                for (RawMaterials material : materialsList) {
                    totalValue = totalValue.add(material.getCost());
                }
                totalValueLabel.setText("💰 Total Value: $" + totalValue.toString());
            } else {
                totalValueLabel.setText("💰 Total Value: $0.00");
            }

        } catch (Exception e) {
            System.err.println("Error updating statistics: " + e.getMessage());
        }
    }

    private void fillFormWithSelectedItem(RawMaterials material) {
        nameField.setText(material.getName());
        supplierIdField.setText(String.valueOf(material.getSupplierID()));
        quantityField.setText(String.valueOf(material.getQuantity()));
        costField.setText(material.getUnitCost().toString());
        dateReceivedPicker.setValue(material.getDateReceived());
    }

    private void clearForm() {
        nameField.clear();
        supplierIdField.clear();
        quantityField.clear();
        costField.clear();
        dateReceivedPicker.setValue(LocalDate.now());
        consumeQuantityField.clear();
        addQuantityField.clear();
        tableView.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public ObservableList<RawMaterials> getMaterialsList() {
        return materialsList;
    }

    public RawMaterials getSelectedMaterial() {
        return tableView.getSelectionModel().getSelectedItem();
    }

    public int getMaterialsCount() {
        return materialsList.size();
    }

    public static void openFromMain() {
        Platform.runLater(() -> {
            Stage stage = new Stage();
            RawMaterialsGUI rawMaterialsGUI = new RawMaterialsGUI(null);
            stage.setScene(new Scene(rawMaterialsGUI, 1400, 900));
            stage.setTitle("Raw Materials Management");
            stage.show();
        });
    }
}