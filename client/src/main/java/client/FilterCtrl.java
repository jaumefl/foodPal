package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;

public class FilterCtrl {

    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

    @FXML
    private TextField minCaloriesField;
    @FXML
    private TextField maxCaloriesField;

    /**
     * Injects the current primaryCTRL and Server inside of the controller.
     *
     * @param primaryCtrl = primary controller
     * @param server      = current server we're running on.
     */
    @Inject
    public FilterCtrl(PrimaryCtrl primaryCtrl, ServerUtils server) {
        this.primaryCtrl = primaryCtrl;
        this.server = server;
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
        System.out.println("Applying filters." + readIntOrNull(minCaloriesField) + " " + readIntOrNull(maxCaloriesField) + '\n');
        primaryCtrl.mainSceneCtrl.refreshFilterByCalories(readIntOrNull(minCaloriesField),
                readIntOrNull(maxCaloriesField));
    }

    @FXML
    private void onResetFilters() {
        primaryCtrl.mainSceneCtrl.bigRefresh();
    }
}
