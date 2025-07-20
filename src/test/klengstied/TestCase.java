package test.klengstied;

/**
 * Base class for all test cases in the game testing framework.
 * <p>
 * This class provides a standardized way to implement and run tests across the game system.
 * Each test case should extend this class and implement the {@link #run()} method to perform
 * its specific testing logic.
 * </p>
 * <p>
 * The class also maintains global test statistics across all test cases, including:
 * - Total number of tests run
 * - Number of tests passed
 * - Number of tests failed
 * </p>
 * <p>
 * Usage example:
 * <pre>
 * public class MyTest extends TestCase {
 *     public MyTest() {
 *         super("My Test Name");
 *     }
 *
 *     {@literal @}Override
 *     public void run() {
 *         try {
 *             // Test logic here
 *             pass();
 *         } catch (Exception e) {
 *             fail(e.getMessage());
 *         }
 *     }
 * }</pre>
 * </p>
 */
public abstract class TestCase {

    private static int totalTests = 0;
    private static int passedTests = 0;

    /**
     * The name of this test case.
     * Used for identification and reporting.
     */
    private String name;

    /**
     * Indicates whether this test has passed.
     * Initialized to false and should be set to true using {@link #pass()} when the test passes.
     */
    private boolean passed;

    /**
     * Error message if the test fails.
     * Set when calling {@link #fail(String)}.
     */
    private String errorMessage;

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
     * Prints a summary of all tests run.
     */
    protected void printTestSummary() {
        System.out.println("\nTest Summary:");
        System.out.println("Total tests: " + totalTests);
        System.out.println("Passed tests: " + passedTests);
        System.out.println("Failed tests: " + (totalTests - passedTests));
    }

    /**
     * Runs the test case.
     * This method should not be called directly by test cases.
     * Instead, it is called by the TestCase framework.
     *
     * @return true if the test passed, false otherwise
     */
    public boolean runTest() {
        resetTestCounters();

        System.out.println("\n=======================================\n" +
                           "Running " + getName() + " Suite\n" +
                           "=======================================\n");

        boolean result = run();
        printTestSummary();

        if (result && getPassedTests() == getTotalTests()) {
            this.passed = true;
            System.out.println("\n=== " + getName() + " passed ===\n");
        } else {
            this.passed = false;
            System.out.println("\nNot all tests passed for " + getName());
            System.out.println("The following error occurred:");
            System.out.println(getErrorMessage());

            System.out.println("\n=== " + getName() + " failed ===\n");
        }

        return this.passed;
    }

    /**
     * Executes the test logic.
     * This method must be implemented by concrete test classes to perform their specific testing.
     * The implementation should call either {@link #pass()} if the test passes or
     * {@link #fail(String)} if the test fails.
     *
     * @return true if the test runs successfully, false otherwise (e.g. due to an exception).
     *   This does not indicate whether the test passed or failed.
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
}
