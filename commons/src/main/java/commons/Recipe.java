package commons;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
@Entity
public class Recipe implements Comparable<Recipe> {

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
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Recipe recipe = (Recipe) o;
        return Objects.equals(name, recipe.name) && Objects.equals(ingredients, recipe.ingredients) && Objects.equals(cookingTools, recipe.cookingTools) && Objects.equals(steps, recipe.steps);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, ingredients, cookingTools, steps);
    }

    //Sort by name.
    @Override
    public int compareTo(Recipe o) {
        return this.name.compareTo(o.name);
    }

    public int getCalories() {
        int calories = 0;
        if(ingredients == null){
            return 0;
        }
        for(Ingredient ingredient : ingredients){
            calories += ingredient.calories;
        }
        return calories;
    }


    public String getName() {
        return name;
    }

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    public int getIngredientCount() {
        return this.ingredients.size();
    }
//Alternative sortings.

    public static final Comparator<Recipe> BY_CALORIES_INC =
            Comparator.comparingInt(Recipe::getCalories);

    public static final Comparator<Recipe> BY_CALORIES_DESC =
            Comparator.comparingInt(Recipe::getCalories).reversed();

    public static final Comparator<Recipe> BY_INGREDIENT_COUNT =
            Comparator.comparingInt(Recipe::getIngredientCount);

}
