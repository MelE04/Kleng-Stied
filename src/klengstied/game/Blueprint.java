package klengstied.game;

import java.util.ArrayList;
import java.util.List;

import kleinestaedte.preset.Position;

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

    /**
     * Gets the minimum coordinates of the blueprint.
     *
     * @return Point representing the minimum coordinates
     */
    public Position getMinCoordinates() {
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        for (ResourceAt resourceAt : requiredResources) {
            int x = resourceAt.getPosition().getX();
            int y = resourceAt.getPosition().getY();
            if (x < minX) {
                minX = x;
            }
            if (y < minY) {
                minY = y;
            }
        }
        return new Position(minX, minY);
    }

    /**
     * Gets the maximum coordinates of the blueprint.
     *
     * @return Point representing the maximum coordinates
     */
    public Position getMaxCoordinates() {
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        for (ResourceAt resourceAt : requiredResources) {
            int x = resourceAt.getPosition().getX();
            int y = resourceAt.getPosition().getY();
            if (x > maxX) {
                maxX = x;
            }
            if (y > maxY) {
                maxY = y;
            }
        }
        return new Position(maxX, maxY);
    }

    /**
     * Gets the width of the blueprint.
     *
     * @return int representing the width
     */
    public int getWidth() {
        Position min = getMinCoordinates();
        Position max = getMaxCoordinates();
        return max.getX() - min.getX() + 1;
    }

    /**
     * Gets the height of the blueprint.
     *
     * @return int representing the height
     */
    public int getHeight() {
        Position min = getMinCoordinates();
        Position max = getMaxCoordinates();
        return max.getY() - min.getY() + 1;
    }
}
