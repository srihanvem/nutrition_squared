import javafx.application.Application;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class DailyLogScreen extends Application {
    private String username;

    public DailyLogScreen(String username) {
        this.username = username;
    }

    public DailyLogScreen() {}

    @Override
    public void start(Stage primaryStage) {
        TableView<UserDataManager.MealEntry> table = new TableView<>();

        TableColumn<UserDataManager.MealEntry, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(param -> new SimpleObjectProperty<>(param.getValue().getDate()));

        TableColumn<UserDataManager.MealEntry, String> foodCol = new TableColumn<>("Food");
        foodCol.setCellValueFactory(new PropertyValueFactory<>("food"));

        TableColumn<UserDataManager.MealEntry, Double> qtyCol = new TableColumn<>("Quantity(g)");
        qtyCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        TableColumn<UserDataManager.MealEntry, Double> calCol = new TableColumn<>("Calories");
        calCol.setCellValueFactory(new PropertyValueFactory<>("calories"));

        table.getColumns().addAll(dateCol, foodCol, qtyCol, calCol);

        // Load data from user manager
        UserDataManager userData = UserDataManager.getInstance();
        Map<LocalDate, List<UserDataManager.MealEntry>> dailyLogs = userData.getDailyLogs();

        // If username matches stored username, show data
        if (username != null && username.equals(userData.getUsername())) {
            for (Map.Entry<LocalDate, List<UserDataManager.MealEntry>> entry : dailyLogs.entrySet()) {
                table.getItems().addAll(entry.getValue());
            }
        }

        VBox layout = new VBox(table);

        Scene scene = new Scene(layout, 600, 400);
        primaryStage.setTitle("Daily Log");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}
