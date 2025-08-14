import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.*;
import javafx.application.Application;
import javafx.scene.layout.*;
import javafx.geometry.Pos;
import javafx.geometry.Insets;

public class RegisterScreen extends Application {
    private TextField usernameField, ageField, weightField, heightField;
    private PasswordField passwordField;
    private Button registerButton;
    private ComboBox<String> genderComboBox;

    @Override
    public void start(Stage primaryStage) {
        // Create the input fields for registration
        usernameField = new TextField();
        passwordField = new PasswordField();
        ageField = new TextField();
        weightField = new TextField();
        heightField = new TextField();

        // Only allow numeric input for age, weight, height
        makeNumericOnly(ageField);
        makeNumericOnly(weightField);
        makeNumericOnly(heightField);

        genderComboBox = new ComboBox<>();
        genderComboBox.getItems().addAll("Male", "Female");
        genderComboBox.setPromptText("Select Gender");

        // Set prompt texts
        usernameField.setPromptText("Enter username");
        passwordField.setPromptText("Enter password");
        ageField.setPromptText("Enter age");
        weightField.setPromptText("Enter weight (kg)");
        heightField.setPromptText("Enter height (cm)");

        // Create the register button
        registerButton = new Button("Register");
        registerButton.setOnAction(e -> handleRegister(primaryStage));

        VBox layout = new VBox(10,
            new Label("Username:"), usernameField,
            new Label("Password:"), passwordField,
            new Label("Age:"), ageField,
            new Label("Weight:"), weightField,
            new Label("Height:"), heightField,
            new Label("Gender:"), genderComboBox,
            registerButton
        );
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.CENTER);

        Scene scene = new Scene(layout, 300, 400);
        primaryStage.setTitle("Register");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void handleRegister(Stage primaryStage) {
        try {
            String username = usernameField.getText();
            String password = passwordField.getText();
            int age = Integer.parseInt(ageField.getText());
            double weight = Double.parseDouble(weightField.getText());
            double height = Double.parseDouble(heightField.getText());
            String gender = genderComboBox.getValue();

            if (gender == null || gender.isEmpty()) {
                showErrorAlert("Invalid Input", "Please select a gender.");
                return;
            }

            // Save user data using Singleton UserDataManager
            UserDataManager.getInstance().setUserData(
                username, password, age, weight, height, gender
            );

            // Open Dashboard after registration
            DashboardScreen dashboard = new DashboardScreen(username);
            Stage dashboardStage = new Stage();
            dashboard.start(dashboardStage);

            // Close the registration screen
            primaryStage.close();
        } catch (NumberFormatException e) {
            showErrorAlert("Invalid Input", "Please enter valid numbers for age, weight, and height.");
        }
    }

    private void showErrorAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void makeNumericOnly(TextField field) {
        field.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.matches("\\d*")) {
                field.setText(newVal.replaceAll("[^\\d]", ""));
            }
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}
