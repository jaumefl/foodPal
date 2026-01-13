package client;

import commons.Ingredient;
import commons.Recipe;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class OrderingTest {

     static Ingredient first = new Ingredient(50,0,0,
            false,false,false,
            "abc","","");
    static Ingredient second = new Ingredient(50,0,0,
            false,false, false,
            "abcd","","");
    static Ingredient third = new Ingredient(0,0,100,
            false,false,false,
            "abcef","","");

    List<String> cook = new ArrayList<>();
    static List<Ingredient> ingredients1 = new ArrayList<>();
    static List<Ingredient> ingredients2 = new ArrayList<>();
    static List<Ingredient> ingredients3 = new ArrayList<>();


    static Recipe recipe1 = null;
    static Recipe recipe2 = null;
    static Recipe recipe3 = null;
    static List<Recipe> recipes = new ArrayList<>();
    @BeforeAll
    public static void setUpClass() {
        ingredients1.add(first);
        ingredients2.add(second);
        ingredients3.add(third);
        //recipe1 = new Recipe("", null, ingredients1, null, null);
        //recipe2 = new Recipe("", null, ingredients2, null, null);
        //recipe3 = new Recipe("", null, ingredients3, null, null);
        recipes.add(recipe1);
        recipes.add(recipe2);
        recipes.add(recipe3);

    }

    @Test
    public void OrderByCaloriesInc(){
        Collections.sort(recipes, Recipe.BY_CALORIES_INC);
        assertEquals(200, recipes.get(0).getCalories());
    }

}
