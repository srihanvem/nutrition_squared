import javafx.application.Application;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class FoodTrackerScreen extends Application {
    private ObservableList<FoodEntry> foodData = FXCollections.observableArrayList();
    private ObservableList<FoodEntry> selectedFoods = FXCollections.observableArrayList();
    private DashboardScreen dashboardScreen;

    public FoodTrackerScreen(DashboardScreen dashboardScreen) {
        this.dashboardScreen = dashboardScreen;
    }

    public FoodTrackerScreen() {}

    @Override
    public void start(Stage primaryStage) {
        loadCSVData("food_nutritional_info_1.csv");

        TableView<FoodEntry> tableView = createTableViewWithCheckbox();

        TextField foodSearchBox = new TextField();
        foodSearchBox.setPromptText("Search Food");

        FilteredList<FoodEntry> filteredData = new FilteredList<>(foodData, p -> true);
        foodSearchBox.textProperty().addListener((obs, oldVal, newVal) -> {
            filteredData.setPredicate(entry -> {
                if (newVal == null || newVal.isEmpty()) return true;
                return entry.getFood().toLowerCase().contains(newVal.toLowerCase());
            });
        });

        tableView.setItems(filteredData);

        Button addFoodsButton = new Button("Add Foods");
        addFoodsButton.setOnAction(e -> {
            selectedFoods.clear();
            tableView.getItems().stream()
                .filter(FoodEntry::isSelected)
                .forEach(selectedFoods::add);

            if (!selectedFoods.isEmpty()) {
                openQuantityInputScreen(primaryStage);
            } else {
                showAlert("Please select at least one food item.");
            }
        });

        VBox layout = new VBox(10, foodSearchBox, tableView, addFoodsButton);
        layout.setPadding(new Insets(10));

        Scene scene = new Scene(layout, 1200, 800);
        primaryStage.setTitle("Food Nutrition Tracker");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void loadCSVData(String csvFilePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(csvFilePath))) {
            br.readLine();
            String line;
            String csvSplitBy = ",";
            while ((line = br.readLine()) != null) {
                String[] data = line.split(csvSplitBy);
                FoodEntry entry = new FoodEntry(
                    data[0],
                    parseDoubleOrDefault(data[1]),
                    parseDoubleOrDefault(data[2]),
                    parseDoubleOrDefault(data[3]),
                    parseDoubleOrDefault(data[4]),
                    parseDoubleOrDefault(data[5])
                );
                foodData.add(entry);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private double parseDoubleOrDefault(String value) {
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException | NullPointerException e) {
            return 0.0;
        }
    }

    private void openQuantityInputScreen(Stage primaryStage) {
        Stage quantityStage = new Stage();
        VBox quantityLayout = new VBox(10);
        quantityLayout.setPadding(new Insets(10));

        for (FoodEntry food : selectedFoods) {
            HBox foodRow = new HBox(10);
            Label foodLabel = new Label(food.getFood() + ":");
            TextField quantityField = new TextField();
            quantityField.setPromptText("Enter grams consumed");
            
            quantityField.textProperty().addListener((obs, oldVal, newVal) -> {
                if (!newVal.matches("\\d*")) {
                    quantityField.setText(newVal.replaceAll("[^\\d]", ""));
                }
            });

            food.setQuantityField(quantityField);
            foodRow.getChildren().addAll(foodLabel, quantityField);
            quantityLayout.getChildren().add(foodRow);
        }

        Button calculateButton = new Button("Calculate Nutrients");
        calculateButton.setOnAction(e -> {
            quantityStage.close();
            NutrientCalculationScreen.showNutrientScreen(selectedFoods);
        });

        quantityLayout.getChildren().add(calculateButton);

        Scene quantityScene = new Scene(quantityLayout, 400, 300);
        quantityStage.setTitle("Enter Food Quantities");
        quantityStage.setScene(quantityScene);
        quantityStage.show();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Warning");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private TableView<FoodEntry> createTableViewWithCheckbox() {
        TableView<FoodEntry> tableView = new TableView<>();

        TableColumn<FoodEntry, CheckBox> checkboxColumn = new TableColumn<>("Select");
        checkboxColumn.setCellValueFactory(param -> {
            CheckBox checkBox = new CheckBox();
            checkBox.selectedProperty().bindBidirectional(param.getValue().selectedProperty());
            return new SimpleObjectProperty<>(checkBox);
        });
        checkboxColumn.setCellFactory(param -> new TableCell<FoodEntry, CheckBox>() {
            @Override
            protected void updateItem(CheckBox item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : item);
            }
        });

        TableColumn<FoodEntry, String> foodColumn = new TableColumn<>("Food");
        foodColumn.setCellValueFactory(new PropertyValueFactory<>("food"));

        TableColumn<FoodEntry, Double> caloriesColumn = new TableColumn<>("Calories");
        caloriesColumn.setCellValueFactory(new PropertyValueFactory<>("calories"));

        TableColumn<FoodEntry, Double> proteinColumn = new TableColumn<>("Protein");
        proteinColumn.setCellValueFactory(new PropertyValueFactory<>("protein"));

        TableColumn<FoodEntry, Double> fiberColumn = new TableColumn<>("Fiber");
        fiberColumn.setCellValueFactory(new PropertyValueFactory<>("fiber"));

        TableColumn<FoodEntry, Double> sugarColumn = new TableColumn<>("Sugar");
        sugarColumn.setCellValueFactory(new PropertyValueFactory<>("sugar"));

        TableColumn<FoodEntry, Double> fatColumn = new TableColumn<>("Fat");
        fatColumn.setCellValueFactory(new PropertyValueFactory<>("fat"));

        tableView.getColumns().addAll(
            checkboxColumn,
            foodColumn,
            caloriesColumn,
            proteinColumn,
            fiberColumn,
            sugarColumn,
            fatColumn
        );

        return tableView;
    }

    public static void main(String[] args) {
        launch(args);
    }

    public static class FoodEntry {
        private String food;
        private double calories;
        private double protein;
        private double fiber;
        private double sugar;
        private double fat;
        private BooleanProperty selected = new SimpleBooleanProperty(false);
        private TextField quantityField;

        public FoodEntry(String food, double calories, double protein, double fiber, double sugar, double fat) {
            this.food = food;
            this.calories = calories;
            this.protein = protein;
            this.fiber = fiber;
            this.sugar = sugar;
            this.fat = fat;
        }

        public String getFood() { return food; }
        public double getCalories() { return calories; }
        public double getProtein() { return protein; }
        public double getFiber() { return fiber; }
        public double getSugar() { return sugar; }
        public double getFat() { return fat; }

        public BooleanProperty selectedProperty() { return selected; }
        public boolean isSelected() { return selected.get(); }

        public void setQuantityField(TextField quantityField) {
            this.quantityField = quantityField;
        }

        public TextField getQuantityField() {
            return quantityField;
        }
    }
}
