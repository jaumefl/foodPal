package commons;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Entity
public class Recipe {

    @Id
    @GeneratedValue
    public long id;

    public String name;

    @ManyToMany
    @JoinTable(
            name = "recipe_ingredients",
            joinColumns = @JoinColumn(name = "recipe_id"),
            inverseJoinColumns = @JoinColumn(name = "ingredient_id")
    )

    public List<Ingredient> ingredients = new ArrayList<>();

    @ManyToOne
    public LoginData createdBy;

    @ElementCollection
    public List<String> cookingTools = new ArrayList<>();

    @ElementCollection
    public List<String> steps = new ArrayList<>();

    public Recipe() {}

    public Recipe(String name,
                  List<String> cookingTools,
                  List<Ingredient> ingredients,
                  List<String> steps,
                  LoginData createdBy) {
        this.name = name;
        if (cookingTools != null) this.cookingTools = cookingTools;
        if (ingredients != null) this.ingredients = ingredients;
        if (steps != null) this.steps = steps;
        this.createdBy = createdBy;
    }

    @Override
    public String toString() {
        String s = name + " (created by ";
        s += createdBy == null ? "anonymous" : createdBy.username;
        s += ")";
        return s;
    }
}
