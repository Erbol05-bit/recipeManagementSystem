package org.example.recipemanagementsystem;

/**
 * Класс для хранения данных рецепта
 */
public class Recipe {
    private int id;
    private String name;
    private String category;
    private String ingredients;
    private String description;
    private int cookingTime; // время в минутах
    private String imagePath;

    public Recipe() {
    }

    public Recipe(String name, String category, String ingredients, String description, int cookingTime, String imagePath) {
        this.name = name;
        this.category = category;
        this.ingredients = ingredients;
        this.description = description;
        this.cookingTime = cookingTime;
        this.imagePath = imagePath;
    }

    // Геттеры и сеттеры
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getIngredients() {
        return ingredients;
    }

    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getCookingTime() {
        return cookingTime;
    }

    public void setCookingTime(int cookingTime) {
        this.cookingTime = cookingTime;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
}








