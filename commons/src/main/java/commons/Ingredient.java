package commons;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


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
        return Objects.equals(name, that.name) && Objects.equals(protein, that.protein)
                && Objects.equals(fat, that.fat) && Objects.equals(calories, that.calories)
                && Objects.equals(carbs, that.carbs);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, protein, fat, calories, carbs);
    }

    public Integer fat;
    public Integer calories;
    public Integer carbs;
    public String description;


    @OneToMany(mappedBy = "ingredient")
    public List<Recipe_Ingredient> recipes = new ArrayList<>();
    // Read-only navigation: relationships are managed via Recipe_Ingredient only

    public Ingredient() {
    }


    public Ingredient(Integer protein, Integer carbs, Integer fat,
                      String name, String description) {
        this.fat = fat;
        this.carbs = carbs;
        this.name = name;
        this.protein = protein;
        this.description=description;
        this.calories=getCalories();
    }
    // after mush confusion you need this so the list view just shows the name.

    public long getId() {
        return id;
    }

    @JsonIgnore
    public int getCalories() {
        int p = protein == null ? 0 : protein;
        int c = carbs == null ? 0 : carbs;
        int f = fat == null ? 0 : fat;
        return p * 4 + c * 4 + f * 9;
    }


    @JsonIgnore
    public int getKcalPer100g() {
        return getCalories();
    }


    /**
     * Important for list view to show just the name and not ingreditent@tandomNumbers.
     * @return a string representation of the ingredient.
     */

    @Override
    public String toString() {
        return name;
    }

}