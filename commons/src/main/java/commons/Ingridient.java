package commons;

import java.util.List;
import java.util.Optional;

public class Ingridient {
    public String name; //primary key
    public int protien; // optionals don't work. May be null
    public boolean allergen;
    public boolean vegeterian;
    public boolean vegan;
    public int fiber;
    public int fat;
    public List<String> minerals; // could have 2D array or second array with quantity later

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