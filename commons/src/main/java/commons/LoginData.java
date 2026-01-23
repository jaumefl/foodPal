package commons;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class LoginData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public long id;

    public String username;     // MUST be unique
    public String password;

    public LoginData() {} // required by JPA

    public LoginData(String username, String password) {
        this.username = username;
        this.password = password;
    }


}
