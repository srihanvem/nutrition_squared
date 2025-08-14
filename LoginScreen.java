import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.*;
import javafx.scene.layout.*;

public class LoginScreen extends Application {
    private TextField usernameField;
    private PasswordField passwordField;
    private Button loginButton;

    @Override
    public void start(Stage primaryStage) {
        // Create labels for input fields
        Label usernameLabel = new Label("Username:");
        Label passwordLabel = new Label("Password:");

        // Create the input fields for login
        usernameField = new TextField();
        passwordField = new PasswordField();
        
        // Create the login button
        loginButton = new Button("Login");
        
        // Action when the login button is clicked
        loginButton.setOnAction(e -> handleLogin(primaryStage));
        
        // Set up the layout
        GridPane layout = new GridPane();
        layout.setAlignment(Pos.CENTER);
        layout.setHgap(10);
        layout.setVgap(10);
        layout.setPadding(new Insets(25, 25, 25, 25));
        
        // Add components to the layout
        layout.add(usernameLabel, 0, 0);
        layout.add(usernameField, 1, 0);
        layout.add(passwordLabel, 0, 1);
        layout.add(passwordField, 1, 1);
        layout.add(loginButton, 1, 2);
        
        // Set the scene
        Scene scene = new Scene(layout, 300, 250);
        primaryStage.setTitle("Login");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    
    // Handle the login logic and transition to the next screen (DashboardScreen)
    private void handleLogin(Stage primaryStage) {
        String username = usernameField.getText();
        String password = passwordField.getText();
        
        // Validate login credentials
        if (validateLogin(username, password)) {
            // After successful login, open the DashboardScreen
            try {
                // Pass the username to DashboardScreen
                DashboardScreen dashboard = new DashboardScreen(username);
                Stage dashboardStage = new Stage();
                dashboard.start(dashboardStage);
                
                // Close the login screen
                primaryStage.close();
            } catch (Exception e) {
                showErrorAlert("Error", "Could not open Dashboard: " + e.getMessage());
            }
        } else {
            // Show error if login fails
            showErrorAlert("Login Failed", "Invalid username or password.");
        }
    }
    
    // Validate login credentials against stored user data
    private boolean validateLogin(String username, String password) {
        // Retrieve user data from UserDataManager
        UserDataManager userDataManager = UserDataManager.getInstance();
        
        // Check if username exists and password matches
        return userDataManager.validateUser(username, password);
    }
    
    // Helper method to show error alerts
    private void showErrorAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}