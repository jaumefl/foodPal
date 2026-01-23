package commons;

import jakarta.persistence.*;

@Entity
public class Unit {
    @Id @GeneratedValue
    public long id;

    @Column(unique = true, nullable = false)
    public String name;          // "g", "kg", "pcs", "myScoop"

    public Double gramsFactor;   // how many grams per 1 unit, if convertible to grams (null = not convertible)

    public Unit() {}

    public Unit(String name, Double gramsFactor) {
        this.name = name;
        this.gramsFactor = gramsFactor;
    }
}
