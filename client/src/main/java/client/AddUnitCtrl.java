package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import commons.dto.UnitDTO;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class AddUnitCtrl {

    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

    @FXML private TextField nameField;
    @FXML private TextField gramsFactorField;
    @FXML private Label errorLabel;

    @Inject
    public AddUnitCtrl(PrimaryCtrl primaryCtrl, ServerUtils server) {
        this.primaryCtrl = primaryCtrl;
        this.server = server;
    }

    public void setCreateMode() {
        nameField.clear();
        gramsFactorField.clear();
        errorLabel.setText("");
    }

    @FXML
    public void cancel() {
        primaryCtrl.showIngredientManager();
    }

    @FXML
    public void create() {
        errorLabel.setText("");

        String name = nameField.getText() == null ? "" : nameField.getText().trim();
        String gfStr = gramsFactorField.getText() == null ? "" : gramsFactorField.getText().replace(',', '.').trim();

        if (name.isEmpty()) {
            errorLabel.setText("Name is required.");
            return;
        }

        double gf;
        try {
            gf = Double.parseDouble(gfStr);
        } catch (Exception e) {
            errorLabel.setText("gramsFactor must be a number.");
            return;
        }

        if (gf <= 0) {
            errorLabel.setText("gramsFactor must be > 0.");
            return;
        }

        UnitDTO dto = new UnitDTO();
        dto.name = name;
        dto.gramsFactor = gf;

        server.addUnit(dto);
        primaryCtrl.ingredientManagerCtrl.refreshUnits();
        primaryCtrl.showIngredientManager();
    }
}
