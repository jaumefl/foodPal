package client;

import client.utils.ServerUtils;
import com.google.inject.Inject;
import javafx.fxml.FXML;

public class UserManagementCtrl {
    private final PrimaryCtrl primaryCtrl;

    private final ServerUtils server;

    /**
     * Constructor for this class
     * @param primaryCtrl
     * @param server
     */
    @Inject
    public UserManagementCtrl(PrimaryCtrl primaryCtrl, ServerUtils server) {
        this.primaryCtrl = primaryCtrl;
        this.server = server;
    }

    /**
     * Goes to logout and sets current user to none.
     */
    @FXML
    public void logout() {
        System.out.println("Going back to login");
        primaryCtrl.loggedInUser = null;
        primaryCtrl.showLogin();
    }

    /**
     * Goes to main menu.
     */
    @FXML
    public void goToMain() {
        System.out.println("Going back to main menu");
        primaryCtrl.showMainMenu();
    }

    /**
     * Deletes account. TODO: add a are you sure? or something along those lines. Also, how will this work with comments? It will probably be like reddit and will be deleted user.
     */
    @FXML
    public void deleteAccount() {
        // Ask the user if they're sure
        System.out.println("Deleting account: " + primaryCtrl.loggedInUser
        );

        try {
            server.deleteUser(primaryCtrl.loggedInUser
                    .username);
            System.out.println("Account deleted!");
            primaryCtrl.showLogin();
        } catch (Exception e) {
            System.out.println("Error deleting user: " + e.getMessage());
        }

    }
    /**
     * Goes to the shopping list screen.
     */
    @FXML
    public void goToShoppingList() {
        System.out.println("Going to shopping list");
        primaryCtrl.showShoppingList();
    }

}
