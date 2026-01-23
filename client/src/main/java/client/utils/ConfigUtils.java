package client.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import commons.Config;
import java.io.File;
import java.io.IOException;

public class ConfigUtils {

    private static final File CONFIG_FILE =
            new File(System.getProperty("user.home"), ".clientConfig.json");

    /**
     * Serializes the config files and writes it into CONFIG_FILE.
     * Creates the file in case it does not exist.
     * @param config the preferences user has (language, url, favourite recipes)
     */
    public void write(Config config) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            mapper.writeValue(CONFIG_FILE, config);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Loads the config from CONFIG_FILE (local file from disk).
     * @return the config object created
     */
    public Config read() {
        ObjectMapper mapper = new ObjectMapper();
        try {
            if (CONFIG_FILE.exists()) {
                return mapper.readValue(CONFIG_FILE, Config.class);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        // Return default config if file doesn't exist
        return new Config();
    }
}