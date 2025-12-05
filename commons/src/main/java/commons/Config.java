package commons;

import static org.apache.commons.lang3.builder.ToStringStyle.MULTI_LINE_STYLE;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

/**
 * Stores the local configuration and server url.
 * All the user's preferences will be stored in a JSON file locally.
 */
public class Config {
    public String serverUrl = "http://localhost:8080";
    public String language = "";

    public List<Long> favoriteRecipeIds;

    public Config(String serverUrl, String language, List<Long> favorites) {
        this.serverUrl = serverUrl;
        this.language = language;
        this.favoriteRecipeIds = favorites;
    }
    //required for deserialization
    @SuppressWarnings("unused")
    private Config() {}

    @Override
    public boolean equals(Object obj) {
        return EqualsBuilder.reflectionEquals(this, obj);
    }

    @Override
    public int hashCode() {
        return HashCodeBuilder.reflectionHashCode(this);
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, MULTI_LINE_STYLE);
    }
}