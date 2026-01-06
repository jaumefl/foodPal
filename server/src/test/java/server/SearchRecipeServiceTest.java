package server;

import commons.Recipe;
import commons.Ingredient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import server.database.RecipeRepository;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class SearchRecipeServiceTest {
    private RecipeRepository mockRepo;
    private SearchRecipeService sut;

    @BeforeEach
    public void setup() {
        mockRepo = mock(RecipeRepository.class);
        sut = new SearchRecipeService(mockRepo);
    }

    private Ingredient mockIngredient(String name) {
        Ingredient mockI = mock(Ingredient.class);
        mockI.name = name;
        return mockI;
    }

    @Test
    public void searchBySingleTermInName() {

        Recipe r1 = new Recipe();
        r1.name = "Pizza Dough";
        r1.ingredients = List.of(mockIngredient("salt"));
        r1.steps = List.of("mix");

        Recipe r2 = new Recipe();
        r2.name = "Bread Soup";
        r2.ingredients = List.of(mockIngredient("sugar"));
        r2.steps = List.of("boil");

        when(mockRepo.findAll()).thenReturn(List.of(r1, r2));
        List<Recipe> actual = sut.searchByQuery("Piz");
        assertEquals(List.of(r1), actual);
    }

    @Test
    public void searchByTwoTermsInIngredientsAndSteps() {
        Ingredient mockSalt = mockIngredient("salt");
        Ingredient mockSugar = mockIngredient("sugar");

        Recipe r1 = new Recipe();
        r1.name = "Soup";
        r1.ingredients = List.of(mockSalt);
        r1.steps = List.of("dice", "boil");

        Recipe r2 = new Recipe();
        r2.name = "Stew";
        r2.ingredients = List.of(mockSalt, mockSugar);
        r2.steps = List.of("chop");

        when(mockRepo.findAll()).thenReturn(List.of(r1, r2));
        List<Recipe> actual = sut.searchByQuery("salt dice");
        assertEquals(List.of(r1), actual);
    }
}