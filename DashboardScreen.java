import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javafx.util.Duration;

public class DashboardScreen extends Application {
    private String username;
    private LocalDate lastLoginDate = LocalDate.now();
    private double totalCalories = 0;
    private int mealCount = 0;

    public DashboardScreen(String username) {
        this.username = username;
    }

    public DashboardScreen() {
        this.username = "Guest";
    }

    @Override
    public void start(Stage primaryStage) {
        Label greetingLabel = new Label("Hello, " + username + "!");
        
        Label timeLabel = new Label();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("h:mm a");

        // Update time label every second
        Timeline timeTimeline = new Timeline(
            new KeyFrame(Duration.seconds(1), e -> {
                LocalTime currentTime = LocalTime.now();
                timeLabel.setText(currentTime.format(timeFormatter));
            })
        );
        timeTimeline.setCycleCount(Timeline.INDEFINITE);
        timeTimeline.play();

        Button foodTrackerButton = new Button("Food Tracker");
        foodTrackerButton.setOnAction(e -> openFoodTrackerScreen());

        Button viewDailyLogButton = new Button("View Daily Log");
        viewDailyLogButton.setOnAction(e -> openDailyLogScreen());

        Button viewCalorieGraphButton = new Button("View Calorie Graph");
        viewCalorieGraphButton.setOnAction(e -> openCalorieGraphScreen());

        Button userGuideButton = new Button("User Guide");
        userGuideButton.setOnAction(e -> openUserGuideScreen());

        VBox layout = new VBox(10);
        layout.getChildren().addAll(
            greetingLabel, 
            timeLabel, 
            foodTrackerButton, 
            viewDailyLogButton, 
            viewCalorieGraphButton, 
            userGuideButton
        );

        // Align everything in the center
        layout.setAlignment(Pos.CENTER);

        layout.setStyle("-fx-padding: 20;");

        Scene scene = new Scene(layout, 300, 300);
        primaryStage.setTitle("Dashboard");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void openFoodTrackerScreen() {
        if (!lastLoginDate.equals(LocalDate.now())) {
            totalCalories = 0;
            mealCount = 0;
            lastLoginDate = LocalDate.now();
        }

        Stage foodTrackerStage = new Stage();
        FoodTrackerScreen foodTrackerScreen = new FoodTrackerScreen(this);
        foodTrackerScreen.start(foodTrackerStage);
    }

    private void openDailyLogScreen() {
        Stage logStage = new Stage();
        DailyLogScreen logScreen = new DailyLogScreen(username);
        logScreen.start(logStage);
    }

    private void openCalorieGraphScreen() {
        Stage graphStage = new Stage();
        CalorieGraphScreen graphScreen = new CalorieGraphScreen();
        graphScreen.start(graphStage);
    }

    private void openUserGuideScreen() {
        Stage guideStage = new Stage();
        UserGuideScreen guideScreen = new UserGuideScreen(username);
        guideScreen.start(guideStage);
    }

    public void logMeal(double mealCalories) {
        totalCalories += mealCalories;
        mealCount++;
        System.out.println("Meal " + mealCount + " logged. Total Calories: " + totalCalories);
    }

    public double getTotalCalories() {
        return totalCalories;
    }

    public int getMealCount() {
        return mealCount;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
