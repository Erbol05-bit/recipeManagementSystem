package org.example.recipemanagementsystem;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;

/**
 * Контроллер для диалога добавления рецепта
 */
public class AddRecipeController {
    @FXML
    private TextField nameField;
    @FXML
    private ComboBox<String> categoryField;
    @FXML
    private TextArea ingredientsField;
    @FXML
    private TextArea descriptionField;
    @FXML
    private TextField cookingTimeField;
    @FXML
    private TextField imagePathField;
    @FXML
    private Label titleLabel;

    private RecipeController recipeController;
    private RecipeDAO recipeDAO;
    private Stage stage;
    private Recipe editingRecipe; // Рецепт для редактирования (null если добавляем новый)

    @FXML
    public void initialize() {
        recipeDAO = new RecipeDAO();
        
        // Заполняем категории
        categoryField.setItems(FXCollections.observableArrayList(
                "Суп", "Салат", "Десерт", "Основное блюдо", "Закуска", "Напиток"
        ));
    }

    public void setRecipeController(RecipeController controller) {
        this.recipeController = controller;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public Label getTitleLabel() {
        return titleLabel;
    }

    /**
     * Загружает данные рецепта для редактирования
     */
    public void loadRecipeForEditing(Recipe recipe) {
        this.editingRecipe = recipe;
        if (titleLabel != null) {
            titleLabel.setText("✏️ Редактировать рецепт");
        }
        nameField.setText(recipe.getName());
        categoryField.getSelectionModel().select(recipe.getCategory());
        ingredientsField.setText(recipe.getIngredients());
        descriptionField.setText(recipe.getDescription());
        cookingTimeField.setText(String.valueOf(recipe.getCookingTime()));
        imagePathField.setText(recipe.getImagePath() != null ? recipe.getImagePath() : "");
    }

    /**
     * Сохраняет новый рецепт в базу данных
     */
    @FXML
    private void saveRecipe() {
        // Проверка заполненности полей
        if (nameField.getText().trim().isEmpty()) {
            showAlert("Ошибка", "Введите название рецепта");
            return;
        }
        if (categoryField.getSelectionModel().getSelectedItem() == null) {
            showAlert("Ошибка", "Выберите категорию");
            return;
        }
        if (ingredientsField.getText().trim().isEmpty()) {
            showAlert("Ошибка", "Введите ингредиенты");
            return;
        }
        if (descriptionField.getText().trim().isEmpty()) {
            showAlert("Ошибка", "Введите описание приготовления");
            return;
        }
        
        int cookingTime;
        try {
            cookingTime = Integer.parseInt(cookingTimeField.getText().trim());
            if (cookingTime <= 0) {
                showAlert("Ошибка", "Время готовки должно быть положительным числом");
                return;
            }
        } catch (NumberFormatException e) {
            showAlert("Ошибка", "Введите корректное время готовки (число)");
            return;
        }

        try {
            if (editingRecipe != null) {
                // Редактирование существующего рецепта
                editingRecipe.setName(nameField.getText().trim());
                editingRecipe.setCategory(categoryField.getSelectionModel().getSelectedItem());
                editingRecipe.setIngredients(ingredientsField.getText().trim());
                editingRecipe.setDescription(descriptionField.getText().trim());
                editingRecipe.setCookingTime(cookingTime);
                editingRecipe.setImagePath(imagePathField.getText().trim());
                
                recipeDAO.updateRecipe(editingRecipe);
                showAlert("Успех", "Рецепт успешно обновлен!");
            } else {
                // Создание нового рецепта
                Recipe recipe = new Recipe(
                        nameField.getText().trim(),
                        categoryField.getSelectionModel().getSelectedItem(),
                        ingredientsField.getText().trim(),
                        descriptionField.getText().trim(),
                        cookingTime,
                        imagePathField.getText().trim()
                );
                
                recipeDAO.addRecipe(recipe);
                showAlert("Успех", "Рецепт успешно добавлен!");
            }
            
            if (recipeController != null) {
                recipeController.refreshRecipes();
            }
            editingRecipe = null; // Сбрасываем режим редактирования
            if (stage != null) {
                stage.close();
            }
        } catch (SQLException e) {
            showAlert("Ошибка", "Не удалось сохранить рецепт: " + e.getMessage());
        }
    }

    /**
     * Закрывает окно
     */
    @FXML
    private void cancel() {
        editingRecipe = null; // Сбрасываем режим редактирования
        if (stage != null) {
            stage.close();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

