package server.api;

import commons.LoginData;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.LoginDataRepository;

@RestController
@RequestMapping("/api/users")
public class LoginDataController {

    private final LoginDataRepository repo;

    public LoginDataController(LoginDataRepository repo) {
        this.repo = repo;
    }

    @PostMapping("/signup")
    public ResponseEntity<LoginData> signup(@RequestBody LoginData user) {

        // Check if username already exists
        if (repo.findByUsername(user.username) != null) {
            return ResponseEntity.badRequest().build();
        }

        // Save user in DB
        LoginData saved = repo.save(user);
        return ResponseEntity.ok(saved);
    }
}
