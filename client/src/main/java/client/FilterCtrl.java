package client;

import client.utils.ConfigUtils;
import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.Config;
import commons.ShoppingListEntry;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;
import java.util.Map;

public class FilterCtrl {

    @FXML
    private TextField minCaloriesField;
    @FXML
    private TextField maxCaloriesField;

    @FXML
    private ListView<ShoppingListEntry> pantryIngredientList;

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

        var selectedPantry = List.copyOf(pantryIngredientList.getSelectionModel().getSelectedItems());


        boolean onlyMode = onlyRadio.isSelected();

        primaryCtrl.mainSceneCtrl.filterByCaloriesAndPantry(min, max, selectedPantry, onlyMode);

    }


    public void onResetFilters() {
        primaryCtrl.mainSceneCtrl.clearPantryFilters();
        primaryCtrl.mainSceneCtrl.bigRefresh();
    }

    @FXML
    public void initialize() {
        pantryIngredientList.getSelectionModel()
                .setSelectionMode(SelectionMode.MULTIPLE);

        includeRadio.setSelected(true);

        loadPantryIngredients();

        pantryIngredientList.setCellFactory(list ->
                new ListCell<>() {

                    private final CheckBox checkBox = new CheckBox();

                    {
                        checkBox.setOnAction(e -> {
                            ShoppingListEntry item = getItem();
                            if (item == null) return;

                            if (checkBox.isSelected()) {
                                pantryIngredientList.getSelectionModel()
                                        .select(item);
                            } else {
                                pantryIngredientList.getSelectionModel()
                                        .clearSelection(getIndex());
                            }
                        });
                    }

                    @Override
                    protected void updateItem(ShoppingListEntry item, boolean empty) {
                        super.updateItem(item, empty);

                        if (empty || item == null) {
                            setGraphic(null);
                            return;
                        }

                        String unitName = (item.unit == null || item.unit.name == null) ? "" : item.unit.name;

                        checkBox.setText(
                                item.ingredientName + " – " +
                                        String.format("%.2f", item.amount) + " " + unitName
                        );

                        checkBox.setSelected(
                                pantryIngredientList.getSelectionModel()
                                        .getSelectedItems()
                                        .contains(item)
                        );

                        setGraphic(checkBox);
                    }
                }
        );

        pantryIngredientList.getSelectionModel()
                .getSelectedItems()
                .addListener((ListChangeListener<ShoppingListEntry>) c ->
                        pantryIngredientList.refresh()
                );
    }



    public void loadPantryIngredients() {
        Config config = configUtils.read();
        pantryIngredientList.getItems().setAll(config.pantryList);
    }

}

