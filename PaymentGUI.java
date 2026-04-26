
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
import java.util.Comparator;

public class PaymentGUI extends VBox {

  
    private final ObservableList<Payment> paymentsList = FXCollections.observableArrayList();
    private final TableView<Payment> tableView = new TableView<>();


    private final TextField orderIdField = new TextField();
    private final TextField amountField = new TextField();
    private final DatePicker datePicker = new DatePicker();
    private final TextField methodField = new TextField();
    private final TextField statusField = new TextField();
    private final TextField searchField = new TextField();

  
    private final Label totalPaymentsLabel = new Label("💳 Total Payments: 0");
    private final Label selectedPaymentLabel = new Label("📋 No payment selected");
    private final Label totalAmountLabel = new Label("💰 Total Amount: $0.00");


    private final PaymentDAO paymentDAO;
    private final OrderDetailsDAO orderDetailsDAO;


    public PaymentGUI(PaymentDAO paymentDAO, OrderDetailsDAO orderDetailsDAO) {
        this.paymentDAO = paymentDAO;
        this.orderDetailsDAO = orderDetailsDAO;
        setupGUI();
        loadPaymentsFromDatabase();
        updateStatistics();
    }


    public PaymentGUI(PaymentDAO paymentDAO) {
        this(paymentDAO, null);
    }

    private void setupGUI() {
        this.setSpacing(20);
        this.setPadding(new Insets(20));

        Label titleLabel = new Label("Payment Management");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        HBox searchBox = createSearchSection();

       
        GridPane inputForm = createInputForm();

      
        HBox buttonBox = createButtonSection();

       
        HBox statsBox = createStatisticsSection();

        createTable();

        this.getChildren().addAll(titleLabel, searchBox, inputForm, buttonBox, statsBox, tableView);
        VBox.setVgrow(tableView, Priority.ALWAYS);

        setupEventHandlers();
    }

    private HBox createSearchSection() {
        HBox searchBox = new HBox();
        searchBox.setSpacing(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);

        Label searchLabel = new Label("Search:");
        searchLabel.setStyle("-fx-font-weight: bold;");

        searchField.setPromptText("Search by Order ID, Status, or Method...");
        searchField.setPrefWidth(250);

        Button clearBtn = new Button("Clear");
        clearBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");
        clearBtn.setOnAction(e -> {
            searchField.clear();
            loadPaymentsFromDatabase();
        });

        Button showAllBtn = new Button("Show All");
        showAllBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        showAllBtn.setOnAction(e -> loadPaymentsFromDatabase());

        searchBox.getChildren().addAll(searchLabel, searchField, clearBtn, showAllBtn);
        return searchBox;
    }

    private GridPane createInputForm() {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setAlignment(Pos.CENTER);

        Label orderIdLabel = new Label("Order ID:");
        orderIdLabel.setStyle("-fx-font-weight: bold;");
        orderIdField.setPromptText("Enter order ID (amount will auto-calculate)");

        Label amountLabel = new Label("Amount:");
        amountLabel.setStyle("-fx-font-weight: bold;");
        amountField.setPromptText("Amount (auto-calculated from Order ID)");
        amountField.setStyle("-fx-background-color: #f0f8ff;");


        Button calculateBtn = new Button("📊 Calculate");
        calculateBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px;");
        calculateBtn.setOnAction(e -> calculateAmountFromOrderId());


        Label dateLabel = new Label("Payment Date:");
        dateLabel.setStyle("-fx-font-weight: bold;");
        datePicker.setPromptText("Select date");


        Label methodLabel = new Label("Method:");
        methodLabel.setStyle("-fx-font-weight: bold;");
        methodField.setPromptText("Enter payment method");

        Label statusLabel = new Label("Status:");
        statusLabel.setStyle("-fx-font-weight: bold;");
        statusField.setPromptText("Enter status");


        grid.add(orderIdLabel, 0, 0);
        grid.add(orderIdField, 1, 0);
        grid.add(calculateBtn, 2, 0);

        grid.add(amountLabel, 0, 1);
        grid.add(amountField, 1, 1);

        grid.add(dateLabel, 0, 2);
        grid.add(datePicker, 1, 2);
        grid.add(methodLabel, 2, 2);
        grid.add(methodField, 3, 2);

        grid.add(statusLabel, 0, 3);
        grid.add(statusField, 1, 3);

        return grid;
    }

    private HBox createButtonSection() {
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button addBtn = new Button("Add Payment");
        addBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-padding: 10px;");
        addBtn.setOnAction(e -> addPayment());

        Button updateBtn = new Button("Update Selected");
        updateBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-padding: 10px;");
        updateBtn.setOnAction(e -> updatePayment());

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-padding: 10px;");
        deleteBtn.setOnAction(e -> deletePayment());

        Button clearBtn = new Button("Clear All Fields");
        clearBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-padding: 10px;");
        clearBtn.setOnAction(e -> clearForm());

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 10px;");
        refreshBtn.setOnAction(e -> {
            loadPaymentsFromDatabase();
            updateStatistics();
        });

        Button sortBtn = new Button("Sort by Date");
        sortBtn.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-padding: 10px;");
        sortBtn.setOnAction(e -> paymentsList.sort(Comparator.comparing(Payment::getPaymentDate)));

        buttonBox.getChildren().addAll(addBtn, updateBtn, deleteBtn, clearBtn, refreshBtn, sortBtn);
        return buttonBox;
    }

    private HBox createStatisticsSection() {
        HBox statsBox = new HBox();
        statsBox.setSpacing(30);
        statsBox.setAlignment(Pos.CENTER);
        statsBox.setPadding(new Insets(10));
        statsBox.setStyle("-fx-background-color: #f8f9fa; -fx-border-radius: 8px;");

        totalPaymentsLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        selectedPaymentLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #27ae60;");
        totalAmountLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #8e44ad;");

        statsBox.getChildren().addAll(totalPaymentsLabel, selectedPaymentLabel, totalAmountLabel);
        return statsBox;
    }

    private void createTable() {
        TableColumn<Payment, Integer> paymentIdCol = new TableColumn<>("Payment ID");
        paymentIdCol.setCellValueFactory(new PropertyValueFactory<>("paymentID"));
        paymentIdCol.setPrefWidth(100);

        TableColumn<Payment, Integer> orderIdCol = new TableColumn<>("Order ID");
        orderIdCol.setCellValueFactory(new PropertyValueFactory<>("orderID"));
        orderIdCol.setPrefWidth(100);

        TableColumn<Payment, BigDecimal> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));
        amountCol.setPrefWidth(120);

        TableColumn<Payment, LocalDate> dateCol = new TableColumn<>("Payment Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("paymentDate"));
        dateCol.setPrefWidth(150);

        TableColumn<Payment, String> methodCol = new TableColumn<>("Method");
        methodCol.setCellValueFactory(new PropertyValueFactory<>("method"));
        methodCol.setPrefWidth(150);

        TableColumn<Payment, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(120);

        tableView.getColumns().addAll(paymentIdCol, orderIdCol, amountCol, dateCol, methodCol, statusCol);
        tableView.setItems(paymentsList);

        tableView.setOnMouseClicked(e -> {
            Payment selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                fillFormWithSelectedItem(selected);
                selectedPaymentLabel.setText("📋 Selected: Payment ID " + selected.getPaymentID());
            }
        });
    }

    private void setupEventHandlers() {
       
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            searchPayments(newValue);
        });

       
        orderIdField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.trim().isEmpty() && !newValue.equals(oldValue)) {
                
                Platform.runLater(() -> {
                    try {
                        Integer.parseInt(newValue.trim());
                        calculateAmountFromOrderId();
                    } catch (NumberFormatException e) {
                        
                    }
                });
            }
        });
    }

 
    private void calculateAmountFromOrderId() {
        try {
            String orderIdText = orderIdField.getText().trim();
            
            if (orderIdText.isEmpty()) {
                amountField.clear();
                return;
            }

            if (orderDetailsDAO == null) {
                showAlert("Warning", "Order details system not available. Please enter amount manually.");
                return;
            }

            int orderId = Integer.parseInt(orderIdText);
            
          
            BigDecimal totalAmount = orderDetailsDAO.getTotalValueByOrder(orderId);
            
            if (totalAmount.compareTo(BigDecimal.ZERO) > 0) {
                amountField.setText(totalAmount.toString());
                amountField.setStyle("-fx-background-color: #e8f5e8;");
                
               
                showInfoMessage("Order Total", 
                    "Order ID " + orderId + " total amount: $" + totalAmount + 
                    "\n(Calculated from order details)");
            } else {
                amountField.clear();
                amountField.setStyle("-fx-background-color: #ffe8e8;"); 
                showAlert("Information", "No order details found for Order ID " + orderId + 
                         "\nPlease verify the Order ID or enter amount manually.");
            }

        } catch (NumberFormatException e) {
            amountField.clear();
            amountField.setStyle("-fx-background-color: #f0f8ff;");
            showAlert("Error", "Please enter a valid Order ID number.");
        } catch (Exception e) {
            showAlert("Error", "Error calculating order total: " + e.getMessage());
        }
    }

    private void loadPaymentsFromDatabase() {
        try {
            paymentsList.clear();
            List<Payment> paymentsFromDB = paymentDAO.getAllPayments();
            paymentsList.addAll(paymentsFromDB);
            updateStatistics();
        } catch (Exception e) {
            showAlert("Error", "Failed to load payments: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void addPayment() {
        try {
            String orderIdText = orderIdField.getText().trim();
            String amountText = amountField.getText().trim();
            LocalDate date = datePicker.getValue();
            String method = methodField.getText().trim();
            String status = statusField.getText().trim();

            if (orderIdText.isEmpty() || amountText.isEmpty() || date == null || 
                method.isEmpty() || status.isEmpty()) {
                showAlert("Error", "Please fill in all fields!");
                return;
            }

            int orderId = Integer.parseInt(orderIdText);
            BigDecimal amount = new BigDecimal(amountText);

            Payment newPayment = new Payment();
            newPayment.setOrderID(orderId);
            newPayment.setAmount(amount);
            newPayment.setPaymentDate(date);
            newPayment.setMethod(method);
            newPayment.setStatus(status);

            if (paymentDAO.addPayment(newPayment)) {
                loadPaymentsFromDatabase();
                clearForm();
                showAlert("Success", "Payment added successfully!\n" + 
                         "Payment ID: " + newPayment.getPaymentID() + "\n" + 
                         "Order ID: " + newPayment.getOrderID() + "\n" +
                         "Amount: $" + newPayment.getAmount());
            } else {
                showAlert("Error", "Failed to add payment to database!");
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter valid numbers for Order ID and Amount!");
        } catch (Exception e) {
            showAlert("Error", "Error adding payment: " + e.getMessage());
        }
    }

    private void updatePayment() {
        Payment selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select a payment to update!");
            return;
        }

        try {
            String orderIdText = orderIdField.getText().trim();
            String amountText = amountField.getText().trim();
            LocalDate date = datePicker.getValue();
            String method = methodField.getText().trim();
            String status = statusField.getText().trim();

            if (orderIdText.isEmpty() || amountText.isEmpty() || date == null || 
                method.isEmpty() || status.isEmpty()) {
                showAlert("Error", "Please fill in all fields!");
                return;
            }

            int orderId = Integer.parseInt(orderIdText);
            BigDecimal amount = new BigDecimal(amountText);

            selected.setOrderID(orderId);
            selected.setAmount(amount);
            selected.setPaymentDate(date);
            selected.setMethod(method);
            selected.setStatus(status);

            if (paymentDAO.updatePayment(selected)) {
                loadPaymentsFromDatabase();
                clearForm();
                showAlert("Success", "Payment updated successfully!");
            } else {
                showAlert("Error", "Failed to update payment in database!");
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter valid numbers for Order ID and Amount!");
        } catch (Exception e) {
            showAlert("Error", "Error updating payment: " + e.getMessage());
        }
    }

    private void deletePayment() {
        Payment selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select a payment to delete!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setContentText("Are you sure you want to delete payment ID: " + selected.getPaymentID() + 
                              " for Order ID: " + selected.getOrderID() + "?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (paymentDAO.deletePayment(selected.getPaymentID())) {
                loadPaymentsFromDatabase();
                clearForm();
                showAlert("Success", "Payment deleted successfully!");
            } else {
                showAlert("Error", "Failed to delete payment from database!");
            }
        }
    }

    private void searchPayments(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            loadPaymentsFromDatabase();
            return;
        }

        try {
            List<Payment> searchResults = paymentDAO.searchPayments(searchText);
            paymentsList.clear();
            paymentsList.addAll(searchResults);
            updateStatistics();
        } catch (Exception e) {
            showAlert("Error", "Error searching payments: " + e.getMessage());
        }
    }

    private void updateStatistics() {
        try {
            int totalPayments = paymentsList.size();
            totalPaymentsLabel.setText("💳 Total Payments: " + totalPayments);

            BigDecimal totalAmount = paymentsList.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            totalAmountLabel.setText("💰 Total Amount: $" + totalAmount);

        } catch (Exception e) {
          
        }
    }

    private void fillFormWithSelectedItem(Payment payment) {
        orderIdField.setText(String.valueOf(payment.getOrderID()));
        amountField.setText(String.valueOf(payment.getAmount()));
        datePicker.setValue(payment.getPaymentDate());
        methodField.setText(payment.getMethod());
        statusField.setText(payment.getStatus());
        
       
        amountField.setStyle("-fx-background-color: white;");
    }

    private void clearForm() {
        orderIdField.clear();
        amountField.clear();
        datePicker.setValue(null);
        methodField.clear();
        statusField.clear();
        tableView.getSelectionModel().clearSelection();
        selectedPaymentLabel.setText("📋 No payment selected");
        
       
        amountField.setStyle("-fx-background-color: #f0f8ff;");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

  
    private void showInfoMessage(String title, String message) {
        Alert info = new Alert(Alert.AlertType.INFORMATION);
        info.setTitle(title);
        info.setHeaderText(null);
        info.setContentText(message);
        
    }


    public ObservableList<Payment> getPaymentsList() {
        return paymentsList;
    }

    public Payment getSelectedPayment() {
        return tableView.getSelectionModel().getSelectedItem();
    }

    public int getPaymentsCount() {
        return paymentsList.size();
    }

 
    public static void openFromMain() {
        Platform.runLater(() -> {
            Stage stage = new Stage();
            PaymentGUI paymentGUI = new PaymentGUI(null, null);
            stage.setScene(new Scene(paymentGUI, 1200, 800));
            stage.setTitle("Payment Management");
            stage.show();
        });
    }

    public static void openFromExternal(String user) {
        Platform.runLater(() -> {
            Stage stage = new Stage();
            stage.setTitle("Payment Management - " + user);
            stage.setScene(new Scene(new PaymentGUI(null, null), 1200, 800));
            stage.show();
        });
    }
}