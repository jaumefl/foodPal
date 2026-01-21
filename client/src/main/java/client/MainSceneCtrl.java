package client;

import client.services.DownloadRecipeService;
import client.utils.ConfigUtils;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Config;
import commons.Unit;
import commons.ShoppingListEntry;
import commons.dto.RecipeDTO;
import commons.dto.mappers.RecipeMapper;
import commons.dto.RecipeIngredientDTO;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import static commons.Unit.g;
import static commons.Unit.kg;

public class MainSceneCtrl {

    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;
    private Set<Long> favorites;
    private ConfigUtils configUtils;
    private Config config;
    private DownloadRecipeService downloadService;

    //show recipes in the mainScene
    @FXML public ListView<RecipeDTO> recipeList;

    //recipe title popup
    @FXML public Label recipeTitleLabel;

    @FXML public Label languageLabel;

    //ingredients in the popup
    @FXML public ListView<String> detailIngredientList;

    //steps in the popup
    @FXML public ListView<String> detailStepsList;

    //Field for recipe search
    @FXML
    private TextField searchField;

    @FXML
    private void switchLanguageEn() { changeLanguage("en"); }

    @FXML
    private void switchLanguageNl() { changeLanguage("nl"); }

    @FXML
    private void switchLanguageDe() { changeLanguage("de"); }

    @FXML private Button favFilterBtn;

    @FXML private CheckMenuItem englishFilter;
    @FXML private CheckMenuItem dutchFilter;
    @FXML private CheckMenuItem germanFilter;

    @FXML private Label caloriesLabel;
    @FXML private Label proteinLabel;
    @FXML private Label carbsLabel;
    @FXML private Label fatLabel;


    private List<String> selectedLanguages = new ArrayList<>();

    //Inherits from all recipes.
    private List<RecipeDTO> filteredRecipes;

    //To stop calling server every time, i get everything once, and then refresh it if it gets messed up.
    private List<RecipeDTO> allRecipes;

    /**
     * Constructs the controller with necessary dependencies.
     * @param primaryCtrl as the main controller.
     * @param server for server-side API communication.
     * @param configUtils to manage local client configuration.
     * @param downloadService service used for downloading recipes.
     */
    @Inject
    public MainSceneCtrl(
            PrimaryCtrl primaryCtrl,
            ServerUtils server,
            ConfigUtils configUtils,
            DownloadRecipeService downloadService
    ) {
        this.server = server;
        this.primaryCtrl = primaryCtrl;
        this.configUtils = configUtils;
        this.downloadService = downloadService;
    }

    /**
     * Changes the language toggled from mainScene
     * it then sends a language to restart the pages
     * with that language.
     * @param langCode the language selected
     */
    private void changeLanguage(String langCode) {

        config.language = langCode;
        configUtils.write(config);
        //live switching requires reloading the FXML with the new bundle.
        //this method should be in PrimaryCtrl
        //primaryCtrl.reloadMainScene(langCode);
    }

    @FXML
    public void goToUserManagement() {
        System.out.println("Going to user manager");
        primaryCtrl.showUserManagerScene();
    }


    /**
     * Initializes the list view in the fxml files.
     * It now has different click behaviour:
     * Once click: Recipe Popup
     * Two clicks: Toggle Favorite
     */
    @FXML
    public void initialize() {
        System.out.println("MainSceneCtrl initialized!");

        this.config = configUtils.read();
        if (config.favoriteRecipeIds == null) {
            config.favoriteRecipeIds = new ArrayList<>();
        }
        if (config.languageFilter != null) {
            selectedLanguages = new ArrayList<>(config.languageFilter);
        }
        this.favorites = new HashSet<>(config.favoriteRecipeIds);
        updateLanguageFilterCheckboxes();

        //Use the esc button to clear search
        searchField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                searchField.clear();
                refreshRecipes("");
            }
        });

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            refreshRecipes(newValue);
        });
        refreshAllRecipes();
        refreshFilteredRecipes();
        render(filteredRecipes);

        recipeList.setOnMouseClicked(e -> {
            int selectedIdx = recipeList.getSelectionModel().getSelectedIndex();
            if (selectedIdx < 0) return;

            RecipeDTO selectedRecipe = filteredRecipes.get(selectedIdx);

            if (e.getClickCount() == 2) {
                // Double Click: Toggle Favorite
                toggleFavorite(selectedRecipe);
            } else {
                //One Click: Popup recipe
                System.out.println("Clicked recipe: " + selectedRecipe.name);
                System.out.println(selectedRecipe.calories);

                // TO DO: add popup
            }
        });

        //new initialize logic to process a recipe dto instead of a string
        recipeList.setCellFactory(param -> new javafx.scene.control.ListCell<>() {
            @Override
            public void updateItem(RecipeDTO r, boolean empty) {
                super.updateItem(r, empty);
                if (empty || r == null) {
                    setText(null);
                } else {
                    String star = favorites.contains(r.id) ? "⭐ " : "";
                    String creator = (r.createdBy != null && r.createdBy.username != null)
                            ? r.createdBy.username : "Unknown";
                    setText(star + r.name + " (by " + creator + ")");
                }
            }
        });

        //update the listener to call the detail logic
        recipeList.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                showRecipeDetails(newVal);
            }
        });
    }

    private void updateLanguageFilterCheckboxes() {
        Set<String> lowerCaseSelected = selectedLanguages.stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
        englishFilter.setSelected(lowerCaseSelected.contains("english"));
        dutchFilter.setSelected(lowerCaseSelected.contains("dutch"));
        germanFilter.setSelected(lowerCaseSelected.contains("german"));
    }

    private boolean favoritesOnlyMode = false;


    @FXML
    public void deleteRecipe() {
        RecipeDTO selected = recipeList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.INFORMATION, "Select a recipe first.").showAndWait();
            return;
        }

        try {
            server.deleteRecipe(selected.id);

            // clear details panel
            recipeTitleLabel.setText("");
            languageLabel.setText("");
            detailIngredientList.getItems().clear();
            detailStepsList.getItems().clear();
            clearNutritionLabels();

            bigRefresh();

        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    /**
     * Makes it such that you can only
     * see favourite recipes or all.
     */
    @FXML
    public void toggleFavoritesFilter() {
        favoritesOnlyMode = !favoritesOnlyMode;
        if (favoritesOnlyMode) {
            favFilterBtn.setStyle("-fx-background-color: #ffca28; -fx-text-fill: black;"); // Gold highlight
        } else {
            favFilterBtn.setStyle(""); // Reset to default
        }
        refreshRecipes(searchField.getText());
    }

    /**
     * Performs a complete synchronization
     * of the latest data.
     */
    public void bigRefresh() {
        refreshAllRecipes();
        refreshFilteredRecipes();
        render(filteredRecipes);
    }

    /**
     * Refreshes all recipes but also checks for deletions
     * so the recipe can be mourned.
     */
    public void refreshAllRecipes() {
        List<RecipeDTO> listRecipes = server.getAllRecipes("", selectedLanguages);;
        checkForDeletedFavorites(listRecipes);
        this.allRecipes = listRecipes;
    }

    /**
     * Compares local favorites to a server list
     * to check if any are missing.
     * If they are missing, then they are removed locally
     * and a mourning window pops up.
     * @param r as the most recent recipes
     */
    private void toggleFavorite(RecipeDTO r) {
        if (favorites.contains(r.id)) {
            favorites.remove(r.id);
            System.out.println("Unstarred: " + r.name);
        } else {
            favorites.add(r.id);
            System.out.println("Starred: " + r.name);
        }
        config.favoriteRecipeIds = new ArrayList<>(favorites);
        configUtils.write(config);
        refreshRecipes(searchField.getText());
        recipeList.refresh();
        render(filteredRecipes);
    }

    private void checkForDeletedFavorites(List<RecipeDTO> latestServerRecipes) {
        if (favorites == null || favorites.isEmpty() || latestServerRecipes == null) {
            return;
        }
        Set<Long> serverIds = latestServerRecipes.stream()
                .map(r -> r.id)
                .collect(java.util.stream.Collectors.toSet());

        List<Long> missingIds = favorites.stream()
                .filter(id -> !serverIds.contains(id))
                .toList();

        if (!missingIds.isEmpty()) {
            favorites.removeAll(missingIds);
            config.favoriteRecipeIds = new ArrayList<>(favorites);
            configUtils.write(config);
            showMourningAlert(missingIds.size());
        }
    }

    private static double toGrams(double amount, Unit unit) {
        if (unit == null) return Double.NaN;
        return switch (unit) {
            case g -> amount;
            case kg -> amount * 1000.0;
            default -> Double.NaN;
        };
    }

    private static double contrib(double grams, Integer per100g) {
        if (per100g == null) return 0.0;
        return (grams / 100.0) * per100g;
    }

    private void clearNutritionLabels() {
        caloriesLabel.setText("-");
        proteinLabel.setText("-");
        carbsLabel.setText("-");
        fatLabel.setText("-");
    }

    /**
     * Displays a window to the user
     * to mourn a lost recipe.
     * @param count of recipes lost.
     */
    private void showMourningAlert(int count) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Mourning");
        alert.setHeaderText("A favorite recipe was deleted");
        alert.setContentText(count + "recipes were deleted. They " +
                "have been removed from your local favorites.");
        alert.showAndWait();
    }

    public void refreshFilteredRecipes() {
        filteredRecipes = new ArrayList<>(allRecipes);
    }

    /**
     * Clears and re-adds the recipes, also adding a star
     * if favourite.
     * @param recipes that will be shown
     */
    private void render(List<RecipeDTO> recipes) {
        recipeList.getItems().setAll(recipes); //set the object, not strings anymore
    }

    /**
     * Puts the data of a recipe on the right side of the mainScene.fxml
     * title, ingredients and steps are included
     * @param recipe that will get displayed
     */
    private void showRecipeDetails(RecipeDTO recipe) {
        //Used for downloading recipes
        downloadService.setRecipe(recipe);

        //title
        recipeTitleLabel.setText(recipe.name);
        languageLabel.setText(recipe.language);

        double totalKcal = 0, totalP = 0, totalC = 0, totalF = 0;

        detailIngredientList.getItems().clear();
        if (recipe.ingredients != null) {
            for (var ri : recipe.ingredients) {
                String ingredientDisplay = String.format("%.2f %s %s",
                        ri.amount,
                        ri.unit != null ? ri.unit.toString().toLowerCase() : "",
                        ri.name != null ? ri.name : "Unknown Ingredient");
                detailIngredientList.getItems().add(ingredientDisplay);

                double grams = toGrams(ri.amount, ri.unit);
                if (Double.isNaN(grams)) continue;

                totalKcal += contrib(grams, ri.calories);
                totalP += contrib(grams, ri.protein);
                totalC += contrib(grams, ri.carbs);
                totalF += contrib(grams, ri.fat);
                System.out.println(
                        "DTO ri: name=" + ri.name +
                                " amount=" + ri.amount +
                                " unit=" + ri.unit +
                                " kcal=" + ri.calories +
                                " p=" + ri.protein +
                                " c=" + ri.carbs +
                                " f=" + ri.fat
                );
            }
        }

        caloriesLabel.setText(String.valueOf((int) Math.round(totalKcal)));
        proteinLabel.setText(String.valueOf((int) Math.round(totalP)));
        carbsLabel.setText(String.valueOf((int) Math.round(totalC)));
        fatLabel.setText(String.valueOf((int) Math.round(totalF)));

        detailStepsList.getItems().clear();
        if (recipe.steps != null) {
            detailStepsList.getItems().setAll(recipe.steps);
        }
    }



    /**
     * Sort the lists by what the user chooses
     * This is based on:
     * - name
     * - calories
     * - ingredient count
     * @param query - user's option to sort.
     */
    public void refreshAfterSorting(String query) {
        List<RecipeDTO> recipes = new ArrayList<>(filteredRecipes);
        switch (query.toLowerCase()) {
            case "name":
                System.out.println("Ordering recipes by name");
                recipes.sort(Comparator.comparing(r -> r.name, String.CASE_INSENSITIVE_ORDER));
                break;
            case "calories increasing":
                System.out.println("Ordering recipes by calories increasing");
                recipes.sort(Comparator.comparingInt(r -> r.calories));
                break;
            case "calories decreasing":
                System.out.println("Ordering recipes by calories decreasing");
                recipes.sort(Comparator.comparingInt((RecipeDTO r) -> r.calories).reversed());
                break;
            case "ingredient count":
                System.out.println("Ordering recipes by ingredient count");
                recipes.sort(Comparator.comparingInt(r -> r.ingredients.size()));
                break;

            default:
                //fix this
                System.out.println("Invalid option");
        }
        recipes.forEach(r -> System.out.println(r.name));
        filteredRecipes = recipes;
        render(recipes);
    }



//    public void filterByCaloriesAndPantry(Integer min, Integer max, List<String> pantryItems, boolean onlyMode) {
//        List<RecipeDTO> recipes = server.getAllRecipes("");
//        // calories
//        if (min != null) {
//            recipes = recipes.stream()
//                    .filter(r -> r.calories >= min)
//                    .toList();
//        }
//        if (max != null) {
//            recipes = recipes.stream()
//                    .filter(r -> r.calories <= max)
//                    .toList();
//        }
//
//        if (!pantryItems.isEmpty()) {
//            recipes = recipes.stream().filter(r -> matchesPantry(r, pantryItems, onlyMode)).toList();
//        }
//
//        render(recipes);
//    }




    private boolean matchesPantry(
            RecipeDTO recipe,
            java.util.List<String> pantry,
            boolean onlyMode
    ) {
        var recipeIngredients = recipe.ingredients.stream()
                .map(i -> i.name)
                .toList();

        if (onlyMode) {
            // recipe may ONLY contain pantry items
            return recipeIngredients.stream()
                    .allMatch(pantry::contains);
        } else {
            // recipe must INCLUDE all selected pantry items
            return pantry.stream()
                    .allMatch(recipeIngredients::contains);
        }
    }



    /**
     * opens recipe FXML for the purpose of adding one.
     */
    @FXML
    public void AddRecipe() {
        System.out.println("adding recipe");
        primaryCtrl.showAddRecipe();
    }

    @FXML
    public void editRecipe() {
        RecipeDTO selected = recipeList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.INFORMATION, "Select a recipe first.").showAndWait();
            return;
        }
        primaryCtrl.showAddRecipe(selected); // overloaded method
    }

    @FXML
    public void cloneRecipe() {
        RecipeDTO selected = recipeList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.INFORMATION, "Select a recipe first.").showAndWait();
            return;
        }
        primaryCtrl.showAddRecipeClone(selected);
    }


    @FXML
    public void Order() {
        System.out.println("Ordering the list of recipes.");
        primaryCtrl.showOrder();
    }

    @FXML
    public void Filter() {
        System.out.println("Filtering recipes");
        primaryCtrl.showFilter();
    }
    @FXML
    public void shop(){
        System.out.println("shopping recipes");
        RecipeDTO selected = recipeList
                .getSelectionModel()
                .getSelectedItem();

        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setHeaderText("No recipe selected");
            alert.setContentText("Please select a recipe first.");
            alert.show();
            return;
        }

        primaryCtrl.openShopping(selected);
    }

    @FXML
    public void downloadRecipe() {
        System.out.println("Downloading Recipe:\n" + downloadService.getRecipeContents());

        if(downloadService.getRecipeContents() == null){
            System.out.println("This can theoretically never happen, " +
                    "but if it does, you somehow selected a recipe that doesn't exist");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Download Recipe");

        //Set default directory to the user's documents directory
        String documentsPath = System.getProperty("user.home") + File.separator + "Documents";
        File documentsDir = new File(documentsPath);

        if(documentsDir.exists() && documentsDir.isDirectory()){
            fileChooser.setInitialDirectory(documentsDir);
        }else{
            //If Documents doesn't exist, use home directory instead
            fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));
            System.out.println("Could not find documents directory; now using home instead");
        }

        //Set initial file name to the recipe's name
        fileChooser.setInitialFileName(downloadService.getRecipeName() + ".txt");

        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files","*.txt"));

        Stage stage = new Stage();

        File file = fileChooser.showSaveDialog(stage);

        if (file != null){
            try(FileWriter writer = new FileWriter(file)){
                String content = downloadService.getRecipeContents();
                writer.write(content);
                System.out.println("Saved file at: " + file.getAbsolutePath());
            }catch(IOException e){
                System.out.println("Error when selecting file");
                e.printStackTrace();
            }
        }
    }

    public void clearDownloadRecipeData(){
        downloadService.clearRecipe();
    }

    public void handleDelete(ActionEvent actionEvent) {
        //not yet working, unsure how to deal with deleting yet
    }

    @FXML
    public void toggleLanguageFilter(ActionEvent event) {
        CheckMenuItem source = (CheckMenuItem) event.getSource();
        String language = source.getText().toLowerCase().replace("show ", "").replace(" recipes", "");

        if (source.isSelected()) {
            if (!selectedLanguages.contains(language)) {
                selectedLanguages.add(language);
            }
        } else {
            selectedLanguages.remove(language);
        }

        config.languageFilter = selectedLanguages;
        configUtils.write(config);
        refreshRecipes(searchField.getText());
    }
    private boolean pantryFilterActive = false;
    private Integer filterMinCalories = null;
    private Integer filterMaxCalories = null;
    private List<ShoppingListEntry> filterSelectedPantry = List.of();

    private boolean filterOnlyMode = false;
    public void filterByCaloriesAndPantry(Integer minCalories, Integer maxCalories,
                                          List<ShoppingListEntry> selectedPantry,
                                          boolean onlyMode) {
        pantryFilterActive = true;
        filterMinCalories = minCalories;
        filterMaxCalories = maxCalories;
        filterSelectedPantry = (selectedPantry == null) ? List.of() : new ArrayList<>(selectedPantry);
        filterOnlyMode = onlyMode;

        refreshRecipes(searchField.getText());
    }

    public void clearPantryFilters() {
        pantryFilterActive = false;
        filterMinCalories = null;
        filterMaxCalories = null;
        filterSelectedPantry = List.of();
        filterOnlyMode = false;
    }
    public void refreshRecipes(String query) {

        List<RecipeDTO> serverRecipes = server.getAllRecipes(query, selectedLanguages);

        // favorites mode (keep your existing behavior)
        if (favoritesOnlyMode) {
            serverRecipes = serverRecipes.stream()
                    .filter(r -> favorites.contains(r.id))
                    .toList();
        }

        // pantry filter mode (NEW)
        if (pantryFilterActive) {

            Map<String, ShoppingListEntry> pantry = pantryByName();

            serverRecipes = serverRecipes.stream()
                    .filter(r -> filterMinCalories == null || r.calories >= filterMinCalories)
                    .filter(r -> filterMaxCalories == null || r.calories <= filterMaxCalories)
                    .filter(r -> pantryTextMatch(r, filterSelectedPantry, filterOnlyMode))
                    //.filter(r -> pantryCanCook(r, pantry)) TODO: precise qunatitys.
                    .toList();
        }

        filteredRecipes = serverRecipes;     // IMPORTANT
        render(filteredRecipes);
    }
    private boolean pantryTextMatch(RecipeDTO r, List<ShoppingListEntry> selected, boolean onlyMode) {
        if (selected == null || selected.isEmpty()) return true;
        if (r.ingredients == null) return false;

        var recipeNames = r.ingredients.stream()
                .map(i -> i.name == null ? "" : i.name.trim().toLowerCase())
                .filter(s -> !s.isBlank())
                .toList();

        // treat selection as a set of ingredient names (ignore amount/unit for now)
        var selectedNames = selected.stream()
                .map(e -> e.ingredientName == null ? "" : e.ingredientName.trim().toLowerCase())
                .filter(s -> !s.isBlank())
                .distinct()
                .toList();

        if (onlyMode) {
            return recipeNames.stream().allMatch(selectedNames::contains);
        } else {
            return selectedNames.stream().allMatch(recipeNames::contains);
        }
    }

    private Map<String, ShoppingListEntry> pantryByName() {
        Config config = configUtils.read();

        Map<String, ShoppingListEntry> map = new HashMap<>();
        for (ShoppingListEntry e : config.pantryList) {
            if (e.ingredientName == null) continue;
            map.put(e.ingredientName.trim().toLowerCase(), e);
        }
        return map;
    }

    private boolean pantryCanCook(RecipeDTO recipe, Map<String, ShoppingListEntry> pantry) { //TODO.
        if (recipe.ingredients == null) return false;

        for (RecipeIngredientDTO req : recipe.ingredients) {
            if (req.name == null) return false;

            ShoppingListEntry have = pantry.get(req.name.trim().toLowerCase());
            if (have == null) return false;

            if (have.unit != req.unit) return false;
            if (have.amount < req.amount) return false;
        }
        return true;
    }

}
