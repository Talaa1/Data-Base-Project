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

public class OrderDetailsInterface extends VBox {

    private final ObservableList<OrderDetails> orderDetailsList = FXCollections.observableArrayList();
    private final TableView<OrderDetails> tableView = new TableView<>();

    private final TextField orderIdField = new TextField();
    private final TextField productIdField = new TextField();
    private final TextField quantityField = new TextField();
    private final TextField unitPriceField = new TextField();
    private final TextField totalValueField = new TextField();
    private final TextField searchField = new TextField();

    private final Label productInfoLabel = new Label("Product Info: Not selected");
    private final Label productNameLabel = new Label("Product: -");
    private final Label productTypeLabel = new Label("Type: -");

    private final OrderDetailsDAO orderDetailsDAO;
    private final ProductDAO productDAO;

    public OrderDetailsInterface(OrderDetailsDAO orderDetailsDAO, ProductDAO productDAO) {
        this.orderDetailsDAO = orderDetailsDAO;
        this.productDAO = productDAO;
        setupGUI();
        loadOrderDetailsFromDatabase();
    }

    public OrderDetailsInterface(OrderDetailsDAO orderDetailsDAO) {
        this(orderDetailsDAO, null);
    }

    private void setupGUI() {
        this.setSpacing(20);
        this.setPadding(new Insets(20));

        Label titleLabel = new Label("Order Details Management");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        HBox searchBox = createSearchSection();
        VBox productInfoSection = createProductInfoSection();
        GridPane inputForm = createInputForm();
        HBox buttonBox = createButtonSection();
        createTable();

        this.getChildren().addAll(titleLabel, searchBox, productInfoSection, inputForm, buttonBox, tableView);
        VBox.setVgrow(tableView, Priority.ALWAYS);

        setupEventHandlers();
    }

    private HBox createSearchSection() {
        HBox searchBox = new HBox();
        searchBox.setSpacing(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        Label searchLabel = new Label("Search:");
        searchLabel.setStyle("-fx-font-weight: bold;");

        searchField.setPromptText("Search by Order ID or Product ID...");
        searchField.setPrefWidth(300);

        Button clearBtn = new Button("Clear");
        clearBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");
        clearBtn.setOnAction(e -> {
            searchField.clear();
            loadOrderDetailsFromDatabase();
        });

        searchBox.getChildren().addAll(searchLabel, searchField, clearBtn);
        return searchBox;
    }

    private VBox createProductInfoSection() {
        VBox productInfoSection = new VBox();
        productInfoSection.setSpacing(5);
        productInfoSection.setPadding(new Insets(10));
        productInfoSection.setStyle("-fx-background-color: #f8f9fa; -fx-border-radius: 8px; -fx-border-color: #dee2e6; -fx-border-width: 1px;");

        Label sectionTitle = new Label("Product Information");
        sectionTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        productInfoLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #27ae60;");
        productNameLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #2c3e50;");
        productTypeLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #2c3e50;");

        productInfoSection.getChildren().addAll(sectionTitle, productInfoLabel, productNameLabel, productTypeLabel);
        return productInfoSection;
    }

    private GridPane createInputForm() {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setAlignment(Pos.CENTER);

        Label orderIdLabel = new Label("Order ID:");
        orderIdLabel.setStyle("-fx-font-weight: bold;");
        orderIdField.setPromptText("Enter Order ID");

        Label productIdLabel = new Label("Product ID:");
        productIdLabel.setStyle("-fx-font-weight: bold;");
        productIdField.setPromptText("Enter Product ID (price will auto-load)");
        productIdField.setStyle("-fx-background-color: #f0f8ff;");

        Label quantityLabel = new Label("Quantity:");
        quantityLabel.setStyle("-fx-font-weight: bold;");
        quantityField.setPromptText("Enter Quantity");

        Label unitPriceLabel = new Label("Unit Price:");
        unitPriceLabel.setStyle("-fx-font-weight: bold;");
        unitPriceField.setPromptText("Unit Price (auto-loaded from Product)");
        unitPriceField.setStyle("-fx-background-color: #f0f8ff;");

        Label totalValueLabel = new Label("Total Value:");
        totalValueLabel.setStyle("-fx-font-weight: bold;");
        totalValueField.setPromptText("Total Value");
        totalValueField.setEditable(false);
        totalValueField.setStyle("-fx-background-color: #f0f0f0;");

        grid.add(orderIdLabel, 0, 0);
        grid.add(orderIdField, 1, 0);
        grid.add(productIdLabel, 2, 0);
        grid.add(productIdField, 3, 0);

        grid.add(quantityLabel, 0, 1);
        grid.add(quantityField, 1, 1);
        grid.add(unitPriceLabel, 2, 1);
        grid.add(unitPriceField, 3, 1);

        grid.add(totalValueLabel, 0, 2);
        grid.add(totalValueField, 1, 2);

        return grid;
    }

    private HBox createButtonSection() {
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button addBtn = new Button("Add Detail");
        addBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-padding: 10px;");
        addBtn.setOnAction(e -> addOrderDetail());

        Button updateBtn = new Button("Update Selected");
        updateBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-padding: 10px;");
        updateBtn.setOnAction(e -> updateOrderDetail());

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-padding: 10px;");
        deleteBtn.setOnAction(e -> deleteOrderDetail());

        Button clearBtn = new Button("Clear All Fields");
        clearBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-padding: 10px;");
        clearBtn.setOnAction(e -> clearForm());

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 10px;");
        refreshBtn.setOnAction(e -> loadOrderDetailsFromDatabase());

        buttonBox.getChildren().addAll(addBtn, updateBtn, deleteBtn, clearBtn, refreshBtn);
        return buttonBox;
    }

    private void createTable() {
        TableColumn<OrderDetails, Integer> orderIdCol = new TableColumn<>("Order ID");
        orderIdCol.setCellValueFactory(new PropertyValueFactory<>("orderID"));
        orderIdCol.setPrefWidth(100);

        TableColumn<OrderDetails, Integer> productIdCol = new TableColumn<>("Product ID");
        productIdCol.setCellValueFactory(new PropertyValueFactory<>("productID"));
        productIdCol.setPrefWidth(100);

        TableColumn<OrderDetails, Integer> quantityCol = new TableColumn<>("Quantity");
        quantityCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        quantityCol.setPrefWidth(100);

        TableColumn<OrderDetails, BigDecimal> priceCol = new TableColumn<>("Unit Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        priceCol.setPrefWidth(120);

        TableColumn<OrderDetails, String> totalCol = new TableColumn<>("Total Value");
        totalCol.setCellValueFactory(cellData -> {
            OrderDetails detail = cellData.getValue();
            BigDecimal total = detail.getUnitPrice().multiply(BigDecimal.valueOf(detail.getQuantity()));
            return new javafx.beans.property.SimpleStringProperty("$" + total.toString());
        });
        totalCol.setPrefWidth(120);

        tableView.getColumns().addAll(orderIdCol, productIdCol, quantityCol, priceCol, totalCol);
        tableView.setItems(orderDetailsList);

        tableView.setOnMouseClicked(e -> {
            OrderDetails selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                fillFormWithSelectedItem(selected);
                loadProductInfo(selected.getProductID());
            }
        });
    }

    private void setupEventHandlers() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            searchOrderDetails(newValue);
        });

        productIdField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.trim().isEmpty() && !newValue.equals(oldValue)) {
                Platform.runLater(() -> {
                    try {
                        Integer.parseInt(newValue.trim());
                        validateAndLoadProduct();
                    } catch (NumberFormatException e) {
                        clearProductInfo();
                    }
                });
            } else if (newValue == null || newValue.trim().isEmpty()) {
                clearProductInfo();
            }
        });

        quantityField.textProperty().addListener((observable, oldValue, newValue) -> {
            calculateTotal();
        });

        unitPriceField.textProperty().addListener((observable, oldValue, newValue) -> {
            calculateTotal();
        });
    }

    private void validateAndLoadProduct() {
        try {
            String productIdText = productIdField.getText().trim();
            
            if (productIdText.isEmpty()) {
                clearProductInfo();
                return;
            }

            if (productDAO == null) {
                showAlert("Warning", "Product validation system not available. Please verify Product ID manually.");
                return;
            }

            int productId = Integer.parseInt(productIdText);
            Product product = productDAO.getProductById(productId);
            
            if (product != null) {
                unitPriceField.setText(product.getUnitPrice().toString());
                unitPriceField.setStyle("-fx-background-color: #e8f5e8;");
                productIdField.setStyle("-fx-background-color: #e8f5e8;");
                
                loadProductInfo(productId);
                calculateTotal();
                    
            } else {
                unitPriceField.clear();
                unitPriceField.setStyle("-fx-background-color: #ffe8e8;");
                productIdField.setStyle("-fx-background-color: #ffe8e8;");
                clearProductInfo();
                
                showAlert("Product Not Found", 
                    "Product ID " + productId + " does not exist in the system.\n" +
                    "Please verify the Product ID or add the product first.");
            }

        } catch (NumberFormatException e) {
            unitPriceField.clear();
            unitPriceField.setStyle("-fx-background-color: #f0f8ff;");
            productIdField.setStyle("-fx-background-color: #f0f8ff;");
            clearProductInfo();
            showAlert("Error", "Please enter a valid Product ID number.");
        } catch (Exception e) {
            showAlert("Error", "Error validating product: " + e.getMessage());
        }
    }

    private void loadProductInfo(int productId) {
        try {
            if (productDAO == null) {
                clearProductInfo();
                return;
            }

            Product product = productDAO.getProductById(productId);
            
            if (product != null) {
                productInfoLabel.setText("Product Info: Found");
                productInfoLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #27ae60;");
                productNameLabel.setText("Product: " + product.getProductName());
                productTypeLabel.setText("Type: " + product.getType());
            } else {
                clearProductInfo();
            }
        } catch (Exception e) {
            clearProductInfo();
        }
    }

    private void clearProductInfo() {
        productInfoLabel.setText("Product Info: Not selected");
        productInfoLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #6c757d;");
        productNameLabel.setText("Product: -");
        productTypeLabel.setText("Type: -");
    }

    private void loadOrderDetailsFromDatabase() {
        try {
            orderDetailsList.clear();
            List<OrderDetails> detailsFromDB = orderDetailsDAO.getAllOrderDetails();
            orderDetailsList.addAll(detailsFromDB);
        } catch (Exception e) {
            showAlert("Error", "Failed to load order details: " + e.getMessage());
        }
    }

    private void addOrderDetail() {
        try {
            String orderIdText = orderIdField.getText().trim();
            String productIdText = productIdField.getText().trim();
            String quantityText = quantityField.getText().trim();
            String priceText = unitPriceField.getText().trim();

            if (orderIdText.isEmpty() || productIdText.isEmpty() || 
                quantityText.isEmpty() || priceText.isEmpty()) {
                showAlert("Error", "Please fill in all fields!");
                return;
            }

            int orderId = Integer.parseInt(orderIdText);
            int productId = Integer.parseInt(productIdText);
            int quantity = Integer.parseInt(quantityText);
            BigDecimal unitPrice = new BigDecimal(priceText);

            if (quantity <= 0) {
                showAlert("Error", "Quantity must be greater than 0!");
                return;
            }

            if (unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
                showAlert("Error", "Unit price must be greater than 0!");
                return;
            }

            if (productDAO != null && !productDAO.productExists(productId)) {
                showAlert("Error", "Product ID " + productId + " does not exist in the system!\nPlease add the product first or use a valid Product ID.");
                return;
            }

            if (orderDetailsDAO.orderDetailExists(orderId, productId)) {
                showAlert("Error", "Order detail for Order ID " + orderId + " and Product ID " + productId + " already exists!");
                return;
            }

            OrderDetails newDetail = new OrderDetails(orderId, productId, quantity, unitPrice);

            if (orderDetailsDAO.addOrderDetail(newDetail)) {
                orderDetailsList.add(newDetail);
                clearForm();
                showAlert("Success", "Order detail added successfully!\n" +
                         "Order ID: " + orderId + "\n" +
                         "Product ID: " + productId + "\n" +
                         "Total Value: $" + unitPrice.multiply(BigDecimal.valueOf(quantity)));
            } else {
                showAlert("Error", "Failed to add order detail to database!");
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter valid numbers!");
        } catch (Exception e) {
            showAlert("Error", "Error adding order detail: " + e.getMessage());
        }
    }

    private void updateOrderDetail() {
        OrderDetails selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select an order detail to update!");
            return;
        }

        try {
            String orderIdText = orderIdField.getText().trim();
            String productIdText = productIdField.getText().trim();
            String quantityText = quantityField.getText().trim();
            String priceText = unitPriceField.getText().trim();

            if (orderIdText.isEmpty() || productIdText.isEmpty() || 
                quantityText.isEmpty() || priceText.isEmpty()) {
                showAlert("Error", "Please fill in all fields!");
                return;
            }

            int orderId = Integer.parseInt(orderIdText);
            int productId = Integer.parseInt(productIdText);
            int quantity = Integer.parseInt(quantityText);
            BigDecimal unitPrice = new BigDecimal(priceText);

            if (quantity <= 0) {
                showAlert("Error", "Quantity must be greater than 0!");
                return;
            }

            if (unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
                showAlert("Error", "Unit price must be greater than 0!");
                return;
            }

            if (productDAO != null && !productDAO.productExists(productId)) {
                showAlert("Error", "Product ID " + productId + " does not exist in the system!");
                return;
            }

            selected.setOrderID(orderId);
            selected.setProductID(productId);
            selected.setQuantity(quantity);
            selected.setUnitPrice(unitPrice);

            if (orderDetailsDAO.updateOrderDetail(selected)) {
                tableView.refresh();
                clearForm();
                showAlert("Success", "Order detail updated successfully!");
            } else {
                showAlert("Error", "Failed to update order detail in database!");
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter valid numbers!");
        } catch (Exception e) {
            showAlert("Error", "Error updating order detail: " + e.getMessage());
        }
    }

    private void deleteOrderDetail() {
        OrderDetails selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select an order detail to delete!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setContentText("Are you sure you want to delete this order detail?\n" +
                              "Order ID: " + selected.getOrderID() + "\n" +
                              "Product ID: " + selected.getProductID());

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (orderDetailsDAO.deleteOrderDetail(selected.getOrderID(), selected.getProductID())) {
                orderDetailsList.remove(selected);
                clearForm();
                showAlert("Success", "Order detail deleted successfully!");
            } else {
                showAlert("Error", "Failed to delete order detail from database!");
            }
        }
    }

    private void searchOrderDetails(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            loadOrderDetailsFromDatabase();
            return;
        }

        orderDetailsList.clear();

        try {
            List<OrderDetails> allDetails = orderDetailsDAO.getAllOrderDetails();
            
            for (OrderDetails detail : allDetails) {
                String orderIdStr = String.valueOf(detail.getOrderID());
                String productIdStr = String.valueOf(detail.getProductID());
                
                if (orderIdStr.contains(searchText) || productIdStr.contains(searchText)) {
                    orderDetailsList.add(detail);
                }
            }
        } catch (Exception e) {
            showAlert("Error", "Error searching order details: " + e.getMessage());
        }
    }

    private void fillFormWithSelectedItem(OrderDetails detail) {
        orderIdField.setText(String.valueOf(detail.getOrderID()));
        productIdField.setText(String.valueOf(detail.getProductID()));
        quantityField.setText(String.valueOf(detail.getQuantity()));
        unitPriceField.setText(detail.getUnitPrice().toString());
        
        productIdField.setStyle("-fx-background-color: white;");
        unitPriceField.setStyle("-fx-background-color: white;");
        
        calculateTotal();
    }

    private void calculateTotal() {
        try {
            String quantityText = quantityField.getText().trim();
            String priceText = unitPriceField.getText().trim();

            if (!quantityText.isEmpty() && !priceText.isEmpty()) {
                int quantity = Integer.parseInt(quantityText);
                BigDecimal price = new BigDecimal(priceText);
                BigDecimal total = price.multiply(BigDecimal.valueOf(quantity));
                totalValueField.setText("$" + total.toString());
            } else {
                totalValueField.setText("");
            }
        } catch (NumberFormatException e) {
            totalValueField.setText("");
        }
    }

    private void clearForm() {
        orderIdField.clear();
        productIdField.clear();
        quantityField.clear();
        unitPriceField.clear();
        totalValueField.clear();
        tableView.getSelectionModel().clearSelection();
        
        productIdField.setStyle("-fx-background-color: #f0f8ff;");
        unitPriceField.setStyle("-fx-background-color: #f0f8ff;");
        
        clearProductInfo();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public ObservableList<OrderDetails> getOrderDetailsList() {
        return orderDetailsList;
    }

    public OrderDetails getSelectedOrderDetail() {
        return tableView.getSelectionModel().getSelectedItem();
    }

    public int getOrderDetailsCount() {
        return orderDetailsList.size();
    }

    public static void openFromMain() {
        Platform.runLater(() -> {
            Stage stage = new Stage();
            OrderDetailsInterface orderDetailsInterface = new OrderDetailsInterface(null, null);
            stage.setScene(new Scene(orderDetailsInterface, 1000, 700));
            stage.setTitle("Order Details Management");
            stage.show();
        });
    }
}