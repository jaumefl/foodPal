package client.services;

import commons.dto.RecipeDTO;
import commons.dto.RecipeIngredientDTO;

import java.util.List;
import java.util.Objects;

public class DownloadRecipeService {

    private RecipeDTO recipe;

    public void setRecipe(RecipeDTO recipe){
        this.recipe = recipe;
    }

    public void clearRecipe(){
        this.recipe = null;
    }

    public String getRecipeName(){
        return this.recipe.name;
    }

    /**
     * @return the string representation of the recipe currently set, returns null if nothing is selected.
     * */
    public String getRecipeContents(){
        if (Objects.equals(recipe, null)){  return null;}

        StringBuilder fileContent = new StringBuilder();

        fileContent.append(recipe.name).append("\n");
        fileContent.append("By: ").append(recipe.createdBy.username);
        fileContent.append("\n\n");

        fileContent.append("Ingredients:\n");

        if(!recipe.ingredients.isEmpty()){
            RecipeIngredientDTO ingredient;
            for(int i = 0; i < recipe.ingredients.size(); i++){
                ingredient = recipe.ingredients.get(i);

                fileContent.append("   -   ")
                        .append(ingredient.amount)
                        .append(" ")
                        .append(ingredient.unitName.toString())
                        .append(" of ")
                        .append(ingredient.name)
                        .append("\n");
            }
        }else{
            fileContent.append("(This recipe has no ingredients)\n");
        }

        fileContent.append("\nInstructions:\n");
        //Does this recipe have steps?
        if(recipe.steps.isEmpty()){ fileContent.append("(This recipe has no Instructions)\n");}
        else{

            List<String> list = recipe.steps;
            for(int i=0 ; i< list.size() ; i++){
                fileContent.append("   ")
                        .append(i+1)
                        .append(". ")
                        .append(list.get(i))
                        .append("\n");
            }
        }

        return fileContent.toString();
    }

}
