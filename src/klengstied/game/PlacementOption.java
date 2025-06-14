package klengstied.game;

// TODO: Einfügen wo die Blueprints herkommen
// import klengstied.;

/**
 * Encapsulates a possible placement move for a building.
 */
public class PlacementOption {
    private Blueprint blueprint;
    private Point anchor;

    /**
     * Constructs a PlacementOption with the given blueprint and anchor point.
     * 
     * @param blueprint the blueprint used for placement
     * @param anchor the anchor point where the building is placed
     */
    public PlacementOption(Blueprint blueprint, Point anchor) {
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
    public Point getAnchor() {
        return anchor;
    }

    /** Sets the anchor point. */
    public void setAnchor(Point anchor) {
        this.anchor = anchor;
    }

    // TODO: Auch hier, brauchen wir das?
    @Override
    public String toString() {
        return "PlacementOption[blueprint=" + blueprint + ", anchor=" + anchor + "]";
    }
}