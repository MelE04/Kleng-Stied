package klengstied.config;

/**
 * An exception that is thrown when an invalid configuration file is encountered.
 * This exception extends {@link RuntimeException}, indicating a serious issue during runtime
 * related to configuration.
 *
 * @author Alexander Vorwerk
 */
public class InvalidConfigException extends RuntimeException {

    /**
     * Constructs a new InvalidConfigException with a default error message indicating 
     * that an invalid configuration file was provided.
     */
    public InvalidConfigException() {
        super("Invalid configuration file provided.");
    }

    /**
     * Constructs a new InvalidConfigException with a specified detail message.
     * This message includes additional context about the invalid configuration encountered.
     *
     * @param message the detail message providing specific information about the invalid configuration
     */
    public InvalidConfigException(String message) {
        super("Invalid configuration file provided: " + message);
    }
}
