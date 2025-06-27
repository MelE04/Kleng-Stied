package test.klengstied;

import test.klengstied.config.ConfigTest;

public class MetaTestSuite {

    /**
     * Runs all tests in the test suite.
     */
    public static void main(String[] args) {
        try {
            ConfigTest.runTests();
            System.out.println("All tests passed successfully!");
        } catch (Exception e) {
            System.err.println("Test failed: " + e.getMessage());
            System.exit(1);
        }
    }
}
