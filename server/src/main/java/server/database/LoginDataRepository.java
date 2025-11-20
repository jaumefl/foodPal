package server.database;

import commons.LoginData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

public interface LoginDataRepository extends JpaRepository<LoginData, Long> {
    LoginData findByUsername(String username);




    @PostMapping("/login")
    public ResponseEntity<LoginData> login(@RequestBody LoginData user) {

        var existing = users.findByUsername(user.username);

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

}
