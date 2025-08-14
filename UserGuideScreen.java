import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class UserGuideScreen extends Application {
    private String username;

    public UserGuideScreen(String username) {
        this.username = username;
    }

    public UserGuideScreen() {}

    @Override
    public void start(Stage primaryStage) {
        UserDataManager userData = UserDataManager.getInstance();

        String guideText = "User Guide:\n\n" +
                "1. Registration:\n" +
                "- Enter username, password, age, weight, height, and gender.\n" +
                "- Data is saved so you can log in later.\n\n" +
                "2. Login:\n" +
                "- Use your registered username and password.\n" +
                "- If you try to login without an account, it won't work.\n\n" +
                "3. Tracking Meals:\n" +
                "- In the Dashboard, click 'Food Tracker' to add meals.\n" +
                "- You can add multiple meals by pressing 'Add Another Meal'.\n\n" +
                "4. Viewing Logs:\n" +
                "- 'View Daily Log' shows what you've eaten each day.\n" +
                "- 'View Calorie Graph' shows calorie consumption over time.\n\n";

        if ("srihan".equalsIgnoreCase(username) && "1234".equalsIgnoreCase(userData.getUsername()) &&
            "1234".equalsIgnoreCase(userData.getUsername()) && userData.getUsername().equals("srihan")) {
            guideText += "\nSince you are user 'srihan', you can see your previous data in the daily log.\n";
        }

        Label guideLabel = new Label(guideText);

        VBox layout = new VBox(guideLabel);
        layout.setSpacing(10);
        layout.setPadding(new javafx.geometry.Insets(10));

        Scene scene = new Scene(layout, 500, 400);
        primaryStage.setTitle("User Guide");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}
