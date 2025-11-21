package commons;

import java.util.List;

public class Recipie {
    public String name;
    public List<Ingridient> ingridients;
    public List<String> cookingTools;
    public List<String> steps; //is cooking steps
    // add optional picture?

    public Recipie(String name,List<String> cookingTools, List<Ingridient> ingridients, List<String> steps) {
        this.cookingTools = cookingTools;
        this.ingridients = ingridients;
        this.steps = steps;
        this.name=name;
    }
}
