import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.collections.ObservableList;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class NutrientCalculationScreen extends Application {
    private ObservableList<FoodTrackerScreen.FoodEntry> selectedFoods;
    private double totalCalories;
    private double totalProtein;
    private double totalFiber;
    private double totalSugar;
    private double totalFat;

    public NutrientCalculationScreen(ObservableList<FoodTrackerScreen.FoodEntry> selectedFoods) {
        this.selectedFoods = selectedFoods;
    }

    public static void showNutrientScreen(ObservableList<FoodTrackerScreen.FoodEntry> selectedFoods) {
        NutrientCalculationScreen nutrientCalculationScreen = new NutrientCalculationScreen(selectedFoods);
        Stage nutrientStage = new Stage();
        nutrientCalculationScreen.start(nutrientStage);
    }

    @Override
    public void start(Stage primaryStage) {
        VBox mainLayout = new VBox(10);
        mainLayout.setPadding(new Insets(20));

        // Calculate and display total nutrients
        totalCalories = 0;
        totalProtein = 0;
        totalFiber = 0;
        totalSugar = 0;
        totalFat = 0;

        VBox foodDetailsLayout = new VBox(5);
        List<UserDataManager.MealEntry> mealEntries = new ArrayList<>();

        for (FoodTrackerScreen.FoodEntry food : selectedFoods) {
            String quantityText = food.getQuantityField().getText();
            if (quantityText != null && !quantityText.isEmpty()) {
                double quantity = Double.parseDouble(quantityText);

                double caloriesConsumed = food.getCalories() * quantity;
                double proteinConsumed = food.getProtein() * quantity;
                double fiberConsumed = food.getFiber() * quantity;
                double sugarConsumed = food.getSugar() * quantity;
                double fatConsumed = food.getFat() * quantity;

                totalCalories += caloriesConsumed;
                totalProtein += proteinConsumed;
                totalFiber += fiberConsumed;
                totalSugar += sugarConsumed;
                totalFat += fatConsumed;

                Label foodLabel = new Label(String.format(
                    "%s (%.1f g): %.1f calories, %.1f protein, %.1f fiber, %.1f sugar, %.1f fat", 
                    food.getFood(), quantity, 
                    caloriesConsumed, proteinConsumed, fiberConsumed, 
                    sugarConsumed, fatConsumed
                ));
                foodDetailsLayout.getChildren().add(foodLabel);

                // Create a meal entry
                mealEntries.add(new UserDataManager.MealEntry(
                    food.getFood(), quantity, caloriesConsumed, proteinConsumed, fiberConsumed, sugarConsumed, fatConsumed, LocalDate.now()
                ));
            }
        }

        // Retrieve user data
        UserDataManager userData = UserDataManager.getInstance();
        double userWeight = userData.getWeight();
        double userHeight = userData.getHeight();
        int userAge = userData.getAge();
        String gender = userData.getGender();

        // Calculate daily recommended calorie intake based on gender
        double recommendedCalories;
        if ("Male".equalsIgnoreCase(gender)) {
            recommendedCalories = 10 * userWeight + 6.25 * userHeight - 5 * userAge + 5;
        } else {
            recommendedCalories = 10 * userWeight + 6.25 * userHeight - 5 * userAge - 161;
        }

        double remainingCalories = recommendedCalories - totalCalories;

        Label totalNutrientsLabel = new Label("Total Nutrients for this Meal:");
        totalNutrientsLabel.setStyle("-fx-font-weight: bold;");

        Label nutrientSummaryLabel = new Label(String.format(
            "Calories Consumed: %.1f\n" +
            "Protein: %.1f g\n" +
            "Fiber: %.1f g\n" +
            "Sugar: %.1f g\n" +
            "Fat: %.1f g", 
            totalCalories, totalProtein, totalFiber, totalSugar, totalFat
        ));

        Label recommendedCaloriesLabel = new Label(String.format("Daily Recommended Calories: %.1f", recommendedCalories));
        recommendedCaloriesLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        Label remainingCaloriesLabel = new Label(String.format("Calories Left: %.1f", remainingCalories));
        remainingCaloriesLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: green;");

        PieChart pieChart = new PieChart();
        double totalNutrients = totalProtein + totalFiber + totalSugar + totalFat;
        if (totalNutrients == 0) totalNutrients = 1; // Avoid division by zero

        PieChart.Data proteinData = new PieChart.Data(String.format("Protein %.2f%%", (totalProtein / totalNutrients) * 100), totalProtein);
        PieChart.Data fiberData = new PieChart.Data(String.format("Fiber %.2f%%", (totalFiber / totalNutrients) * 100), totalFiber);
        PieChart.Data sugarData = new PieChart.Data(String.format("Sugar %.2f%%", (totalSugar / totalNutrients) * 100), totalSugar);
        PieChart.Data fatData = new PieChart.Data(String.format("Fat %.2f%%", (totalFat / totalNutrients) * 100), totalFat);

        pieChart.getData().addAll(proteinData, fiberData, sugarData, fatData);
        pieChart.setTitle("Nutrient Breakdown");

        VBox legendLayout = new VBox(10);
        legendLayout.getChildren().addAll(
            new Label("Legend:"),
            new Label("Protein: %.1f g".formatted(totalProtein)),
            new Label("Fiber: %.1f g".formatted(totalFiber)),
            new Label("Sugar: %.1f g".formatted(totalSugar)),
            new Label("Fat: %.1f g".formatted(totalFat))
        );

        HBox chartAndLegend = new HBox(20);
        chartAndLegend.getChildren().addAll(pieChart, legendLayout);

        // Buttons
        Button addAnotherMealBtn = new Button("Add Another Meal");
        addAnotherMealBtn.setOnAction(e -> {
            // Log the meals so far
            userData.logMeal(LocalDate.now(), mealEntries);
            // Close and go back to FoodTracker to add more
            primaryStage.close();
        });

        Button doneBtn = new Button("Done");
        doneBtn.setOnAction(e -> {
            // Log the meals and close
            userData.logMeal(LocalDate.now(), mealEntries);
            primaryStage.close();
        });

        mainLayout.getChildren().addAll(
            totalNutrientsLabel,
            nutrientSummaryLabel,
            new Label("\nFood Breakdown:"),
            foodDetailsLayout,
            new Label("\nDaily Calorie Summary:"),
            recommendedCaloriesLabel,
            remainingCaloriesLabel,
            chartAndLegend,
            addAnotherMealBtn,
            doneBtn
        );

        Scene scene = new Scene(mainLayout, 700, 600);
        primaryStage.setTitle("Nutrient Calculation");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
