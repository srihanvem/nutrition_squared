import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class CalorieGraphScreen extends Application {

    @Override
    public void start(Stage primaryStage) {
        UserDataManager userData = UserDataManager.getInstance();
        Map<LocalDate, List<UserDataManager.MealEntry>> dailyLogs = userData.getDailyLogs();

        NumberAxis xAxis = new NumberAxis();
        NumberAxis yAxis = new NumberAxis();
        xAxis.setLabel("Day Count");
        yAxis.setLabel("Total Calories");

        LineChart<Number, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle("Calorie Consumption Over Days");

        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName("Calories");

        int dayCount = 1;
        for (Map.Entry<LocalDate, List<UserDataManager.MealEntry>> entry : dailyLogs.entrySet()) {
            double dayCalories = entry.getValue().stream().mapToDouble(UserDataManager.MealEntry::getCalories).sum();
            series.getData().add(new XYChart.Data<>(dayCount, dayCalories));
            dayCount++;
        }

        lineChart.getData().add(series);

        VBox layout = new VBox(lineChart);
        Scene scene = new Scene(layout, 800, 600);
        primaryStage.setTitle("Calorie Graph");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}
