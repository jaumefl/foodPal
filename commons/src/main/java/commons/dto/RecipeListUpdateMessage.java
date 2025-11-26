package commons.dto;

public class RecipeListUpdateMessage {
    public enum Type { CREATED, UPDATED, DELETED }

    private Type type;
    private Long id;
    private String title;

    public RecipeListUpdateMessage(){}
}
