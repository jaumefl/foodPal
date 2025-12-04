package commons;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Entity
public class Ingredient {
    @Id
    @GeneratedValue
    public long id;



    public String name;
    public Integer protein; // optionals don't work. May be null
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Ingredient that = (Ingredient) o;
        return allergen == that.allergen && vegetarian == that.vegetarian && vegan == that.vegan
                && Objects.equals(name, that.name) && Objects.equals(protein, that.protein)
                && Objects.equals(fat, that.fat) && Objects.equals(calories, that.calories)
                && Objects.equals(carbs, that.carbs);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, protein, allergen, vegetarian, vegan, fat, calories, carbs);
    }

    public boolean allergen;
    public boolean vegetarian;
    public boolean vegan;
    public Integer fat;
    public Integer calories;
    public Integer carbs;
    public String description;
    public String locations;
    //many ingredients one recipe.


    @ManyToMany(mappedBy = "ingredients")
    @JsonBackReference
    public List<Recipe> recipes = new ArrayList<>();



    public Ingredient() {
    }

    /**
     * * returns the caloric intake of a specified ingredient using the following formula
     *      * calories = protein * 4
     *      *          + carbs   * 4
     *      *          + fat     * 9
     * @param protein
     * @param carbs
     * @param fat
     * @return - returns the amount of calories inside an ingredient.
     */
    public static Integer calculateCalories(Integer protein, Integer carbs, Integer fat) {
        return protein * 4 + carbs * 4 + fat * 9;
    }


    public Ingredient(Integer protein, Integer carbs, Integer fat,
                      boolean allergen, boolean vegan, boolean vegetarian,
                      String name, String description,String locations) {
        this.allergen = allergen;
        this.fat = fat;
        this.carbs = carbs;
        this.name = name;
        this.protein = protein;
        this.vegan = vegan;
        this.vegetarian = vegetarian;
        this.description=description;
        this.locations=locations;
        this.calories=Ingredient.calculateCalories(protein,carbs,fat);
    }
    // after mush confusion you need this so the list view just shows the name.

    /**
     * Important for list view to show just the name and not ingreditent@tandomNumbers.
     * @return a string representation of the ingredient.
     */
    @Override
    public String toString() {
        return name;
    }
    @PostLoad
    @PostPersist
    @PostUpdate
    public void computeCalories() {
        if (protein != null && carbs != null && fat != null) {
            this.calories = calculateCalories(protein, carbs, fat);
        }
    }

}