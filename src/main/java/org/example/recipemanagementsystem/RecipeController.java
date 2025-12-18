package org.example.recipemanagementsystem;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Контроллер для главного окна приложения
 */
public class RecipeController {
    @FXML
    private TableView<Recipe> recipeTable;
    @FXML
    private TableColumn<Recipe, String> nameColumn;
    @FXML
    private TableColumn<Recipe, String> categoryColumn;
    @FXML
    private TableColumn<Recipe, String> ingredientsColumn;
    @FXML
    private TableColumn<Recipe, Integer> cookingTimeColumn;
    @FXML
    private TableColumn<Recipe, String> descriptionColumn;
    @FXML
    private ComboBox<String> categoryFilter;
    @FXML
    private Label statusLabel;
    @FXML
    private ImageView recipeImageView;
    @FXML
    private Label imageInfoLabel;

    private RecipeDAO recipeDAO;
    private ObservableList<Recipe> allRecipes;
    private ObservableList<Recipe> filteredRecipes;

    @FXML
    public void initialize() {
        recipeDAO = new RecipeDAO();
        allRecipes = FXCollections.observableArrayList();
        filteredRecipes = FXCollections.observableArrayList();
        
        // Настройка таблицы
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        ingredientsColumn.setCellValueFactory(new PropertyValueFactory<>("ingredients"));
        cookingTimeColumn.setCellValueFactory(new PropertyValueFactory<>("cookingTime"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        
        // Настройка ячейки описания для отображения с многоточием
        descriptionColumn.setCellFactory(column -> {
            return new TableCell<Recipe, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        // Обрезаем текст если он слишком длинный
                        if (item.length() > 50) {
                            setText(item.substring(0, 47) + "...");
                        } else {
                            setText(item);
                        }
                    }
                }
            };
        });
        
        // Добавляем обработчик двойного клика для просмотра полного описания
        recipeTable.setRowFactory(tv -> {
            TableRow<Recipe> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    Recipe recipe = row.getItem();
                    showFullDescription(recipe);
                }
            });
            return row;
        });

        // Обновляем изображение при смене выбранного рецепта
        recipeTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> updateRecipeImage(newValue)
        );
        
        recipeTable.setItems(filteredRecipes);
        
        // Загрузка данных
        loadRecipes();
        loadCategories();
    }

    /**
     * Загружает все рецепты из базы данных
     */
    private void loadRecipes() {
        try {
            List<Recipe> recipes = recipeDAO.getAllRecipes();
            allRecipes.clear();
            allRecipes.addAll(recipes);
            filteredRecipes.clear();
            filteredRecipes.addAll(recipes);
            statusLabel.setText("Загружено рецептов: " + recipes.size());
        } catch (SQLException e) {
            statusLabel.setText("Ошибка загрузки: " + e.getMessage());
            showAlert("Ошибка", "Не удалось загрузить рецепты: " + e.getMessage());
        }
    }

    /**
     * Загружает список категорий для фильтра
     */
    private void loadCategories() {
        try {
            List<String> categories = allRecipes.stream()
                    .map(Recipe::getCategory)
                    .distinct()
                    .collect(Collectors.toList());
            categories.add(0, "Все категории");
            categoryFilter.setItems(FXCollections.observableArrayList(categories));
        } catch (Exception e) {
            statusLabel.setText("Ошибка загрузки категорий");
        }
    }

    /**
     * Применяет фильтр по категории
     */
    @FXML
    private void applyFilter() {
        String selectedCategory = categoryFilter.getSelectionModel().getSelectedItem();
        
        if (selectedCategory == null || selectedCategory.equals("Все категории")) {
            filteredRecipes.clear();
            filteredRecipes.addAll(allRecipes);
            statusLabel.setText("Показаны все рецепты");
        } else {
            filteredRecipes.clear();
            filteredRecipes.addAll(allRecipes.stream()
                    .filter(r -> r.getCategory().equals(selectedCategory))
                    .collect(Collectors.toList()));
            statusLabel.setText("Найдено рецептов: " + filteredRecipes.size());
        }
    }

    /**
     * Сбрасывает фильтр
     */
    @FXML
    private void resetFilter() {
        categoryFilter.getSelectionModel().clearSelection();
        filteredRecipes.clear();
        filteredRecipes.addAll(allRecipes);
        statusLabel.setText("Фильтр сброшен. Всего рецептов: " + allRecipes.size());
    }

    /**
     * Показывает диалог для добавления нового рецепта
     */
    @FXML
    private void showAddRecipeDialog() {
        showRecipeDialog(null, "Добавить новый рецепт");
    }

    /**
     * Показывает диалог для редактирования рецепта
     */
    @FXML
    private void editRecipe() {
        Recipe selectedRecipe = recipeTable.getSelectionModel().getSelectedItem();
        if (selectedRecipe == null) {
            showAlert("Внимание", "Выберите рецепт для редактирования");
            return;
        }
        showRecipeDialog(selectedRecipe, "Редактировать рецепт");
    }

    /**
     * Удаляет выбранный рецепт
     */
    @FXML
    private void deleteRecipe() {
        Recipe selectedRecipe = recipeTable.getSelectionModel().getSelectedItem();
        if (selectedRecipe == null) {
            showAlert("Внимание", "Выберите рецепт для удаления");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Подтверждение удаления");
        confirmAlert.setHeaderText(null);
        confirmAlert.setContentText("Вы уверены, что хотите удалить рецепт \"" + selectedRecipe.getName() + "\"?");
        
        confirmAlert.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                try {
                    recipeDAO.deleteRecipe(selectedRecipe.getId());
                    statusLabel.setText("Рецепт удален");
                    refreshRecipes();
                } catch (SQLException e) {
                    showAlert("Ошибка", "Не удалось удалить рецепт: " + e.getMessage());
                }
            }
        });
    }

    /**
     * Показывает диалог для добавления/редактирования рецепта
     */
    private void showRecipeDialog(Recipe recipe, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("add-recipe-dialog.fxml"));
            javafx.scene.Parent root = loader.load();
            AddRecipeController controller = loader.getController();
            controller.setRecipeController(this);

            if (recipe != null) {
                controller.loadRecipeForEditing(recipe);
            } else {
                // Сбрасываем режим редактирования для нового рецепта
                if (controller.getTitleLabel() != null) {
                    controller.getTitleLabel().setText("📝 Добавить новый рецепт");
                }
            }

            Stage dialogStage = new Stage();
            dialogStage.setTitle(title);
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setScene(new Scene(root));
            controller.setStage(dialogStage);
            dialogStage.showAndWait();
        } catch (IOException e) {
            showAlert("Ошибка", "Не удалось открыть диалог: " + e.getMessage());
        }
    }

    /**
     * Показывает полное описание рецепта в отдельном окне
     */
    private void showFullDescription(Recipe recipe) {
        // Создаем TextArea для лучшего отображения длинного текста
        TextArea textArea = new TextArea();
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setPrefRowCount(15);
        textArea.setPrefColumnCount(50);
        
        String content = "═══════════════════════════════════════\n" +
                "           " + recipe.getName() + "\n" +
                "═══════════════════════════════════════\n\n" +
                "📋 Категория: " + recipe.getCategory() + "\n\n" +
                "⏱ Время готовки: " + recipe.getCookingTime() + " минут\n\n" +
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                "🥘 ИНГРЕДИЕНТЫ:\n" +
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                recipe.getIngredients() + "\n\n" +
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                "👨‍🍳 ОПИСАНИЕ ПРИГОТОВЛЕНИЯ:\n" +
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                recipe.getDescription();
        
        if (recipe.getImagePath() != null && !recipe.getImagePath().trim().isEmpty()) {
            content += "\n\n🖼 Путь к изображению: " + recipe.getImagePath();
        }
        
        textArea.setText(content);
        textArea.setStyle("-fx-font-family: 'Consolas', 'Monaco', monospace; -fx-font-size: 13px;");
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Полное описание рецепта");
        alert.setHeaderText(recipe.getName());
        alert.getDialogPane().setContent(textArea);
        alert.setResizable(true);
        alert.getDialogPane().setPrefWidth(700);
        alert.getDialogPane().setPrefHeight(500);
        alert.showAndWait();
    }

    /**
     * Обновляет список рецептов (вызывается из диалога добавления)
     */
    public void refreshRecipes() {
        loadRecipes();
        loadCategories();
    }

    /**
     * Загружает и показывает изображение для выбранного рецепта
     */
    private void updateRecipeImage(Recipe recipe) {
        if (recipeImageView == null || imageInfoLabel == null) {
            return;
        }

        if (recipe == null || recipe.getImagePath() == null || recipe.getImagePath().trim().isEmpty()) {
            recipeImageView.setImage(null);
            imageInfoLabel.setText("Картинка не выбрана");
            return;
        }

        String path = recipe.getImagePath().trim();
        Image image = null;

        try {
            // Если путь абсолютный (например, C:\...), используем его как файл
            File file = new File(path);
            if (file.exists()) {
                image = new Image(file.toURI().toString());
            } else {
                // Пытаемся трактовать путь как относительный (от папки проекта)
                File relative = new File(System.getProperty("user.dir"), path);
                if (relative.exists()) {
                    image = new Image(relative.toURI().toString());
                    path = relative.getAbsolutePath();
                }
            }
        } catch (Exception e) {
            image = null;
        }

        if (image != null && !image.isError()) {
            recipeImageView.setImage(image);
            imageInfoLabel.setText("Путь к картинке:\n" + path);
        } else {
            recipeImageView.setImage(null);
            imageInfoLabel.setText("Не удалось загрузить картинку по пути:\n" + recipe.getImagePath());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

