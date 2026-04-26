import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Driver extends Application {
    
    private MainGUI mainGUI;
    private MainDatabaseGUI databaseGUI;
    private Stage primaryStage;
    private Connection connection;
    private UserDAO userDAO;
    
   
    private static final String DB_URL = "jdbc:mysql://localhost:3306/Project?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USERNAME = "root"; 
    private static final String DB_PASSWORD = "12345678";     
    
    public void start(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("Al Amour Industrial Management System");
        
        if (!setupDatabase()) {
            showAlert("Database Error", "Cannot connect to database. Please check your MySQL connection.");
            return;
        }
        
       
        userDAO = new UserDAO(connection);
        
       
        mainGUI = new MainGUI(connection);
        
        Scene scene = new Scene(mainGUI, 800, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
        
        checkLoginStatus();
    }
    
    private boolean setupDatabase() {
        try {
          
            connection = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
            System.out.println("Database connected successfully!");
            return true;
        } catch (SQLException e) {
            System.out.println("Database connection failed!");
            System.out.println("Error message: " + e.getMessage());
            return false;
        }
    }
    
    private void checkLoginStatus() {
        Thread loginChecker = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(1000);
                    
                    if (mainGUI.isUserLoggedIn()) {
                        switchToDatabaseSystem();
                        break;
                    }
                } catch (Exception e) {
                   
                }
            }
        });
        loginChecker.setDaemon(true);
        loginChecker.start();
    }
    
    private void switchToDatabaseSystem() {
        javafx.application.Platform.runLater(() -> {
            String currentUser = mainGUI.getCurrentUser();
          
            databaseGUI = new MainDatabaseGUI(currentUser, userDAO, connection);
            
            primaryStage.getScene().setRoot(databaseGUI);
            primaryStage.setTitle("Al Amour Database Management - " + currentUser);
            primaryStage.setMaximized(true);
            
            System.out.println("User " + currentUser + " logged in successfully");
        });
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    @Override
    public void stop() throws Exception {
        if (connection != null && !connection.isClosed()) {
            connection.close();
            System.out.println("Database connection closed.");
        }
        super.stop();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}