import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class PromotionGUI extends VBox {

    private final ObservableList<Promotion> promotionList = FXCollections.observableArrayList();
    private final TableView<Promotion> tableView = new TableView<>();

    private final TextField employeeIdField = new TextField();
    private final TextField oldPositionField = new TextField();
    private final TextField newPositionField = new TextField();
    private final DatePicker datePicker = new DatePicker();
    private final TextField searchField = new TextField();

    private final Label totalPromotionsLabel = new Label("Total Promotions: 0");
    private final Label selectedPromotionLabel = new Label("No promotion selected");

    private final PromotionDAO promotionDAO;

    public PromotionGUI(PromotionDAO promotionDAO) {
        this.promotionDAO = promotionDAO;
        setupGUI();
        loadPromotionsFromDatabase();
        updateStatistics();
    }

    private void setupGUI() {
        this.setSpacing(20);
        this.setPadding(new Insets(20));

        Label titleLabel = new Label("Promotion Management");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        VBox searchSection = createSearchSection();
        GridPane inputForm = createInputForm();
        HBox buttonBox = createButtonSection();
        HBox statsBox = createStatisticsSection();
        createTable();

        this.getChildren().addAll(titleLabel, searchSection, inputForm, buttonBox, statsBox, tableView);
        VBox.setVgrow(tableView, Priority.ALWAYS);

        setupEventHandlers();
    }

    private VBox createSearchSection() {
        VBox searchSection = new VBox();
        searchSection.setSpacing(10);

        HBox searchRow = new HBox();
        searchRow.setSpacing(10);
        searchRow.setAlignment(Pos.CENTER_LEFT);

        Label searchLabel = new Label("Search:");
        searchLabel.setStyle("-fx-font-weight: bold;");

        searchField.setPromptText("Search by Employee ID, Name, or Position...");
        searchField.setPrefWidth(300);

        Button clearSearchBtn = new Button("Clear");
        clearSearchBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");
        clearSearchBtn.setOnAction(e -> {
            searchField.clear();
            loadPromotionsFromDatabase();
        });

        searchRow.getChildren().addAll(searchLabel, searchField, clearSearchBtn);
        searchSection.getChildren().add(searchRow);
        
        return searchSection;
    }

    private GridPane createInputForm() {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setAlignment(Pos.CENTER);

        Label employeeIdLabel = new Label("Employee ID:");
        employeeIdLabel.setStyle("-fx-font-weight: bold;");
        employeeIdField.setPromptText("Enter Employee ID");

        Label oldPositionLabel = new Label("Old Position:");
        oldPositionLabel.setStyle("-fx-font-weight: bold;");
        oldPositionField.setPromptText("Enter current position");

        Label newPositionLabel = new Label("New Position:");
        newPositionLabel.setStyle("-fx-font-weight: bold;");
        newPositionField.setPromptText("Enter new position");

        Label dateLabel = new Label("Promotion Date:");
        dateLabel.setStyle("-fx-font-weight: bold;");
        datePicker.setPromptText("Select promotion date");
        datePicker.setValue(LocalDate.now());

        grid.add(employeeIdLabel, 0, 0);
        grid.add(employeeIdField, 1, 0);
        grid.add(oldPositionLabel, 2, 0);
        grid.add(oldPositionField, 3, 0);

        grid.add(newPositionLabel, 0, 1);
        grid.add(newPositionField, 1, 1);
        grid.add(dateLabel, 2, 1);
        grid.add(datePicker, 3, 1);

        return grid;
    }

    private HBox createButtonSection() {
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button addBtn = new Button("Add Promotion");
        addBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-padding: 10px;");
        addBtn.setOnAction(e -> addPromotion());

        Button updateBtn = new Button("Update Selected");
        updateBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-padding: 10px;");
        updateBtn.setOnAction(e -> updatePromotion());

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-padding: 10px;");
        deleteBtn.setOnAction(e -> deletePromotion());

        Button clearBtn = new Button("Clear Fields");
        clearBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-padding: 10px;");
        clearBtn.setOnAction(e -> clearForm());

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 10px;");
        refreshBtn.setOnAction(e -> {
            loadPromotionsFromDatabase();
            updateStatistics();
        });

        buttonBox.getChildren().addAll(addBtn, updateBtn, deleteBtn, clearBtn, refreshBtn);
        return buttonBox;
    }

    private HBox createStatisticsSection() {
        HBox statsBox = new HBox();
        statsBox.setSpacing(30);
        statsBox.setAlignment(Pos.CENTER);
        statsBox.setPadding(new Insets(10));
        statsBox.setStyle("-fx-background-color: #f8f9fa; -fx-border-radius: 8px; -fx-border-color: #dee2e6;");

        totalPromotionsLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        selectedPromotionLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");

        statsBox.getChildren().addAll(totalPromotionsLabel, selectedPromotionLabel);
        return statsBox;
    }

    private void createTable() {
        TableColumn<Promotion, Integer> promotionIdCol = new TableColumn<>("ID");
        promotionIdCol.setCellValueFactory(new PropertyValueFactory<>("promotionID"));
        promotionIdCol.setPrefWidth(60);

        TableColumn<Promotion, Integer> employeeIdCol = new TableColumn<>("Employee ID");
        employeeIdCol.setCellValueFactory(new PropertyValueFactory<>("employeeID"));
        employeeIdCol.setPrefWidth(100);

        TableColumn<Promotion, String> oldPositionCol = new TableColumn<>("Old Position");
        oldPositionCol.setCellValueFactory(new PropertyValueFactory<>("oldPosition"));
        oldPositionCol.setPrefWidth(150);

        TableColumn<Promotion, String> newPositionCol = new TableColumn<>("New Position");
        newPositionCol.setCellValueFactory(new PropertyValueFactory<>("newPosition"));
        newPositionCol.setPrefWidth(150);

        TableColumn<Promotion, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateCol.setPrefWidth(120);

        tableView.getColumns().addAll(promotionIdCol, employeeIdCol, oldPositionCol, newPositionCol, dateCol);
        tableView.setItems(promotionList);

        tableView.setOnMouseClicked(e -> {
            Promotion selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                fillFormWithSelectedItem(selected);
                selectedPromotionLabel.setText("Selected: Promotion ID " + selected.getPromotionID());
            }
        });
    }

    private void setupEventHandlers() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            searchPromotions(newValue);
        });
    }

    private void loadPromotionsFromDatabase() {
        try {
            promotionList.clear();
            List<Promotion> promotionsFromDB = promotionDAO.getAllPromotions();
            promotionList.addAll(promotionsFromDB);
            updateStatistics();
        } catch (Exception e) {
            showAlert("Error", "Failed to load promotion records: " + e.getMessage());
        }
    }

    private void addPromotion() {
        try {
            String employeeIdText = employeeIdField.getText().trim();
            String oldPosition = oldPositionField.getText().trim();
            String newPosition = newPositionField.getText().trim();
            LocalDate date = datePicker.getValue();

            if (employeeIdText.isEmpty() || oldPosition.isEmpty() || newPosition.isEmpty() || date == null) {
                showAlert("Error", "Please fill in all fields!");
                return;
            }

            int employeeId = Integer.parseInt(employeeIdText);

            if (!promotionDAO.employeeExists(employeeId)) {
                showAlert("Error", "Employee with ID " + employeeId + " does not exist in the system!");
                return;
            }

            Promotion newPromotion = new Promotion(employeeId, oldPosition, newPosition, date);

            if (promotionDAO.addPromotion(newPromotion)) {
                promotionList.add(newPromotion);
                clearForm();
                updateStatistics();
                showAlert("Success", "Promotion added successfully!\n" +
                         "Promotion ID: " + newPromotion.getPromotionID() + "\n" +
                         "Employee: " + employeeId + "\n" +
                         "From: " + oldPosition + " → To: " + newPosition);
            } else {
                showAlert("Error", "Failed to add promotion to database!");
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid Employee ID!");
        } catch (Exception e) {
            showAlert("Error", "Error adding promotion: " + e.getMessage());
        }
    }

    private void updatePromotion() {
        Promotion selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select a promotion record to update!");
            return;
        }

        try {
            String employeeIdText = employeeIdField.getText().trim();
            String oldPosition = oldPositionField.getText().trim();
            String newPosition = newPositionField.getText().trim();
            LocalDate date = datePicker.getValue();

            if (employeeIdText.isEmpty() || oldPosition.isEmpty() || newPosition.isEmpty() || date == null) {
                showAlert("Error", "Please fill in all fields!");
                return;
            }

            int employeeId = Integer.parseInt(employeeIdText);

            if (!promotionDAO.employeeExists(employeeId)) {
                showAlert("Error", "Employee with ID " + employeeId + " does not exist in the system!");
                return;
            }

            selected.setEmployeeID(employeeId);
            selected.setOldPosition(oldPosition);
            selected.setNewPosition(newPosition);
            selected.setDate(date);

            if (promotionDAO.updatePromotion(selected)) {
                tableView.refresh();
                clearForm();
                updateStatistics();
                showAlert("Success", "Promotion updated successfully!");
            } else {
                showAlert("Error", "Failed to update promotion in database!");
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid Employee ID!");
        } catch (Exception e) {
            showAlert("Error", "Error updating promotion: " + e.getMessage());
        }
    }

    private void deletePromotion() {
        Promotion selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select a promotion record to delete!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setContentText("Are you sure you want to delete this promotion record?\n" +
                              "Employee ID: " + selected.getEmployeeID() + "\n" +
                              "From: " + selected.getOldPosition() + " → To: " + selected.getNewPosition());

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (promotionDAO.deletePromotion(selected.getPromotionID())) {
                promotionList.remove(selected);
                clearForm();
                updateStatistics();
                showAlert("Success", "Promotion deleted successfully!");
            } else {
                showAlert("Error", "Failed to delete promotion from database!");
            }
        }
    }

    private void searchPromotions(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            loadPromotionsFromDatabase();
            return;
        }

        try {
            List<Promotion> searchResults = promotionDAO.searchPromotions(searchText);
            promotionList.clear();
            promotionList.addAll(searchResults);
            updateStatistics();
        } catch (Exception e) {
            showAlert("Error", "Error searching promotion records: " + e.getMessage());
        }
    }

    private void updateStatistics() {
        try {
            int totalPromotions = promotionList.size();
            totalPromotionsLabel.setText("Total Promotions: " + totalPromotions);
        } catch (Exception e) {
            System.err.println("Error updating statistics: " + e.getMessage());
        }
    }

    private void fillFormWithSelectedItem(Promotion promotion) {
        employeeIdField.setText(String.valueOf(promotion.getEmployeeID()));
        oldPositionField.setText(promotion.getOldPosition());
        newPositionField.setText(promotion.getNewPosition());
        datePicker.setValue(promotion.getDate());
    }

    private void clearForm() {
        employeeIdField.clear();
        oldPositionField.clear();
        newPositionField.clear();
        datePicker.setValue(LocalDate.now());
        tableView.getSelectionModel().clearSelection();
        selectedPromotionLabel.setText("No promotion selected");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public ObservableList<Promotion> getPromotionList() {
        return promotionList;
    }

    public Promotion getSelectedPromotion() {
        return tableView.getSelectionModel().getSelectedItem();
    }

    public int getPromotionCount() {
        return promotionList.size();
    }

    public static void openFromMain() {
        Platform.runLater(() -> {
            Stage stage = new Stage();
            PromotionGUI promotionGUI = new PromotionGUI(null);
            stage.setScene(new Scene(promotionGUI, 1200, 700));
            stage.setTitle("Promotion Management");
            stage.show();
        });
    }
}