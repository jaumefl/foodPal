package server.database;

import commons.LoginData;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoginDataRepository extends JpaRepository<LoginData, Long> {
    LoginData findByUsername(String username);
}
