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
import java.util.List;
import java.util.Optional;

public class InventoryGUI extends VBox {

    private final ObservableList<InventoryWithProduct> inventoryList = FXCollections.observableArrayList();
    private final TableView<InventoryWithProduct> tableView = new TableView<>();

    private final TextField productIdField = new TextField();
    private final TextField quantityField = new TextField();
    private final TextField searchField = new TextField();
    private final TextField addStockField = new TextField();
    private final TextField removeStockField = new TextField();

    private final Label totalItemsLabel = new Label("📦 Total Items: 0");
    private final Label totalValueLabel = new Label("💰 Total Value: $0.00");
    private final Label lowStockLabel = new Label("⚠️ Low Stock: 0");
    private final Label outOfStockLabel = new Label("❌ Out of Stock: 0");

    private final InventoryDAO inventoryDAO;

    public InventoryGUI(InventoryDAO inventoryDAO) {
        this.inventoryDAO = inventoryDAO;
        setupGUI();
        loadInventoryFromDatabase();
        updateStatistics();
    }

    private void setupGUI() {
        this.setSpacing(20);
        this.setPadding(new Insets(20));

        Label titleLabel = new Label("Inventory Management");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        HBox searchSection = createSearchSection();
        GridPane inputForm = createInputForm();
        HBox buttonBox = createButtonSection();
        HBox stockManagementBox = createStockManagementSection();
        HBox statsBox = createStatisticsSection();
        createTable();

        this.getChildren().addAll(titleLabel, searchSection, inputForm, buttonBox, 
                                 stockManagementBox, statsBox, tableView);
        VBox.setVgrow(tableView, Priority.ALWAYS);

        setupEventHandlers();
    }

    private HBox createSearchSection() {
        HBox searchBox = new HBox();
        searchBox.setSpacing(15);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        Label searchLabel = new Label("Search:");
        searchLabel.setStyle("-fx-font-weight: bold;");

        searchField.setPromptText("Search by product name...");
        searchField.setPrefWidth(200);

        Button clearBtn = new Button("Clear");
        clearBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");
        clearBtn.setOnAction(e -> {
            searchField.clear();
            loadInventoryFromDatabase();
        });

        Button lowStockBtn = new Button("Show Low Stock");
        lowStockBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        lowStockBtn.setOnAction(e -> showLowStockItems());

        Button outOfStockBtn = new Button("Show Out of Stock");
        outOfStockBtn.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white;");
        outOfStockBtn.setOnAction(e -> showOutOfStockItems());

        Button showAllBtn = new Button("Show All");
        showAllBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        showAllBtn.setOnAction(e -> loadInventoryFromDatabase());

        searchBox.getChildren().addAll(searchLabel, searchField, clearBtn, 
                                      lowStockBtn, outOfStockBtn, showAllBtn);
        return searchBox;
    }

    private GridPane createInputForm() {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setAlignment(Pos.CENTER);

        Label productIdLabel = new Label("Product ID:");
        productIdLabel.setStyle("-fx-font-weight: bold;");
        productIdField.setPromptText("Enter Product ID");

        Label quantityLabel = new Label("Quantity Available:");
        quantityLabel.setStyle("-fx-font-weight: bold;");
        quantityField.setPromptText("Enter quantity");

        grid.add(productIdLabel, 0, 0);
        grid.add(productIdField, 1, 0);
        grid.add(quantityLabel, 2, 0);
        grid.add(quantityField, 3, 0);

        return grid;
    }

    private HBox createButtonSection() {
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button addBtn = new Button("Add Inventory");
        addBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-padding: 10px;");
        addBtn.setOnAction(e -> addInventory());

        Button updateBtn = new Button("Update Selected");
        updateBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-padding: 10px;");
        updateBtn.setOnAction(e -> updateInventory());

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-padding: 10px;");
        deleteBtn.setOnAction(e -> deleteInventory());

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 10px;");
        refreshBtn.setOnAction(e -> {
            loadInventoryFromDatabase();
            updateStatistics();
        });

        buttonBox.getChildren().addAll(addBtn, updateBtn, deleteBtn, refreshBtn);
        return buttonBox;
    }

    private HBox createStockManagementSection() {
        HBox stockBox = new HBox();
        stockBox.setSpacing(15);
        stockBox.setAlignment(Pos.CENTER);
        stockBox.setPadding(new Insets(10));
        stockBox.setStyle("-fx-background-color: #ecf0f1; -fx-border-radius: 8px;");

        Label stockLabel = new Label("Stock Management:");
        stockLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        addStockField.setPromptText("Add quantity");
        addStockField.setPrefWidth(100);

        Button addStockBtn = new Button("Add Stock");
        addStockBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
        addStockBtn.setOnAction(e -> addStock());

        removeStockField.setPromptText("Remove quantity");
        removeStockField.setPrefWidth(100);

        Button removeStockBtn = new Button("Remove Stock");
        removeStockBtn.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white;");
        removeStockBtn.setOnAction(e -> removeStock());

        stockBox.getChildren().addAll(stockLabel, addStockField, addStockBtn, 
                                     new Separator(), removeStockField, removeStockBtn);
        return stockBox;
    }

    private HBox createStatisticsSection() {
        HBox statsBox = new HBox();
        statsBox.setSpacing(30);
        statsBox.setAlignment(Pos.CENTER);
        statsBox.setPadding(new Insets(10));
        statsBox.setStyle("-fx-background-color: #f8f9fa; -fx-border-radius: 8px;");

        totalItemsLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        totalValueLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #27ae60;");
        lowStockLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");
        outOfStockLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #c0392b;");

        statsBox.getChildren().addAll(totalItemsLabel, totalValueLabel, lowStockLabel, outOfStockLabel);
        return statsBox;
    }

    private void createTable() {
        TableColumn<InventoryWithProduct, Integer> idCol = new TableColumn<>("Inventory ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("inventoryID"));
        idCol.setPrefWidth(100);

        TableColumn<InventoryWithProduct, Integer> productIdCol = new TableColumn<>("Product ID");
        productIdCol.setCellValueFactory(new PropertyValueFactory<>("productID"));
        productIdCol.setPrefWidth(100);

        TableColumn<InventoryWithProduct, String> nameCol = new TableColumn<>("Product Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("productName"));
        nameCol.setPrefWidth(200);

        TableColumn<InventoryWithProduct, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        typeCol.setPrefWidth(120);

        TableColumn<InventoryWithProduct, Integer> quantityCol = new TableColumn<>("Quantity Available");
        quantityCol.setCellValueFactory(new PropertyValueFactory<>("quantityAvailable"));
        quantityCol.setPrefWidth(140);

        TableColumn<InventoryWithProduct, Integer> minStockCol = new TableColumn<>("Min Stock Level");
        minStockCol.setCellValueFactory(new PropertyValueFactory<>("minStockLevel"));
        minStockCol.setPrefWidth(120);

        TableColumn<InventoryWithProduct, BigDecimal> priceCol = new TableColumn<>("Unit Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        priceCol.setPrefWidth(100);

        TableColumn<InventoryWithProduct, String> totalValueCol = new TableColumn<>("Total Value");
        totalValueCol.setCellValueFactory(cellData -> {
            InventoryWithProduct item = cellData.getValue();
            BigDecimal totalValue = item.getTotalValue();
            return new javafx.beans.property.SimpleStringProperty("$" + totalValue.toString());
        });
        totalValueCol.setPrefWidth(100);

        TableColumn<InventoryWithProduct, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData -> {
            InventoryWithProduct item = cellData.getValue();
            String status;
            if (item.isOutOfStock()) {
                status = "Out of Stock";
            } else if (item.isLowStock()) {
                status = "Low Stock";
            } else {
                status = "In Stock";
            }
            return new javafx.beans.property.SimpleStringProperty(status);
        });
        statusCol.setPrefWidth(100);

        tableView.getColumns().addAll(idCol, productIdCol, nameCol, typeCol, quantityCol, 
                                     minStockCol, priceCol, totalValueCol, statusCol);
        tableView.setItems(inventoryList);

        tableView.setOnMouseClicked(e -> {
            InventoryWithProduct selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                fillFormWithSelectedItem(selected);
            }
        });
    }

    private void setupEventHandlers() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            searchInventory(newValue);
        });
    }

    private void loadInventoryFromDatabase() {
        try {
            inventoryList.clear();
            List<InventoryWithProduct> inventoryFromDB = inventoryDAO.getAllInventoryWithProductDetails();
            inventoryList.addAll(inventoryFromDB);
            updateStatistics();
        } catch (Exception e) {
            showAlert("Error", "Failed to load inventory: " + e.getMessage());
        }
    }

    private void addInventory() {
        try {
            String productIdText = productIdField.getText().trim();
            String quantityText = quantityField.getText().trim();

            if (productIdText.isEmpty() || quantityText.isEmpty()) {
                showAlert("Error", "Please fill in all fields!");
                return;
            }

            int productId = Integer.parseInt(productIdText);
            int quantity = Integer.parseInt(quantityText);

            if (inventoryDAO.inventoryExistsForProduct(productId)) {
                showAlert("Error", "Inventory already exists for this product! Use 'Add Stock' instead.");
                return;
            }

            if (quantity < 0) {
                showAlert("Error", "Quantity cannot be negative!");
                return;
            }

            Inventory newInventory = new Inventory(productId, quantity);

            if (inventoryDAO.addInventory(newInventory)) {
                loadInventoryFromDatabase();
                clearForm();
                showAlert("Success", "Inventory added successfully with ID: " + newInventory.getInventoryID());
            } else {
                showAlert("Error", "Failed to add inventory to database!");
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter valid numbers for Product ID and Quantity!");
        } catch (Exception e) {
            showAlert("Error", "Error adding inventory: " + e.getMessage());
        }
    }

    private void updateInventory() {
        InventoryWithProduct selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select an inventory item to update!");
            return;
        }

        try {
            String quantityText = quantityField.getText().trim();

            if (quantityText.isEmpty()) {
                showAlert("Error", "Please enter a quantity!");
                return;
            }

            int quantity = Integer.parseInt(quantityText);

            if (quantity < 0) {
                showAlert("Error", "Quantity cannot be negative!");
                return;
            }

            Inventory inventory = new Inventory(selected.getInventoryID(), selected.getProductID(), quantity);

            if (inventoryDAO.updateInventory(inventory)) {
                loadInventoryFromDatabase();
                clearForm();
                showAlert("Success", "Inventory updated successfully!");
            } else {
                showAlert("Error", "Failed to update inventory in database!");
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid number for quantity!");
        } catch (Exception e) {
            showAlert("Error", "Error updating inventory: " + e.getMessage());
        }
    }

    private void deleteInventory() {
        InventoryWithProduct selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select an inventory item to delete!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setContentText("Are you sure you want to delete inventory for: " + selected.getProductName() + "?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (inventoryDAO.deleteInventory(selected.getInventoryID())) {
                loadInventoryFromDatabase();
                clearForm();
                showAlert("Success", "Inventory deleted successfully!");
            } else {
                showAlert("Error", "Failed to delete inventory from database!");
            }
        }
    }

    private void addStock() {
        InventoryWithProduct selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select an inventory item to add stock to!");
            return;
        }

        try {
            String addQuantityText = addStockField.getText().trim();
            if (addQuantityText.isEmpty()) {
                showAlert("Error", "Please enter quantity to add!");
                return;
            }

            int addQuantity = Integer.parseInt(addQuantityText);
            if (addQuantity <= 0) {
                showAlert("Error", "Quantity to add must be positive!");
                return;
            }

            if (inventoryDAO.addStock(selected.getInventoryID(), addQuantity)) {
                loadInventoryFromDatabase();
                addStockField.clear();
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

    private void removeStock() {
        InventoryWithProduct selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select an inventory item to remove stock from!");
            return;
        }

        try {
            String removeQuantityText = removeStockField.getText().trim();
            if (removeQuantityText.isEmpty()) {
                showAlert("Error", "Please enter quantity to remove!");
                return;
            }

            int removeQuantity = Integer.parseInt(removeQuantityText);
            if (removeQuantity <= 0) {
                showAlert("Error", "Quantity to remove must be positive!");
                return;
            }

            if (removeQuantity > selected.getQuantityAvailable()) {
                showAlert("Error", "Cannot remove more stock than available! Available: " + selected.getQuantityAvailable());
                return;
            }

            if (inventoryDAO.removeStock(selected.getInventoryID(), removeQuantity)) {
                loadInventoryFromDatabase();
                removeStockField.clear();
                showAlert("Success", "Stock removed successfully! Removed " + removeQuantity + " units.");
            } else {
                showAlert("Error", "Failed to remove stock!");
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid number!");
        } catch (Exception e) {
            showAlert("Error", "Error removing stock: " + e.getMessage());
        }
    }

    private void searchInventory(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            loadInventoryFromDatabase();
            return;
        }

        try {
            List<InventoryWithProduct> searchResults = inventoryDAO.searchInventoryByProductName(searchText);
            inventoryList.clear();
            inventoryList.addAll(searchResults);
            updateStatistics();
        } catch (Exception e) {
            showAlert("Error", "Error searching inventory: " + e.getMessage());
        }
    }

    private void showLowStockItems() {
        try {
            List<InventoryWithProduct> lowStockItems = inventoryDAO.getLowStockItems();
            inventoryList.clear();
            inventoryList.addAll(lowStockItems);
            updateStatistics();
            
            if (lowStockItems.isEmpty()) {
                showAlert("Information", "No low stock items found!");
            }
        } catch (Exception e) {
            showAlert("Error", "Error loading low stock items: " + e.getMessage());
        }
    }

    private void showOutOfStockItems() {
        try {
            List<InventoryWithProduct> outOfStockItems = inventoryDAO.getOutOfStockItems();
            inventoryList.clear();
            inventoryList.addAll(outOfStockItems);
            updateStatistics();
            
            if (outOfStockItems.isEmpty()) {
                showAlert("Information", "No out of stock items found!");
            }
        } catch (Exception e) {
            showAlert("Error", "Error loading out of stock items: " + e.getMessage());
        }
    }

    private void updateStatistics() {
        try {
            int totalItems = inventoryList.size();
            totalItemsLabel.setText("📦 Total Items: " + totalItems);

            if (totalItems > 0) {
                BigDecimal totalValue = BigDecimal.ZERO;
                int lowStockCount = 0;
                int outOfStockCount = 0;

                for (InventoryWithProduct item : inventoryList) {
                    totalValue = totalValue.add(item.getTotalValue());
                    
                    if (item.isOutOfStock()) {
                        outOfStockCount++;
                    } else if (item.isLowStock()) {
                        lowStockCount++;
                    }
                }

                totalValueLabel.setText("💰 Total Value: $" + totalValue.toString());
                lowStockLabel.setText("⚠️ Low Stock: " + lowStockCount);
                outOfStockLabel.setText("❌ Out of Stock: " + outOfStockCount);
            } else {
                totalValueLabel.setText("💰 Total Value: $0.00");
                lowStockLabel.setText("⚠️ Low Stock: 0");
                outOfStockLabel.setText("❌ Out of Stock: 0");
            }

        } catch (Exception e) {
            System.err.println("Error updating statistics: " + e.getMessage());
        }
    }

    private void fillFormWithSelectedItem(InventoryWithProduct item) {
        productIdField.setText(String.valueOf(item.getProductID()));
        quantityField.setText(String.valueOf(item.getQuantityAvailable()));
    }

    private void clearForm() {
        productIdField.clear();
        quantityField.clear();
        addStockField.clear();
        removeStockField.clear();
        tableView.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public ObservableList<InventoryWithProduct> getInventoryList() {
        return inventoryList;
    }

    public InventoryWithProduct getSelectedInventoryItem() {
        return tableView.getSelectionModel().getSelectedItem();
    }

    public int getInventoryCount() {
        return inventoryList.size();
    }

    public static void openFromMain() {
        Platform.runLater(() -> {
            Stage stage = new Stage();
            InventoryGUI inventoryGUI = new InventoryGUI(null);
            stage.setScene(new Scene(inventoryGUI, 1400, 800));
            stage.setTitle("Inventory Management");
            stage.show();
        });
    }
}