package com.example.cq_hackathon;

import java.util.ArrayList;
import java.util.List;

public class Recipe {
    private String name;
    private String cuisine;
    private double averageCost;
    private boolean vegan;
    private boolean vegetarian;
    private List<String> ingredients;

    public Recipe(String name, String cuisine, double averageCost, boolean vegan, boolean vegetarian) {
        this.name = name;
        this.cuisine = cuisine;
        this.averageCost = averageCost;
        this.vegan = vegan;
        this.vegetarian = vegetarian;
        this.ingredients = new ArrayList<>();
    }

    public void addIngredient(String ingredient) {
        ingredients.add(ingredient);
    }

    public String getName() { return name; }
    public String getCuisine() { return cuisine; }
    public double getAverageCost() { return averageCost; }
    public boolean isVegan() { return vegan; }
    public boolean isVegetarian() { return vegetarian; }
    public List<String> getIngredients() { return ingredients; }

    @Override
    public String toString() {
        return name;
    }
}