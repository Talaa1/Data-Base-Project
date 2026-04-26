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

public class OffTimeGUI extends VBox {

    private final ObservableList<OffTime> offTimeList = FXCollections.observableArrayList();
    private final TableView<OffTime> tableView = new TableView<>();

    private final TextField employeeIdField = new TextField();
    private final TextField leaveTypeField = new TextField();
    private final DatePicker startDatePicker = new DatePicker();
    private final DatePicker endDatePicker = new DatePicker();
    private final TextField searchField = new TextField();

    private final ComboBox<String> leaveTypeFilterCombo = new ComboBox<>();
    private final TextField employeeIdSearchField = new TextField();

    private final Label totalLeavesLabel = new Label("📋 Total Leaves: 0");
    private final Label activeLeavesLabel = new Label("✅ Active Leaves: 0");
    private final Label selectedLeaveLabel = new Label("📋 No leave selected");

    private final OffTimeDAO offTimeDAO;

    public OffTimeGUI(OffTimeDAO offTimeDAO) {
        this.offTimeDAO = offTimeDAO;
        setupGUI();
        loadOffTimeFromDatabase();
        loadLeaveTypes();
        updateStatistics();
    }

    private void setupGUI() {
        this.setSpacing(20);
        this.setPadding(new Insets(20));

        Label titleLabel = new Label("Leave Management");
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

        Label searchLabel = new Label("Search:");
        searchLabel.setStyle("-fx-font-weight: bold;");

        searchField.setPromptText("Search by Employee ID or Leave Type...");
        searchField.setPrefWidth(250);

        Button clearSearchBtn = new Button("Clear");
        clearSearchBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");
        clearSearchBtn.setOnAction(e -> {
            searchField.clear();
            loadOffTimeFromDatabase();
        });

        searchRow.getChildren().addAll(searchLabel, searchField, clearSearchBtn);

        HBox filterRow = new HBox();
        filterRow.setSpacing(15);
        filterRow.setAlignment(Pos.CENTER_LEFT);

        Label typeLabel = new Label("Filter by Leave Type:");
        typeLabel.setStyle("-fx-font-weight: bold;");

        leaveTypeFilterCombo.setPromptText("All Leave Types");
        leaveTypeFilterCombo.setPrefWidth(150);

        Label empLabel = new Label("Employee ID:");
        empLabel.setStyle("-fx-font-weight: bold;");

        employeeIdSearchField.setPromptText("Employee ID");
        employeeIdSearchField.setPrefWidth(100);

        Button filterBtn = new Button("Apply Filters");
        filterBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        filterBtn.setOnAction(e -> applyFilters());

        Button activeBtn = new Button("Show Active");
        activeBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        activeBtn.setOnAction(e -> showActiveLeaves());

        Button showAllBtn = new Button("Show All");
        showAllBtn.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white;");
        showAllBtn.setOnAction(e -> {
            clearFilters();
            loadOffTimeFromDatabase();
        });

        filterRow.getChildren().addAll(typeLabel, leaveTypeFilterCombo, empLabel, employeeIdSearchField, 
                                      filterBtn, activeBtn, showAllBtn);

        filterSection.getChildren().addAll(searchRow, filterRow);
        return filterSection;
    }

    private GridPane createInputForm() {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setAlignment(Pos.CENTER);

        Label employeeIdLabel = new Label("Employee ID:");
        employeeIdLabel.setStyle("-fx-font-weight: bold;");
        employeeIdField.setPromptText("Enter Employee ID");

        Label leaveTypeLabel = new Label("Leave Type:");
        leaveTypeLabel.setStyle("-fx-font-weight: bold;");
        leaveTypeField.setPromptText("Enter leave type (e.g., Sick, Vacation)");

        Label startDateLabel = new Label("Start Date:");
        startDateLabel.setStyle("-fx-font-weight: bold;");
        startDatePicker.setPromptText("Select start date");

        Label endDateLabel = new Label("End Date:");
        endDateLabel.setStyle("-fx-font-weight: bold;");
        endDatePicker.setPromptText("Select end date");

        grid.add(employeeIdLabel, 0, 0);
        grid.add(employeeIdField, 1, 0);
        grid.add(leaveTypeLabel, 2, 0);
        grid.add(leaveTypeField, 3, 0);

        grid.add(startDateLabel, 0, 1);
        grid.add(startDatePicker, 1, 1);
        grid.add(endDateLabel, 2, 1);
        grid.add(endDatePicker, 3, 1);

        return grid;
    }

    private HBox createButtonSection() {
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button addBtn = new Button("Add Leave");
        addBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-padding: 10px;");
        addBtn.setOnAction(e -> addOffTime());

        Button updateBtn = new Button("Update Selected");
        updateBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-padding: 10px;");
        updateBtn.setOnAction(e -> updateOffTime());

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-padding: 10px;");
        deleteBtn.setOnAction(e -> deleteOffTime());

        Button clearBtn = new Button("Clear All Fields");
        clearBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-padding: 10px;");
        clearBtn.setOnAction(e -> clearForm());

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 10px;");
        refreshBtn.setOnAction(e -> {
            loadOffTimeFromDatabase();
            loadLeaveTypes();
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
        statsBox.setStyle("-fx-background-color: #f8f9fa; -fx-border-radius: 8px;");

        totalLeavesLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        activeLeavesLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #27ae60;");
        selectedLeaveLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #8e44ad;");

        statsBox.getChildren().addAll(totalLeavesLabel, activeLeavesLabel, selectedLeaveLabel);
        return statsBox;
    }

    private void createTable() {
        TableColumn<OffTime, Integer> leaveIdCol = new TableColumn<>("Leave ID");
        leaveIdCol.setCellValueFactory(new PropertyValueFactory<>("leaveID"));
        leaveIdCol.setPrefWidth(80);

        TableColumn<OffTime, Integer> employeeIdCol = new TableColumn<>("Employee ID");
        employeeIdCol.setCellValueFactory(new PropertyValueFactory<>("employeeID"));
        employeeIdCol.setPrefWidth(100);

        TableColumn<OffTime, String> leaveTypeCol = new TableColumn<>("Leave Type");
        leaveTypeCol.setCellValueFactory(new PropertyValueFactory<>("leaveType"));
        leaveTypeCol.setPrefWidth(120);

        TableColumn<OffTime, LocalDate> startDateCol = new TableColumn<>("Start Date");
        startDateCol.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        startDateCol.setPrefWidth(120);

        TableColumn<OffTime, LocalDate> endDateCol = new TableColumn<>("End Date");
        endDateCol.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        endDateCol.setPrefWidth(120);

        TableColumn<OffTime, String> durationCol = new TableColumn<>("Duration (Days)");
        durationCol.setCellValueFactory(cellData -> {
            OffTime offTime = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(String.valueOf(offTime.getDurationInDays()));
        });
        durationCol.setPrefWidth(120);

        TableColumn<OffTime, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData -> {
            OffTime offTime = cellData.getValue();
            String status = offTime.isActive() ? "Active" : "Inactive";
            return new javafx.beans.property.SimpleStringProperty(status);
        });
        statusCol.setPrefWidth(100);

        tableView.getColumns().addAll(leaveIdCol, employeeIdCol, leaveTypeCol, startDateCol, 
                                     endDateCol, durationCol, statusCol);
        tableView.setItems(offTimeList);

        tableView.setOnMouseClicked(e -> {
            OffTime selected = tableView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                fillFormWithSelectedItem(selected);
                selectedLeaveLabel.setText("📋 Selected: Leave ID " + selected.getLeaveID());
            }
        });
    }

    private void setupEventHandlers() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            searchOffTime(newValue);
        });

        leaveTypeFilterCombo.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.equals("All Leave Types")) {
                filterByLeaveType(newValue);
            }
        });
    }

    private void loadOffTimeFromDatabase() {
        try {
            offTimeList.clear();
            List<OffTime> offTimeFromDB = offTimeDAO.getAllOffTime();
            offTimeList.addAll(offTimeFromDB);
            updateStatistics();
        } catch (Exception e) {
            showAlert("Error", "Failed to load leave records: " + e.getMessage());
        }
    }

    private void loadLeaveTypes() {
        try {
            List<String> types = offTimeDAO.getAllLeaveTypes();
            leaveTypeFilterCombo.getItems().clear();
            leaveTypeFilterCombo.getItems().add("All Leave Types");
            leaveTypeFilterCombo.getItems().addAll(types);
        } catch (Exception e) {
            System.err.println("Failed to load leave types: " + e.getMessage());
        }
    }

    private void addOffTime() {
        try {
            String employeeIdText = employeeIdField.getText().trim();
            String leaveType = leaveTypeField.getText().trim();
            LocalDate startDate = startDatePicker.getValue();
            LocalDate endDate = endDatePicker.getValue();

            if (employeeIdText.isEmpty() || leaveType.isEmpty() || startDate == null || endDate == null) {
                showAlert("Error", "Please fill in all fields!");
                return;
            }

            int employeeId = Integer.parseInt(employeeIdText);

            if (endDate.isBefore(startDate)) {
                showAlert("Error", "End date cannot be before start date!");
                return;
            }

            if (offTimeDAO.hasOverlappingLeave(employeeId, startDate, endDate, 0)) {
                showAlert("Error", "This employee already has overlapping leave during this period!");
                return;
            }

            OffTime newOffTime = new OffTime(employeeId, leaveType, startDate, endDate);

            if (offTimeDAO.addOffTime(newOffTime)) {
                offTimeList.add(newOffTime);
                clearForm();
                loadLeaveTypes();
                updateStatistics();
                showAlert("Success", "Leave added successfully!\n" +
                         "Leave ID: " + newOffTime.getLeaveID() + "\n" +
                         "Duration: " + newOffTime.getDurationInDays() + " days");
            } else {
                showAlert("Error", "Failed to add leave to database!");
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid Employee ID!");
        } catch (Exception e) {
            showAlert("Error", "Error adding leave: " + e.getMessage());
        }
    }

    private void updateOffTime() {
        OffTime selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select a leave record to update!");
            return;
        }

        try {
            String employeeIdText = employeeIdField.getText().trim();
            String leaveType = leaveTypeField.getText().trim();
            LocalDate startDate = startDatePicker.getValue();
            LocalDate endDate = endDatePicker.getValue();

            if (employeeIdText.isEmpty() || leaveType.isEmpty() || startDate == null || endDate == null) {
                showAlert("Error", "Please fill in all fields!");
                return;
            }

            int employeeId = Integer.parseInt(employeeIdText);

            if (endDate.isBefore(startDate)) {
                showAlert("Error", "End date cannot be before start date!");
                return;
            }

            if (offTimeDAO.hasOverlappingLeave(employeeId, startDate, endDate, selected.getLeaveID())) {
                showAlert("Error", "This employee already has overlapping leave during this period!");
                return;
            }

            selected.setEmployeeID(employeeId);
            selected.setLeaveType(leaveType);
            selected.setStartDate(startDate);
            selected.setEndDate(endDate);

            if (offTimeDAO.updateOffTime(selected)) {
                tableView.refresh();
                clearForm();
                loadLeaveTypes();
                updateStatistics();
                showAlert("Success", "Leave updated successfully!");
            } else {
                showAlert("Error", "Failed to update leave in database!");
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid Employee ID!");
        } catch (Exception e) {
            showAlert("Error", "Error updating leave: " + e.getMessage());
        }
    }

    private void deleteOffTime() {
        OffTime selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select a leave record to delete!");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setContentText("Are you sure you want to delete this leave record?\n" +
                              "Leave Type: " + selected.getLeaveType() + "\n" +
                              "Employee ID: " + selected.getEmployeeID());

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (offTimeDAO.deleteOffTime(selected.getLeaveID())) {
                offTimeList.remove(selected);
                clearForm();
                loadLeaveTypes();
                updateStatistics();
                showAlert("Success", "Leave deleted successfully!");
            } else {
                showAlert("Error", "Failed to delete leave from database!");
            }
        }
    }

    private void searchOffTime(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            loadOffTimeFromDatabase();
            return;
        }

        try {
            List<OffTime> searchResults = offTimeDAO.searchOffTime(searchText);
            offTimeList.clear();
            offTimeList.addAll(searchResults);
            updateStatistics();
        } catch (Exception e) {
            showAlert("Error", "Error searching leave records: " + e.getMessage());
        }
    }

    private void filterByLeaveType(String leaveType) {
        try {
            List<OffTime> filteredOffTime = offTimeDAO.getOffTimeByLeaveType(leaveType);
            offTimeList.clear();
            offTimeList.addAll(filteredOffTime);
            updateStatistics();
        } catch (Exception e) {
            showAlert("Error", "Error filtering leave records: " + e.getMessage());
        }
    }

    private void applyFilters() {
        try {
            String selectedType = leaveTypeFilterCombo.getValue();
            String employeeIdText = employeeIdSearchField.getText().trim();

            if (selectedType != null && !selectedType.equals("All Leave Types")) {
                filterByLeaveType(selectedType);
                return;
            }

            if (!employeeIdText.isEmpty()) {
                int employeeId = Integer.parseInt(employeeIdText);
                List<OffTime> filteredOffTime = offTimeDAO.getOffTimeByEmployeeId(employeeId);
                offTimeList.clear();
                offTimeList.addAll(filteredOffTime);
                updateStatistics();
            } else {
                loadOffTimeFromDatabase();
            }

        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid Employee ID!");
        } catch (Exception e) {
            showAlert("Error", "Error applying filters: " + e.getMessage());
        }
    }

    private void showActiveLeaves() {
        try {
            List<OffTime> activeLeaves = offTimeDAO.getActiveOffTime();
            offTimeList.clear();
            offTimeList.addAll(activeLeaves);
            updateStatistics();
            
            if (activeLeaves.isEmpty()) {
                showAlert("Information", "No active leaves found!");
            }
        } catch (Exception e) {
            showAlert("Error", "Error loading active leaves: " + e.getMessage());
        }
    }

    private void clearFilters() {
        leaveTypeFilterCombo.setValue(null);
        employeeIdSearchField.clear();
        searchField.clear();
    }

    private void updateStatistics() {
        try {
            int totalLeaves = offTimeList.size();
            totalLeavesLabel.setText("📋 Total Leaves: " + totalLeaves);

            int activeCount = 0;
            for (OffTime offTime : offTimeList) {
                if (offTime.isActive()) {
                    activeCount++;
                }
            }
            activeLeavesLabel.setText("✅ Active Leaves: " + activeCount);

        } catch (Exception e) {
            System.err.println("Error updating statistics: " + e.getMessage());
        }
    }

    private void fillFormWithSelectedItem(OffTime offTime) {
        employeeIdField.setText(String.valueOf(offTime.getEmployeeID()));
        leaveTypeField.setText(offTime.getLeaveType());
        startDatePicker.setValue(offTime.getStartDate());
        endDatePicker.setValue(offTime.getEndDate());
    }

    private void clearForm() {
        employeeIdField.clear();
        leaveTypeField.clear();
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        tableView.getSelectionModel().clearSelection();
        selectedLeaveLabel.setText("📋 No leave selected");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public ObservableList<OffTime> getOffTimeList() {
        return offTimeList;
    }

    public OffTime getSelectedOffTime() {
        return tableView.getSelectionModel().getSelectedItem();
    }

    public int getOffTimeCount() {
        return offTimeList.size();
    }

    public static void openFromMain() {
        Platform.runLater(() -> {
            Stage stage = new Stage();
            OffTimeGUI offTimeGUI = new OffTimeGUI(null);
            stage.setScene(new Scene(offTimeGUI, 1200, 800));
            stage.setTitle("Leave Management");
            stage.show();
        });
    }
}