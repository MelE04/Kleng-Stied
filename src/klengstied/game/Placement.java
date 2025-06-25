package klengstied.game;

import kleinestaedte.preset.Position;

/**
 * TODO: Brauchen wir? Wird derzeit nicht mehr verwendet.
 * Interface representing an object that are placed at a specific position in the game.
 */
public interface Placement {
    /**
     * Gets the position where this object is placed in the game.
     *
     * @return The position point
     */
    Position getPosition();
}
