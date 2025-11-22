package commons;

import jakarta.persistence.*;
import java.util.List;

@Entity
public class Recipe {

    @Id
    @GeneratedValue
    public long id;

    public String name;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "recipie_id")
    public List<Ingredient> ingredients;

    @ElementCollection
    public List<String> cookingTools;

    @ElementCollection
    public List<String> steps;

    public Recipe() {}

    public Recipe(String name,
                  List<String> cookingTools,
                  List<Ingredient> ingredients,
                  List<String> steps) {
        this.name = name;
        this.cookingTools = cookingTools;
        this.ingredients = ingredients;
        this.steps = steps;
    }
}
