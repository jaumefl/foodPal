package commons;

import jakarta.persistence.*;
import java.util.List;

@Entity
public class Recipie {

    @Id
    @GeneratedValue
    public long id;

    public String name;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "recipie_id")
    public List<Ingridient> ingridients;

    @ElementCollection
    public List<String> cookingTools;

    @ElementCollection
    public List<String> steps;

    public Recipie() {}

    public Recipie(String name,
                   List<String> cookingTools,
                   List<Ingridient> ingridients,
                   List<String> steps) {
        this.name = name;
        this.cookingTools = cookingTools;
        this.ingridients = ingridients;
        this.steps = steps;
    }
}
