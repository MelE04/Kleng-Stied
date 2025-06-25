package klengstied.game;

import kleinestaedte.preset.Position;

/**
 * Encapsulates a possible placement move for a building.
 */
public class PlacementOption {
    private Blueprint blueprint;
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

    /** Returns the blueprint used for placement. */
    public Blueprint getBlueprint() {
        return blueprint;
    }

    /** Sets the blueprint used for placement. */
    public void setBlueprint(Blueprint blueprint) {
        this.blueprint = blueprint;
    }

    /** Returns the anchor point. */
    public Position getAnchor() {
        return anchor;
    }

    /** Sets the anchor point. */
    public void setAnchor(Position anchor) {
        this.anchor = anchor;
    }

    // TODO: Auch hier, brauchen wir das?
    @Override
    public String toString() {
        return "PlacementOption[blueprint=" + blueprint + ", anchor=" + anchor + "]";
    }
}