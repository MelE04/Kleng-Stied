package test.klengstied.config;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.util.concurrent.Callable;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

import javax.xml.parsers.ParserConfigurationException;
import org.xml.sax.SAXException;

import klengstied.config.Config;
import klengstied.game.Resource;
import klengstied.game.Building;
import klengstied.game.BoardSetup;
import klengstied.game.ResourceAt;
import klengstied.game.BuildingAt;
import kleinestaedte.preset.Position;
import test.klengstied.TestCase;

/**
 * Comprehensive test suite for the Config class.
 * <p>
 * This test suite verifies all aspects of the configuration system including:
 * - Game description parsing
 * - Resource definition validation
 * - Building configuration
 * - Board setup verification
 * - XML file structure
 * </p>
 */
public class ConfigTest extends TestCase {

    public ConfigTest() {
        super("Config Test");
    }

    /**
     * Runs all tests in this test suite.
     * This method is called by the TestCase framework when running the test.
     */
    @Override
    public void run() {
        try {
            System.out.println("\n=======================================\n" +
                             "Running Config Test Suite\n" +
                             "=======================================\n");
            testValidConfigurations();
            testErrorHandling();
            printTestSummary();
        } catch (Exception e) {
            System.err.println("\n=== Config Test Suite Failed ===\n");
            fail(e.getMessage());
        }
        if ( getPassedTests() == getTotalTests() ) {
            pass();
            System.out.println("\n=== All Config tests passed ===\n");
        } else {
            fail("Not all Config tests passed");
            System.out.println("\n=== Not all Config tests passed ===\n");
        }
    }

    /**
     * Tests all valid configuration files in the resources directory.
     *
     * @throws IOException If there's an error reading configuration files
     * @throws ParserConfigurationException If there's an error in XML parsing configuration
     * @throws SAXException If there's an error parsing XML files
     */
    private void testValidConfigurations() throws IOException, ParserConfigurationException, SAXException {
        File configDir = new File("resources/gameconfigs");
        File[] xmlFiles = configDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".xml"));

        if (xmlFiles == null || xmlFiles.length == 0) {
            throw new IOException("No XML files found in resources/gameconfigs/ directory.");
        }

        for (File configFile : xmlFiles) {
            System.out.println(
                "\n=======================================\n" +
                "Testing configuration: " + configFile.getName() + "\n" +
                "=======================================\n"
            );
            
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

    /**
     * Tests the game description section of the configuration.
     * Verifies that the description is properly loaded and formatted.
     *
     * @param config The Config instance to test
     * @throws IOException If the description is invalid
     */
    private static void testGameDescription(Config config) throws IOException {
        System.out.println("\n[TEST] Game description");
        String description = config.getDescription();
        if (description == null || description.isEmpty()) {
            throw new IOException("Game description is null or empty");
        }
        System.out.println("[PASSED] Description loaded successfully");
        System.out.println("Description length: " + description.length());
    }

    /**
     * Tests the resources section of the configuration.
     * Verifies that all resources are properly defined and unique.
     *
     * @param config The Config instance to test
     * @throws IOException If any resource validation fails
     */
    private static void testResources(Config config) throws IOException {
        System.out.println("\n[TEST] Resources");
        Map<String, Resource> resources = config.getResources();
        if (resources == null || resources.isEmpty()) {
            throw new IOException("Resources map is null or empty");
        }

        // Check for duplicate resource names
        Set<String> resourceNames = new HashSet<>();
        for (Map.Entry<String, Resource> entry : resources.entrySet()) {
            String name = entry.getValue().getName();
            if (!resourceNames.add(name)) {
                throw new IOException("Duplicate resource name: " + name);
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

    /**
     * Tests the buildings section of the configuration.
     * Verifies that all buildings are properly defined and unique.
     *
     * @param config The Config instance to test
     * @throws IOException If any building validation fails
     */
    private static void testBuildings(Config config) throws IOException {
        System.out.println("\n[TEST] Buildings");
        Map<String, Building> buildings = config.getBuildings();
        if (buildings == null || buildings.isEmpty()) {
            throw new IOException("Buildings map is null or empty");
        }

        // Check for duplicate building names
        Set<String> buildingNames = new HashSet<>();
        for (Map.Entry<String, Building> entry : buildings.entrySet()) {
            String name = entry.getValue().getName();
            if (!buildingNames.add(name)) {
                throw new IOException("Duplicate building name: " + name);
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

    /**
     * Tests the board setup section of the configuration.
     * Verifies that the board is properly configured with valid dimensions and placements.
     *
     * @param config The Config instance to test
     * @throws IOException If any board setup validation fails
     */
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

    /**
     * Tests the XML file structure and parsing.
     * Verifies that the XML file is well-formed and contains all required elements.
     *
     * @param config The Config instance to test
     * @throws IOException If any XML validation fails
     */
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

    /**
     * Tests error handling by creating and testing invalid XML configurations.
     * Each test creates a temporary XML file with specific invalid content
     * to verify that the Config class properly handles and reports errors.
     *
     * @throws IOException If there's an error creating temporary files
     * @throws SAXException If there's an error parsing XML
     * @throws ParserConfigurationException If there's an error in XML parsing configuration
     */
    private void testErrorHandling() throws IOException, SAXException, ParserConfigurationException {
        System.out.println("\n=======================================\n" +
                          "Testing error handling with invalid XML files\n" +
                          "=======================================\n");
        runInvalidConfigTest("Missing XML file", () -> testMissingFile());
        runInvalidConfigTest("Invalid XML structure", () -> testInvalidXmlStructure());
        runInvalidConfigTest("Missing description", () -> testMissingDescription());
        runInvalidConfigTest("Invalid resource definition", () -> testInvalidResourceDefinition());
        runInvalidConfigTest("Invalid building definition", () -> testInvalidBuildingDefinition());
        runInvalidConfigTest("Invalid board dimensions", () -> testInvalidBoardDimensions());
    }

    /**
     * Helper method to run an invalid config test and handle its execution.
     * This method ensures proper test counter incrementing and error handling.
     *
     * @param testName The name of the test for reporting
     * @param test The test method to execute, which returns a boolean indicating success/failure
     */
    private void runInvalidConfigTest(String testName, Callable<Boolean> test) {
        incrementTotalTests();
        System.out.println("\n[TEST] " + testName);
        try {
            if (test.call()) {
                incrementPassedTests();
            }
        } catch (Exception e) {
            System.err.println("[FAILED] " + testName + " - " + e.getMessage());
        }
    }

    /**
     * Tests handling of a missing XML file.
     * Should throw IOException for non-existent file.
     */
    private boolean testMissingFile() {
        try {
            new Config(new FileReader("nonexistent.xml"));
            throw new AssertionError("Should have thrown exception for missing file");
        } catch (IOException e) {
            System.out.println("[PASSED] Missing XML file test");
            return true;
        } catch (Exception e) {
            System.err.println("[FAILED] Missing XML file test - " + e.getMessage());
            return false;
        }
    }

    /**
     * Tests handling of invalid XML structure (missing root element).
     */
    private boolean testInvalidXmlStructure() {
        String invalidXml = "<KleineStaedteGameConfiguration version=\"1\">\n" +
                         "  <Resource name=\"Test\" emoji=\"🌲\" color=\"#00FF00\"/>\n";
        return testInvalidConfig(invalidXml, "Invalid XML structure", 
            "XML document structures must start and end within the same entity.");
    }

    /**
     * Tests handling of missing description section.
     */
    private boolean testMissingDescription() {
        String invalidXml = "<KleineStaedteGameConfiguration version=\"1\">\n" +
                         "  <Resource name=\"TestResource\" emoji=\"🌲\" color=\"#00FF00\"/>\n" +
                         "  <Building name=\"TestBuilding\" emoji=\"⬡\" color=\"#0000FF\">\n" +
                         "    <Blueprint>\n" +
                         "      <ResourceAt resource=\"TestResource\" x=\"0\" y=\"0\"/>\n" +
                         "    </Blueprint>\n" +
                         "    <Effects>\n" +
                         "      <FlatPointsEffect points=\"1\"/>\n" +
                         "    </Effects>\n" +
                         "  </Building>\n" +
                         "  <Board width=\"2\" height=\"2\"/>\n" +
                         "</KleineStaedteGameConfiguration>";
        return testInvalidConfig(invalidXml, "Missing description", "Description not found.");
    }

    /**
     * Tests handling of invalid resource definition (missing emoji).
     */
    private boolean testInvalidResourceDefinition() {
        String invalidXml = "<KleineStaedteGameConfiguration version=\"1\">\n" +
                         "  <Description>Test</Description>\n" +
                         "  <Resource name=\"TestResource\" color=\"#00FF00\"/>\n" +
                         "  <Building name=\"TestBuilding\" emoji=\"⬡\" color=\"#0000FF\">\n" +
                         "    <Blueprint>\n" +
                         "      <ResourceAt resource=\"TestResource\" x=\"0\" y=\"0\"/>\n" +
                         "    </Blueprint>\n" +
                         "    <Effects>\n" +
                         "      <FlatPointsEffect points=\"1\"/>\n" +
                         "    </Effects>\n" +
                         "  </Building>\n" +
                         "  <Board width=\"2\" height=\"2\"/>\n" +
                         "</KleineStaedteGameConfiguration>";
        return testInvalidConfig(invalidXml, "Invalid resource definition", "Required attribute 'emoji' not found or empty in element 'Resource'.");
    }

    /**
     * Tests handling of invalid building definition (missing blueprint).
     */
    private boolean testInvalidBuildingDefinition() {
        String invalidXml = "<KleineStaedteGameConfiguration version=\"1\">\n" +
                         "  <Description>Test</Description>\n" +
                         "  <Resource name=\"TestResource\" emoji=\"🌲\" color=\"#00FF00\"/>\n" +
                         "  <Building name=\"TestBuilding\" emoji=\"⬡\" color=\"#0000FF\">\n" +
                         "    <!-- Missing Blueprint section -->\n" +
                         "    <Effects>\n" +
                         "      <FlatPointsEffect points=\"1\"/>\n" +
                         "    </Effects>\n" +
                         "  </Building>\n" +
                         "  <Board width=\"2\" height=\"2\"/>\n" +
                         "</KleineStaedteGameConfiguration>";
        return testInvalidConfig(invalidXml, "Invalid building definition - missing blueprint", "Blueprint for building TestBuilding not found.");
    }

    /**
     * Tests handling of invalid board dimensions (too small).
     */
    private boolean testInvalidBoardDimensions() {
        String invalidXml = "<KleineStaedteGameConfiguration version=\"1\">\n" +
                         "  <Description>Test</Description>\n" +
                         "  <Resource name=\"TestResource\" emoji=\"🌲\" color=\"#00FF00\"/>\n" +
                         "  <Building name=\"TestBuilding\" emoji=\"⬡\" color=\"#0000FF\">\n" +
                         "    <Blueprint>\n" +
                         "      <ResourceAt resource=\"TestResource\" x=\"0\" y=\"0\"/>\n" +
                         "    </Blueprint>\n" +
                         "    <Effects>\n" +
                         "      <FlatPointsEffect points=\"1\"/>\n" +
                         "    </Effects>\n" +
                         "  </Building>\n" +
                         "  <Board width=\"1\" height=\"1\"/>\n" +  // Invalid: minimum size is 2x2
                         "</KleineStaedteGameConfiguration>";
        return testInvalidConfig(invalidXml, "Invalid board dimensions - too small", "The dimensions of the board must be at least 2x2.");
    }

    /**
     * Helper method to test invalid configurations.
     * Creates a temporary file with the provided XML content and verifies that
     * the Config constructor throws an appropriate exception.
     *
     * @param xmlContent The invalid XML content to test
     * @param testName The name of the test case for reporting
     * @param expectedException The expected exception message
     */
    private boolean testInvalidConfig(String xmlContent, String testName, String expectedException) {
        File tempFile = null;
        try {
            // Create temporary file with the test XML content
            tempFile = File.createTempFile("invalid-config-", ".xml");
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {
                writer.write(xmlContent);
            }

            // Try to create a Config instance with the invalid XML
            new Config(new FileReader(tempFile));
            
            // If we get here, the test should fail as we expected an exception
            System.err.println("[FAILED] " + testName + " - Expected exception not thrown");
            return false;
        } catch (Exception e) {
            // Check if the exception message contains the expected text
            String errorMessage = e.getMessage() != null ? e.getMessage() : "";
            if (errorMessage.contains(expectedException) || 
                (e.getCause() != null && e.getCause().getMessage() != null && 
                 e.getCause().getMessage().contains(expectedException))) {
                System.out.println("[PASSED] " + testName);
                System.out.println("  Expected: " + expectedException);
                System.out.println("  Got: " + errorMessage);
                return true;
            } else {
                // Unexpected exception type or message
                System.err.println("[FAILED] " + testName + " - Unexpected exception: " + e.getClass().getName());
                System.err.println("  Expected to contain: " + expectedException);
                System.err.println("  Actual message: " + errorMessage);
                if (e.getCause() != null && e.getCause().getMessage() != null) {
                    System.err.println("  Caused by: " + e.getCause().getMessage());
                }
                return false;
            }
        } finally {
            // Clean up the temporary file
            if (tempFile != null && tempFile.exists() && !tempFile.delete()) {
                System.err.println("Warning: Could not delete temporary file: " + tempFile.getAbsolutePath());
            }
        }
    }
}