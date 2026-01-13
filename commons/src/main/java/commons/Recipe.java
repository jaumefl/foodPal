package commons;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.util.ArrayList;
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

    @OneToMany(
            mappedBy = "recipe",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )

    @JsonIgnore //TODO: CHANGE
    public List<Recipe_Ingredient> ingredients = new ArrayList<>();

    @ManyToOne
    public LoginData createdBy; //do I have to add this to LoginData later?

    @ElementCollection
    public List<String> cookingTools= new ArrayList<>();

    @ElementCollection
    public List<String> steps = new ArrayList<>();

    public Recipe() {}

    public void removeIngredient(Recipe_Ingredient ingredient) {
        ingredients.remove(ingredient);
    }


    public Recipe(String name,
                  List<String> cookingTools,
                  List<String> steps,
                  LoginData createdBy) {
        this.name = name;
        this.createdBy=createdBy;
        if (cookingTools != null) this.cookingTools = cookingTools;
        if (steps != null) this.steps = steps;
    }

    /**
     * Equals methods.
     * @param o   the reference object with which to compare.
     * @return true if its equal and false if it isn't.
     */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Recipe recipe = (Recipe) o;
        return Objects.equals(name, recipe.name) && Objects.equals(ingredients, recipe.ingredients) &&
                Objects.equals(cookingTools, recipe.cookingTools) && Objects.equals(steps, recipe.steps);
    }
    /**
     * Returns unique hash for ingredient.
     * @return the int hash.
     */
    @Override
    public int hashCode() {
        return Objects.hash(name, ingredients, cookingTools, steps);
    }

    /**
     * Since this implements comparable it needs something to compare to. This is needed to sort by name.
     * @param o recipe to compare with
     * @return integer value from comparable.
     */
    @Override
    public int compareTo(Recipe o) {
        return this.name.compareTo(o.name);
    }
    /**
     * Gets total Calories from recipe.
     * @return total Calories.
     */
    public int getCalories() {
        int calories = 0;
        if(ingredients == null){
            return 0;
        }
        for(Recipe_Ingredient ri : ingredients){
            calories += ri.ingredient.calories;
        }
        return calories;
    }
    /**
     * Tells you if recipe solely contains vegetarian ingredients.
     * @return true if vegetarian, false if not.
     */
    public boolean isVegeterian(){
        boolean flag=true;
        for (Recipe_Ingredient ri : ingredients){
            if(!ri.ingredient.vegetarian){
                flag=false;
                break;
            }
        }
        return flag;
    }

    /**
     * Returns if it's vegan or not.
     * @return true if it doesn't contain any animal products, false if it does.
     */
    public boolean isVegan(){
        boolean flag=true;
        for (Recipe_Ingredient ri : ingredients){
            if(!ri.ingredient.vegan){
                flag=false;
                break;
            }
        }
        return flag;
    }

    /**
     * Searches for allergens.
     * @return returns empty list if no allergens, else returns the allergens.
     */
    public List<Ingredient> allergens(){
        List<Ingredient> ingredient=new ArrayList<>();
        for(Recipe_Ingredient ri :ingredients){
            if(ri.ingredient.allergen){
                ingredient.add(ri.ingredient);
            }
        }
        if(ingredient.size()==0){
            return new ArrayList<>();
        }
        else return ingredient;
    }
    public String getName() {
        return name;
    }

    public List<Ingredient> getIngredients() {
        return ingredients.stream()
                .map(ri -> ri.ingredient).toList();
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
    /**
     * Gets total protein per 100g.
     * @return total protein
     */
    public int totalProtein(){
        int protein=0;
        for (Recipe_Ingredient ri: ingredients){
            if(ri.ingredient.protein!=null){
                protein+=ri.ingredient.protein;
            }
        }
        return protein;
    }
    /**
     * find total carbs from recipe.
     * @return total carbs/
     */
    public int totalCarbs(){
        int carbs =0;
        for (Recipe_Ingredient ri: ingredients){
            if(ri.ingredient.carbs!=null){
                carbs += ri.ingredient.carbs;
            }
        }
        return carbs;
    }
    /**
     * Gets total fat from recipe.
     * @return total fat.
     */
    public int totalFat(){
        int fat =0;
        for (Recipe_Ingredient ri: ingredients){
            if(ri.ingredient.fat!=null){
                fat += ri.ingredient.fat;
            }
        }
        return fat;
    }
//Alternative sortings.

    public static final Comparator<Recipe> BY_CALORIES_INC =
            Comparator.comparingInt(Recipe::getCalories);

    public static final Comparator<Recipe> BY_CALORIES_DESC =
            Comparator.comparingInt(Recipe::getCalories).reversed();

    public static final Comparator<Recipe> BY_INGREDIENT_COUNT =
            Comparator.comparingInt(Recipe::getIngredientCount);

}
