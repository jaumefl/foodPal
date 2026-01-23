package client.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import commons.Config;
import java.io.File;
import java.io.IOException;

public class ConfigUtils {

    private final File configFile;

    public ConfigUtils() {
        this(new File(System.getProperty("user.home"), ".clientConfig.json"));
    }

    public ConfigUtils(File configFile) {
        this.configFile = configFile;
    }

    public void write(Config config) {
        try {
            new ObjectMapper().writeValue(configFile, config);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public Config read() {
        try {
            if (configFile.exists()) {
                return new ObjectMapper().readValue(configFile, Config.class);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return new Config();
    }
}