package klengstied.game;

import kleinestaedte.preset.Position;

/**
 * Encapsulates a possible placement move for a building.
 * 
 * @author Melina Eckert
 */
public class PlacementOption {
    private Blueprint blueprint;
    private Position anchor;

    /**
     * The rotation of the blueprint.
     *
     * 0 = no rotation
     * 1 = 90 degrees clockwise
     * 2 = 180 degrees clockwise
     * 3 = 270 degrees clockwise
     */
    private int rotation;

    /**
     * Constructs a PlacementOption with the given blueprint and anchor point.
     * The rotation is set to 0 (no rotation).
     *
     * @param blueprint the blueprint used for placement
     * @param anchor the anchor point where the building is placed
     */
    public PlacementOption(Blueprint blueprint, Position anchor) {
        this(blueprint, anchor, 0);
    }

    /**
     * Constructs a PlacementOption with the given blueprint, anchor point and rotation.
     *
     * @param blueprint the blueprint used for placement
     * @param anchor the anchor point where the building is placed
     * @param rotation the rotation of the blueprint
     */
    public PlacementOption(Blueprint blueprint, Position anchor, int rotation) {
        this.blueprint = blueprint;
        this.anchor = anchor;
        this.rotation = rotation;
    }

    /**
     * Returns the blueprint used for placement.
     *
     * @return the blueprint used for placement
     */
    public Blueprint getBlueprint() {
        return blueprint;
    }

    /**
     * Sets the blueprint used for placement.
     *
     * @param blueprint the blueprint used for placement
     */
    public void setBlueprint(Blueprint blueprint) {
        this.blueprint = blueprint;
    }

    /**
     * Returns the anchor point.
     *
     * @return the anchor point
     */
    public Position getAnchor() {
        return anchor;
    }

    /**
     * Sets the anchor point.
     *
     * @param anchor the anchor point
     */
    public void setAnchor(Position anchor) {
        this.anchor = anchor;
    }

    /**
     * Returns the rotation of the blueprint.
     *
     * @return the rotation of the blueprint
     */
    public int getRotation() {
        return rotation;
    }

    /**
     * Sets the rotation of the blueprint.
     *
     * @param rotation the rotation of the blueprint
     */
    public void setRotation(int rotation) {
        this.rotation = rotation;
    }

    /**
     * Returns a string representation of the placement option.
     *
     * @return a string representation of the placement option
     */
    @Override
    public String toString() {
        return "PlacementOption[blueprint=" + blueprint + ", anchor=" + anchor + ", rotation=" + rotation + "]";
    }
}