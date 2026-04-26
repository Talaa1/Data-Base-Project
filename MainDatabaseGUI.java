import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.application.Platform;
import java.sql.Connection;
import java.util.Optional;

public class MainDatabaseGUI extends BorderPane {

    private TabPane mainTabPane;
    private MenuBar menuBar;
    private VBox userPanel;
    private String currentUser;
    private UserDAO userDAO;
    private Connection connection;
    private ClientDAO clientDAO;
    private EmployeeDAO employeeDAO;
    private DepartmentDAO departmentDAO;
    private EmployeeRoleDAO employeeRoleDAO;
    private OrderDAO orderDAO;
    private OrderDetailsDAO orderDetailsDAO;
    private ProductDAO productDAO;
    private InventoryDAO inventoryDAO;
    private RawMaterialsDAO rawMaterialsDAO;
    private SupplierDAO supplierDAO;
    private PaymentDAO paymentDAO;
    private OffTimeDAO offTimeDAO;
    private PromotionDAO promotionDAO;
    private PurchaseDAO purchaseDAO;
    private BranchDAO branchDAO;
    private MachineDAO machineDAO;
    private ProductionDAO productionDAO;

   
    private Label totalEmployeesValue;
    private Label totalProductsValue;
    private Label activeOrdersValue;
    private Label totalSuppliersValue;

    public MainDatabaseGUI(String username, UserDAO userDAO, Connection connection) {
        this.currentUser = username;
        this.userDAO = userDAO;
        this.connection = connection;
        
        this.clientDAO = new ClientDAO(connection);
        this.employeeDAO = new EmployeeDAO(connection);
        this.departmentDAO = new DepartmentDAO(connection);
        this.employeeRoleDAO = new EmployeeRoleDAO(connection);
        this.orderDAO = new OrderDAO(connection);
        this.orderDetailsDAO = new OrderDetailsDAO(connection);
        this.productDAO = new ProductDAO(connection);
        this.inventoryDAO = new InventoryDAO(connection);
        this.rawMaterialsDAO = new RawMaterialsDAO(connection);
        this.supplierDAO = new SupplierDAO(connection);
        this.paymentDAO = new PaymentDAO(connection);
        this.offTimeDAO = new OffTimeDAO(connection);
        this.promotionDAO = new PromotionDAO(connection);
        this.purchaseDAO = new PurchaseDAO(connection);
        this.branchDAO = new BranchDAO(connection);
        this.machineDAO = new MachineDAO(connection);
        this.productionDAO = new ProductionDAO(connection);

        createGUI();
        updateDashboardStatistics();
    }

    private void createGUI() {
        VBox centerContent = new VBox();
        centerContent.setSpacing(0);

        mainTabPane = new TabPane();
        mainTabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        createHumanResourcesTab();
        createInventoryTab();
        createProductionTab();
        createSalesTab();
        createPurchasingTab();
        createOperationsTab();

        centerContent.getChildren().addAll(mainTabPane);
        VBox.setVgrow(mainTabPane, Priority.ALWAYS);

        userPanel = createUserPanel();

        this.setCenter(centerContent);
        this.setRight(userPanel);
    }

    private void updateDashboardStatistics() {
        try {
           
            int employeeCount = getEmployeeCount();
            int productCount = getProductCount();
            int activeOrderCount = getActiveOrderCount();
            int supplierCount = getSupplierCount();

          
            if (totalEmployeesValue != null) {
                totalEmployeesValue.setText(String.valueOf(employeeCount));
            }
            if (totalProductsValue != null) {
                totalProductsValue.setText(String.valueOf(productCount));
            }
            if (activeOrdersValue != null) {
                activeOrdersValue.setText(String.valueOf(activeOrderCount));
            }
            if (totalSuppliersValue != null) {
                totalSuppliersValue.setText(String.valueOf(supplierCount));
            }
        } catch (Exception e) {
            System.err.println("Error updating dashboard statistics: " + e.getMessage());
        }
    }

    private int getEmployeeCount() {
        try {
            return employeeDAO.getEmployeeCount();
        } catch (Exception e) {
            System.err.println("Error getting employee count: " + e.getMessage());
            return 0;
        }
    }

    private int getProductCount() {
        try {
            return productDAO.getTotalProductCount();
        } catch (Exception e) {
            System.err.println("Error getting product count: " + e.getMessage());
            return 0;
        }
    }

    private int getActiveOrderCount() {
        try {
            return orderDAO.getTotalOrderCount();
        } catch (Exception e) {
            System.err.println("Error getting order count: " + e.getMessage());
            return 0;
        }
    }

    private int getSupplierCount() {
        try {
            return supplierDAO.getSuppliersCount();
        } catch (Exception e) {
            System.err.println("Error getting supplier count: " + e.getMessage());
            return 0;
        }
    }

    
    private void openClientManagement() {
        try {
            ClientGUI clientGUI = new ClientGUI(clientDAO);
            Stage clientStage = new Stage();
            clientStage.setTitle("Client Management - " + currentUser);
            Scene clientScene = new Scene(clientGUI, 1000, 700);
            clientStage.setScene(clientScene);
            clientStage.show();
        } catch (Exception ex) {
            showAlert("Error", "Failed to open Client Management: " + ex.getMessage());
        }
    }
    
    private void openOffTimeManagement() {
        try {
            if (offTimeDAO == null) {
                showAlert("Error", "Leave management system is not properly initialized!");
                return;
            }
            
            OffTimeGUI offTimeGUI = new OffTimeGUI(offTimeDAO);
            Stage offTimeStage = new Stage();
            offTimeStage.setTitle("Leave Management - " + currentUser);
            Scene offTimeScene = new Scene(offTimeGUI, 1200, 800);
            offTimeStage.setScene(offTimeScene);
            offTimeStage.show();
        } catch (Exception ex) {
            showAlert("Error", "Failed to open Leave Management: " + ex.getMessage());
        }
    }

    private void openPromotionManagement() {
        try {
            PromotionGUI promotionInterface = new PromotionGUI(promotionDAO);
            Stage promotionStage = new Stage();
            promotionStage.setTitle("Promotion Management - " + currentUser);
            Scene promotionScene = new Scene(promotionInterface, 1400, 900);
            promotionStage.setScene(promotionScene);
            promotionStage.show();
        } catch (Exception ex) {
            showAlert("Error", "Failed to open Promotion Management: " + ex.getMessage());
        }
    }
    
    private void openPurchaseManagement() {
        try {
            if (purchaseDAO == null) {
                showAlert("Error", "Purchase management system is not properly initialized!");
                return;
            }

            PurchaseGUI purchaseGUI = new PurchaseGUI(purchaseDAO);
            Stage purchaseStage = new Stage();
            purchaseStage.setTitle("Purchase Management - " + currentUser);
            Scene purchaseScene = new Scene(purchaseGUI, 1400, 900);
            purchaseStage.setScene(purchaseScene);
            purchaseStage.show();
        } catch (Exception ex) {
            showAlert("Error", "Failed to open Purchase Management: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
    private void openOrderManagement() {
        try {
            OrderInterface orderInterface = new OrderInterface(orderDAO);
            Stage orderStage = new Stage();
            orderStage.setTitle("Order Management - " + currentUser);
            Scene orderScene = new Scene(orderInterface, 1000, 700);
            orderStage.setScene(orderScene);
            orderStage.show();
        } catch (Exception ex) {
            showAlert("Error", "Failed to open Order Management: " + ex.getMessage());
        }
    }

    private void openPaymentManagement() {
        try {
            if (paymentDAO == null) {
                showAlert("Error", "Payment system is not properly initialized!");
                return;
            }
            
            PaymentGUI paymentGUI = new PaymentGUI(paymentDAO, orderDetailsDAO);
            Stage paymentStage = new Stage();
            paymentStage.setTitle("Payment Management - " + currentUser);
            Scene paymentScene = new Scene(paymentGUI, 1200, 800);
            paymentStage.setScene(paymentScene);
            paymentStage.show();
        } catch (Exception ex) {
            showAlert("Error", "Failed to open Payment Management: " + ex.getMessage());
        }
    }

    private void openRawMaterialsManagement() {
        try {
            if (rawMaterialsDAO == null) {
                showAlert("Error", "Raw Materials system is not properly initialized!");
                return;
            }
            
            RawMaterialsGUI rawMaterialsGUI = new RawMaterialsGUI(rawMaterialsDAO);
            Stage rawMaterialsStage = new Stage();
            rawMaterialsStage.setTitle("Raw Materials Management - " + currentUser);
            Scene rawMaterialsScene = new Scene(rawMaterialsGUI, 1500, 900);
            rawMaterialsStage.setScene(rawMaterialsScene);
            rawMaterialsStage.show();
        } catch (Exception ex) {
            showAlert("Error", "Failed to open Raw Materials Management: " + ex.getMessage());
        }
    }

    private void openInventoryManagement() {
        try {
            if (inventoryDAO == null) {
                showAlert("Error", "Inventory system is not properly initialized!");
                return;
            }
            
            InventoryGUI inventoryGUI = new InventoryGUI(inventoryDAO);
            Stage inventoryStage = new Stage();
            inventoryStage.setTitle("Inventory Management - " + currentUser);
            Scene inventoryScene = new Scene(inventoryGUI, 1400, 800);
            inventoryStage.setScene(inventoryScene);
            inventoryStage.show();
        } catch (Exception ex) {
            showAlert("Error", "Failed to open Inventory Management: " + ex.getMessage());
        }
    }

    private void openProductionManagement() {
        try {
            if (productionDAO == null) {
                showAlert("Error", "Production management system is not properly initialized!");
                return;
            }

           
            ProductionGUI productionGUI = new ProductionGUI(productionDAO, inventoryDAO, rawMaterialsDAO);
            Stage productionStage = new Stage();
            productionStage.setTitle("Production Management - " + currentUser);
            Scene productionScene = new Scene(productionGUI, 1500, 1000);
            productionStage.setScene(productionScene);
            productionStage.show();
        } catch (Exception ex) {
            showAlert("Error", "Failed to open Production Management: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
    private void openProductManagement() {
        try {
            ProductGUI productGUI = new ProductGUI(productDAO, inventoryDAO);
            Stage productStage = new Stage();
            productStage.setTitle("Product Management - " + currentUser);
            Scene productScene = new Scene(productGUI, 1200, 800);
            productStage.setScene(productScene);
            productStage.show();
        } catch (Exception ex) {
            showAlert("Error", "Failed to open Product Management: " + ex.getMessage());
        }
    }

    private void openOrderDetailsManagement() {
        try {
            OrderDetailsInterface orderDetailsInterface = new OrderDetailsInterface(orderDetailsDAO, productDAO);
            Stage orderDetailsStage = new Stage();
            orderDetailsStage.setTitle("Order Details Management - " + currentUser);
            Scene orderDetailsScene = new Scene(orderDetailsInterface, 1000, 700);
            orderDetailsStage.setScene(orderDetailsScene);
            orderDetailsStage.show();
        } catch (Exception ex) {
            showAlert("Error", "Failed to open Order Details Management: " + ex.getMessage());
        }
    }

    private void openEmployeeRoleManagement() {
        try {
            EmployeeRoleGUI employeeRoleGUI = new EmployeeRoleGUI(employeeRoleDAO);
            Stage employeeRoleStage = new Stage();
            employeeRoleStage.setTitle("Employee Role Management - " + currentUser);
            Scene employeeRoleScene = new Scene(employeeRoleGUI, 1000, 700);
            employeeRoleStage.setScene(employeeRoleScene);
            employeeRoleStage.show();
        } catch (Exception ex) {
            showAlert("Error", "Failed to open Employee Role Management: " + ex.getMessage());
        }
    }
    
    private void openBranchManagement() {
        try {
            if (branchDAO == null) {
                showAlert("Error", "Branch management system is not properly initialized!");
                return;
            }

            BranchGUI branchGUI = new BranchGUI(branchDAO);
            Stage branchStage = new Stage();
            branchStage.setTitle("Branch Management - " + currentUser);
            Scene branchScene = new Scene(branchGUI, 1300, 800);
            branchStage.setScene(branchScene);
            branchStage.show();
        } catch (Exception ex) {
            showAlert("Error", "Failed to open Branch Management: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
    private void openDepartmentManagement() {
        try {
            DepartmentGUI departmentGUI = new DepartmentGUI(departmentDAO);
            Stage departmentStage = new Stage();
            departmentStage.setTitle("Department Management - " + currentUser);
            Scene departmentScene = new Scene(departmentGUI, 1000, 700);
            departmentStage.setScene(departmentScene);
            departmentStage.show();
        } catch (Exception ex) {
            showAlert("Error", "Failed to open Department Management: " + ex.getMessage());
        }
    }
    
    private void openEmployeeManagement() {
        try {
            EmployeeGUI employeeGUI = new EmployeeGUI(employeeDAO);
            Stage employeeStage = new Stage();
            employeeStage.setTitle("Employee Management - " + currentUser);
            Scene employeeScene = new Scene(employeeGUI, 1000, 700);
            employeeStage.setScene(employeeScene);
            employeeStage.show();
            
            // Refresh dashboard after potentially adding/removing employees
            updateDashboardStatistics();
        } catch (Exception ex) {
            showAlert("Error", "Failed to open Employee Management: " + ex.getMessage());
        }
    }

    private void openSupplierManagement() {
        try {
            if (supplierDAO == null) {
                showAlert("Error", "Supplier system is not properly initialized!");
                return;
            }
            
            SupplierGUI supplierGUI = new SupplierGUI(supplierDAO);
            Stage supplierStage = new Stage();
            supplierStage.setTitle("Supplier Management - " + currentUser);
            Scene supplierScene = new Scene(supplierGUI, 1300, 850);
            supplierStage.setScene(supplierScene);
            supplierStage.show();
            
           
            updateDashboardStatistics();
        } catch (Exception ex) {
            showAlert("Error", "Failed to open Supplier Management: " + ex.getMessage());
        }
    }
    
    private void openMachineManagement() {
        try {
            if (machineDAO == null) {
                showAlert("Error", "Machine management system is not properly initialized!");
                return;
            }

           
            MachineGUI machineGUI = new MachineGUI(machineDAO, branchDAO);
            Stage machineStage = new Stage();
            machineStage.setTitle("Machine Management - " + currentUser);
            Scene machineScene = new Scene(machineGUI, 1500, 900); // Increased width for branch column
            machineStage.setScene(machineScene);
            machineStage.show();
        } catch (Exception ex) {
            showAlert("Error", "Failed to open Machine Management: " + ex.getMessage());
            ex.printStackTrace(); 
        }
    }

  
    private VBox createUserPanel() {
        VBox panel = new VBox();
        panel.setSpacing(15);
        panel.setPadding(new Insets(20));
        panel.setPrefWidth(250);
        panel.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-width: 0 0 0 1;");

        Label userTitle = new Label("Account Info");
        userTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label welcomeLabel = new Label("Welcome back!");
        welcomeLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #6c757d;");

        Label usernameLabel = new Label(currentUser);
        usernameLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2ecc71;");

        Separator separator1 = new Separator();

        Label actionsTitle = new Label("Account Actions");
        actionsTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        Button changePasswordBtn = new Button("Change Password");
        changePasswordBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        changePasswordBtn.setPrefWidth(200);
        changePasswordBtn.setOnAction(e -> changePassword());

        Button deleteAccountBtn = new Button("Delete Account");
        deleteAccountBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        deleteAccountBtn.setPrefWidth(200);
        deleteAccountBtn.setOnAction(e -> deleteAccount());

        Separator separator2 = new Separator();

        Label systemTitle = new Label("System");
        systemTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        Button refreshStatsBtn = new Button("Refresh Dashboard");
        refreshStatsBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        refreshStatsBtn.setPrefWidth(200);
        refreshStatsBtn.setOnAction(e -> updateDashboardStatistics());

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        logoutBtn.setPrefWidth(200);
        logoutBtn.setOnAction(e -> logout());

        Button exitBtn = new Button("Exit Application");
        exitBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 12px; -fx-background-radius: 8px;");
        exitBtn.setPrefWidth(200);
        exitBtn.setOnAction(e -> exitApplication());

        panel.getChildren().addAll(userTitle, welcomeLabel, usernameLabel, separator1, actionsTitle, changePasswordBtn,
                deleteAccountBtn, separator2, systemTitle, refreshStatsBtn, logoutBtn, exitBtn);

        return panel;
    }

    private void changePassword() {
        Dialog<String[]> dialog = new Dialog<>();
        dialog.setTitle("Change Password");
        dialog.setHeaderText("Change password for: " + currentUser);

        VBox content = new VBox();
        content.setSpacing(10);
        content.setPadding(new Insets(20));

        Label oldPassLabel = new Label("Current Password:");
        oldPassLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        PasswordField oldPassField = new PasswordField();
        oldPassField.setPromptText("Enter current password");

        Label newPassLabel = new Label("New Password:");
        newPassLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        PasswordField newPassField = new PasswordField();
        newPassField.setPromptText("Enter new password");

        Label confirmPassLabel = new Label("Confirm New Password:");
        confirmPassLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        PasswordField confirmPassField = new PasswordField();
        confirmPassField.setPromptText("Confirm new password");

        content.getChildren().addAll(oldPassLabel, oldPassField, newPassLabel, newPassField, confirmPassLabel, confirmPassField);

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                return new String[] { oldPassField.getText(), newPassField.getText(), confirmPassField.getText() };
            }
            return null;
        });

        Optional<String[]> result = dialog.showAndWait();
        if (result.isPresent()) {
            String[] passwords = result.get();
            String oldPass = passwords[0];
            String newPass = passwords[1];
            String confirmPass = passwords[2];

            if (oldPass.trim().equals("") || newPass.trim().equals("")) {
                showAlert("Error", "Passwords cannot be empty!");
                return;
            }

            if (!newPass.equals(confirmPass)) {
                showAlert("Error", "New passwords do not match!");
                return;
            }

            if (userDAO.validateLogin(currentUser, oldPass)) {
                if (userDAO.changePassword(currentUser, newPass)) {
                    showAlert("Success", "Password changed successfully!");
                } else {
                    showAlert("Error", "Failed to change password!");
                }
            } else {
                showAlert("Error", "Current password is incorrect!");
            }
        }
    }

    private void deleteAccount() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Account");
        confirm.setHeaderText("Delete Account: " + currentUser);
        confirm.setContentText("Are you sure you want to permanently delete your account?\nThis action cannot be undone!");

        ButtonType deleteButton = new ButtonType("Delete Account", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        confirm.getButtonTypes().setAll(deleteButton, cancelButton);

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == deleteButton) {

            TextInputDialog passwordDialog = new TextInputDialog();
            passwordDialog.setTitle("Confirm Deletion");
            passwordDialog.setHeaderText("Enter your password to confirm account deletion:");
            passwordDialog.setContentText("Password:");

            Optional<String> passwordResult = passwordDialog.showAndWait();
            if (passwordResult.isPresent()) {
                String password = passwordResult.get();

                if (userDAO.validateLogin(currentUser, password)) {
                    if (userDAO.deleteUser(currentUser)) {
                        showAlert("Account Deleted", "Your account has been successfully deleted.");
                        exitApplication();
                    } else {
                        showAlert("Error", "Failed to delete account!");
                    }
                } else {
                    showAlert("Error", "Incorrect password!");
                }
            }
        }
    }

    private void logout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Logout");
        confirm.setContentText("Are you sure you want to logout?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Platform.runLater(() -> {
                try {
                    showAlert("Logout", "Logout successful. Please restart the application to login again.");
                    exitApplication();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }
    }

    private void exitApplication() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Exit Application");
        confirm.setContentText("Are you sure you want to exit the application?");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Platform.exit();
            System.exit(0);
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void createHumanResourcesTab() {
        Tab hrTab = new Tab("Human Resources");

        VBox hrContent = new VBox();
        hrContent.setSpacing(15);
        hrContent.setPadding(new Insets(20));

        Label hrTitle = new Label("Human Resources Management");
        hrTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        GridPane hrGrid = new GridPane();
        hrGrid.setHgap(20);
        hrGrid.setVgap(15);
        hrGrid.setAlignment(Pos.CENTER);

        VBox employeeBox = createModuleBox("Employee Management", "Manage employee records and information", "#2ecc71");
        Button empButton = new Button("Manage Employees");
        empButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        empButton.setPrefWidth(150);
        empButton.setOnAction(e -> openEmployeeManagement());
        employeeBox.getChildren().add(empButton);

        VBox deptBox = createModuleBox("Department Management", "Manage departments and structures", "#3498db");
        Button deptButton = new Button("Manage Departments");
        deptButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        deptButton.setPrefWidth(150);
        deptButton.setOnAction(e -> openDepartmentManagement());
        deptBox.getChildren().add(deptButton);

        VBox roleBox = createModuleBox("Employee Roles", "Assign and manage employee roles", "#9b59b6");
        Button roleButton = new Button("Manage Roles");
        roleButton.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        roleButton.setPrefWidth(150);
        roleButton.setOnAction(e -> openEmployeeRoleManagement());
        roleBox.getChildren().add(roleButton);

        VBox offTimeBox = createModuleBox("Leave Management", "Track employee time off and leaves", "#e67e22");
        Button offTimeButton = new Button("Manage Leaves");
        offTimeButton.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        offTimeButton.setPrefWidth(150);
        offTimeButton.setOnAction(e -> openOffTimeManagement());
        offTimeBox.getChildren().add(offTimeButton);

        VBox promoBox = createModuleBox("Promotions", "Track employee promotions and career progress", "#f39c12");
        Button promoButton = new Button("Manage Promotions");
        promoButton.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        promoButton.setPrefWidth(150);
        promoButton.setOnAction(e ->openPromotionManagement());
        promoBox.getChildren().add(promoButton);

        VBox branchBox = createModuleBox("Branch Management", "Manage company branches and locations", "#1abc9c");
        Button branchButton = new Button("Manage Branches");
        branchButton.setStyle("-fx-background-color: #1abc9c; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        branchButton.setPrefWidth(150);
        branchButton.setOnAction(e ->openBranchManagement());
        branchBox.getChildren().add(branchButton);

        hrGrid.add(employeeBox, 0, 0);
        hrGrid.add(deptBox, 1, 0);
        hrGrid.add(roleBox, 2, 0);
        hrGrid.add(offTimeBox, 0, 1);
        hrGrid.add(promoBox, 1, 1);
        hrGrid.add(branchBox, 2, 1);

        hrContent.getChildren().addAll(hrTitle, hrGrid);
        hrTab.setContent(hrContent);
        mainTabPane.getTabs().add(hrTab);
    }

    private void createInventoryTab() {
        Tab invTab = new Tab("Inventory & Products");

        VBox invContent = new VBox();
        invContent.setSpacing(15);
        invContent.setPadding(new Insets(20));

        Label invTitle = new Label("Inventory & Product Management");
        invTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        GridPane invGrid = new GridPane();
        invGrid.setHgap(20);
        invGrid.setVgap(15);
        invGrid.setAlignment(Pos.CENTER);

        VBox productBox = createModuleBox("Product Management", "Manage product catalog and specifications", "#e74c3c");
        Button productButton = new Button("Manage Products");
        productButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        productButton.setPrefWidth(150);
        productButton.setOnAction(e -> {
            openProductManagement();
            updateDashboardStatistics(); // Refresh stats after product changes
        });
        productBox.getChildren().add(productButton);

        VBox inventoryBox = createModuleBox("Inventory Control", "Track stock levels and inventory", "#27ae60");
        Button inventoryButton = new Button("Manage Inventory");
        inventoryButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        inventoryButton.setPrefWidth(150);
        inventoryButton.setOnAction(e -> openInventoryManagement());
        inventoryBox.getChildren().add(inventoryButton);

        VBox rawMatBox = createModuleBox("Raw Materials", "Manage raw material inventory", "#8e44ad");
        Button rawMatButton = new Button("Manage Materials");
        rawMatButton.setStyle("-fx-background-color: #8e44ad; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        rawMatButton.setPrefWidth(150);
        rawMatButton.setOnAction(e -> openRawMaterialsManagement());
        rawMatBox.getChildren().add(rawMatButton);

        invGrid.add(productBox, 0, 0);
        invGrid.add(inventoryBox, 1, 0);
        invGrid.add(rawMatBox, 0, 1);

        invContent.getChildren().addAll(invTitle, invGrid);
        invTab.setContent(invContent);
        mainTabPane.getTabs().add(invTab);
    }

    private void createProductionTab() {
        Tab prodTab = new Tab("Production");

        VBox prodContent = new VBox();
        prodContent.setSpacing(15);
        prodContent.setPadding(new Insets(20));

        Label prodTitle = new Label("Production Management");
        prodTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        GridPane prodGrid = new GridPane();
        prodGrid.setHgap(20);
        prodGrid.setVgap(15);
        prodGrid.setAlignment(Pos.CENTER);

        VBox machineBox = createModuleBox("Machine Management", "Monitor and manage production machines", "#34495e");
        Button machineButton = new Button("Manage Machines");
        machineButton.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        machineButton.setPrefWidth(150);
        machineButton.setOnAction(e -> openMachineManagement());
        machineBox.getChildren().add(machineButton);

        VBox productionBox = createModuleBox("Production Tracking", "Track daily production and output", "#16a085");
        Button productionButton = new Button("Track Production");
        productionButton.setStyle("-fx-background-color: #16a085; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        productionButton.setPrefWidth(150);
        productionButton.setOnAction(e -> openProductionManagement());
        productionBox.getChildren().add(productionButton);

        prodGrid.add(machineBox, 0, 0);
        prodGrid.add(productionBox, 1, 0);

        prodContent.getChildren().addAll(prodTitle, prodGrid);
        prodTab.setContent(prodContent);
        mainTabPane.getTabs().add(prodTab);
    }

    private void createSalesTab() {
        Tab salesTab = new Tab("Sales & Orders");

        VBox salesContent = new VBox();
        salesContent.setSpacing(15);
        salesContent.setPadding(new Insets(20));

        Label salesTitle = new Label("Sales & Order Management");
        salesTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        GridPane salesGrid = new GridPane();
        salesGrid.setHgap(20);
        salesGrid.setVgap(15);
        salesGrid.setAlignment(Pos.CENTER);

        VBox clientBox = createModuleBox("Client Management", "Manage customer database and relations", "#2980b9");
        Button clientButton = new Button("Manage Clients");
        clientButton.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        clientButton.setPrefWidth(150);
        clientButton.setOnAction(e -> openClientManagement());
        clientBox.getChildren().add(clientButton);

        VBox orderBox = createModuleBox("Order Management", "Process and track customer orders", "#c0392b");
        Button orderButton = new Button("Manage Orders");
        orderButton.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        orderButton.setPrefWidth(150);
        orderButton.setOnAction(e -> {
            openOrderManagement();
            updateDashboardStatistics(); 
        });
        orderBox.getChildren().add(orderButton);

        VBox orderDetailsBox = createModuleBox("Order Details", "Detailed order line items and specifications", "#e67e22");
        Button orderDetailsButton = new Button("Order Details");
        orderDetailsButton.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        orderDetailsButton.setPrefWidth(150);
        orderDetailsButton.setOnAction(e -> openOrderDetailsManagement());
        orderDetailsBox.getChildren().add(orderDetailsButton);

        VBox paymentBox = createModuleBox("Payment Management", "Track payments and financial transactions", "#27ae60");
        Button paymentButton = new Button("Manage Payments");
        paymentButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        paymentButton.setPrefWidth(150);
        paymentButton.setOnAction(e -> openPaymentManagement());
        paymentBox.getChildren().add(paymentButton);

        salesGrid.add(clientBox, 0, 0);
        salesGrid.add(orderBox, 1, 0);
        salesGrid.add(orderDetailsBox, 0, 1);
        salesGrid.add(paymentBox, 1, 1);

        salesContent.getChildren().addAll(salesTitle, salesGrid);
        salesTab.setContent(salesContent);
        mainTabPane.getTabs().add(salesTab);
    }

    private void createPurchasingTab() {
        Tab purchaseTab = new Tab("Purchasing");

        VBox purchaseContent = new VBox();
        purchaseContent.setSpacing(15);
        purchaseContent.setPadding(new Insets(20));

        Label purchaseTitle = new Label("Purchasing Management");
        purchaseTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        GridPane purchaseGrid = new GridPane();
        purchaseGrid.setHgap(20);
        purchaseGrid.setVgap(15);
        purchaseGrid.setAlignment(Pos.CENTER);

        VBox supplierBox = createModuleBox("Supplier Management", "Manage supplier database and contacts", "#7f8c8d");
        Button supplierButton = new Button("Manage Suppliers");
        supplierButton.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        supplierButton.setPrefWidth(150);
        supplierButton.setOnAction(e -> openSupplierManagement());
        supplierBox.getChildren().add(supplierButton);

        VBox purchaseOrderBox = createModuleBox("Purchase Orders", "Create and manage purchase orders", "#8e44ad");
        Button purchaseOrderButton = new Button("Purchase Orders");
        purchaseOrderButton.setStyle("-fx-background-color: #8e44ad; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        purchaseOrderButton.setPrefWidth(150);
        purchaseOrderButton.setOnAction(e -> openPurchaseManagement());
        purchaseOrderBox.getChildren().add(purchaseOrderButton);

        purchaseGrid.add(supplierBox, 0, 0);
        purchaseGrid.add(purchaseOrderBox, 1, 0);

        purchaseContent.getChildren().addAll(purchaseTitle, purchaseGrid);
        purchaseTab.setContent(purchaseContent);
        mainTabPane.getTabs().add(purchaseTab);
    }

    private void createOperationsTab() {
        Tab opsTab = new Tab("Operations");

        VBox opsContent = new VBox();
        opsContent.setSpacing(15);
        opsContent.setPadding(new Insets(20));

        Label opsTitle = new Label("Operations Dashboard");
        opsTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        HBox statsBox = new HBox();
        statsBox.setSpacing(15);
        statsBox.setAlignment(Pos.CENTER);

      
        VBox totalEmployeesBox = createStatBoxWithRef("Total Employees", "0", "#3498db");
        VBox totalProductsBox = createStatBoxWithRef("Total Products", "0", "#e74c3c");
        VBox activeOrdersBox = createStatBoxWithRef("Total Orders", "0", "#2ecc71");
        VBox totalSuppliersBox = createStatBoxWithRef("Total Suppliers", "0", "#f39c12");

        statsBox.getChildren().addAll(totalEmployeesBox, totalProductsBox, activeOrdersBox, totalSuppliersBox);

        Label quickActionsLabel = new Label("Quick Actions");
        quickActionsLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        HBox quickActionsBox = new HBox();
        quickActionsBox.setSpacing(15);
        quickActionsBox.setAlignment(Pos.CENTER);

        Button addEmployeeBtn = new Button("Add Employee");
        addEmployeeBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        addEmployeeBtn.setPrefWidth(120);
        addEmployeeBtn.setOnAction(e -> openEmployeeManagement());

        Button newOrderBtn = new Button("New Order");
        newOrderBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        newOrderBtn.setPrefWidth(120);
        newOrderBtn.setOnAction(e -> openOrderManagement());

        Button orderDetailsBtn = new Button("Order Details");
        orderDetailsBtn.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        orderDetailsBtn.setPrefWidth(120);
        orderDetailsBtn.setOnAction(e -> openOrderDetailsManagement());

        Button manageInventoryBtn = new Button("Manage Inventory");
        manageInventoryBtn.setStyle("-fx-background-color: #16a085; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        manageInventoryBtn.setPrefWidth(120);
        manageInventoryBtn.setOnAction(e -> openInventoryManagement());

        Button managePaymentsBtn = new Button("Manage Payments");
        managePaymentsBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        managePaymentsBtn.setPrefWidth(120);
        managePaymentsBtn.setOnAction(e -> openPaymentManagement());

        Button manageSuppliersBtn = new Button("Manage Suppliers");
        manageSuppliersBtn.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        manageSuppliersBtn.setPrefWidth(120);
        manageSuppliersBtn.setOnAction(e -> openSupplierManagement());

        quickActionsBox.getChildren().addAll(addEmployeeBtn, newOrderBtn, orderDetailsBtn, manageInventoryBtn, managePaymentsBtn, manageSuppliersBtn);

        opsContent.getChildren().addAll(opsTitle, statsBox, quickActionsLabel, quickActionsBox);
        opsTab.setContent(opsContent);
        mainTabPane.getTabs().add(opsTab);
    }

    private VBox createModuleBox(String title, String description, String color) {
        VBox box = new VBox();
        box.setSpacing(15); 
        box.setPadding(new Insets(20));
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-border-color: " + color + "; -fx-border-width: 2; -fx-border-radius: 8; -fx-background-radius: 8;");
        box.setPrefWidth(280); 
        box.setPrefHeight(200);

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        titleLabel.setWrapText(true);

        Label descLabel = new Label(description);
        descLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;"); 
        descLabel.setWrapText(true);

        box.getChildren().addAll(titleLabel, descLabel);
        return box;
    }

    private VBox createStatBoxWithRef(String title, String value, String color) {
        VBox box = new VBox();
        box.setSpacing(5);
        box.setPadding(new Insets(15));
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 8;");
        box.setPrefWidth(200);
        box.setPrefHeight(100);

        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: white;");

       
        if (title.equals("Total Employees")) {
            totalEmployeesValue = valueLabel;
        } else if (title.equals("Total Products")) {
            totalProductsValue = valueLabel;
        } else if (title.equals("Total Orders")) {
            activeOrdersValue = valueLabel;
        } else if (title.equals("Total Suppliers")) {
            totalSuppliersValue = valueLabel;
        }

        box.getChildren().addAll(valueLabel, titleLabel);
        return box;
    }
}