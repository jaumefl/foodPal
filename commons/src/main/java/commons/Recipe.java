package commons;

import jakarta.persistence.*;
import java.util.Comparator;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
public class Recipe implements Comparable<Recipe> {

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
    public LoginData createdBy; //do I have to add this to LoginData later?

    @ElementCollection
    public List<String> cookingTools = new ArrayList<>();

    @ElementCollection
    public List<String> steps = new ArrayList<>();


    public int ingredientCount=0; //added to sort by count.

    public Integer calories;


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
        this.calories=getCalories();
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
    @Override
    public String toString() {
        String s = name + " (created by ";
        s += createdBy == null ? "anonymous" : createdBy.username;
        s += ")";
        return s;
    }
//Alternative sortings.

    public static final Comparator<Recipe> BY_CALORIES =
            Comparator.comparingInt(Recipe::getCalories);

    public static final Comparator<Recipe> BY_INGREDIENT_COUNT =
            Comparator.comparingInt(Recipe::getIngredientCount);



}
