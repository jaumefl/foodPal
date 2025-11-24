package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;

public class AddIngredientCtrl {
    private final PrimaryCtrl primaryCtrl;
    private final ServerUtils server;

    @Inject
    public AddIngredientCtrl(PrimaryCtrl primaryCtrl, ServerUtils server) {
        this.server = server;
        this.primaryCtrl = primaryCtrl;

    }
}
