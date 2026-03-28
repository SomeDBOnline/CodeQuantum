package com.example.cq_hackathon;

import java.io.*;

public class RecipeSaver {

    public static void saveRecipe(String filePath, Recipe recipe) {
        File file = new File(filePath);
        boolean fileExists = file.exists();

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {

            if (!fileExists) {
                bw.write("Name,Cuisine,AverageCost,Ingredient Number,Ingredient,Vegan,Vegetarian\n");
            }

            int num = 1;
            for (String ing : recipe.getIngredients()) {
                bw.write(recipe.getName() + "," +
                        recipe.getCuisine() + "," +
                        recipe.getAverageCost() + "," +
                        num++ + "," +
                        ing + "," +
                        recipe.isVegan() + "," +
                        recipe.isVegetarian() + "\n");
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}