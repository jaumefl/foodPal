package client;

import com.google.inject.Inject;

public class MainSceneCtrl {

    private final PrimaryCtrl primaryCtrl;
    @Inject
    public MainSceneCtrl(PrimaryCtrl primaryCtrl) {
        this.primaryCtrl = primaryCtrl;
    }

    // once you've logged in, do tings.
}