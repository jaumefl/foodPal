import client.utils.ConfigUtils;
import commons.Config;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ConfigUtilsTest {

    private ConfigUtils sut;
    private final File testFile = new File("client_config.json");

    /**
     * Makes sure that we start with a new test file everytime.
     */
    @BeforeEach
    public void setup() {
        sut = new ConfigUtils();
        if (testFile.exists()) {
            testFile.delete();
        }
    }

    /**
     * Tests that the config is the same if we write into
     * a file and fetch back.
     */
    @Test
    public void testPersistence() {
        //Create a specific config
        Config expected = new Config();
        expected.serverUrl = "http://production-server.com:1234/";
        expected.language = "Dutch";
        expected.favoriteRecipeIds = List.of(1L, 55L, 100L);

        //Save it to disk
        sut.write(expected);

        //Read it back from the disk
        Config actual = sut.read();

        //The loaded object should match the saved one
        assertEquals(expected.serverUrl, actual.serverUrl);
        assertEquals(expected.language, actual.language);
        assertEquals(expected.favoriteRecipeIds, actual.favoriteRecipeIds);

        //Testing everything together
        assertEquals(expected, actual);
    }

    @Test
    public void testToString() {
        Config config = new Config("http://test.com", "German", List.of(5L));

        String result = config.toString();

        assertTrue(result.contains("http://test.com"));
        assertTrue(result.contains("German"));
    }
}