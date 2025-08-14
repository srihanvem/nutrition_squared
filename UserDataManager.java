import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class UserDataManager implements Serializable {
    private static UserDataManager instance;

    // User data storage
    private String storedUsername;
    private String storedPassword;
    private int age;
    private double weight;
    private double height;
    private String gender;

    // Daily log of meals: date -> list of MealEntries
    private Map<LocalDate, List<MealEntry>> dailyLogs = new HashMap<>();

    // File to store user data
    private static final String DATA_FILE = "user_data.ser";

    // Private constructor to prevent direct instantiation
    private UserDataManager() {}

    // Singleton getInstance method with file loading
    public static UserDataManager getInstance() {
        if (instance == null) {
            instance = loadFromFile();
            if (instance == null) {
                instance = new UserDataManager();
            }
        }
        return instance;
    }

    // Method to set user data during registration
    public void setUserData(String username, String password,
                             int age, double weight, double height, String gender) {
        this.storedUsername = username;
        this.storedPassword = password;
        this.age = age;
        this.weight = weight;
        this.height = height;
        this.gender = gender;
        saveToFile();
    }

    // Save user data to file
    private void saveToFile() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            out.writeObject(this);
            System.out.println("User data saved successfully.");
        } catch (IOException e) {
            System.err.println("Error saving user data: " + e.getMessage());
        }
    }

    // Load user data from file
    private static UserDataManager loadFromFile() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
            UserDataManager loadedData = (UserDataManager) in.readObject();
            System.out.println("User data loaded successfully.");
            return loadedData;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("No existing user data found or error loading: " + e.getMessage());
            return null;
        }
    }

    // Method to validate user credentials
    public boolean validateUser(String username, String password) {
        return username != null 
               && password != null 
               && username.equals(storedUsername) 
               && password.equals(storedPassword);
    }

    // Log a meal into dailyLogs
    public void logMeal(LocalDate date, List<MealEntry> meals) {
        dailyLogs.computeIfAbsent(date, d -> new ArrayList<>()).addAll(meals);
        saveToFile();
    }

    public Map<LocalDate, List<MealEntry>> getDailyLogs() {
        return dailyLogs;
    }

    // Getter methods for user data
    public String getUsername() {
        return storedUsername;
    }

    public int getAge() {
        return age;
    }

    public double getWeight() {
        return weight;
    }

    public double getHeight() {
        return height;
    }

    public String getGender() {
        return gender;
    }

    // MealEntry as a static inner class
    public static class MealEntry implements Serializable {
        private String food;
        private double quantity; // in grams
        private double calories;
        private double protein;
        private double fiber;
        private double sugar;
        private double fat;
        private LocalDate date;

        public MealEntry(String food, double quantity, double calories,
                         double protein, double fiber, double sugar, double fat, LocalDate date) {
            this.food = food;
            this.quantity = quantity;
            this.calories = calories;
            this.protein = protein;
            this.fiber = fiber;
            this.sugar = sugar;
            this.fat = fat;
            this.date = date;
        }

        public String getFood() { return food; }
        public double getQuantity() { return quantity; }
        public double getCalories() { return calories; }
        public double getProtein() { return protein; }
        public double getFiber() { return fiber; }
        public double getSugar() { return sugar; }
        public double getFat() { return fat; }
        public LocalDate getDate() { return date; }
    }
}
