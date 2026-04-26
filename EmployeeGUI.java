import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.util.Optional;

public class EmployeeGUI extends VBox {

    private TableView<Employee> tableView;
    private ObservableList<Employee> employees;
    private EmployeeDAO employeeDAO;
    
    private TextField searchField;
    private TextField nameField;
    private TextField positionField;
    private TextField salaryField;
    private TextField deptField;
    private DatePicker joinDatePicker;
    private DatePicker filterDatePicker;

    public EmployeeGUI(EmployeeDAO employeeDAO) {
        this.employeeDAO = employeeDAO;
        this.employees = FXCollections.observableArrayList();
        
        setupGUI();
        loadEmployeesFromDatabase();
    }

    private void setupGUI() {
        this.setSpacing(15);
        this.setPadding(new Insets(20));
        this.setAlignment(Pos.TOP_CENTER);
        
        Label titleLabel = new Label("Employee Management");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        
        HBox searchBox = createSearchSection();
        
        VBox inputSection = createInputSection();
        
        HBox buttonSection = createButtonSection();
        
        HBox filterSortSection = createFilterSortSection();
        
        tableView = createTable();
        
        this.getChildren().addAll(titleLabel, searchBox, inputSection, buttonSection, filterSortSection, tableView);
        VBox.setVgrow(tableView, Priority.ALWAYS);
    }

    private HBox createSearchSection() {
        HBox searchBox = new HBox();
        searchBox.setSpacing(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        
        Label searchLabel = new Label("Search:");
        searchLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        searchField = new TextField();
        searchField.setPromptText("Search by name or position...");
        searchField.setPrefWidth(200);
        
        Button clearSearchBtn = new Button("Clear");
        clearSearchBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        clearSearchBtn.setOnAction(e -> {
            searchField.clear();
            tableView.setItems(employees);
        });
        
        searchField.textProperty().addListener((obs, oldText, newText) -> {
            searchEmployees(newText);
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
        
        Label nameLabel = new Label("Name:");
        nameLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        nameField = new TextField();
        nameField.setPromptText("Employee name");
        
        Label positionLabel = new Label("Position:");
        positionLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        positionField = new TextField();
        positionField.setPromptText("Position");
        
        Label salaryLabel = new Label("Salary:");
        salaryLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        salaryField = new TextField();
        salaryField.setPromptText("Salary");
        
        Label deptLabel = new Label("Department:");
        deptLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        deptField = new TextField();
        deptField.setPromptText("Department ID");
        
        Label joinDateLabel = new Label("Join Date:");
        joinDateLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        joinDatePicker = new DatePicker();
        joinDatePicker.setPromptText("Select join date");
        joinDatePicker.setValue(LocalDate.now()); 
        
        inputGrid.add(nameLabel, 0, 0);
        inputGrid.add(nameField, 1, 0);
        inputGrid.add(positionLabel, 2, 0);
        inputGrid.add(positionField, 3, 0);
        inputGrid.add(salaryLabel, 0, 1);
        inputGrid.add(salaryField, 1, 1);
        inputGrid.add(deptLabel, 2, 1);
        inputGrid.add(deptField, 3, 1);
        inputGrid.add(joinDateLabel, 0, 2);
        inputGrid.add(joinDatePicker, 1, 2);
        
        inputSection.getChildren().add(inputGrid);
        return inputSection;
    }

    private HBox createButtonSection() {
        HBox buttonBox = new HBox();
        buttonBox.setSpacing(15);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button addBtn = new Button("Add Employee");
        addBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        addBtn.setOnAction(e -> addEmployee());
        
        Button updateBtn = new Button("Update Selected");
        updateBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        updateBtn.setOnAction(e -> updateEmployee());
        
        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        deleteBtn.setOnAction(e -> deleteEmployee());
        
        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        refreshBtn.setOnAction(e -> loadEmployeesFromDatabase());
        
        buttonBox.getChildren().addAll(addBtn, updateBtn, deleteBtn, refreshBtn);
        return buttonBox;
    }

    private HBox createFilterSortSection() {
        HBox filterSortBox = new HBox();
        filterSortBox.setSpacing(15);
        filterSortBox.setAlignment(Pos.CENTER);
        filterSortBox.setPadding(new Insets(10, 0, 0, 0));
        
        Label filterLabel = new Label("Filter by Join Date:");
        filterLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        
        filterDatePicker = new DatePicker();
        filterDatePicker.setPromptText("Select date to filter");
        filterDatePicker.setPrefWidth(150);
        
        Button filterByDateBtn = new Button("Filter by Date");
        filterByDateBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        filterByDateBtn.setOnAction(e -> filterByDate());
        
        Button sortByNameBtn = new Button("Sort by Name");
        sortByNameBtn.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        sortByNameBtn.setOnAction(e -> sortByName());
        
        Button sortBySalaryBtn = new Button("Sort by Salary");
        sortBySalaryBtn.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        sortBySalaryBtn.setOnAction(e -> sortBySalary());
        
        Button showAllBtn = new Button("Show All");
        showAllBtn.setStyle("-fx-background-color: #16a085; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        showAllBtn.setOnAction(e -> showAll());
        
        filterSortBox.getChildren().addAll(filterLabel, filterDatePicker, filterByDateBtn, 
                                         new Separator(), sortByNameBtn, sortBySalaryBtn, showAllBtn);
        return filterSortBox;
    }

    private TableView<Employee> createTable() {
        TableView<Employee> table = new TableView<>();
        
        TableColumn<Employee, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("employeeID"));
        idCol.setPrefWidth(60);
        
        TableColumn<Employee, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("employeeName"));
        nameCol.setPrefWidth(150);
        
        TableColumn<Employee, String> positionCol = new TableColumn<>("Position");
        positionCol.setCellValueFactory(new PropertyValueFactory<>("position"));
        positionCol.setPrefWidth(120);
        
        TableColumn<Employee, Integer> salaryCol = new TableColumn<>("Salary");
        salaryCol.setCellValueFactory(new PropertyValueFactory<>("salary"));
        salaryCol.setPrefWidth(100);
        
        TableColumn<Employee, Integer> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(new PropertyValueFactory<>("departmentID"));
        deptCol.setPrefWidth(100);
        
        TableColumn<Employee, LocalDate> joinDateCol = new TableColumn<>("Join Date");
        joinDateCol.setCellValueFactory(new PropertyValueFactory<>("joinDate"));
        joinDateCol.setPrefWidth(120);
        
        table.getColumns().addAll(idCol, nameCol, positionCol, salaryCol, deptCol, joinDateCol);
        table.setItems(employees);
        
        table.setOnMouseClicked(e -> {
            Employee selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                populateFields(selected);
            }
        });
        
        return table;
    }

    private void addEmployee() {
        try {
            String name = nameField.getText().trim();
            String position = positionField.getText().trim();
            String salaryText = salaryField.getText().trim();
            String deptText = deptField.getText().trim();
            LocalDate joinDate = joinDatePicker.getValue();
            
            if (name.equals("") || position.equals("") || salaryText.equals("") || deptText.equals("")) {
                showAlert("Error", "Name, Position, Salary, and Department are required!");
                return;
            }
            
            if (joinDate == null) {
                joinDate = LocalDate.now();
            }
            
            int departmentId;
            try {
                departmentId = Integer.parseInt(deptText);
            } catch (NumberFormatException e) {
                showAlert("Error", "Please enter a valid number for Department ID!");
                return;
            }
            
            if (!employeeDAO.departmentExists(departmentId)) {
                showAlert("Error", "Department ID " + departmentId + " does not exist in the system!\nPlease add the department first or use an existing Department ID.");
                return;
            }
            
            Employee newEmployee = new Employee(0, name, position, Integer.parseInt(salaryText), departmentId, joinDate);
            
            if (employeeDAO.addEmployee(newEmployee)) {
                showAlert("Success", "Employee added successfully!");
                loadEmployeesFromDatabase();
                clearFields();
            } else {
                showAlert("Error", "Failed to add employee!");
            }
            
        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter valid numbers for salary and department!");
        } catch (Exception e) {
            showAlert("Error", e.getMessage());
        }
    }

    private void updateEmployee() {
        Employee selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select an employee to update!");
            return;
        }
        
        try {
            String name = nameField.getText().trim();
            String position = positionField.getText().trim();
            String salaryText = salaryField.getText().trim();
            String deptText = deptField.getText().trim();
            LocalDate joinDate = joinDatePicker.getValue();
            
            if (name.equals("") || position.equals("") || salaryText.equals("") || deptText.equals("")) {
                showAlert("Error", "Name, Position, Salary, and Department are required!");
                return;
            }
            
            if (joinDate == null) {
                joinDate = LocalDate.now();
            }
            
            int departmentId;
            try {
                departmentId = Integer.parseInt(deptText);
            } catch (NumberFormatException e) {
                showAlert("Error", "Please enter a valid number for Department ID!");
                return;
            }
            
          
            if (!employeeDAO.departmentExists(departmentId)) {
                showAlert("Error", "Department ID " + departmentId + " does not exist in the system!\nPlease add the department first or use an existing Department ID.");
                return;
            }
            
            selected.setEmployeeName(name);
            selected.setPosition(position);
            selected.setSalary(Integer.parseInt(salaryText));
            selected.setDepartmentID(departmentId);
            selected.setJoinDate(joinDate);
            
            if (employeeDAO.updateEmployee(selected)) {
                showAlert("Success", "Employee updated successfully!");
                loadEmployeesFromDatabase();
                clearFields();
            } else {
                showAlert("Error", "Failed to update employee!");
            }
            
        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter valid numbers for salary and department!");
        } catch (Exception e) {
            showAlert("Error", e.getMessage());
        }
    }

    private void deleteEmployee() {
        Employee selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select an employee to delete!");
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setContentText("Are you sure you want to delete " + selected.getEmployeeName() + "?");
        
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (employeeDAO.deleteEmployee(selected.getEmployeeID())) {
                showAlert("Success", "Employee deleted successfully!");
                loadEmployeesFromDatabase();
                clearFields();
            } else {
                showAlert("Error", "Failed to delete employee!");
            }
        }
    }

    private void filterByDate() {
        LocalDate selectedDate = filterDatePicker.getValue();
        if (selectedDate == null) {
            showAlert("Error", "Please select a date to filter by!");
            return;
        }
        
        ObservableList<Employee> filteredEmployees = FXCollections.observableArrayList();
        for (Employee employee : employees) {
            if (employee.getJoinDate() != null && employee.getJoinDate().equals(selectedDate)) {
                filteredEmployees.add(employee);
            }
        }
        
        if (filteredEmployees.isEmpty()) {
            showAlert("Information", "No employees found for the selected date: " + selectedDate);
        }
        
        tableView.setItems(filteredEmployees);
    }

    private void sortByName() {
        ObservableList<Employee> sortedEmployees = FXCollections.observableArrayList(employees);
        sortedEmployees.sort((a, b) -> a.getEmployeeName().compareToIgnoreCase(b.getEmployeeName()));
        tableView.setItems(sortedEmployees);
    }

    private void sortBySalary() {
        ObservableList<Employee> sortedEmployees = FXCollections.observableArrayList(employees);
        sortedEmployees.sort((a, b) -> Integer.compare(b.getSalary(), a.getSalary())); 
        tableView.setItems(sortedEmployees);
    }

    private void showAll() {
        searchField.clear();
        filterDatePicker.setValue(null);
        tableView.setItems(employees);
    }

    private void searchEmployees(String searchText) {
        if (searchText == null || searchText.trim().equals("")) {
            tableView.setItems(employees);
            return;
        }
        
        ObservableList<Employee> filteredEmployees = FXCollections.observableArrayList();
        for (Employee employee : employees) {
            if (employee.getEmployeeName().toLowerCase().contains(searchText.toLowerCase()) ||
                employee.getPosition().toLowerCase().contains(searchText.toLowerCase())) {
                filteredEmployees.add(employee);
            }
        }
        tableView.setItems(filteredEmployees);
    }

    private void loadEmployeesFromDatabase() {
        employees.clear();
        employees.addAll(employeeDAO.getAllEmployees());
        tableView.setItems(employees);
    }

    private void populateFields(Employee employee) {
        nameField.setText(employee.getEmployeeName());
        positionField.setText(employee.getPosition());
        salaryField.setText(String.valueOf(employee.getSalary()));
        deptField.setText(String.valueOf(employee.getDepartmentID()));
        joinDatePicker.setValue(employee.getJoinDate());
    }

    private void clearFields() {
        nameField.clear();
        positionField.clear();
        salaryField.clear();
        deptField.clear();
        joinDatePicker.setValue(LocalDate.now());
        tableView.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

 
    public ObservableList<Employee> getEmployees() {
        return employees;
    }

    public Employee getEmployeeById(int id) {
        return employeeDAO.getEmployeeById(id);
    }

    public void addEmployeeExternal(Employee employee) {
        if (employeeDAO.addEmployee(employee)) {
            loadEmployeesFromDatabase();
        }
    }

    public Employee getSelectedEmployee() {
        return tableView.getSelectionModel().getSelectedItem();
    }

    public int getEmployeeCount() {
        return employees.size();
    }
}