
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.*;

public class OrderInterface extends VBox {

    private final ObservableList<Order> orders = FXCollections.observableArrayList();
    private final TableView<Order> tableView = new TableView<>();
    private final FilteredList<Order> filteredOrders = new FilteredList<>(orders, p -> true);
    private final SortedList<Order> sortedOrders = new SortedList<>(filteredOrders);
    
    private final TextField searchField = new TextField();
    private final TextField clientField = new TextField();
    private final TextField clientOrderCountField = new TextField();
    private final DatePicker orderDatePicker = new DatePicker();
    private final DatePicker deliveryDatePicker = new DatePicker();
    private final ComboBox<String> statusCombo = new ComboBox<>();
    private final DatePicker filterDatePicker = new DatePicker();
    private final Label dailyOrderCountLabel = new Label("📦 Daily Orders: 0");
    
    private final OrderDAO orderDAO;

    public OrderInterface(OrderDAO orderDAO) {
        this.orderDAO = orderDAO;
        setupGUI();
        loadOrdersFromDatabase();
    }

    private void setupGUI() {
        this.setSpacing(15);
        this.setPadding(new Insets(20));
        this.setAlignment(Pos.TOP_CENTER);
        

        Label titleLabel = new Label("Order Management");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        

        HBox searchBox = createSearchSection();
        

        VBox inputSection = createInputSection();
        

        HBox buttonSection = createButtonSection();
        

        HBox filterSortSection = createFilterSortSection();
        

        createTable();
        
        this.getChildren().addAll(titleLabel, searchBox, inputSection, buttonSection, filterSortSection, tableView);
        VBox.setVgrow(tableView, Priority.ALWAYS);
        
        setupEventHandlers();
    }

    private HBox createSearchSection() {
        HBox searchBox = new HBox();
        searchBox.setSpacing(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        
        Label searchLabel = new Label("Search:");
        searchLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        searchField.setPromptText("Search by Client ID or Status...");
        searchField.setPrefWidth(200);
        
        Button clearSearchBtn = new Button("Clear");
        clearSearchBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        clearSearchBtn.setOnAction(e -> {
            searchField.clear();
            tableView.setItems(sortedOrders);
        });
        
        searchField.textProperty().addListener((obs, oldText, newText) -> {
            searchOrders(newText);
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
        
        
        Label clientLabel = new Label("Client ID:");
        clientLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        clientField.setPromptText("Client ID");
        

        Label orderDateLabel = new Label("Order Date:");
        orderDateLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        orderDatePicker.setPromptText("Select order date");
        orderDatePicker.setValue(LocalDate.now()); 
        

        Label deliveryDateLabel = new Label("Delivery Date:");
        deliveryDateLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        deliveryDatePicker.setPromptText("Select delivery date");
        
        
        Label statusLabel = new Label("Status:");
        statusLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        statusCombo.getItems().addAll("Pending", "Shipped", "Delivered", "Cancelled");
        statusCombo.setPromptText("Select status");
        
       
        Label clientOrderCountLabel = new Label("Client Order Count:");
        clientOrderCountLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        clientOrderCountField.setPromptText("Client Orders Count");
        clientOrderCountField.setEditable(false);
        clientOrderCountField.setStyle("-fx-background-color: #ecf0f1;");
        
        inputGrid.add(clientLabel, 0, 0);
        inputGrid.add(clientField, 1, 0);
        inputGrid.add(orderDateLabel, 2, 0);
        inputGrid.add(orderDatePicker, 3, 0);
        
        inputGrid.add(deliveryDateLabel, 0, 1);
        inputGrid.add(deliveryDatePicker, 1, 1);
        inputGrid.add(statusLabel, 2, 1);
        inputGrid.add(statusCombo, 3, 1);
        
        inputGrid.add(clientOrderCountLabel, 0, 2);
        inputGrid.add(clientOrderCountField, 1, 2);
        
        inputSection.getChildren().add(inputGrid);
        return inputSection;
    }

    private HBox createButtonSection() {
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(15);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button addBtn = new Button("Add Order");
        addBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        addBtn.setOnAction(e -> addOrder());
        
        Button updateBtn = new Button("Update Selected");
        updateBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        updateBtn.setOnAction(e -> updateOrder());
        
        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        deleteBtn.setOnAction(e -> deleteOrder());
        
        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        refreshBtn.setOnAction(e -> loadOrdersFromDatabase());
        
        buttonBox.getChildren().addAll(addBtn, updateBtn, deleteBtn, refreshBtn);
        return buttonBox;
    }

    private HBox createFilterSortSection() {
        HBox filterSortBox = new HBox();
        filterSortBox.setSpacing(15);
        filterSortBox.setAlignment(Pos.CENTER);
        filterSortBox.setPadding(new Insets(10, 0, 0, 0));
        
        Label filterLabel = new Label("Filter by Order Date:");
        filterLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        
        filterDatePicker.setPromptText("Select date to filter");
        filterDatePicker.setPrefWidth(150);
        
        Button filterByDateBtn = new Button("Filter by Date");
        filterByDateBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        filterByDateBtn.setOnAction(e -> filterByDate());
        
        Button sortByClientBtn = new Button("Sort by Client ID");
        sortByClientBtn.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        sortByClientBtn.setOnAction(e -> sortByClientID());
        
        Button sortByDateBtn = new Button("Sort by Order Date");
        sortByDateBtn.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        sortByDateBtn.setOnAction(e -> sortByOrderDate());
        
        Button showAllBtn = new Button("Show All");
        showAllBtn.setStyle("-fx-background-color: #16a085; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        showAllBtn.setOnAction(e -> showAllOrders());
        
        dailyOrderCountLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        filterSortBox.getChildren().addAll(filterLabel, filterDatePicker, filterByDateBtn, 
                                         new Separator(), sortByClientBtn, sortByDateBtn, showAllBtn,
                                         new Separator(), dailyOrderCountLabel);
        return filterSortBox;
    }

    private void createTable() {
        TableColumn<Order, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("orderID"));
        idCol.setPrefWidth(60);

        TableColumn<Order, Integer> clientCol = new TableColumn<>("Client ID");
        clientCol.setCellValueFactory(new PropertyValueFactory<>("clientID"));
        clientCol.setPrefWidth(100);

        TableColumn<Order, LocalDate> odCol = new TableColumn<>("Order Date");
        odCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getOrderDate()));
        odCol.setPrefWidth(120);

        TableColumn<Order, LocalDate> ddCol = new TableColumn<>("Delivery Date");
        ddCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getDeliveryDate()));
        ddCol.setPrefWidth(120);

        TableColumn<Order, String> stCol = new TableColumn<>("Status");
        stCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getStatus()));
        stCol.setCellFactory(ComboBoxTableCell.forTableColumn("Pending", "Shipped", "Delivered", "Cancelled"));
        stCol.setOnEditCommit(e -> {
            Order order = e.getRowValue();
            order.setStatus(e.getNewValue());
            if (orderDAO.updateOrder(order)) {
                showAlert("Success", "Order status updated successfully!");
            } else {
                showAlert("Error", "Failed to update order status!");
                tableView.refresh();
            }
        });
        stCol.setPrefWidth(100);

        tableView.getColumns().addAll(idCol, clientCol, odCol, ddCol, stCol);
        tableView.setItems(sortedOrders);
        tableView.setEditable(true);
        
        tableView.setOnMouseClicked(e -> {
            Order selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                populateFields(selected);
            }
        });
    }

    private void setupEventHandlers() {
        filterDatePicker.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null) {
                filteredOrders.setPredicate(order -> true);
            } else {
                filteredOrders.setPredicate(order -> order.getOrderDate().equals(newVal));
            }
            updateDailyOrderCount();
        });

       
        clientField.textProperty().addListener((obs, oldVal, newVal) -> {
            try {
                if (newVal != null && !newVal.trim().isEmpty()) {
                    int id = Integer.parseInt(newVal);
                    try {
                        int count = orderDAO.getOrderCountByClient(id);
                        clientOrderCountField.setText(String.valueOf(count));
                    } catch (Exception dbException) {
                        long count = orders.stream()
                                .filter(order -> order.getClientID() == id)
                                .count();
                        clientOrderCountField.setText(String.valueOf(count));
                        System.err.println("Database count failed, using local count: " + dbException.getMessage());
                    }
                } else {
                    clientOrderCountField.setText("0");
                }
            } catch (NumberFormatException e) {
                clientOrderCountField.setText("0");
            }
        });
    }

    private void loadOrdersFromDatabase() {
        try {
            orders.clear();
            List<Order> ordersFromDB = orderDAO.getAllOrders();
            orders.addAll(ordersFromDB);
            updateDailyOrderCount();
            
            if (!clientField.getText().trim().isEmpty()) {
                try {
                    int clientId = Integer.parseInt(clientField.getText().trim());
                    int count = orderDAO.getOrderCountByClient(clientId);
                    clientOrderCountField.setText(String.valueOf(count));
                } catch (NumberFormatException e) {
                }
            }
            
            System.out.println("Loaded " + ordersFromDB.size() + " orders from database");
        } catch (Exception e) {
            showAlert("Error", "Failed to load orders from database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void addOrder() {
        try {
            String clientText = clientField.getText().trim();
            LocalDate orderDate = orderDatePicker.getValue();
            LocalDate deliveryDate = deliveryDatePicker.getValue();
            String status = statusCombo.getValue();
            
            if (clientText.isEmpty() || orderDate == null) {
                showAlert("Error", "Client ID and Order Date are required!");
                return;
            }
            
            if (status == null || status.isEmpty()) {
                status = "Pending";
            }
            
            int clientID = Integer.parseInt(clientText);
            Order newOrder = new Order(clientID, orderDate);
            if (deliveryDate != null) {
                newOrder.setDeliveryDate(deliveryDate);
            }
            newOrder.setStatus(status);
            
            if (orderDAO.addOrder(newOrder)) {
                orders.add(newOrder);
                showAlert("Success", "Order added successfully with ID: " + newOrder.getOrderID());
                clearFields();
                updateDailyOrderCount();
             
                updateClientOrderCount(clientID);
            } else {
                showAlert("Error", "Failed to add order to database!");
            }
            
        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid number for Client ID!");
        } catch (Exception ex) {
            showAlert("Error", "Error adding order: " + ex.getMessage());
        }
    }

    private void updateOrder() {
        Order selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select an order to update!");
            return;
        }
        
        try {
            String clientText = clientField.getText().trim();
            LocalDate orderDate = orderDatePicker.getValue();
            LocalDate deliveryDate = deliveryDatePicker.getValue();
            String status = statusCombo.getValue();
            
            if (clientText.isEmpty() || orderDate == null) {
                showAlert("Error", "Client ID and Order Date are required!");
                return;
            }
            
            selected.setClientID(Integer.parseInt(clientText));
            selected.setOrderDate(orderDate);
            selected.setDeliveryDate(deliveryDate);
            if (status != null) {
                selected.setStatus(status);
            }
            
         
            if (orderDAO.updateOrder(selected)) {
                tableView.refresh();
                showAlert("Success", "Order updated successfully!");
                clearFields();
                updateDailyOrderCount();
            } else {
                showAlert("Error", "Failed to update order in database!");
            }
            
        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid number for Client ID!");
        } catch (Exception ex) {
            showAlert("Error", "Error updating order: " + ex.getMessage());
        }
    }

    private void deleteOrder() {
        Order selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select an order to delete!");
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setContentText("Are you sure you want to delete Order ID: " + selected.getOrderID() + "?");
        
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            int clientID = selected.getClientID(); 
          
            if (orderDAO.deleteOrder(selected.getOrderID())) {
                orders.remove(selected);
                showAlert("Success", "Order deleted successfully!");
                clearFields();
                updateDailyOrderCount();
                // Refresh client order count if client field matches deleted order
                try {
                    if (!clientField.getText().trim().isEmpty() && 
                        Integer.parseInt(clientField.getText().trim()) == clientID) {
                        updateClientOrderCount(clientID);
                    }
                } catch (NumberFormatException e) {
                 
                }
            } else {
                showAlert("Error", "Failed to delete order from database!");
            }
        }
    }

    private void filterByDate() {
        LocalDate selectedDate = filterDatePicker.getValue();
        if (selectedDate == null) {
            showAlert("Error", "Please select a date to filter by!");
            return;
        }
        
        filteredOrders.setPredicate(order -> order.getOrderDate().equals(selectedDate));
        updateDailyOrderCount();
        
        if (filteredOrders.isEmpty()) {
            showAlert("Information", "No orders found for the selected date: " + selectedDate);
        }
    }

    private void sortByClientID() {
        ObservableList<Order> sortedOrdersList = FXCollections.observableArrayList(orders);
        sortedOrdersList.sort((a, b) -> Integer.compare(a.getClientID(), b.getClientID()));
        tableView.setItems(sortedOrdersList);
    }

    private void sortByOrderDate() {
        ObservableList<Order> sortedOrdersList = FXCollections.observableArrayList(orders);
        sortedOrdersList.sort((a, b) -> a.getOrderDate().compareTo(b.getOrderDate()));
        tableView.setItems(sortedOrdersList);
    }

    private void showAllOrders() {
        searchField.clear();
        filterDatePicker.setValue(null);
        filteredOrders.setPredicate(order -> true);
        tableView.setItems(sortedOrders);
        updateDailyOrderCount();
    }

    private void searchOrders(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            filteredOrders.setPredicate(order -> true);
            return;
        }
        
        filteredOrders.setPredicate(order -> {
            String lowerCaseFilter = searchText.toLowerCase();
            return String.valueOf(order.getClientID()).contains(lowerCaseFilter) ||
                   order.getStatus().toLowerCase().contains(lowerCaseFilter);
        });
    }

  
    private void populateFields(Order order) {
        clientField.setText(String.valueOf(order.getClientID()));
        orderDatePicker.setValue(order.getOrderDate());
        deliveryDatePicker.setValue(order.getDeliveryDate());
        statusCombo.setValue(order.getStatus());
        
        // Update client order count when order is selected
        updateClientOrderCount(order.getClientID());
    }

    private void updateClientOrderCount(int clientID) {
        try {
            int count = orderDAO.getOrderCountByClient(clientID);
            clientOrderCountField.setText(String.valueOf(count));
        } catch (Exception e) {
        
            long count = orders.stream()
                    .filter(order -> order.getClientID() == clientID)
                    .count();
            clientOrderCountField.setText(String.valueOf(count));
        }
    }

    private void clearFields() {
        clientField.clear();
        clientOrderCountField.clear();
        orderDatePicker.setValue(LocalDate.now());
        deliveryDatePicker.setValue(null);
        statusCombo.setValue(null);
        tableView.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void updateDailyOrderCount() {
        LocalDate selectedDate = filterDatePicker.getValue();
        if (selectedDate == null) {
            dailyOrderCountLabel.setText("📦 Total Orders: " + orders.size());
        } else {
            long count = orders.stream().filter(order -> order.getOrderDate().equals(selectedDate)).count();
            dailyOrderCountLabel.setText("📦 Daily Orders: " + count);
        }
    }

 
    public ObservableList<Order> getOrders() {
        return orders;
    }

    public Order getSelectedOrder() {
        return tableView.getSelectionModel().getSelectedItem();
    }

    public int getOrderCount() {
        return orders.size();
    }

 
    public static void openFromMain() {
        Platform.runLater(() -> {
            Stage stage = new Stage();
            stage.setTitle("Order Management");
            stage.show();
        });
    }
}