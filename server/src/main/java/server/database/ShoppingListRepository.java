package server.database;

import commons.ShoppingListItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShoppingListRepository
        extends JpaRepository<ShoppingListItem, Long> {
}
