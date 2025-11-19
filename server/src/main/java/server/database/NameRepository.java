package server.database;

import org.springframework.data.jpa.repository.JpaRepository;
import commons.Name;
public interface NameRepository extends JpaRepository <Name, Long> {
    //empty!
}