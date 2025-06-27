package test.klengstied;

/**
 * Base class for all test cases in the game testing framework.
 * <p>
 * This class provides a standardized way to implement and run tests across the game system.
 * Each test case should extend this class and implement the {@link #run()} method to perform
 * its specific testing logic.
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
        this.passed = false;
    }
    
    /**
     * Executes the test logic.
     * This method must be implemented by concrete test classes to perform their specific testing.
     * The implementation should call either {@link #pass()} if the test passes or
     * {@link #fail(String)} if the test fails.
     */
    public abstract void run();

    /**
     * Marks this test as passed.
     * Should be called when the test completes successfully.
     */
    public void pass() {
        this.passed = true;
    }

    /**
     * Marks this test as failed with the provided error message.
     * Should be called when the test encounters an error or fails validation.
     * 
     * @param errorMessage The error message explaining why the test failed
     */
    public void fail(String errorMessage) {
        this.passed = false;
        this.errorMessage = errorMessage;
    }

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
