package klengstied.game;

import kleinestaedte.preset.Position;

/**
 * Encapsulates a possible placement move for a building.
 * 
 * @author Melina Eckert
 */
public class PlacementOption {
    /**
     * The blueprint used for placement.
     */
    private Blueprint blueprint;

    /**
     * The anchor point where the building is placed.
     */
    private Position anchor;

    /**
     * Constructs a PlacementOption with the given blueprint and anchor point.
     *
     * @param blueprint the blueprint used for placement
     * @param anchor the anchor point where the building is placed
     */
    public PlacementOption(Blueprint blueprint, Position anchor) {
        this.blueprint = blueprint;
        this.anchor = anchor;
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
     * Returns a string representation of the placement option.
     *
     * @return a string representation of the placement option
     */
    @Override
    public String toString() {
        return "PlacementOption[blueprint=" + blueprint + ", anchor=" + anchor + "]";
    }
}