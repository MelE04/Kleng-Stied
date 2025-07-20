package test.klengstied;

import kleinestaedte.preset.Logger;
import kleinestaedte.preset.LogLevel;
import test.klengstied.config.ConfigTest;

public class MetaTestingSuite {

    /**
     * The list of tests to run.
     */
    private static final TestCase[] tests = {
        new ConfigTest()
    };

    /**
     * Runs all tests in the test suite.
     */
    public static void main(String[] args) {
        Logger.setMaxLogLevel(LogLevel.INFO);

        for (TestCase test : tests) {
            test.run();
            if (!test.isPassed()) {
                System.err.println("Test " + test.getName() + " failed with error: " + test.getErrorMessage());
            }
        }
    }
}
