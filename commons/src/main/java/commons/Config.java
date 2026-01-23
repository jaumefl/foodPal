package commons;

import static org.apache.commons.lang3.builder.ToStringStyle.MULTI_LINE_STYLE;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores the local configuration and server url.
 * All the user's preferences will be stored in a JSON file locally.
 */
public class Config {
    public String serverUrl = "";
    public String language = "";
    public List<String> languageFilter;

    public List<Long> favoriteRecipeIds;
    public List<ShoppingListEntry> shoppingList = new ArrayList<>();
    public List<ShoppingListEntry> pantryList = new ArrayList<>();

    /**
     * creates the config object with user preferences
     * @param serverUrl url of the server used
     * @param language preferred user language
     * @param favorites list of preferred recipes
     */
    public Config(String serverUrl, String language, List<Long> favorites) {
        this.serverUrl = serverUrl;
        this.language = language;
        this.favoriteRecipeIds = favorites;
    }

    /**
     * required for deserialization
     */
    @SuppressWarnings("unused")
    public Config() {}

    /**
     * equals method
     */
    @Override
    public boolean equals(Object obj) {
        return EqualsBuilder.reflectionEquals(this, obj);
    }

    /**
     * hashCode method
     */
    @Override
    public int hashCode() {
        return HashCodeBuilder.reflectionHashCode(this);
    }

    /**
     * toString method
     */
    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, MULTI_LINE_STYLE);
    }
}