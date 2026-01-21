package commons;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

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

    public String language;

    @OneToMany(
            mappedBy = "recipe",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )

    public List<Recipe_Ingredient> ingredients = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "created_by_id", nullable = true)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    public LoginData createdBy; //do I have to add this to LoginData later?

    @ElementCollection
    public List<String> steps = new ArrayList<>();

    public Recipe() {
    }

    public void removeIngredient(Recipe_Ingredient ingredient) {
        ingredients.remove(ingredient);
    }


    public Recipe(String name,
                  List<String> steps,
                  LoginData createdBy) {
        this.name = name;
        this.createdBy = createdBy;
        this.steps = steps;
    }

    public Recipe(String name,
                  String language,
                  List<String> steps,
                  LoginData createdBy) {
        this.name = name;
        this.language = language;
        this.createdBy = createdBy;
        this.steps = steps;
    }

    /**
     * Equals methods.
     *
     * @param o the reference object with which to compare.
     * @return true if its equal and false if it isn't.
     */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Recipe recipe = (Recipe) o;
        return Objects.equals(name, recipe.name) && Objects.equals(language, recipe.language) && Objects.equals(ingredients, recipe.ingredients) &&
                Objects.equals(steps, recipe.steps);
    }

    /**
     * Returns unique hash for ingredient.
     *
     * @return the int hash.
     */
    @Override
    public int hashCode() {
        return Objects.hash(name, language, ingredients, steps);
    }

    /**
     * Since this implements comparable it needs something to compare to. This is needed to sort by name.
     *
     * @param o recipe to compare with
     * @return integer value from comparable.
     */
    @Override
    public int compareTo(Recipe o) {
        return this.name.compareTo(o.name);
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
     * to Grams function, transforming the unit to 100g.
     *
     * @param ri = the recipe ingredient i am to transform to grams
     * @return - the number of grams.
     */
    private static double toGrams(Recipe_Ingredient ri) {
        if (ri == null) return Double.NaN;

        double amount = ri.amount;
        Unit unit = ri.unit;

        if (unit == null) return Double.NaN;

        return switch (unit) {
            case g -> amount;
            case kg -> amount * 1000.0;

            // informal / not safely convertible (for now)
            case pinch, PCS, mL, L, tablespoon, teaspoon, cup -> Double.NaN;
        };
    }

    public int getCalories() {
        if (ingredients == null) return 0;

        double total = 0;

        for (Recipe_Ingredient ri : ingredients) {
            if (ri == null || ri.ingredient == null) continue;
            System.out.println("RI: " + ri.ingredient.name + " " + ri.amount + " " + ri.unit);
            double grams = toGrams(ri);
            if (Double.isNaN(grams)) {
                // ignore informal / non-convertible units for now
                continue;
            }

            int kcalPer100g = ri.ingredient.getCalories();
            total += (grams / 100.0) * kcalPer100g;
        }

        return (int) Math.round(total);
    }


    private static double scaledPer100g(double grams, Integer per100g) {
        if (per100g == null) return 0.0;
        return (grams / 100.0) * per100g;
    }

    public int totalProtein() {
        if (ingredients == null) return 0;

        double total = 0;
        for (Recipe_Ingredient ri : ingredients) {
            if (ri == null || ri.ingredient == null) continue;

            double grams = toGrams(ri);
            if (Double.isNaN(grams)) continue;

            total += scaledPer100g(grams, ri.ingredient.protein);
        }
        return (int) Math.round(total);
    }

    public int totalCarbs() {
        if (ingredients == null) return 0;

        double total = 0;
        for (Recipe_Ingredient ri : ingredients) {
            if (ri == null || ri.ingredient == null) continue;

            double grams = toGrams(ri);
            if (Double.isNaN(grams)) continue;

            total += scaledPer100g(grams, ri.ingredient.carbs);
        }
        return (int) Math.round(total);
    }

    public int totalFat() {
        if (ingredients == null) return 0;

        double total = 0;
        for (Recipe_Ingredient ri : ingredients) {
            if (ri == null || ri.ingredient == null) continue;

            double grams = toGrams(ri);
            if (Double.isNaN(grams)) continue;

            total += scaledPer100g(grams, ri.ingredient.fat);
        }
        return (int) Math.round(total);
    }
//Alternative sortings.

    public static final Comparator<Recipe> BY_CALORIES_INC =
            Comparator.comparingInt(Recipe::getCalories);

    public static final Comparator<Recipe> BY_CALORIES_DESC =
            Comparator.comparingInt(Recipe::getCalories).reversed();

    public static final Comparator<Recipe> BY_INGREDIENT_COUNT =
            Comparator.comparingInt(Recipe::getIngredientCount);

}
