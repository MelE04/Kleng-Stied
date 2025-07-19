package klengstied.game;

import kleinestaedte.preset.Position;

/**
 * Represents a resource placed at a specific position in the game.
 * This class extends the basic Resource functionality by adding positional information.
 *
 * @author Alexander Vorwerk
 */
public class ResourceAt {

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
     * Gets the resource that is placed at the specific position.
     *
     * @return The resource object
     */
    public Resource getResource() {
        return resource;
    }

    /**
     * Gets the position where the resource is placed.
     *
     * @return The position point
     */
    public Position getPosition() {
        return position;
    }

    /**
     * Returns a string representation of the resource at a specific position.
     *
     * @return a string representation of the resource at the specified position
     */
    @Override
    public String toString() {
        return "ResourceAt{" + "resource=" + resource + ", position=" + position + '}';
    }
}
