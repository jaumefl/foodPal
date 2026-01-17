package commons;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.EnumType;


@Entity
@JsonIgnoreProperties("recipe")
// prevents infinite JSON loop, as Recipe contains Recipe_Ingredient and each
// of these point back to the Recipe. This way Jackson serializes correctly
public class Recipe_Ingredient {

    @Id
    @GeneratedValue
    public long id;

    @ManyToOne(optional = false)
    @JsonIgnore
    public Recipe recipe;

    @ManyToOne(optional = false)
    public Ingredient ingredient;

    public double amount;

    @Enumerated(EnumType.STRING)
    public Unit unit;


    public Recipe_Ingredient() {}

    public Recipe_Ingredient(Recipe recipe, Ingredient ingredient, double amount, Unit unit) {
        this.recipe = recipe;
        this.ingredient = ingredient;
        this.amount = amount;
        this.unit = unit;
    }


    public String toString() {
        return this.ingredient.toString();
    }

}
