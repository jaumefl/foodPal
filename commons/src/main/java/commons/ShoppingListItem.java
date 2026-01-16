package commons;

import jakarta.persistence.*;

@Entity
public class ShoppingListItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    public LoginData user;

    @ManyToOne(optional = false)
    public Ingredient ingredient;

    @ManyToOne
    public Recipe recipe;

    public double amount;




    @Enumerated(EnumType.STRING)
    public Unit unit;

    public boolean inShoppingList;
}

