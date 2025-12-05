package client.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import commons.Config;
import java.io.File;
import java.io.IOException;

public class ConfigUtils {

    private static final File CONFIG_FILE = new File("clientConfig.json");

    public void write(Config config) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            mapper.writeValue(CONFIG_FILE, config);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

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