package commons;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

import java.util.List;

@Entity
public class Ingridient {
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


    @ElementCollection
    public List<String> minerals; // could have 2D array or second array with quantity later

    public Ingridient() {
    }

    public Ingridient(boolean allergen, int fat, int fiber, List<String> minerals, String name, int protein, boolean vegan, boolean vegetarian) {
        this.allergen = allergen;
        this.fat = fat;
        this.fiber = fiber;
        this.minerals = minerals;
        this.name = name;
        this.protein = protein;
        this.vegan = vegan;
        this.vegetarian = vegetarian;
    }
}