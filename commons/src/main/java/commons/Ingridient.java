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
    public int protien; // optionals don't work. May be null
    public boolean allergen;
    public boolean vegeterian;
    public boolean vegan;
    public int fiber;
    public int fat;
    @ElementCollection
    public List<String> minerals; // could have 2D array or second array with quantity later

    public Ingridient() {
    }

    public Ingridient(boolean allergen, int fat, int fiber, List<String> minerals, String name, int protien, boolean vegan, boolean vegeterian) {
        this.allergen = allergen;
        this.fat = fat;
        this.fiber = fiber;
        this.minerals = minerals;
        this.name = name;
        this.protien = protien;
        this.vegan = vegan;
        this.vegeterian = vegeterian;
    }
}