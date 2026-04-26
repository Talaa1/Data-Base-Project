import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import java.sql.Connection;

public class MainGUI extends VBox {
    
    private UserDAO userDAO;
    private VBox welcomePanel;
    private VBox loginPanel;
    private VBox signupPanel;
    private String currentUser;
    private boolean isLoggedIn;
    
    public MainGUI(Connection connection) {
        userDAO = new UserDAO(connection);
        currentUser = "";
        isLoggedIn = false;
        
        setupGUI();
        showWelcomeScreen();
    }
    
    private void setupGUI() {
        this.setSpacing(10);
        this.setPadding(new Insets(20));
        this.setAlignment(Pos.CENTER);
        
        createWelcomePanel();
        createLoginPanel();
        createSignupPanel();
    }
    
    private void createWelcomePanel() {
        welcomePanel = new VBox();
        welcomePanel.setSpacing(20);
        welcomePanel.setAlignment(Pos.CENTER);
        welcomePanel.setPadding(new Insets(30));
        
        Label titleLabel = new Label("Al Amour for Industrial and Trading");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        Label subtitleLabel = new Label("Steel • Construction • Trading");
        subtitleLabel.setStyle("-fx-font-size: 16px;");
        
        Label taglineLabel = new Label("Building the Future with Strength");
        taglineLabel.setStyle("-fx-font-size: 14px;");
        
        Button startButton = new Button("Start");
        startButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        startButton.setOnAction(e -> showLoginScreen());
        
        welcomePanel.getChildren().add(titleLabel);
        welcomePanel.getChildren().add(subtitleLabel);
        welcomePanel.getChildren().add(taglineLabel);
        welcomePanel.getChildren().add(startButton);
    }
    
    private void createLoginPanel() {
        loginPanel = new VBox();
        loginPanel.setSpacing(15);
        loginPanel.setAlignment(Pos.CENTER);
        loginPanel.setPadding(new Insets(30));
        
        Label loginTitle = new Label("Log In");
        loginTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        
        Label userLabel = new Label("Username:");
        userLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        
        Label passLabel = new Label("Password:");
        passLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        
        Button loginButton = new Button("Log In");
        loginButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        
        Button signupButton = new Button("Sign Up");
        signupButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        
        Button backButton = new Button("Back");
        backButton.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        
        Label messageLabel = new Label("");
        
        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().add(loginButton);
        buttonBox.getChildren().add(signupButton);
        buttonBox.getChildren().add(backButton);
        
        loginButton.setOnAction(e -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            
            if (userDAO.validateLogin(username, password)) {
                currentUser = username;
                isLoggedIn = true;
                messageLabel.setText("Login successful!");
                messageLabel.setStyle("-fx-text-fill: green;");
            } else {
                messageLabel.setText("Invalid username or password!");
                messageLabel.setStyle("-fx-text-fill: red;");
                passwordField.clear();
            }
        });
        
        signupButton.setOnAction(e -> showSignupScreen());
        backButton.setOnAction(e -> showWelcomeScreen());
        
        loginPanel.getChildren().add(loginTitle);
        loginPanel.getChildren().add(userLabel);
        loginPanel.getChildren().add(usernameField);
        loginPanel.getChildren().add(passLabel);
        loginPanel.getChildren().add(passwordField);
        loginPanel.getChildren().add(buttonBox);
        loginPanel.getChildren().add(messageLabel);
    }
    
    private void createSignupPanel() {
        signupPanel = new VBox();
        signupPanel.setSpacing(15);
        signupPanel.setAlignment(Pos.CENTER);
        signupPanel.setPadding(new Insets(30));
        
        Label signupTitle = new Label("Sign Up");
        signupTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        
        Label userLabel = new Label("Username:");
        userLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        TextField newUsernameField = new TextField();
        newUsernameField.setPromptText("Username");
        
        Label passLabel = new Label("Password:");
        passLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setPromptText("Password");
        
        Label confirmLabel = new Label("Confirm Password:");
        confirmLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm Password");
        
        Button createButton = new Button("Create Account");
        createButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        
        Button backToLoginButton = new Button("Back");
        backToLoginButton.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 8px;");
        
        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().add(createButton);
        buttonBox.getChildren().add(backToLoginButton);
        
        Label signupMessageLabel = new Label("");
        
        createButton.setOnAction(e -> {
            String newUsername = newUsernameField.getText().trim();
            String newPassword = newPasswordField.getText().trim();
            String confirmPassword = confirmPasswordField.getText().trim();
            
            if (newUsername.equals("") || newPassword.equals("")) {
                signupMessageLabel.setText("Username and password cannot be empty!");
                signupMessageLabel.setStyle("-fx-text-fill: red;");
                return;
            }
            
            if (!newPassword.equals(confirmPassword)) {
                signupMessageLabel.setText("Passwords do not match!");
                signupMessageLabel.setStyle("-fx-text-fill: red;");
                return;
            }
            
            if (userDAO.userExists(newUsername)) {
                signupMessageLabel.setText("Username already exists!");
                signupMessageLabel.setStyle("-fx-text-fill: red;");
                return;
            }
            
            if (userDAO.addUser(newUsername, newPassword)) {
                signupMessageLabel.setText("Account created successfully!");
                signupMessageLabel.setStyle("-fx-text-fill: green;");
                
                newUsernameField.clear();
                newPasswordField.clear();
                confirmPasswordField.clear();
            } else {
                signupMessageLabel.setText("Error creating account!");
                signupMessageLabel.setStyle("-fx-text-fill: red;");
            }
        });
        
        backToLoginButton.setOnAction(e -> showLoginScreen());
        
        signupPanel.getChildren().add(signupTitle);
        signupPanel.getChildren().add(userLabel);
        signupPanel.getChildren().add(newUsernameField);
        signupPanel.getChildren().add(passLabel);
        signupPanel.getChildren().add(newPasswordField);
        signupPanel.getChildren().add(confirmLabel);
        signupPanel.getChildren().add(confirmPasswordField);
        signupPanel.getChildren().add(buttonBox);
        signupPanel.getChildren().add(signupMessageLabel);
    }
    
    private void showWelcomeScreen() {
        this.getChildren().clear();
        this.getChildren().add(welcomePanel);
    }
    
    private void showLoginScreen() {
        this.getChildren().clear();
        this.getChildren().add(loginPanel);
    }
    
    private void showSignupScreen() {
        this.getChildren().clear();
        this.getChildren().add(signupPanel);
    }
    
    public String getCurrentUser() {
        return currentUser;
    }
    
    public boolean isUserLoggedIn() {
        return isLoggedIn;
    }
    
    public void logout() {
        isLoggedIn = false;
        currentUser = "";
        showWelcomeScreen();
    }
    
    public int getUserCount() {
        return userDAO.getUserCount();
    }
}