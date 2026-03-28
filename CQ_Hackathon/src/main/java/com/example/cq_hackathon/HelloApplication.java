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

    private final String FILE_PATH = "recipes.csv";

    private ListView<Recipe> recipeListView = new ListView<>();
    private TextArea detailsArea = new TextArea();
    private List<Recipe> allRecipes = new ArrayList<>();

    @Override
    public void start(Stage stage) {

        TextField searchField = new TextField();
        searchField.setPromptText("Search recipes...");

        Button loadButton = new Button("Load Recipes");
        Button createButton = new Button("Create Recipe");

        loadButton.setOnAction(e -> loadRecipes());
        createButton.setOnAction(e -> openCreateWindow());

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            filterRecipes(newVal);
        });

        recipeListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Recipe recipe, boolean empty) {
                super.updateItem(recipe, empty);
                setText(empty || recipe == null ? null : recipe.getName());
            }
        });

        recipeListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, recipe) -> {
            if (recipe != null) {
                detailsArea.clear();

                detailsArea.appendText("Cuisine: " + recipe.getCuisine() + "\n");
                detailsArea.appendText("Average Cost: $" + recipe.getAverageCost() + "\n");
                detailsArea.appendText("Vegan: " + recipe.isVegan() + "\n");
                detailsArea.appendText("Vegetarian: " + recipe.isVegetarian() + "\n\n");

                detailsArea.appendText("Ingredients:\n");
                int i = 1;
                for (String ing : recipe.getIngredients()) {
                    detailsArea.appendText(i++ + ". " + ing + "\n");
                }
            }
        });

        detailsArea.setEditable(false);

        VBox left = new VBox(10, searchField, loadButton, createButton, recipeListView);
        left.setPadding(new Insets(10));
        left.setPrefWidth(220);

        VBox right = new VBox(10, new Label("Details:"), detailsArea);
        right.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setLeft(left);
        root.setCenter(right);

        stage.setScene(new Scene(root, 700, 450));
        stage.setTitle("Recipe Book");
        stage.show();
    }

    private void loadRecipes() {
        allRecipes = RecipeLoader.loadRecipes(FILE_PATH);
        recipeListView.getItems().setAll(allRecipes);
    }

    private void filterRecipes(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            recipeListView.getItems().setAll(allRecipes);
            return;
        }

        String lower = keyword.toLowerCase();
        List<Recipe> filtered = new ArrayList<>();

        for (Recipe r : allRecipes) {

            if (r.getName().toLowerCase().contains(lower) ||
                    r.getCuisine().toLowerCase().contains(lower) ||
                    String.valueOf(r.getAverageCost()).contains(lower) ||
                    String.valueOf(r.isVegan()).toLowerCase().contains(lower) ||
                    String.valueOf(r.isVegetarian()).toLowerCase().contains(lower)) {

                filtered.add(r);
                continue;
            }

            for (String ing : r.getIngredients()) {
                if (ing.toLowerCase().contains(lower)) {
                    filtered.add(r);
                    break;
                }
            }
        }

        recipeListView.getItems().setAll(filtered);
    }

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