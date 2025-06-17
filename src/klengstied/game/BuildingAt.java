package klengstied.game;

/**
 * Represents a building placed at a specific position in the game.
 * This class extends the basic Building functionality by adding positional information.
 * Implements the Placement interface to provide position-related functionality.
 */
public class BuildingAt implements Placement {

    /**
     * The building that is placed at a specific position.
     */
    private Building building;
    /**
     * The position where the building is placed in the game grid.
     */
    private Point position;

    /**
     * Creates a new BuildingAt instance with the specified building and position.
     *
     * @param building The building to be placed
     * @param position The position where the building will be placed
     */
    public BuildingAt(Building building, Point position) {
        this.building = building;
        this.position = position;
    }

    /**
     * Gets the building that is placed at this position.
     *
     * @return The building object
     */
    public Building getBuilding() {
        return building;
    }

    /**
     * Gets the position where this building is placed.
     *
     * @return The position point
     */
    @Override
    public Point getPosition() {
        return position;
    }
}
