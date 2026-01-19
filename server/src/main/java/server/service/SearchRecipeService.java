package server.service;

import commons.Recipe;
import org.springframework.stereotype.Service;
import server.database.RecipeRepository;

import java.util.List;

@Service
public class SearchRecipeService {
    private final RecipeRepository repo;

    /**
     * Injects the recipe repository.
     * @param recipeRepo recipe repository
     */
    public SearchRecipeService(RecipeRepository recipeRepo) {
        this.repo = recipeRepo;
    }

    /**
     * Used as an intermediary between controller and repository.
     * @return List<Recipe> recipes
     */
    public List<Recipe> findAll(){
        return repo.findAll();
    }

    /**
     * Searches the recipes in the full list by either
     * <ul>
     *     name
     *     ingredients
     *     instructions
     * </ul>
     * @param query the terms entered
     * @return the list of recipes filtered
     */
    public List<Recipe> searchByQuery(String query){
        String[] finalQuery = query.toLowerCase().split(" ");
        List<Recipe> filteredRepo = repo.findAll();

        for(String term : finalQuery){
            filteredRepo = filteredRepo.stream()
                    .filter(r -> r.name.toLowerCase().contains(term) ||
                            r.ingredients.stream().map(ri -> ri.ingredient)
                                    .anyMatch(i -> i.name
                                    .toLowerCase().contains(term)) ||
                            r.steps.stream().anyMatch(s -> s.toLowerCase().contains(term)))
                    .toList();
        }
        return filteredRepo;
    }

    /**
     * Searches the recipes in the full list by either
     * <ul>
     *     name
     *     ingredients
     *     instructions
     * </ul>
     * and by language
     * @param query the terms entered
     * @param languages the languages to filter by
     * @return the list of recipes filtered
     */
    public List<Recipe> searchByQueryAndLanguage(String query, List<String> languages){
        String[] finalQuery = query.toLowerCase().split(" ");
        List<Recipe> filteredRepo = repo.findByLanguageInIgnoreCase(languages);

        for(String term : finalQuery){
            filteredRepo = filteredRepo.stream()
                    .filter(r -> r.name.toLowerCase().contains(term) ||
                            r.ingredients.stream().map(ri -> ri.ingredient)
                                    .anyMatch(i -> i.name
                                    .toLowerCase().contains(term)) ||
                            r.steps.stream().anyMatch(s -> s.toLowerCase().contains(term)))
                    .toList();
        }
        return filteredRepo;
    }
}
