package client;

import client.utils.ConfigUtils;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Config;
import commons.ShoppingListEntry;
import commons.dto.RecipeDTO;
import commons.dto.RecipeIngredientDTO;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextField;

import java.util.Map;

public class FilterCtrl {

    @FXML
    private TextField minCaloriesField;
    @FXML
    private TextField maxCaloriesField;

    @FXML
    private ListView<String> pantryIngredientList;

    @FXML
    private RadioButton includeRadio;

    @FXML
    private RadioButton onlyRadio;


    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;
    private final ConfigUtils configUtils;

    @Inject
    public FilterCtrl(PrimaryCtrl primaryCtrl,
                      ServerUtils server,
                      ConfigUtils configUtils) {
        this.primaryCtrl = primaryCtrl;
        this.server = server;
        this.configUtils = configUtils;
    }


    private Integer readIntOrNull(TextField field) {
        String s = field.getText();
        if (s == null) return null;
        s = s.trim();
        if (s.isEmpty()) return null;

        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return null; // invalid input → treated as no bound
        }
    }

    @FXML
    private void onApplyFilters() {

        Integer min = readIntOrNull(minCaloriesField);
        Integer max = readIntOrNull(maxCaloriesField);

        var selectedPantry =
                pantryIngredientList.getSelectionModel().getSelectedItems();

        boolean onlyMode = onlyRadio.isSelected();

        primaryCtrl.mainSceneCtrl.filterByCaloriesAndPantry(min, max, selectedPantry, onlyMode);

    }


    public void onResetFilters() {
        primaryCtrl.mainSceneCtrl.clearPantryFilters();
        primaryCtrl.mainSceneCtrl.bigRefresh();
    }

    @FXML
    public void initialize() {
        pantryIngredientList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        includeRadio.setSelected(true);

        loadPantryIngredients();
    }


    public void loadPantryIngredients() {
        Config config = configUtils.read();
        pantryIngredientList.getItems().setAll(config.pantryList.stream().map(e -> e.ingredientName).distinct().sorted().toList());
    }




}

