package commons;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;


@Entity
public class Ingredient {
    @Id
    @GeneratedValue
    public long id;



    public String name;
    public int protein; // optionals don't work. May be null
    public boolean allergen;
    public boolean vegetarian;
    public boolean vegan;
    public int fiber;
    public int fat;
    public int calories;
    public String description;
    public String locations;





    public Ingredient() {
    }

    public Ingredient(boolean allergen, int fat, int fiber, String name, int protein, boolean vegan, boolean vegetarian,int calories, String description,String locations) {
        this.allergen = allergen;
        this.fat = fat;
        this.fiber = fiber;
        this.name = name;
        this.protein = protein;
        this.vegan = vegan;
        this.vegetarian = vegetarian;
        this.calories=calories;
        this.description=description;
        this.locations=locations;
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

}