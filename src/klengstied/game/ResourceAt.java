package klengstied.game;

import kleinestaedte.preset.Position;

/**
 * Represents a resource placed at a specific position in the game.
 * This class extends the basic Resource functionality by adding positional information.
 * Implements the Placement interface to provide position-related functionality.
 */
public class ResourceAt implements Placement {

    /**
     * The resource that is placed at a specific position.
     */
    private Resource resource;
    /**
     * The position where the resource is placed in the game grid.
     */
    private Position position;

    /**
     * Creates a new ResourceAt instance with the specified resource and position.
     *
     * @param resource The resource to be placed
     * @param position The position where the resource will be placed
     */
    public ResourceAt(Resource resource, Position position) {
        this.resource = resource;
        this.position = position;
    }

    /**
     * Gets the resource that is placed at this position.
     *
     * @return The resource object
     */
    public Resource getResource() {
        return resource;
    }

    /**
     * Gets the position where this resource is placed.
     *
     * @return The position point
     */
    @Override
    public Position getPosition() {
        return position;
    }

    @Override
    public String toString() {
        return "ResourceAt{" + "resource=" + resource + ", position=" + position + '}';
    }
}
