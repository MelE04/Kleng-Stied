package test.klengstied.config;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import klengstied.config.Config;

import klengstied.game.Building;
import klengstied.game.Resource;

import test.klengstied.TestCase;

/**
 * Test suite for validating error handling of invalid configuration files.
 * This class tests various error conditions and invalid inputs.
 */
public class InvalidConfigTest extends TestCase {

    public InvalidConfigTest() {
        super("Invalid Config Test");
    }

    @Override
    public boolean run() {
        try {
            testMissingFile();
            testErrorHandling();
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
     * Tests handling of a missing XML file.
     * Should throw IOException for non-existent file.
     */
    private boolean testMissingFile() {
        incrementTotalTests();
        try {
            new Config(new FileReader("nonexistent.xml"));
            System.err.println("[FAILED] Missing XML file test - Expected exception not thrown");
            return false;
        } catch (Exception e) {
            // Check if this is an IOException or a wrapped IOException
            // Use a counter to prevent infinite loops in case of circular references
            final int MAX_CAUSE_CHAIN_LENGTH = 20;
            int chainLength = 0;
            Throwable cause = e;

            while (cause != null && !(cause instanceof IOException) && chainLength < MAX_CAUSE_CHAIN_LENGTH) {
                cause = cause.getCause();
                chainLength++;
            }

            if (chainLength >= MAX_CAUSE_CHAIN_LENGTH) {
                System.err.println("[FAILED] Missing XML file test - Exception chain too long, possible circular reference");
                return false;
            }

            if (cause != null) {
                // If we found an IOException, the test passes
                incrementPassedTests();
                System.out.println("[PASSED] Missing XML file test");
                return true;
            } else {
                // If we get here, the exception wasn't an IOException
                System.err.println("[FAILED] Missing XML file test - Expected IOException but got: " + e.getClass().getName());
                System.err.println("  Message: " + (e.getMessage() != null ? e.getMessage() : "No message"));
                if (e.getCause() != null) {
                    System.err.println("  Caused by: " + e.getCause().getClass().getName() + ": " +
                                     (e.getCause().getMessage() != null ? e.getCause().getMessage() : "No message"));
                }
                return false;
            }
        }
    }

    /**
     * Tests error handling by creating and testing invalid XML configurations.
     * Uses a data provider pattern to test multiple invalid configurations.
     */
    private void testErrorHandling() throws Exception {
        Object[][] testData = invalidConfigTestData();
        for (Object[] testCase : testData) {
            String testName = (String) testCase[0];
            String xmlContent = (String) testCase[1];
            String expectedError = (String) testCase[2];

            // Execute test and handle result
            incrementTotalTests();
            if (testInvalidConfig(xmlContent, testName, expectedError)) {
                incrementPassedTests();
            }
        }
    }

    /**
     * Helper method to test invalid configurations.
     * Creates a temporary file with the provided XML content and verifies that
     * the Config constructor throws an appropriate exception.
     */
    private boolean testInvalidConfig(String xmlContent, String testName, String expectedException) {
        File tempFile = null;
        try {
            // Create temporary file with the test XML content
            tempFile = File.createTempFile("invalid-config-", ".xml");
            BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile));
            writer.write(xmlContent);
            writer.close();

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

    /**
     * Data provider for invalid configuration tests.
     * Each entry contains:
     * - Test name
     * - XML content
     * - Expected error message
     * - Custom test method (optional)
     */
    private Object[][] invalidConfigTestData() {
        return new Object[][] {
            // Test invalid XML structure
            {
                "Invalid XML structure",
                "<KleineStaedteGameConfiguration version=\"1\">\n" +
                "  <Resource name=\"Test\" emoji=\"🌲\" color=\"#00FF00\"/>",
                "XML document structures must start and end within the same entity.",
                null
            },

            // Test missing description
            {
                "Missing description",
                "<KleineStaedteGameConfiguration version=\"1\">\n" +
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
                "</KleineStaedteGameConfiguration>",
                "Description not found.",
                null
            },

            // Test invalid resource definition (missing emoji)
            {
                "Invalid resource definition",
                "<KleineStaedteGameConfiguration version=\"1\">\n" +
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
                "</KleineStaedteGameConfiguration>",
                "Required attribute 'emoji' not found or empty in element 'Resource'.",
                null
            },

            // Test invalid building definition (missing blueprint)
            {
                "Invalid building definition - missing blueprint",
                "<KleineStaedteGameConfiguration version=\"1\">\n" +
                "  <Description>Test</Description>\n" +
                "  <Resource name=\"TestResource\" emoji=\"🌲\" color=\"#00FF00\"/>\n" +
                "  <Building name=\"TestBuilding\" emoji=\"⬡\" color=\"#0000FF\">\n" +
                "    <!-- Missing Blueprint section -->\n" +
                "    <Effects>\n" +
                "      <FlatPointsEffect points=\"1\"/>\n" +
                "    </Effects>\n" +
                "  </Building>\n" +
                "  <Board width=\"2\" height=\"2\"/>\n" +
                "</KleineStaedteGameConfiguration>",
                "Blueprint for building TestBuilding not found.",
                null
            },

            // Test invalid board dimensions (too small)
            {
                "Invalid board dimensions - too small",
                "<KleineStaedteGameConfiguration version=\"1\">\n" +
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
                "</KleineStaedteGameConfiguration>",
                "The dimensions of the board must be at least 2x2.",
                null
            }
        };
    }
}
