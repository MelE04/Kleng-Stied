package test.klengstied;

import java.util.concurrent.TimeUnit;

/**
 * Base class for all test cases in the game testing framework.
 * <p>
 * This class provides a standardized way to implement and run tests across the game system.
 * Each test case should extend this class and implement the {@link #run()} method to perform
 * its specific testing logic.
 * </p>
 * <p>
 * The class maintains both instance-level and static test statistics, including:
 * <ul>
 *   <li>Test execution time</li>
 *   <li>Total number of tests run</li>
 *   <li>Number of tests passed</li>
 *   <li>Number of tests failed</li>
 *   <li>Execution time statistics</li>
 * </ul>
 * </p>
 * <p>
 * <strong>Basic Usage:</strong>
 * <pre>{@code
 * public class MyTest extends TestCase {
 *     public MyTest() {
 *         super("My Test Name");
 *     }
 *
 *     @Override
 *     protected void setUp() {
 *         // Initialize test fixtures here
 *     }
 *
 *     @Override
 *     public boolean run() {
 *         try {
 *             incrementTotalTests();
 *             // Test logic here
 *             assertTrue(condition, "Condition should be true");
 *             incrementPassedTests();
 *
 *             return true;
 *         } catch (AssertionError | Exception e) {
 *             fail(e.getMessage());
 *             return false;
 *         }
 *     }
 *
 *     @Override
 *     protected void tearDown() {
 *         // Clean up resources here
 *     }
 * }
 * }</pre>
 * </p>
 */
public abstract class TestCase {

    /** Total number of tests run across all test cases. */
    private static int totalTests = 0;

    /** Number of tests that passed across all test cases. */
    private static int passedTests = 0;

    /** Name of this test case for identification in reports. */
    private final String name;

    /** Whether this test case passed. */
    private boolean passed;

    /**
     * Error message if the test fails.
     * Set when calling {@link #fail(String)}.
     */
    private String errorMessage;

    /** Time taken to execute the test in milliseconds. */
    private long executionTimeMs;

    /**
     * Creates a new test case with the given name.
     *
     * @param name The name of this test case
     */
    public TestCase(String name) {
        this.name = name;
        this.errorMessage = null;
        resetTestCounters();
    }

    /**
     * Resets the test counters to zero.
     * This should be called at the start of a new test run.
     */
    protected void resetTestCounters() {
        totalTests = 0;
        passedTests = 0;
    }

    /**
     * Gets the total number of tests run.
     * This is a static counter that tracks all tests across all test cases.
     *
     * @return The total number of tests run
     */
    protected int getTotalTests() {
        return totalTests;
    }

    /**
     * Gets the number of tests that have passed.
     * This is a static counter that tracks passed tests across all test cases.
     *
     * @return The number of tests that have passed
     */
    protected int getPassedTests() {
        return passedTests;
    }

    /**
     * Increments the total number of tests run.
     * This should be called at the start of each test case.
     */
    protected void incrementTotalTests() {
        totalTests++;
    }

    /**
     * Increments the number of passed tests.
     * This should be called when a test case passes.
     */
    protected void incrementPassedTests() {
        passedTests++;
    }

    /**
     * Marks this test as failed with the provided error message.
     * Should be called when the test encounters an error or fails validation.
     *
     * @param errorMessage The error message explaining why the test failed
     */
    protected void fail(String errorMessage) {
        this.errorMessage = errorMessage;
        this.passed = false;
    }

    /**
     * Prints a summary of the test execution.
     * Includes test counts, pass/fail status, and timing information.
     */
    protected void printTestSummary() {
        System.out.println("\n" + "-".repeat(60));
        System.out.println("TEST SUMMARY: " + getName());
        System.out.println("-".repeat(60));

        if (getTotalTests() > 0) {
            int failedTests = getTotalTests() - getPassedTests();
            double passRate = (getTotalTests() > 0) ?
                (double) getPassedTests() / getTotalTests() * 100 : 0;

            System.out.printf("Total assertions: %d\n", getTotalTests());
            System.out.printf("✓ Passed: %d\n", getPassedTests());
            System.out.printf("✗ Failed: %d\n", failedTests);
            System.out.printf("Pass rate: %.1f%%\n", passRate);
            
            if (failedTests > 0 && getErrorMessage() != null) {
                System.out.println("\nLast error:" +
                    "\n" +
                    "!" + "-".repeat(58) + "!" +
                    "\n! " + getErrorMessage() +
                    "\n" + "!" + "-".repeat(58) + "!");
            }
        } else {
            System.out.println("WARNING: No test assertions were made!");
        }

        System.out.printf("\nExecution time: %d ms\n", executionTimeMs);
        System.out.println("-".repeat(60));
    }

    /**
     * Runs the test case, measuring execution time and handling setup/teardown.
     * This method should not be called directly by test cases.
     * Instead, it is called by the TestCase framework.
     *
     * @return true if the test passed, false otherwise
     */
    public boolean runTest() {
        resetTestCounters();
        long startTime = System.nanoTime();

        try {
            // Run setup
            setUp();

            System.out.println("\n" + "=".repeat(60));
            System.out.println("Running Test Suite: " + getName());
            System.out.println("=".repeat(60) + "\n");

            // Run the test
            boolean result = run();

            // Calculate execution time
            executionTimeMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startTime);

            // Print results
            printTestSummary();

            // Determine if test passed
            this.passed = result && (getPassedTests() == getTotalTests() || getTotalTests() == 0);

            if (this.passed) {
                System.out.printf("\n=== %s passed in %d ms ===\n\n", getName(), executionTimeMs);
            } else {
                System.out.println("\n" + "!" + "-".repeat(58) + "!");
                System.out.println("! TEST FAILED: " + getName());
                if (getErrorMessage() != null) {
                    System.out.println("! Reason: " + getErrorMessage());
                }
                if (getTotalTests() > 0) {
                    System.out.printf("! Passed: %d/%d assertions\n", getPassedTests(), getTotalTests());
                }
                System.out.println("! Time: " + executionTimeMs + " ms");
                System.out.println("!" + "-".repeat(58) + "!\n");
            }

            return this.passed;
        } catch (Exception e) {
            this.passed = false;
            this.errorMessage = "Unexpected exception: " + e.getMessage();
            e.printStackTrace();
            return false;
        } finally {
            try {
                tearDown();
            } catch (Exception e) {
                System.err.println("Error during test teardown: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    /**
     * Executes the test logic.
     * This method must be implemented by concrete test classes to perform their specific testing.
     * The implementation should call {@link #incrementTotalTests()} at the start of each test case,
     * {@link #incrementPassedTests()} for each passing assertion, and {@link #fail(String)}
     * if the test fails any validation.
     *
     * @return true if the test runs successfully without throwing any exceptions, false otherwise.
     *   A return value of true does not necessarily mean the test passed all assertions - it just
     *   indicates that the test completed without throwing any exceptions.
     */
    public abstract boolean run();

    /**
     * Checks if this test has passed.
     *
     * @return true if the test passed, false otherwise
     */
    public boolean isPassed() {
        return passed;
    }

    /**
     * Gets the name of this test case.
     *
     * @return The name of this test case
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the error message if this test failed.
     * Returns null if the test passed.
     *
     * @return The error message explaining why the test failed, or null if the test passed
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    // ===== Test Lifecycle Methods =====

    /**
     * Override this method to set up test fixtures before each test run.
     * This method is called before the test's run() method is executed.
     * The default implementation does nothing.
     */
    protected void setUp() {
        // Default implementation does nothing
    }

    /**
     * Override this method to clean up resources after each test run.
     * This method is called after the test's run() method completes,
     * regardless of whether the test passed or failed.
     * The default implementation does nothing.
     */
    protected void tearDown() {
        // Default implementation does nothing
    }
}
