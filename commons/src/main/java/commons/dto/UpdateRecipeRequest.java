package commons.dto;

import commons.LoginData;

import java.util.List;

public class UpdateRecipeRequest {
    public Long id;
    public String name;
    public List<String> steps;
    public LoginData loginData;
}