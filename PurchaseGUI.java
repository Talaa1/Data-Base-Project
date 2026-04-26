import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

public class PurchaseGUI extends VBox {

    private ObservableList<Purchase> purchases;
    private TableView<Purchase> tableView;
    private PurchaseDAO purchaseDAO;
    private RawMaterialsDAO rawMaterialsDAO;

    private TextField purchaseIdField;
    private TextField supplierIdField;
    private DatePicker purchaseDatePicker;
    private TextField totalAmountField; 
    private ComboBox<RawMaterials> rawMaterialComboBox;
    private TextField quantityField;
    private TextField unitPriceField;
    private TextField searchField;
    private DatePicker filterDatePicker;

    private final VBox chartContainer = new VBox();
    private final PieChart pieChart = new PieChart();

    public PurchaseGUI(PurchaseDAO purchaseDAO) {
        this.purchaseDAO = purchaseDAO;
        this.rawMaterialsDAO = new RawMaterialsDAO(purchaseDAO.connection); // Assuming connection is accessible
        this.purchases = FXCollections.observableArrayList();

        setupGUI();
        loadPurchasesFromDatabase();
        loadRawMaterialsComboBox();
    }

    public PurchaseGUI(PurchaseDAO purchaseDAO, RawMaterialsDAO rawMaterialsDAO) {
        this.purchaseDAO = purchaseDAO;
        this.rawMaterialsDAO = rawMaterialsDAO;
        this.purchases = FXCollections.observableArrayList();

        setupGUI();
        loadPurchasesFromDatabase();
        loadRawMaterialsComboBox();
    }

    private void setupGUI() {
        this.setSpacing(15);
        this.setPadding(new Insets(20));
        this.setAlignment(Pos.TOP_CENTER);
        this.setFillWidth(true);

        Label titleLabel = new Label("Raw Materials Purchase Management");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        HBox searchBox = createSearchSection();

        VBox inputSection = createInputSection();

        HBox buttonSection = createButtonSection();

        HBox filterSortSection = createFilterSortSection();

        tableView = createTable();

        setupChart();

        this.getChildren().addAll(titleLabel, searchBox, inputSection, buttonSection, filterSortSection, tableView,
                chartContainer);

        VBox.setVgrow(tableView, Priority.ALWAYS);
        VBox.setVgrow(chartContainer, Priority.NEVER);
    }

    private HBox createSearchSection() {
        HBox searchBox = new HBox();
        searchBox.setSpacing(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        Label searchLabel = new Label("Search:");
        searchLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        searchField = new TextField();
        searchField.setPromptText("Search by supplier ID or raw material name...");
        searchField.setPrefWidth(250);

        Button clearSearchBtn = new Button("Clear");
        clearSearchBtn.setStyle(
                "-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        clearSearchBtn.setOnAction(e -> {
            searchField.clear();
            tableView.setItems(purchases);
        });

        searchField.textProperty().addListener((obs, oldText, newText) -> {
            searchPurchases(newText);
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

        Label purchaseIdLabel = new Label("Purchase ID:");
        purchaseIdLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        purchaseIdField = new TextField();
        purchaseIdField.setPromptText("Auto-generated");
        purchaseIdField.setEditable(false);
        purchaseIdField.setStyle("-fx-background-color: #f0f0f0;");

        Label supplierIdLabel = new Label("Supplier ID:");
        supplierIdLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        supplierIdField = new TextField();
        supplierIdField.setPromptText("Supplier ID");

        Label dateLabel = new Label("Purchase Date:");
        dateLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        purchaseDatePicker = new DatePicker();
        purchaseDatePicker.setPromptText("Select purchase date");
        purchaseDatePicker.setValue(LocalDate.now());

        Label rawMaterialLabel = new Label("Raw Material:");
        rawMaterialLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        rawMaterialComboBox = new ComboBox<>();
        rawMaterialComboBox.setPromptText("Select raw material");
        rawMaterialComboBox.setPrefWidth(200);

        Label quantityLabel = new Label("Quantity:");
        quantityLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        quantityField = new TextField();
        quantityField.setPromptText("Quantity to purchase");

        Label unitPriceLabel = new Label("Unit Price:");
        unitPriceLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        unitPriceField = new TextField();
        unitPriceField.setPromptText("Unit price");

        Label totalAmountLabel = new Label("Total Amount:");
        totalAmountLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        totalAmountField = new TextField();
        totalAmountField.setPromptText("Auto-calculated");
        totalAmountField.setEditable(false);
        totalAmountField.setStyle("-fx-background-color: #f0f0f0;");

        // Add listeners to auto-calculate total amount
        quantityField.textProperty().addListener((obs, oldVal, newVal) -> calculateTotalAmount());
        unitPriceField.textProperty().addListener((obs, oldVal, newVal) -> calculateTotalAmount());

        inputGrid.add(purchaseIdLabel, 0, 0);
        inputGrid.add(purchaseIdField, 1, 0);
        inputGrid.add(supplierIdLabel, 2, 0);
        inputGrid.add(supplierIdField, 3, 0);
        inputGrid.add(dateLabel, 0, 1);
        inputGrid.add(purchaseDatePicker, 1, 1);
        inputGrid.add(rawMaterialLabel, 2, 1);
        inputGrid.add(rawMaterialComboBox, 3, 1);
        inputGrid.add(quantityLabel, 0, 2);
        inputGrid.add(quantityField, 1, 2);
        inputGrid.add(unitPriceLabel, 2, 2);
        inputGrid.add(unitPriceField, 3, 2);
        inputGrid.add(totalAmountLabel, 0, 3);
        inputGrid.add(totalAmountField, 1, 3);

        inputSection.getChildren().add(inputGrid);
        return inputSection;
    }

    private void calculateTotalAmount() {
        try {
            String quantityText = quantityField.getText().trim();
            String unitPriceText = unitPriceField.getText().trim();

            if (!quantityText.isEmpty() && !unitPriceText.isEmpty()) {
                int quantity = Integer.parseInt(quantityText);
                BigDecimal unitPrice = new BigDecimal(unitPriceText);
                BigDecimal totalAmount = unitPrice.multiply(new BigDecimal(quantity));
                totalAmountField.setText(totalAmount.toPlainString());
            } else {
                totalAmountField.clear();
            }
        } catch (NumberFormatException e) {
            totalAmountField.setText("Invalid input");
        }
    }

    private void loadRawMaterialsComboBox() {
        try {
            List<RawMaterials> rawMaterials = rawMaterialsDAO.getAllRawMaterials();
            rawMaterialComboBox.setItems(FXCollections.observableArrayList(rawMaterials));
            
            // Custom cell factory to display material name and ID
            rawMaterialComboBox.setCellFactory(param -> new ListCell<RawMaterials>() {
                @Override
                protected void updateItem(RawMaterials item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item.getMaterialID() + " - " + item.getName());
                    }
                }
            });
            
            rawMaterialComboBox.setButtonCell(new ListCell<RawMaterials>() {
                @Override
                protected void updateItem(RawMaterials item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item.getMaterialID() + " - " + item.getName());
                    }
                }
            });
        } catch (Exception e) {
            showAlert("Error", "Failed to load raw materials: " + e.getMessage());
        }
    }

    private HBox createButtonSection() {
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button addBtn = new Button("Add Purchase");
        addBtn.setStyle(
                "-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        addBtn.setOnAction(e -> addPurchase());

        Button updateBtn = new Button("Update Selected");
        updateBtn.setStyle(
                "-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        updateBtn.setOnAction(e -> updatePurchase());

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setStyle(
                "-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        deleteBtn.setOnAction(e -> deletePurchase());

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle(
                "-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        refreshBtn.setOnAction(e -> {
            loadPurchasesFromDatabase();
            loadRawMaterialsComboBox();
        });

        Button chartBtn = new Button("Show Chart");
        chartBtn.setStyle(
                "-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        chartBtn.setOnAction(e -> toggleChart());

        Button totalBtn = new Button("Show Totals");
        totalBtn.setStyle(
                "-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        totalBtn.setOnAction(e -> showTotals());

        Button clearBtn = new Button("Clear Fields");
        clearBtn.setStyle(
                "-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        clearBtn.setOnAction(e -> clearFields());

        buttonBox.getChildren().addAll(addBtn, updateBtn, deleteBtn, refreshBtn, chartBtn, totalBtn, clearBtn);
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

        Button sortByAmountBtn = new Button("Sort by Amount");
        sortByAmountBtn.setStyle(
                "-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        sortByAmountBtn.setOnAction(e -> sortByAmount());

        Button sortByDateBtn = new Button("Sort by Date");
        sortByDateBtn.setStyle(
                "-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        sortByDateBtn.setOnAction(e -> sortByDate());

        Button showAllBtn = new Button("Show All");
        showAllBtn.setStyle(
                "-fx-background-color: #16a085; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        showAllBtn.setOnAction(e -> showAll());

        filterSortBox.getChildren().addAll(filterLabel, filterDatePicker, filterByDateBtn, new Separator(),
                sortByAmountBtn, sortByDateBtn, showAllBtn);
        return filterSortBox;
    }

    private TableView<Purchase> createTable() {
        TableView<Purchase> table = new TableView<>();
        table.setPrefHeight(400);
        table.setMinHeight(300);

        TableColumn<Purchase, Integer> idCol = new TableColumn<>("Purchase ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("purchaseID"));
        idCol.setPrefWidth(80);

        TableColumn<Purchase, Integer> supplierCol = new TableColumn<>("Supplier ID");
        supplierCol.setCellValueFactory(new PropertyValueFactory<>("supplierID"));
        supplierCol.setPrefWidth(80);

        TableColumn<Purchase, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("purchaseDate"));
        dateCol.setPrefWidth(100);

        TableColumn<Purchase, BigDecimal> amountCol = new TableColumn<>("Total Amount");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        amountCol.setPrefWidth(100);

        TableColumn<Purchase, Integer> rawMaterialIdCol = new TableColumn<>("Raw Material ID");
        rawMaterialIdCol.setCellValueFactory(new PropertyValueFactory<>("rawMaterialID"));
        rawMaterialIdCol.setPrefWidth(120);

        TableColumn<Purchase, String> rawMaterialNameCol = new TableColumn<>("Raw Material Name");
        rawMaterialNameCol.setCellValueFactory(cellData -> {
            try {
                int rawMaterialID = cellData.getValue().getRawMaterialID();
                RawMaterials material = rawMaterialsDAO.getRawMaterialById(rawMaterialID);
                String name = (material != null) ? material.getName() : "Unknown";
                return new javafx.beans.property.SimpleStringProperty(name);
            } catch (Exception e) {
                return new javafx.beans.property.SimpleStringProperty("Error");
            }
        });
        rawMaterialNameCol.setPrefWidth(150);

        TableColumn<Purchase, Integer> qtyCol = new TableColumn<>("Quantity");
        qtyCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        qtyCol.setPrefWidth(80);

        TableColumn<Purchase, BigDecimal> unitPriceCol = new TableColumn<>("Unit Price");
        unitPriceCol.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        unitPriceCol.setPrefWidth(100);

        table.getColumns().addAll(idCol, supplierCol, dateCol, amountCol, rawMaterialIdCol, rawMaterialNameCol, qtyCol, unitPriceCol);
        table.setItems(purchases);

        table.setOnMouseClicked(e -> {
            Purchase selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                populateFields(selected);
            }
        });

        return table;
    }

    private void setupChart() {
        pieChart.setTitle("Purchase Distribution by Month");
        pieChart.setLabelsVisible(true);
        chartContainer.getChildren().add(pieChart);
        chartContainer.setVisible(false);
    }

    private void addPurchase() {
        try {
            String supplierIdText = supplierIdField.getText().trim();
            String quantityText = quantityField.getText().trim();
            String unitPriceText = unitPriceField.getText().trim();
            LocalDate purchaseDate = purchaseDatePicker.getValue();
            RawMaterials selectedMaterial = rawMaterialComboBox.getValue();

            if (supplierIdText.isEmpty() || quantityText.isEmpty() || unitPriceText.isEmpty() || selectedMaterial == null) {
                showAlert("Error", "All fields are required!");
                return;
            }

            if (purchaseDate == null) {
                purchaseDate = LocalDate.now();
            }

            int supplierID = Integer.parseInt(supplierIdText);
            if (!purchaseDAO.supplierExists(supplierID)) {
                showAlert("Error", "Supplier ID " + supplierID
                        + " does not exist in the system. Please enter a valid supplier ID.");
                return;
            }

            int quantity = Integer.parseInt(quantityText);
            BigDecimal unitPrice = new BigDecimal(unitPriceText);
            BigDecimal totalAmount = unitPrice.multiply(new BigDecimal(quantity));

            Purchase newPurchase = new Purchase(supplierID, purchaseDate, totalAmount, 
                                              selectedMaterial.getMaterialID(), quantity, unitPrice);

            if (purchaseDAO.addPurchase(newPurchase)) {
                showAlert("Success", "Purchase added successfully and raw material inventory updated!\n" +
                         "Purchase ID: " + newPurchase.getPurchaseID() + "\n" +
                         "Raw Material: " + selectedMaterial.getName() + "\n" +
                         "Quantity Added: " + quantity + "\n" +
                         "Total Cost: $" + totalAmount);
                loadPurchasesFromDatabase();
                loadRawMaterialsComboBox(); // Refresh to show updated quantities
                clearFields();
            } else {
                showAlert("Error", "Failed to add purchase! Please check if the supplier and raw material exist.");
            }

        } catch (NumberFormatException e) {
            showAlert("Error",
                    "Please enter valid numbers for Supplier ID, quantity, and unit price!");
        } catch (Exception e) {
            showAlert("Error", e.getMessage());
        }
    }

    private void updatePurchase() {
        Purchase selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select a purchase to update!");
            return;
        }

        try {
            String supplierIdText = supplierIdField.getText().trim();
            String quantityText = quantityField.getText().trim();
            String unitPriceText = unitPriceField.getText().trim();
            LocalDate purchaseDate = purchaseDatePicker.getValue();
            RawMaterials selectedMaterial = rawMaterialComboBox.getValue();

            if (supplierIdText.isEmpty() || quantityText.isEmpty() || unitPriceText.isEmpty() || selectedMaterial == null) {
                showAlert("Error", "All fields are required!");
                return;
            }

            if (purchaseDate == null) {
                purchaseDate = LocalDate.now();
            }

            int supplierID = Integer.parseInt(supplierIdText);
            if (!purchaseDAO.supplierExists(supplierID)) {
                showAlert("Error", "Supplier ID " + supplierID
                        + " does not exist in the system. Please enter a valid supplier ID.");
                return;
            }

            int quantity = Integer.parseInt(quantityText);
            BigDecimal unitPrice = new BigDecimal(unitPriceText);
            BigDecimal totalAmount = unitPrice.multiply(new BigDecimal(quantity));

            selected.setSupplierID(supplierID);
            selected.setPurchaseDate(purchaseDate);
            selected.setTotalAmount(totalAmount);
            selected.setRawMaterialID(selectedMaterial.getMaterialID());
            selected.setQuantity(quantity);
            selected.setUnitPrice(unitPrice);

            if (purchaseDAO.updatePurchase(selected)) {
                showAlert("Success", "Purchase updated successfully!\n" +
                         "Note: Raw material quantities are not automatically adjusted for updates.");
                loadPurchasesFromDatabase();
                clearFields();
            } else {
                showAlert("Error", "Failed to update purchase! Please check if the supplier and raw material exist.");
            }

        } catch (NumberFormatException e) {
            showAlert("Error",
                    "Please enter valid numbers for Supplier ID, quantity, and unit price!");
        } catch (Exception e) {
            showAlert("Error", e.getMessage());
        }
    }

    private void deletePurchase() {
        Purchase selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select a purchase to delete!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setContentText("Are you sure you want to delete Purchase ID " + selected.getPurchaseID() + "?\n" +
                              "Note: This will not adjust raw material quantities.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (purchaseDAO.deletePurchase(selected.getPurchaseID())) {
                showAlert("Success", "Purchase deleted successfully!");
                loadPurchasesFromDatabase();
                clearFields();
            } else {
                showAlert("Error", "Failed to delete purchase!");
            }
        }
    }

    private void filterByDate() {
        LocalDate selectedDate = filterDatePicker.getValue();
        if (selectedDate == null) {
            showAlert("Error", "Please select a date to filter by!");
            return;
        }

        ObservableList<Purchase> filteredPurchases = FXCollections.observableArrayList();
        for (Purchase purchase : purchases) {
            if (purchase.getPurchaseDate() != null && purchase.getPurchaseDate().equals(selectedDate)) {
                filteredPurchases.add(purchase);
            }
        }

        if (filteredPurchases.isEmpty()) {
            showAlert("Information", "No purchases found for the selected date: " + selectedDate);
        }

        tableView.setItems(filteredPurchases);
    }

    private void sortByAmount() {
        ObservableList<Purchase> sortedPurchases = FXCollections.observableArrayList(purchases);
        sortedPurchases.sort((a, b) -> a.getTotalAmount().compareTo(b.getTotalAmount()));
        tableView.setItems(sortedPurchases);
    }

    private void sortByDate() {
        ObservableList<Purchase> sortedPurchases = FXCollections.observableArrayList(purchases);
        sortedPurchases.sort((a, b) -> a.getPurchaseDate().compareTo(b.getPurchaseDate()));
        tableView.setItems(sortedPurchases);
    }

    private void showAll() {
        searchField.clear();
        filterDatePicker.setValue(null);
        tableView.setItems(purchases);
    }

    private void searchPurchases(String searchText) {
        if (searchText == null || searchText.trim().equals("")) {
            tableView.setItems(purchases);
            return;
        }

        List<Purchase> searchResults = purchaseDAO.searchPurchases(searchText);
        ObservableList<Purchase> filteredPurchases = FXCollections.observableArrayList(searchResults);
        tableView.setItems(filteredPurchases);
    }

    private void toggleChart() {
        if (chartContainer.isVisible()) {
            chartContainer.setVisible(false);
        } else {
            chartContainer.setVisible(true);
            updateChart();
        }
    }

    private void updateChart() {
        pieChart.getData().clear();
        Map<String, BigDecimal> monthly = purchases.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getPurchaseDate().getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                        Collectors.reducing(BigDecimal.ZERO, Purchase::getTotalAmount, BigDecimal::add)));
        monthly.forEach((month, total) -> pieChart.getData().add(new PieChart.Data(month, total.doubleValue())));
    }

    private void showTotals() {
        StringBuilder sb = new StringBuilder("Purchase Summary:\n\n");
        BigDecimal grandTotal = BigDecimal.ZERO;

        for (Purchase p : purchases) {
            try {
                RawMaterials material = rawMaterialsDAO.getRawMaterialById(p.getRawMaterialID());
                String materialName = (material != null) ? material.getName() : "Unknown Material";
                
                sb.append("Purchase ID ").append(p.getPurchaseID())
                  .append(": ").append(materialName)
                  .append(" - ").append(p.getTotalAmount())
                  .append(" (").append(p.getQuantity()).append(" × ").append(p.getUnitPrice()).append(")\n");
                grandTotal = grandTotal.add(p.getTotalAmount());
            } catch (Exception e) {
                sb.append("Purchase ID ").append(p.getPurchaseID()).append(": Error loading details\n");
            }
        }

        sb.append("\nGrand Total: ").append(grandTotal);
        sb.append("\nTotal Purchases: ").append(purchases.size());

        showAlert("Purchase Totals", sb.toString());
    }

    private void loadPurchasesFromDatabase() {
        purchases.clear();
        purchases.addAll(purchaseDAO.getAllPurchases());
        tableView.setItems(purchases);
    }

    private void populateFields(Purchase purchase) {
        purchaseIdField.setText(String.valueOf(purchase.getPurchaseID()));
        supplierIdField.setText(String.valueOf(purchase.getSupplierID()));
        purchaseDatePicker.setValue(purchase.getPurchaseDate());
        quantityField.setText(String.valueOf(purchase.getQuantity()));
        unitPriceField.setText(purchase.getUnitPrice().toPlainString());
        totalAmountField.setText(purchase.getTotalAmount().toPlainString());
        
        // Set the selected raw material in combo box
        try {
            RawMaterials material = rawMaterialsDAO.getRawMaterialById(purchase.getRawMaterialID());
            if (material != null) {
                rawMaterialComboBox.setValue(material);
            }
        } catch (Exception e) {
            // Handle error loading material
        }
    }

    private void clearFields() {
        purchaseIdField.clear();
        supplierIdField.clear();
        purchaseDatePicker.setValue(LocalDate.now());
        totalAmountField.clear();
        rawMaterialComboBox.setValue(null);
        quantityField.clear();
        unitPriceField.clear();
        tableView.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public ObservableList<Purchase> getPurchases() {
        return purchases;
    }

    public Purchase getSelectedPurchase() {
        return tableView.getSelectionModel().getSelectedItem();
    }
}