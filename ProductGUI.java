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

public class ProductGUI extends VBox {

    private final ObservableList<Product> productList = FXCollections.observableArrayList();
    private final TableView<Product> tableView = new TableView<>();

    private final TextField productNameField = new TextField();
    private final TextField typeField = new TextField();
    private final TextField unitPriceField = new TextField();
    private final TextField minStockField = new TextField();
    private final TextField searchField = new TextField();

    private final ComboBox<String> typeFilterCombo = new ComboBox<>();
    private final TextField minPriceField = new TextField();
    private final TextField maxPriceField = new TextField();

    private final Label totalProductsLabel = new Label("📦 Total Products: 0");
    private final Label avgPriceLabel = new Label("💰 Average Price: $0.00");

    private final ProductDAO productDAO;
    private final InventoryDAO inventoryDAO;

    public ProductGUI(ProductDAO productDAO, InventoryDAO inventoryDAO) {
        this.productDAO = productDAO;
        this.inventoryDAO = inventoryDAO;
        setupGUI();
        loadProductsFromDatabase();
        loadProductTypes();
        updateStatistics();
    }

    public ProductGUI(ProductDAO productDAO) {
        this(productDAO, null);
    }

    private void setupGUI() {
        this.setSpacing(20);
        this.setPadding(new Insets(20));

        Label titleLabel = new Label("Product Management");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        VBox filterSection = createFilterSection();
        GridPane inputForm = createInputForm();
        HBox buttonBox = createButtonSection();
        HBox statsBox = createStatisticsSection();
        createTable();

        this.getChildren().addAll(titleLabel, filterSection, inputForm, buttonBox, statsBox, tableView);
        VBox.setVgrow(tableView, Priority.ALWAYS);

        setupEventHandlers();
    }

    private VBox createFilterSection() {
        VBox filterSection = new VBox();
        filterSection.setSpacing(15);

        HBox searchRow = new HBox();
        searchRow.setSpacing(10);
        searchRow.setAlignment(Pos.CENTER_LEFT);

        Label searchLabel = new Label("Search Products:");
        searchLabel.setStyle("-fx-font-weight: bold;");

        searchField.setPromptText("Search by product name...");
        searchField.setPrefWidth(200);

        Button clearSearchBtn = new Button("Clear");
        clearSearchBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");
        clearSearchBtn.setOnAction(e -> {
            searchField.clear();
            loadProductsFromDatabase();
        });

        searchRow.getChildren().addAll(searchLabel, searchField, clearSearchBtn);

        HBox filterRow = new HBox();
        filterRow.setSpacing(15);
        filterRow.setAlignment(Pos.CENTER_LEFT);

        Label typeLabel = new Label("Filter by Type:");
        typeLabel.setStyle("-fx-font-weight: bold;");

        typeFilterCombo.setPromptText("All Types");
        typeFilterCombo.setPrefWidth(150);

        Label priceLabel = new Label("Price Range:");
        priceLabel.setStyle("-fx-font-weight: bold;");

        minPriceField.setPromptText("Min Price");
        minPriceField.setPrefWidth(100);

        maxPriceField.setPromptText("Max Price");
        maxPriceField.setPrefWidth(100);

        Button filterBtn = new Button("Apply Filters");
        filterBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        filterBtn.setOnAction(e -> applyFilters());

        Button showAllBtn = new Button("Show All");
        showAllBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        showAllBtn.setOnAction(e -> {
            clearFilters();
            loadProductsFromDatabase();
        });

        filterRow.getChildren().addAll(typeLabel, typeFilterCombo, priceLabel, minPriceField, new Label("-"),
                maxPriceField, filterBtn, showAllBtn);

        filterSection.getChildren().addAll(searchRow, filterRow);
        return filterSection;
    }

    private GridPane createInputForm() {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setAlignment(Pos.CENTER);

        Label nameLabel = new Label("Product Name:");
        nameLabel.setStyle("-fx-font-weight: bold;");
        productNameField.setPromptText("Enter product name");

        Label typeLabel = new Label("Type:");
        typeLabel.setStyle("-fx-font-weight: bold;");
        typeField.setPromptText("Enter product type");

        Label priceLabel = new Label("Unit Price:");
        priceLabel.setStyle("-fx-font-weight: bold;");
        unitPriceField.setPromptText("Enter unit price");

        Label stockLabel = new Label("Min Stock Level:");
        stockLabel.setStyle("-fx-font-weight: bold;");
        minStockField.setPromptText("Enter minimum stock level");

        grid.add(nameLabel, 0, 0);
        grid.add(productNameField, 1, 0);
        grid.add(typeLabel, 2, 0);
        grid.add(typeField, 3, 0);

        grid.add(priceLabel, 0, 1);
        grid.add(unitPriceField, 1, 1);
        grid.add(stockLabel, 2, 1);
        grid.add(minStockField, 3, 1);

        return grid;
    }

    private HBox createButtonSection() {
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button addBtn = new Button("Add Product");
        addBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-padding: 10px;");
        addBtn.setOnAction(e -> addProduct());

        Button updateBtn = new Button("Update Selected");
        updateBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-padding: 10px;");
        updateBtn.setOnAction(e -> updateProduct());

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-padding: 10px;");
        deleteBtn.setOnAction(e -> deleteProduct());

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 10px;");
        refreshBtn.setOnAction(e -> {
            loadProductsFromDatabase();
            loadProductTypes();
            updateStatistics();
        });

        Button updatePriceBtn = new Button("Update Price");
        updatePriceBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-padding: 10px;");
        updatePriceBtn.setOnAction(e -> updateProductPrice());

        buttonBox.getChildren().addAll(addBtn, updateBtn, deleteBtn, refreshBtn, updatePriceBtn);
        return buttonBox;
    }

    private HBox createStatisticsSection() {
        HBox statsBox = new HBox();
        statsBox.setSpacing(30);
        statsBox.setAlignment(Pos.CENTER);
        statsBox.setPadding(new Insets(10));
        statsBox.setStyle("-fx-background-color: #f8f9fa; -fx-border-radius: 8px;");

        totalProductsLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        avgPriceLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        statsBox.getChildren().addAll(totalProductsLabel, avgPriceLabel);
        return statsBox;
    }

    private void createTable() {
        TableColumn<Product, Integer> idCol = new TableColumn<>("Product ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("productID"));
        idCol.setPrefWidth(100);

        TableColumn<Product, String> nameCol = new TableColumn<>("Product Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("productName"));
        nameCol.setPrefWidth(200);

        TableColumn<Product, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        typeCol.setPrefWidth(150);

        TableColumn<Product, BigDecimal> priceCol = new TableColumn<>("Unit Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        priceCol.setPrefWidth(120);

        TableColumn<Product, Integer> stockCol = new TableColumn<>("Min Stock Level");
        stockCol.setCellValueFactory(new PropertyValueFactory<>("minStockLevel"));
        stockCol.setPrefWidth(130);

        tableView.getColumns().addAll(idCol, nameCol, typeCol, priceCol, stockCol);
        tableView.setItems(productList);

        tableView.setOnMouseClicked(e -> {
            Product selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                fillFormWithSelectedItem(selected);
            }
        });
    }

    private void setupEventHandlers() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            searchProducts(newValue);
        });

        typeFilterCombo.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.equals("All Types")) {
                filterByType(newValue);
            }
        });
    }

    private void loadProductsFromDatabase() {
        try {
            productList.clear();
            List<Product> productsFromDB = productDAO.getAllProducts();
            productList.addAll(productsFromDB);
            updateStatistics();
        } catch (Exception e) {
            showAlert("Error", "Failed to load products: " + e.getMessage());
        }
    }

    private void loadProductTypes() {
        try {
            List<String> types = productDAO.getAllProductTypes();
            typeFilterCombo.getItems().clear();
            typeFilterCombo.getItems().add("All Types");
            typeFilterCombo.getItems().addAll(types);
        } catch (Exception e) {
            System.err.println("Failed to load product types: " + e.getMessage());
        }
    }

    private void addProduct() {
        try {
            String name = productNameField.getText().trim();
            String type = typeField.getText().trim();
            String priceText = unitPriceField.getText().trim();
            String stockText = minStockField.getText().trim();

            if (name.isEmpty() || type.isEmpty() || priceText.isEmpty() || stockText.isEmpty()) {
                showAlert("Error", "Please fill in all fields!");
                return;
            }

            if (productDAO.productNameExists(name)) {
                showAlert("Error", "A product with this name already exists!");
                return;
            }

            BigDecimal unitPrice = new BigDecimal(priceText);
            int minStock = Integer.parseInt(stockText);

            if (unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
                showAlert("Error", "Unit price must be greater than 0!");
                return;
            }

            if (minStock < 0) {
                showAlert("Error", "Minimum stock level cannot be negative!");
                return;
            }

            Product newProduct = new Product(name, type, unitPrice, minStock);

            if (productDAO.addProduct(newProduct)) {
                boolean inventoryCreated = false;
                
                if (inventoryDAO != null) {
                    try {
                        Inventory newInventory = new Inventory(newProduct.getProductID(), 0);
                        inventoryCreated = inventoryDAO.addInventory(newInventory);
                    } catch (Exception inventoryError) {
                        System.err.println("Failed to create inventory entry: " + inventoryError.getMessage());
                    }
                }

                productList.add(newProduct);
                clearForm();
                loadProductTypes();
                updateStatistics();

                String successMessage = "Product added successfully with ID: " + newProduct.getProductID();
                if (inventoryCreated) {
                    successMessage += "\nInventory entry created with 0 quantity.";
                } else if (inventoryDAO == null) {
                    successMessage += "\nNote: Inventory system not available - inventory entry not created.";
                } else {
                    successMessage += "\nWarning: Failed to create inventory entry.";
                }

                showAlert("Success", successMessage);
            } else {
                showAlert("Error", "Failed to add product to database!");
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter valid numbers for price and stock level!");
        } catch (Exception e) {
            showAlert("Error", "Error adding product: " + e.getMessage());
        }
    }

    private void updateProduct() {
        Product selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select a product to update!");
            return;
        }

        try {
            String name = productNameField.getText().trim();
            String type = typeField.getText().trim();
            String priceText = unitPriceField.getText().trim();
            String stockText = minStockField.getText().trim();

            if (name.isEmpty() || type.isEmpty() || priceText.isEmpty() || stockText.isEmpty()) {
                showAlert("Error", "Please fill in all fields!");
                return;
            }

            BigDecimal unitPrice = new BigDecimal(priceText);
            int minStock = Integer.parseInt(stockText);

            if (unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
                showAlert("Error", "Unit price must be greater than 0!");
                return;
            }

            if (minStock < 0) {
                showAlert("Error", "Minimum stock level cannot be negative!");
                return;
            }

            selected.setProductName(name);
            selected.setType(type);
            selected.setUnitPrice(unitPrice);
            selected.setMinStockLevel(minStock);

            if (productDAO.updateProduct(selected)) {
                tableView.refresh();
                clearForm();
                loadProductTypes();
                updateStatistics();
                showAlert("Success", "Product updated successfully!");
            } else {
                showAlert("Error", "Failed to update product in database!");
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter valid numbers for price and stock level!");
        } catch (Exception e) {
            showAlert("Error", "Error updating product: " + e.getMessage());
        }
    }

    private void deleteProduct() {
        Product selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select a product to delete!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setContentText("Are you sure you want to delete product: " + selected.getProductName() + "?\n\nNote: This will also delete the associated inventory entry if it exists.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean inventoryDeleted = false;
            
            if (inventoryDAO != null) {
                try {
                    inventoryDeleted = inventoryDAO.deleteInventoryByProductId(selected.getProductID());
                } catch (Exception inventoryError) {
                    System.err.println("Failed to delete inventory entry: " + inventoryError.getMessage());
                }
            }

            if (productDAO.deleteProduct(selected.getProductID())) {
                productList.remove(selected);
                clearForm();
                loadProductTypes();
                updateStatistics();

                String successMessage = "Product deleted successfully!";
                if (inventoryDeleted) {
                    successMessage += "\nAssociated inventory entry also deleted.";
                } else if (inventoryDAO != null) {
                    successMessage += "\nNote: Associated inventory entry may still exist.";
                }

                showAlert("Success", successMessage);
            } else {
                showAlert("Error", "Failed to delete product from database!");
            }
        }
    }

    private void updateProductPrice() {
        Product selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select a product to update price!");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(selected.getUnitPrice().toString());
        dialog.setTitle("Update Product Price");
        dialog.setHeaderText("Update price for: " + selected.getProductName());
        dialog.setContentText("New price:");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            try {
                BigDecimal newPrice = new BigDecimal(result.get());

                if (newPrice.compareTo(BigDecimal.ZERO) <= 0) {
                    showAlert("Error", "Price must be greater than 0!");
                    return;
                }

                if (productDAO.updateProductPrice(selected.getProductID(), newPrice)) {
                    selected.setUnitPrice(newPrice);
                    tableView.refresh();
                    updateStatistics();
                    showAlert("Success", "Product price updated successfully!");
                } else {
                    showAlert("Error", "Failed to update product price!");
                }
            } catch (NumberFormatException e) {
                showAlert("Error", "Please enter a valid price!");
            } catch (Exception e) {
                showAlert("Error", "Error updating price: " + e.getMessage());
            }
        }
    }

    private void searchProducts(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            loadProductsFromDatabase();
            return;
        }

        try {
            List<Product> searchResults = productDAO.searchProductsByName(searchText);
            productList.clear();
            productList.addAll(searchResults);
            updateStatistics();
        } catch (Exception e) {
            showAlert("Error", "Error searching products: " + e.getMessage());
        }
    }

    private void filterByType(String type) {
        try {
            List<Product> filteredProducts = productDAO.getProductsByType(type);
            productList.clear();
            productList.addAll(filteredProducts);
            updateStatistics();
        } catch (Exception e) {
            showAlert("Error", "Error filtering products: " + e.getMessage());
        }
    }

    private void applyFilters() {
        try {
            String selectedType = typeFilterCombo.getValue();
            String minPriceText = minPriceField.getText().trim();
            String maxPriceText = maxPriceField.getText().trim();

            if (selectedType != null && !selectedType.equals("All Types")) {
                filterByType(selectedType);
                return;
            }

            if (!minPriceText.isEmpty() || !maxPriceText.isEmpty()) {
                BigDecimal minPrice = minPriceText.isEmpty() ? BigDecimal.ZERO : new BigDecimal(minPriceText);
                BigDecimal maxPrice = maxPriceText.isEmpty() ? new BigDecimal("999999") : new BigDecimal(maxPriceText);

                if (minPrice.compareTo(maxPrice) > 0) {
                    showAlert("Error", "Minimum price cannot be greater than maximum price!");
                    return;
                }

                List<Product> filteredProducts = productDAO.getProductsByPriceRange(minPrice, maxPrice);
                productList.clear();
                productList.addAll(filteredProducts);
                updateStatistics();
            } else {
                loadProductsFromDatabase();
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter valid price values!");
        } catch (Exception e) {
            showAlert("Error", "Error applying filters: " + e.getMessage());
        }
    }

    private void clearFilters() {
        typeFilterCombo.setValue(null);
        minPriceField.clear();
        maxPriceField.clear();
        searchField.clear();
    }

    private void updateStatistics() {
        try {
            int totalProducts = productList.size();
            totalProductsLabel.setText("📦 Total Products: " + totalProducts);

            if (totalProducts > 0) {
                BigDecimal totalPrice = BigDecimal.ZERO;
                for (Product product : productList) {
                    totalPrice = totalPrice.add(product.getUnitPrice());
                }
                double avgPrice = totalPrice.doubleValue() / totalProducts;
                String formattedAvg = String.format("%.2f", avgPrice);
                avgPriceLabel.setText("💰 Average Price: $" + formattedAvg);
                avgPriceLabel.setText("💰 Average Price: $" + avgPrice);
            } else {
                avgPriceLabel.setText("💰 Average Price: $0.00");
            }

        } catch (Exception e) {
            System.err.println("Error updating statistics: " + e.getMessage());
        }
    }

    private void fillFormWithSelectedItem(Product product) {
        productNameField.setText(product.getProductName());
        typeField.setText(product.getType());
        unitPriceField.setText(product.getUnitPrice().toString());
        minStockField.setText(String.valueOf(product.getMinStockLevel()));
    }

    private void clearForm() {
        productNameField.clear();
        typeField.clear();
        unitPriceField.clear();
        minStockField.clear();
        tableView.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public ObservableList<Product> getProductList() {
        return productList;
    }

    public Product getSelectedProduct() {
        return tableView.getSelectionModel().getSelectedItem();
    }

    public int getProductCount() {
        return productList.size();
    }

    public static void openFromMain() {
        Platform.runLater(() -> {
            Stage stage = new Stage();
            ProductGUI productGUI = new ProductGUI(null, null);
            stage.setScene(new Scene(productGUI, 1200, 800));
            stage.setTitle("Product Management");
            stage.show();
        });
    }
}