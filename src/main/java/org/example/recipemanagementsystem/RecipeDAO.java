package org.example.recipemanagementsystem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Класс для работы с рецептами в базе данных
 */
public class RecipeDAO {
    private DatabaseManager dbManager;

    public RecipeDAO() {
        this.dbManager = DatabaseManager.getInstance();
    }

    /**
     * Добавляет новый рецепт в базу данных
     */
    public void addRecipe(Recipe recipe) throws SQLException {
        String sql = "INSERT INTO recipes (name, category, ingredients, description, cooking_time, image_path) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, recipe.getName());
            pstmt.setString(2, recipe.getCategory());
            pstmt.setString(3, recipe.getIngredients());
            pstmt.setString(4, recipe.getDescription());
            pstmt.setInt(5, recipe.getCookingTime());
            pstmt.setString(6, recipe.getImagePath());
            
            pstmt.executeUpdate();
        }
    }

    /**
     * Получает все рецепты из базы данных
     */
    public List<Recipe> getAllRecipes() throws SQLException {
        List<Recipe> recipes = new ArrayList<>();
        String sql = "SELECT * FROM recipes";
        
        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Recipe recipe = new Recipe();
                recipe.setId(rs.getInt("id"));
                recipe.setName(rs.getString("name"));
                recipe.setCategory(rs.getString("category"));
                recipe.setIngredients(rs.getString("ingredients"));
                recipe.setDescription(rs.getString("description"));
                recipe.setCookingTime(rs.getInt("cooking_time"));
                recipe.setImagePath(rs.getString("image_path"));
                recipes.add(recipe);
            }
        }
        return recipes;
    }

    /**
     * Получает рецепты по категории
     */
    public List<Recipe> getRecipesByCategory(String category) throws SQLException {
        List<Recipe> recipes = new ArrayList<>();
        String sql = "SELECT * FROM recipes WHERE category = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, category);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Recipe recipe = new Recipe();
                recipe.setId(rs.getInt("id"));
                recipe.setName(rs.getString("name"));
                recipe.setCategory(rs.getString("category"));
                recipe.setIngredients(rs.getString("ingredients"));
                recipe.setDescription(rs.getString("description"));
                recipe.setCookingTime(rs.getInt("cooking_time"));
                recipe.setImagePath(rs.getString("image_path"));
                recipes.add(recipe);
            }
        }
        return recipes;
    }

    /**
     * Обновляет существующий рецепт в базе данных
     */
    public void updateRecipe(Recipe recipe) throws SQLException {
        String sql = "UPDATE recipes SET name = ?, category = ?, ingredients = ?, " +
                "description = ?, cooking_time = ?, image_path = ? WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, recipe.getName());
            pstmt.setString(2, recipe.getCategory());
            pstmt.setString(3, recipe.getIngredients());
            pstmt.setString(4, recipe.getDescription());
            pstmt.setInt(5, recipe.getCookingTime());
            pstmt.setString(6, recipe.getImagePath());
            pstmt.setInt(7, recipe.getId());
            
            pstmt.executeUpdate();
        }
    }

    /**
     * Удаляет рецепт из базы данных
     */
    public void deleteRecipe(int id) throws SQLException {
        String sql = "DELETE FROM recipes WHERE id = ?";
        
        try (Connection conn = dbManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
}

