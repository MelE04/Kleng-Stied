package klengstied.game;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a construction blueprint that defines the required resources
 * for constructing a building in the game.
 * This class maintains a list of resources needed for construction and
 * provides methods to manage these requirements.
 */
public class Blueprint {
    
    /**
     * List of resources required for construction, each with its position.
     */
    private List<ResourceAt> requiredResources;

    /**
     * Creates a new empty Blueprint.
     */
    public Blueprint() {
        this.requiredResources = new ArrayList<>();
    }

    /**
     * Adds a required resource to the blueprint.
     *
     * @param resource The resource to add, including its position
     */
    public void addResource(ResourceAt resource) {
        this.requiredResources.add(resource);
    }

    /**
     * Gets the list of required resources for construction.
     * Each resource includes its position information.
     *
     * @return List of required resources
     */
    public List<ResourceAt> getRequiredResources() {
        return this.requiredResources;
    }
}
