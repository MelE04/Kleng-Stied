package test.klengstied.config;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.xml.parsers.ParserConfigurationException;

import klengstied.config.BoardSetup;
import klengstied.config.Config;

import klengstied.game.Building;
import klengstied.game.BuildingAt;
import klengstied.game.Resource;
import klengstied.game.ResourceAt;

import kleinestaedte.preset.Position;

import org.xml.sax.SAXException;

import test.klengstied.TestCase;

/**
 * Test suite for validating correct configuration files.
 * This class tests all aspects of valid game configurations.
 */
public class ValidConfigTest extends TestCase {

    public ValidConfigTest() {
        super("Valid Config Test");
    }

    @Override
    public boolean run() {
        try {
            testValidConfigurations();
            return true;
        } catch (Exception e) {
            fail(e.getMessage());
            return false;
        }
    }

    @Override
    protected void tearDown() {
        Resource.clearStaticState();
        Building.clearStaticState();
    }

    /**
     * Tests all valid configuration files in the resources directory.
     */
    private void testValidConfigurations() throws IOException, ParserConfigurationException, SAXException {
        File configDir = new File("resources/gameconfigs");
        File[] xmlFiles = configDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".xml"));

        if (xmlFiles == null || xmlFiles.length == 0) {
            throw new IOException("No XML files found in resources/gameconfigs/ directory.");
        }

        for (File configFile : xmlFiles) {
            System.out.println("\n=== Testing configuration: " + configFile.getName() + " ===\n");
            
            incrementTotalTests();
            try {
                Config config = new Config(new FileReader(configFile));
                testGameDescription(config);
                testResources(config);
                testBuildings(config);
                testBoardSetup(config);
                testFileStructure(config);

                incrementPassedTests();
                System.out.println("\n=== All tests passed for: " + configFile.getName() + " ===\n");
            } catch (Exception e) {
                System.err.println("\n=== Test failed for: " + configFile.getName() + " ===\n");
                System.err.println("Error: " + e.getMessage());
                throw e;
            } finally {
                // Clear static state in resource and building classes
                Resource.clearStaticState();
                Building.clearStaticState();
            }
        }
    }

    private static void testGameDescription(Config config) throws IOException {
        System.out.println("\n[TEST] Game description");
        String description = config.getDescription();
        if (description == null || description.isEmpty()) {
            throw new IOException("Game description is null or empty");
        }
        System.out.println("[PASSED] Description loaded successfully");
        System.out.println("Description length: " + description.length());
    }

    private static void testResources(Config config) throws IOException {
        System.out.println("\n[TEST] Resources");
        Map<String, Resource> resources = config.getResources();
        if (resources == null || resources.isEmpty()) {
            throw new IOException("Resources map is null or empty");
        }

        // Check for duplicate resource names
        Set<String> resourceNames = new HashSet<>();
        for (String name : resources.keySet()) {
            if (!resourceNames.add(name.toLowerCase())) {
                throw new IOException("Duplicate resource name (case-insensitive): " + name);
            }
        }

        // Validate each resource
        for (Resource resource : resources.values()) {
            if (resource.getName() == null || resource.getName().isEmpty()) {
                throw new IOException("Resource has empty name");
            }
            if (resource.getEmoji() == null) {
                throw new IOException("Resource has null emoji");
            }
            if (resource.getColor() == null) {
                throw new IOException("Resource has null color");
            }
        }

        System.out.println("[PASSED] Resources loaded successfully");
        System.out.println("Number of unique resources: " + resources.size());
    }

    private static void testBuildings(Config config) throws IOException {
        System.out.println("\n[TEST] Buildings");
        Map<String, Building> buildings = config.getBuildings();
        if (buildings == null || buildings.isEmpty()) {
            throw new IOException("Buildings map is null or empty");
        }

        // Check for duplicate building names
        Set<String> buildingNames = new HashSet<>();
        for (String name : buildings.keySet()) {
            if (!buildingNames.add(name.toLowerCase())) {
                throw new IOException("Duplicate building name (case-insensitive): " + name);
            }
        }

        // Validate each building
        for (Building building : buildings.values()) {
            if (building.getName() == null || building.getName().isEmpty()) {
                throw new IOException("Building has empty name");
            }
            if (building.getEmoji() == null) {
                throw new IOException("Building has null emoji");
            }
            if (building.getColor() == null) {
                throw new IOException("Building has null color");
            }
            if (building.getBlueprint() == null) {
                throw new IOException("Building has null blueprint");
            }
            if (building.getEffects() == null) {
                throw new IOException("Building has no effect list");
            }
        }

        System.out.println("[PASSED] Buildings loaded successfully");
        System.out.println("Number of unique buildings: " + buildings.size());
    }

    private static void testBoardSetup(Config config) throws IOException {
        System.out.println("\n[TEST] Board Setup");
        BoardSetup boardSetup = config.getBoardSetup();
        if (boardSetup == null) {
            throw new IOException("Board setup is null");
        }

        // Validate board dimensions
        if (boardSetup.getWidth() < 2 || boardSetup.getHeight() < 2) {
            throw new IOException("Board dimensions are too small (minimum 2x2)");
        }

        // Validate resource placements
        for (ResourceAt resource : boardSetup.getResources()) {
            Position pos = resource.getPosition();
            if (pos.getX() < 0 || pos.getX() >= boardSetup.getWidth() ||
                pos.getY() < 0 || pos.getY() >= boardSetup.getHeight()) {
                throw new IOException("Resource placed outside board bounds: " + pos.getX() + "," + pos.getY());
            }
        }

        // Validate building placements
        for (BuildingAt building : boardSetup.getBuildings()) {
            Position pos = building.getPosition();
            if (pos.getX() < 0 || pos.getX() >= boardSetup.getWidth() ||
                pos.getY() < 0 || pos.getY() >= boardSetup.getHeight()) {
                throw new IOException("Building placed outside board bounds: " + pos.getX() + "," + pos.getY());
            }
        }

        System.out.println("[PASSED] Board setup is valid");
        System.out.println("Board dimensions: " + boardSetup.getWidth() + "x" + boardSetup.getHeight());
        System.out.println("Initial resources: " + boardSetup.getResources().size());
        System.out.println("Initial buildings: " + boardSetup.getBuildings().size());
    }

    private static void testFileStructure(Config config) throws IOException {
        System.out.println("\n[TEST] File Structure");

        // The Config constructor already validates most of the XML structure,
        // so we just need to verify that we can access all required elements
        if (config.getDescription() == null) {
            throw new IOException("Missing game description in XML");
        }
        if (config.getResources().isEmpty()) {
            throw new IOException("Missing resources section in XML");
        }
        if (config.getBuildings().isEmpty()) {
            throw new IOException("Missing buildings section in XML");
        }
        if (config.getBoardSetup() == null) {
            throw new IOException("Missing board setup section in XML");
        }

        System.out.println("[PASSED] XML file structure is valid");
    }
}
