package test.klengstied.config;

import klengstied.config.Config;
import klengstied.game.Resource;
import test.klengstied.TestCase;
import klengstied.game.BoardSetup;
import klengstied.game.Building;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import javax.xml.parsers.ParserConfigurationException;
import org.xml.sax.SAXException;

public class ConfigTest extends TestCase {

    public ConfigTest() {
        super("ConfigTest");
    }

    @Override
    public void run() {
        try {
            runTests();
            pass();
        } catch (Exception e) {
            fail(e.getMessage());
        }
    }

    public static void runTests() throws IOException, ParserConfigurationException, SAXException {
        File configDir = new File("resources/gameconfigs");
        File[] xmlFiles = configDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".xml"));
        
        if (xmlFiles == null || xmlFiles.length == 0) {
            throw new IOException("No XML files found in resources/gameconfigs directory");
        }
        
        for (File configFile : xmlFiles) {
            System.out.println(
                "=======================================\n" +
                "Testing configuration: " + configFile.getName() + "\n" +
                "=======================================\n"
            );
            Config config = new Config(configFile);
            
            // Test game description
            System.out.println("\n[TEST] Game description");
            String description = config.getDescription();
            if (description == null || description.isEmpty()) {
                throw new IOException("Game description is null or empty");
            }
            System.out.println("[PASSED] Description loaded successfully");

            // Test resources
            System.out.println("\n[TEST] Resources");
            Map<String, Resource> resources = config.getResources();
            if (resources == null || resources.isEmpty()) {
                throw new IOException("Resources map is null or empty");
            }
            System.out.println("[PASSED] Resources loaded successfully");
            System.out.println("Number of resources: " + resources.size());

            // Test buildings
            System.out.println("\n[TEST] Buildings");
            Map<String, Building> buildings = config.getBuildings();
            if (buildings != null && !buildings.isEmpty()) {
                System.out.println("[PASSED] Buildings loaded successfully");
                System.out.println("Number of buildings: " + buildings.size());
            } else {
                System.out.println("[FAILED] Buildings map is null or empty");
            }

            // Test board setup
            System.out.println("\n[TEST] Board Setup");
            BoardSetup boardSetup = config.getBoardSetup();
            if (boardSetup == null) {
                throw new IOException("Board setup is null");
            }
            System.out.println("[PASSED] Board setup loaded successfully");
            System.out.println("Board dimensions: " + boardSetup.getWidth() + "x" + boardSetup.getHeight());
        }
    }
}
