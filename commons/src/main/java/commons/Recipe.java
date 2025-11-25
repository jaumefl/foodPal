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
    @JoinColumn(name = "recipe_id")
    public List<Ingredient> ingredients;

    @ManyToOne
    public LoginData createdBy; //do I have to add this to LoginData later?

    @ElementCollection
    public List<String> cookingTools;

    @ElementCollection
    public List<String> steps;

    public Recipe() {}

    public Recipe(String name,
                  List<String> cookingTools,
                  List<Ingredient> ingredients,
                  List<String> steps,
                  LoginData createdBy) {
        this.name = name;
        this.cookingTools = cookingTools;
        this.ingredients = ingredients;
        this.steps = steps;
        this.createdBy=createdBy;
    }

    @Override
    public String toString() {
        String s=name+" (created by ";
        s+=createdBy==null ? "anonymouse" : createdBy.username;
        s+=")";
        return s;
    }
}
