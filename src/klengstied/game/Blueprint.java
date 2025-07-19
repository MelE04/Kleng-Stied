package klengstied.game;

import java.util.ArrayList;
import java.util.List;

import kleinestaedte.preset.ImmutableList;
import kleinestaedte.preset.Position;
import klengstied.util.Pair;

/**
 * Represents a construction blueprint that defines the required resources
 * for constructing a building in the game.
 * This class maintains a list of resources needed for construction and
 * provides methods to manage these requirements.
 *
 * @author Alexander Vorwerk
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
     * Adds a list of required resources to the blueprint.
     *
     * @param resources The resources to add, including their positions
     */
    public void addResources(List<ResourceAt> resources) {
        this.requiredResources.addAll(resources);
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
     * Gets the list of positions of the required resources.
     *
     * @return List of positions
     */
    public ImmutableList<Position> getPositions() {
        ImmutableList<Position> positions = new ImmutableList<>();
        for (ResourceAt resourceAt : requiredResources) {
            positions.add(resourceAt.getPosition());
        }
        return positions;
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

    /**
     * Returns a string representation of the blueprint.
     *
     * @return a string representation of the blueprint
     */
    @Override
    public String toString() {
        return "Blueprint{" + "requiredResources=" + requiredResources + '}';
    }

    /**
     * Clones the blueprint.
     *
     * @return a clone of the blueprint
     */
    @Override
    public Object clone() {
        Object clone = new Blueprint();
        ((Blueprint) clone).addResources(this.requiredResources);
        return clone;
    }

    /**
     * Rotates the blueprint by 90 degrees clockwise.
     */
    public void rotate() {
        rotate(1);
    }

    /**
     * Rotates the blueprint by 90 degrees clockwise times times.
     *
     * @param times the number of times to rotate
     */
    public void rotate(int times) {
        int newRotation = times % 4;
        if ( newRotation % 4 == 0 ) {
            return;
        }

        List<ResourceAt> newResources = new ArrayList<>();

        for (ResourceAt resourceAt : requiredResources) {
            Position pos = resourceAt.getPosition();
            int x = pos.getX();
            int y = pos.getY();

            Position newPos;
            switch (newRotation) {
                case 1:
                    newPos = new Position(y, -x);
                    break;
                case 2:
                    newPos = new Position(-x, -y);
                    break;
                case 3:
                    newPos = new Position(-y, x);
                    break;
                default:
                    throw new IllegalArgumentException("Invalid rotation");
            }

            newResources.add(new ResourceAt(resourceAt.getResource(), newPos));
        }
        requiredResources = newResources;
    }

    /**
     * Converts the blueprint to a 2D array of fields.
     *
     * @return Pair of the 2D array of fields and the anchor of the blueprint
     */
    public Pair<Field[][], Position> toFieldArray() {
        Position min = getMinCoordinates();
        Position max = getMaxCoordinates();
        Field[][] fields = new Field[max.getX() - min.getX() + 1][max.getY() - min.getY() + 1];
        Position anchor = null;
        for (ResourceAt resourceAt : requiredResources) {
            Position pos = resourceAt.getPosition();
            int x = pos.getX();
            int y = pos.getY();
            int newX = x - min.getX();
            int newY = y - min.getY();
            fields[newX][newY] = new Field();
            fields[newX][newY].setResource(resourceAt.getResource());
            if ( x == 0 && y == 0 ) {
                anchor = new Position(newX, newY);
            }
        }
        return new Pair<>(fields, anchor);
    }
}
