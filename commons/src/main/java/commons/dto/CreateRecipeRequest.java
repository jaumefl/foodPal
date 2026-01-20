package commons.dto;

import commons.LoginData;

import java.util.List;

public class CreateRecipeRequest {

    public String name;
    public String language;
    public List<String> steps;

    public LoginData loginData;

    public CreateRecipeRequest() {}
}
