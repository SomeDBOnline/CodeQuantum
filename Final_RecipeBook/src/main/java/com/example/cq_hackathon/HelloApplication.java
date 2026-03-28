package com.example.cq_hackathon;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class HelloApplication extends Application {

    // csv with all recipes
    private final String FILE_PATH = "recipes.csv";

    // text areas, search bars
    private ListView<Recipe> recipeListView = new ListView<>();
    private TextArea detailsArea = new TextArea();
    private List<Recipe> allRecipes = new ArrayList<>();

    private TextField searchField = new TextField();
    private TextField excludeField = new TextField();

    //filter for vegan
    private CheckBox veganFilter = new CheckBox("Vegan Only");
    private CheckBox vegetarianFilter = new CheckBox("Vegetarian Only");

    @Override
    public void start(Stage stage) {

        //search bars and buttons
        searchField.setPromptText("Search (include)...");
        excludeField.setPromptText("Exclude...");

        Button loadButton = new Button("Load Recipes");
        Button createButton = new Button("Create Recipe");

        loadButton.setOnAction(e -> loadRecipes());
        createButton.setOnAction(e -> openCreateWindow());

        //filtering listeners
        searchField.textProperty().addListener((obs, o, n) -> applyFilters());
        excludeField.textProperty().addListener((obs, o, n) -> applyFilters());
        veganFilter.setOnAction(e -> applyFilters());
        vegetarianFilter.setOnAction(e -> applyFilters());

        //recipe names
        recipeListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Recipe recipe, boolean empty) {
                super.updateItem(recipe, empty);
                setText(empty || recipe == null ? null : recipe.getName());
            }
        });

        //show details, ingredients and more
        recipeListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, r) -> {
            if (r != null) {
                detailsArea.clear();

                detailsArea.appendText("Cuisine: " + r.getCuisine() + "\n");
                detailsArea.appendText("Cost: $" + r.getAverageCost() + "\n");
                detailsArea.appendText("Vegan: " + r.isVegan() + "\n");
                detailsArea.appendText("Vegetarian: " + r.isVegetarian() + "\n\n");

                detailsArea.appendText("Ingredients:\n");
                int i = 1;
                for (String ing : r.getIngredients()) {
                    detailsArea.appendText(i++ + ". " + ing + "\n");
                }
            }
        });

        detailsArea.setEditable(false);

        //buttons and filter checks
        VBox left = new VBox(10,
                searchField,
                excludeField,
                veganFilter,
                vegetarianFilter,
                loadButton,
                createButton,
                recipeListView
        );

        //main menu and window specs
        left.setPadding(new Insets(10));
        left.setPrefWidth(250);

        VBox right = new VBox(10, new Label("Details:"), detailsArea);
        right.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setLeft(left);
        root.setCenter(right);

        stage.setScene(new Scene(root, 750, 450));
        stage.setTitle("Recipe Book");
        stage.show();
    }

    private void loadRecipes() {
        allRecipes = RecipeLoader.loadRecipes(FILE_PATH);
        recipeListView.getItems().setAll(allRecipes);
    }

    //file logic
    private void applyFilters() {

        String include = searchField.getText().trim().toLowerCase();
        String exclude = excludeField.getText().trim().toLowerCase();

        List<Recipe> filtered = new ArrayList<>();

        for (Recipe r : allRecipes) {

            //filters
            if (veganFilter.isSelected() && !r.isVegan()) continue;

            if (vegetarianFilter.isSelected() && !r.isVegetarian()) continue;

            //filter to include keywords
            boolean matchesInclude = include.isEmpty() ||
                    r.getName().toLowerCase().contains(include) ||
                    r.getCuisine().toLowerCase().contains(include) ||
                    String.valueOf(r.getAverageCost()).contains(include);

            if (!matchesInclude) {
                for (String ing : r.getIngredients()) {
                    if (ing.toLowerCase().contains(include)) {
                        matchesInclude = true;
                        break;
                    }
                }
            }

            if (!matchesInclude) continue;

            //filter to exclude keywords
            boolean matchesExclude = false;

            if (!exclude.isEmpty()) {
                if (r.getName().toLowerCase().contains(exclude) ||
                        r.getCuisine().toLowerCase().contains(exclude)) {
                    matchesExclude = true;
                }

                for (String ing : r.getIngredients()) {
                    if (ing.toLowerCase().contains(exclude)) {
                        matchesExclude = true;
                        break;
                    }
                }
            }

            if (matchesExclude) continue;

            filtered.add(r);
        }

        recipeListView.getItems().setAll(filtered);
    }

    //create recipes
    private void openCreateWindow() {
        Stage window = new Stage();
        window.setTitle("Create Recipe");

        TextField nameField = new TextField();
        TextField cuisineField = new TextField();
        TextField costField = new TextField();

        CheckBox veganBox = new CheckBox("Vegan");
        CheckBox vegBox = new CheckBox("Vegetarian");

        VBox ingredientBox = new VBox(5);

        Button addBtn = new Button("Add Ingredient");
        Button saveBtn = new Button("Save");

        addIngredientField(ingredientBox);

        addBtn.setOnAction(e -> addIngredientField(ingredientBox));

        saveBtn.setOnAction(e -> {
            try {
                String name = nameField.getText().trim();
                String cuisine = cuisineField.getText().trim();
                double cost = Double.parseDouble(costField.getText().trim());

                Recipe recipe = new Recipe(name, cuisine, cost,
                        veganBox.isSelected(), vegBox.isSelected());

                for (var node : ingredientBox.getChildren()) {
                    if (node instanceof TextField tf) {
                        String text = tf.getText().trim();
                        if (!text.isEmpty()) {
                            recipe.addIngredient(text);
                        }
                    }
                }

                if (!recipe.getIngredients().isEmpty()) {
                    RecipeSaver.saveRecipe(FILE_PATH, recipe);
                    loadRecipes();
                    window.close();
                }

            } catch (Exception e1) {
                System.out.println("Invalid input");
            }
        });

        //labels for recipes
        VBox layout = new VBox(10,
                new Label("Name:"), nameField,
                new Label("Cuisine:"), cuisineField,
                new Label("Average Cost:"), costField,
                veganBox, vegBox,
                new Label("Ingredients:"), ingredientBox,
                addBtn,
                saveBtn
        );

        layout.setPadding(new Insets(10));

        window.setScene(new Scene(layout, 400, 500));
        window.show();
    }

    private void addIngredientField(VBox box) {
        TextField field = new TextField();
        field.setPromptText("Ingredient...");
        box.getChildren().add(field);
    }

    public static void main(String[] args) {
        launch();
    }
}