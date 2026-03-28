package com.example.cq_hackathon;

import java.io.*;
import java.util.*;

public class RecipeLoader {

    public static List<Recipe> loadRecipes(String filePath) {
        Map<String, Recipe> recipeMap = new LinkedHashMap<>();

        File file = new File(filePath);
        if (!file.exists()) return new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            br.readLine();

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");

                if (parts.length < 7) continue;

                String name = parts[0].trim();
                String cuisine = parts[1].trim();
                double cost = Double.parseDouble(parts[2].trim());
                String ingredient = parts[4].trim();
                boolean vegan = Boolean.parseBoolean(parts[5].trim());
                boolean vegetarian = Boolean.parseBoolean(parts[6].trim());

                recipeMap.putIfAbsent(name,
                        new Recipe(name, cuisine, cost, vegan, vegetarian));

                recipeMap.get(name).addIngredient(ingredient);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return new ArrayList<>(recipeMap.values());
    }
}