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
    public int protein;
    public boolean allergen;
    public boolean vegetarian;
    public boolean vegan;
    public int fiber;
    public int fat;
    public int calories;
    public String description;
    public String locations;

    //many ingredients one recipe.
    @ManyToMany(mappedBy = "ingredients")
    @JsonBackReference
    public List<Recipe> recipes = new ArrayList<>();

    public Ingredient() {
    }

    public Ingredient(boolean allergen, int fat, int fiber, String name,
                      int protein, boolean vegan, boolean vegetarian,
                      int calories, String description, String locations) {
        this.allergen = allergen;
        this.fat = fat;
        this.fiber = fiber;
        this.name = name;
        this.protein = protein;
        this.vegan = vegan;
        this.vegetarian = vegetarian;
        this.calories = calories;
        this.description = description;
        this.locations = locations;
    }

    @Override
    public String toString() {
        return name;
    }
}
