package server.api;

import commons.LoginData;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.LoginDataRepository;
import server.database.RecipeRepository;
import commons.Recipe;

@RestController
@RequestMapping("/api/users")
public class LoginDataController {

    private final LoginDataRepository users;
    private final RecipeRepository recipes;

    public LoginDataController(LoginDataRepository users, RecipeRepository recipes) {
        this.users = users;
        this.recipes = recipes;
    }

    /**
     * Adds a new user to the database
     * NOT DONE PROPERLY
     * @param user - gets the user's data
     * @return - returns a response to the user's login data
     */
    @PostMapping("/signup")
    public ResponseEntity<LoginData> signup(@RequestBody LoginData user) {
        LoginData existing = users.findByUsername(user.username);
        if (existing != null) {
            return ResponseEntity.badRequest().build();
        }

        LoginData saved = users.save(user);
        return ResponseEntity.ok(saved);
    }

    /**
     * Verifies user is in the database
     * @param user
     * @return - returns
     */
    @PostMapping("/login")
    public ResponseEntity<LoginData> login(@RequestBody LoginData user) {

        LoginData existing = users.findByUsername(user.username);

        if (existing == null) {
            // Username does not exist
            return ResponseEntity.status(404).build();
        }

        if (!existing.password.equals(user.password)) {
            // Wrong password
            return ResponseEntity.status(401).build();
        }

        // Login successful
        return ResponseEntity.ok(existing);
    }

    /**
     * Deletes user from database.
     * @param username
     * @return weather its deleted.
     */
    @DeleteMapping("/delete/{username}")
    public ResponseEntity<Void> deleteUser(@PathVariable String username) {

        LoginData existing = users.findByUsername(username);

        if (existing == null) {
            return ResponseEntity.notFound().build();
        }

        for (Recipe r : recipes.findAll()) {
            if (r.createdBy != null && r.createdBy.id == existing.id) {
                r.createdBy = null;
                recipes.save(r);
            }
        }

        // Delete the user
        users.delete(existing);
        return ResponseEntity.ok().build();
    }

}
