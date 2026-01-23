package client;

import client.services.DownloadRecipeService;
import client.utils.ConfigUtils;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Config;
import commons.Unit;
import commons.ShoppingListEntry;
import commons.dto.RecipeDTO;
import commons.dto.RecipeIngredientDTO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import javax.swing.text.Element;

import javafx.scene.image.ImageView;
import org.checkerframework.common.reflection.qual.GetClass;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class MainSceneCtrl {

    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;
    private Set<Long> favorites;
    private ConfigUtils configUtils;
    private Config config;
    private DownloadRecipeService downloadService;

    //show recipes in the mainScene
    @FXML
    public ListView<RecipeDTO> recipeList;

    //recipe title popup
    @FXML
    public Label recipeTitleLabel;

    @FXML
    public Label languageLabel;

    @FXML
    private ImageView languageImage;

    //ingredients in the popup
    @FXML
    public ListView<String> detailIngredientList;

    //steps in the popup
    @FXML
    public ListView<String> detailStepsList;

    //Field for recipe search
    @FXML
    private TextField searchField;

    @FXML
    private void switchLanguageEn() {
        changeLanguage("en");
    }

    @FXML
    private void switchLanguageNl() {
        changeLanguage("nl");
    }

    @FXML
    private void switchLanguageDe() { changeLanguage("de"); }

    @FXML
    private void switchLanguageRo() { changeLanguage("ro"); }

    @FXML private Button favFilterBtn;

    @FXML private CheckMenuItem englishFilter;
    @FXML private CheckMenuItem dutchFilter;
    @FXML private CheckMenuItem germanFilter;
    @FXML private CheckMenuItem romanianFilter;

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
     *
     * @param primaryCtrl     as the main controller.
     * @param server          for server-side API communication.
     * @param configUtils     to manage local client configuration.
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
     *
     * @param langCode the language selected
     */
    private void changeLanguage(String langCode) {

        config.language = langCode;
        configUtils.write(config);

        primaryCtrl.onLanguageSwitch(langCode);

        changeLanguageFlag(langCode);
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
        clearNutritionLabels();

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

        changeLanguageFlag(config.language);

    }

    private void updateLanguageFilterCheckboxes() {
        Set<String> lowerCaseSelected = selectedLanguages.stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
        englishFilter.setSelected(lowerCaseSelected.contains("english"));
        dutchFilter.setSelected(lowerCaseSelected.contains("dutch"));
        germanFilter.setSelected(lowerCaseSelected.contains("german"));
        romanianFilter.setSelected(lowerCaseSelected.contains("romanian"));
    }

    private boolean favoritesOnlyMode = false;


    @FXML
    public void deleteRecipe() {
        RecipeDTO selected = recipeList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            String alertMessage = switch(primaryCtrl.getUILanguage()){
                case "nl" -> "Selecteer a.u.b. een recept.";
                case "de" -> "Wähle zuerst ein Rezept.";
                case "ro" -> "Selecteaza mai intai o reteta.";
                default -> "Select a recipe first.";
            };

            new Alert(Alert.AlertType.INFORMATION, alertMessage).showAndWait();
            return;
        }

        try {
            server.deleteRecipe(selected.id);

            // clear details panel
            clearDetailsPanel();

            bigRefresh();

        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    public void clearDetailsPanel() {
        recipeTitleLabel.setText("");
        languageLabel.setText("");
        detailIngredientList.getItems().clear();
        detailStepsList.getItems().clear();
        clearNutritionLabels();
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
        List<RecipeDTO> listRecipes = server.getAllRecipes("", selectedLanguages);
        checkForDeletedFavorites(listRecipes);
        this.allRecipes = listRecipes;
    }

    /**
     * Compares local favorites to a server list
     * to check if any are missing.
     * If they are missing, then they are removed locally
     * and a mourning window pops up.
     *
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

    /**
     * Displays a window to the user
     * to mourn a lost recipe.
     *
     * @param count of recipes lost.
     */
    private void showMourningAlert(int count) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        String header;
        String body;

        switch(primaryCtrl.getUILanguage()){
            case "de":
                header = "Ein favorites Rezept wär entfernt";
                body = count + " Rezepten sind entfernt. Sie sind auch entfernt von Ihrem Favoriten.";
                break;
            case "nl":
                header = "Een favoriet recept was verwijderd";
                body = count + " recepten zijn van uw favorieten verwijderd.";
                break;
            case "ro":
                header = "O reteta favorita a fost stearsa";
                body = count + " retete au fost sterse. Acestea au fost eliminate din favoritele locale.";
                break;
            default:
                header = "A favorite recipe was deleted";
                body = count + " recipes were deleted. They have been removed from your local favorites.";
        }
        alert.setTitle("Mourning");
        alert.setHeaderText(header);
        alert.setContentText(body);
        alert.showAndWait();
    }

    public void refreshFilteredRecipes() {
        filteredRecipes = new ArrayList<>(allRecipes);
    }

    /**
     * Clears and re-adds the recipes, also adding a star
     * if favourite.
     *
     * @param recipes that will be shown
     */
    private void render(List<RecipeDTO> recipes) {
        recipeList.getItems().setAll(recipes); //set the object, not strings anymore
    }

    private static double toGrams(commons.dto.RecipeIngredientDTO ri) {
        if (ri == null) return Double.NaN;
        if (ri.gramsFactor == null) return Double.NaN;
        return ri.amount * ri.gramsFactor;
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
     * Puts the data of a recipe on the right side of the mainScene.fxml
     * title, ingredients and steps are included
     *
     * @param recipe that will get displayed
     */
    private void showRecipeDetails(RecipeDTO recipe) {
        downloadService.setRecipe(recipe);

        recipeTitleLabel.setText(recipe.name);
        languageLabel.setText(recipe.language);

        double totalKcal = 0, totalP = 0, totalC = 0, totalF = 0;

        detailIngredientList.getItems().clear();
        if (recipe.ingredients != null) {
            for (var ri : recipe.ingredients) {
                String unitName = (ri.unitName != null) ? ri.unitName : "";
                String ingredientDisplay = String.format("%.2f %s %s",
                        ri.amount,
                        unitName,
                        ri.name != null ? ri.name : "Unknown Ingredient");
                detailIngredientList.getItems().add(ingredientDisplay);

                double grams = toGrams(ri);
                if (Double.isNaN(grams)) continue;

                totalKcal += contrib(grams, ri.calories);
                totalP += contrib(grams, ri.protein);
                totalC += contrib(grams, ri.carbs);
                totalF += contrib(grams, ri.fat);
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
     * Refreshes recipes each time a new one is added.
     * The recipes are also filtered.
     * Now checks if we are in favorite mode, if we are,
     * then it filters by the config fav list.
     * @param query filters list by terms (each term is separated by space)
     */
    public void refreshRecipes(String query) {
        System.out.println("Refreshing recipes with query: " + query);

        List<RecipeDTO> serverRecipes = server.getAllRecipes(query, selectedLanguages);

        // favorites mode
        if (favoritesOnlyMode) {
            serverRecipes = serverRecipes.stream()
                    .filter(r -> favorites.contains(r.id))
                    .toList();
        }

        // pantry filter mode
        if (pantryFilterActive) {
            serverRecipes = serverRecipes.stream()
                    .filter(r -> filterMinCalories == null || r.calories >= filterMinCalories)
                    .filter(r -> filterMaxCalories == null || r.calories <= filterMaxCalories)
                    .filter(r -> pantryTextMatch(r, filterSelectedPantry, filterOnlyMode))
                    .filter(r -> pantryCanCook(r, pantryByName())) // enable when ready
                    .toList();
        }

        filteredRecipes = serverRecipes;
        render(filteredRecipes);
    }

    /**
     * Sort the lists by what the user chooses
     * This is based on:
     * - name
     * - calories
     * - ingredient count
     *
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

    public void refreshFilterByCalories(Integer min, Integer max) {
        List<RecipeDTO> recipes = filteredRecipes.stream()
                .filter(x -> x.calories >= min && x.calories <= max).toList();
        filteredRecipes = recipes;
        render(recipes);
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
            String alertMessage = switch(primaryCtrl.getUILanguage()) {
                case "nl" -> "Selecteer a.u.b. een recept.";
                case "de" -> "Wähle zuerst ein Rezept.";
                case "ro" -> "Selecteaza mai intai o reteta.";
                default -> "Select a recipe first.";
            };
            new Alert(Alert.AlertType.INFORMATION, alertMessage).showAndWait();
            return;
        }
        primaryCtrl.showAddRecipe(selected);
    }

    @FXML
    public void cloneRecipe() {
        RecipeDTO selected = recipeList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            String alertMessage = switch(primaryCtrl.getUILanguage()) {
                case "nl" -> "Selecteer a.u.b. een recept.";
                case "de" -> "Wähle zuerst ein Rezept.";
                case "ro" -> "Selecteaza mai intai o reteta.";
                default -> "Select a recipe first.";
            };
            new Alert(Alert.AlertType.INFORMATION, alertMessage).showAndWait();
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

        if (downloadService.getRecipeContents() == null) {
            System.out.println("This can theoretically never happen, " +
                    "but if it does, you somehow selected a recipe that doesn't exist");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Download Recipe");

        //Set default directory to the user's documents directory
        String documentsPath = System.getProperty("user.home") + File.separator + "Documents";
        File documentsDir = new File(documentsPath);

        if (documentsDir.exists() && documentsDir.isDirectory()) {
            fileChooser.setInitialDirectory(documentsDir);
        } else {
            //If Documents doesn't exist, use home directory instead
            fileChooser.setInitialDirectory(new File(System.getProperty("user.home")));
            System.out.println("Could not find documents directory; now using home instead");
        }

        //Set initial file name to the recipe's name
        fileChooser.setInitialFileName(downloadService.getRecipeName() + ".txt");

        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));

        Stage stage = new Stage();

        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            try (FileWriter writer = new FileWriter(file)) {
                String content = downloadService.getRecipeContents();
                writer.write(content);
                System.out.println("Saved file at: " + file.getAbsolutePath());
            } catch (IOException e) {
                System.out.println("Error when selecting file");
                e.printStackTrace();
            }
        }
    }

    public void clearDownloadRecipeData() {
        downloadService.clearRecipe();
    }

    public void handleDelete(ActionEvent actionEvent) {
        //not yet working, unsure how to deal with deleting yet
    }

    /**
     * Changes the language filter so it works for
     * all languages toggled
     * @param event
     */
    @FXML
    public void toggleLanguageFilter(ActionEvent event) {
        CheckMenuItem source = (CheckMenuItem) event.getSource();
        String language = switch (source.getId()) {
            case "englishFilter" -> "english";
            case "dutchFilter" -> "dutch";
            case "germanFilter" -> "german";
            case "romanianFilter" -> "romanian";
            default -> null;
        };

        if (language == null) {
            System.err.println("Unknown language filter source: " + source.getId());
            return;
        }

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

    /**
     * Changes the flag of the language dropdown menu to the given flag
     * @param langCode the flag that should be changed to
     * */
    public void changeLanguageFlag(String langCode){
        String flagURL = switch(langCode){
            case "nl" -> "/images/dutch_flag.png";
            case "de" -> "/images/german_flag.png";
            case "ro" -> "/images/romanian_flag.png";
            default -> "/images/us_flag.png";
        };
        Image image = new Image(flagURL, true);
        languageImage.setImage(image);
        languageImage.setVisible(true);
        System.out.println("New flag image set!");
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
        if (config == null || config.pantryList == null) return map;

        for (ShoppingListEntry e : config.pantryList) {
            if (e == null || e.ingredientName == null) continue;
            map.put(e.ingredientName.trim().toLowerCase(), e);
        }
        return map;
    }

    private static String norm(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }

    private static Double toGrams(double amount, Double gramsFactor) {
        return gramsFactor == null ? null : amount * gramsFactor;
    }

    private boolean pantryCanCook(RecipeDTO recipe, Map<String, ShoppingListEntry> pantry) {
        if (recipe == null || recipe.ingredients == null) return false;

        for (RecipeIngredientDTO req : recipe.ingredients) {
            if (req == null || req.name == null) return false;

            ShoppingListEntry have = pantry.get(req.name.trim().toLowerCase());
            if (have == null) return false;

            Double haveGf = (have.unit != null) ? have.unit.gramsFactor : null;
            Double reqGf  = req.gramsFactor;

            // Case 1: both convertible
            if (haveGf != null && reqGf != null) {
                double haveGrams = have.amount * haveGf;
                double reqGrams  = req.amount * reqGf;

                if ((int)haveGrams != (int)reqGrams) return false;
                continue;
            }

            // Case 2: non-convertible units (pcs, scoops, etc.)
            String haveUnitName = have.unit != null ? have.unit.name : null;
            String reqUnitName  = req.unitName;

            if (haveUnitName == null || reqUnitName == null) return false;
            if (!haveUnitName.equalsIgnoreCase(reqUnitName)) return false;
            if ((int)have.amount<(int)req.amount) return false;
        }

        return true;
    }

    /**
     * Goes to shopping list.
     */
    @FXML
    public void goToShoppingList() {
        primaryCtrl.showShoppingList();
    }

}
