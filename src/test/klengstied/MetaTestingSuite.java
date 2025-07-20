package test.klengstied;

import kleinestaedte.preset.Logger;
import test.klengstied.config.ConfigTest;
import test.klengstied.util.PatternMatchingTest;

public class MetaTestingSuite {

    /**
     * The list of tests to run.
     */
    private static final TestCase[] tests = {
        new ConfigTest(),
        new PatternMatchingTest()
    };

    /**
     * Runs all tests in the test suite.
     */
    public static void main(String[] args) {
        try {
            // Redirect logger output to /dev/null (we don't want to see the logger output)
            Logger.setPrintStreams(new java.io.PrintStream("/dev/null"),
                               new java.io.PrintStream("/dev/null"),
                               false);
        } catch (java.io.FileNotFoundException e) {
            // Fallback to system out/err if /dev/null is not available
            Logger.setPrintStreams(System.out, System.err, false);
        }

        for (TestCase test : tests) {
            if (!test.runTest()) {
                break;
            }
        }
    }
}
