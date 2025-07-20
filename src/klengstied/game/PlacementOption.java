package klengstied.game;

import java.util.List;

import kleinestaedte.preset.Position;

/**
 * Encapsulates a possible placement move for a building.
 * 
 * @author Melina Eckert
 */
public class PlacementOption {

    /**
     * The anchor point where the building is placed.
     */
    private Position anchor;

    /**
     * The relative (to anchor) positions of the required resources.
     */
    private List<Position> relativeResourcePositions;

    /**
     * Constructs a PlacementOption with the given anchor point and relative resource positions.
     *
     * @param anchor the anchor point where the building is placed
     * @param relativeResourcePositions the relative (to anchor) positions of the required resources
     */
    public PlacementOption(Position anchor, List<Position> relativeResourcePositions) {
        this.anchor = anchor;
        this.relativeResourcePositions = relativeResourcePositions;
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
     * Returns the relative (to anchor) positions of the required resources.
     *
     * @return the relative (to anchor) positions of the required resources
     */
    public List<Position> getRelativeResourcePositions() {
        return relativeResourcePositions;
    }

    /**
     * Sets the relative (to anchor) positions of the required resources.
     *
     * @param relativeResourcePositions the relative (to anchor) positions of the required resources
     */
    public void setRelativeResourcePositions(List<Position> relativeResourcePositions) {
        this.relativeResourcePositions = relativeResourcePositions;
    }

    /**
     * Returns a string representation of the placement option.
     *
     * @return a string representation of the placement option
     */
    @Override
    public String toString() {
        return "PlacementOption[anchor=" + anchor + ", relativeResourcePositions=" + relativeResourcePositions + "]";
    }
}
