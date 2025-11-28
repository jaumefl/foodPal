package commons;


import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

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

    }
    @PostLoad
    @PostPersist
    @PostUpdate
    public void computeCalories() {
        if (protein != null && carbs != null && fat != null) {
            this.calories = calculateCalories(protein, carbs, fat);
        }
    }


    @Override
    public String toString() {
        return name;
    }
}
