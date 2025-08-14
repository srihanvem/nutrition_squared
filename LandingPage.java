import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class LandingPage extends Application {

    @Override
    public void start(Stage primaryStage) {
        Text title = new Text("Nutri2");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Button registerButton = new Button("Register");
        Button loginButton = new Button("Login");

        registerButton.setOnAction(e -> new RegisterScreen().start(primaryStage));
        loginButton.setOnAction(e -> new LoginScreen().start(primaryStage));

        VBox layout = new VBox(20, title, registerButton, loginButton);
        layout.setStyle("-fx-alignment: center; -fx-padding: 20;");

        Scene scene = new Scene(layout, 300, 200);
        primaryStage.setTitle("Nutri2");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
