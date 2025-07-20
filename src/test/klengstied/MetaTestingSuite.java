package test.klengstied;

import java.util.ArrayList;
import java.util.List;

import kleinestaedte.preset.Logger;

import test.klengstied.config.ElementIteratorTest;
import test.klengstied.config.InvalidConfigTest;
import test.klengstied.config.ValidConfigTest;

import test.klengstied.util.PatternMatchingTest;

public class MetaTestingSuite {

    /**
     * The list of tests to run.
     */
    private static final TestCase[] tests = {
        new ElementIteratorTest(),
        new ValidConfigTest(),
        new InvalidConfigTest(),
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

        long startTime = System.currentTimeMillis();
        int passedTests = 0;
        List<String> failedTests = new ArrayList<>();
        for (TestCase test : tests) {
            if (test.runTest()) {
                passedTests++;
            } else {
                failedTests.add(test.getName() + ": " + test.getErrorMessage());
            }
        }

        // Calculate statistics
        long totalTime = System.currentTimeMillis() - startTime;
        double passRate = tests.length > 0 ?
            (double) passedTests / tests.length * 100 : 0;

        // Print summary
        System.out.println("\n" + "=".repeat(60));
        System.out.println("TEST SUITE SUMMARY");
        System.out.println("=".repeat(60));
        System.out.printf("Tests run:      %d%n", tests.length);
        System.out.printf("Tests passed:   %d%n", passedTests);
        System.out.printf("Tests failed:   %d%n", tests.length - passedTests);
        System.out.printf("Pass rate:      %.1f%%%n", passRate);
        System.out.printf("Total time:     %d ms%n", totalTime);

        // Print failed tests if any
        if (!failedTests.isEmpty()) {
            System.out.println("\nFAILED TESTS:");
            for (String failure : failedTests) {
                System.out.println("  • " + failure);
            }
        }

        System.out.println("\n" + (failedTests.isEmpty() ? "ALL TESTS PASSED!" : "SOME TESTS FAILED!"));
        System.out.println("=".repeat(60) + "\n");

        // Exit with appropriate status code
        System.exit(failedTests.isEmpty() ? 0 : 1);
    }
}
