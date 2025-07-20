package klengstied.game;

import java.awt.Color;
import java.util.HashMap;
import java.util.List;

import kleinestaedte.preset.effects.Effect;

import sag.elements.GEmoji;

/**
 * Represents a building in the game that can be constructed and provides various effects.
 * Each building has a unique name, visual representation (emoji), color, a blueprint for construction,
 * and a list of effects that it provides when built.
 *
 * @author Alexander Vorwerk
 */
public class Building {

    /**
     * A map of one instance of each building, indexed by their names.
     */
    private static HashMap<String, Building> buildings = new HashMap<>();

    /**
     * Clears all static state in Building class for test isolation.
     */
    public static void clearStaticState() {
        buildings.clear();
    }

    /**
     * The name of the building, used for identification and display purposes.
     */
    private final String name;
    /**
     * The emoji representation of the building, used for visual display in the game.
     */
    private final GEmoji emoji;
    /**
     * The color of the building, used for visual representation in the game.
     */
    private final Color color;
    
    /**
     * The blueprint required to construct this building, containing construction requirements.
     */
    private final Blueprint blueprint;
    /**
     * List of effects that this building provides when constructed.
     */
    private final List<Effect> effects;

    /**
     * Creates a new Building object with the specified properties.
     *
     * @param name The name of the building
     * @param emoji The emoji representation of the building
     * @param color The color of the building
     * @param blueprint The blueprint required for construction
     * @param effects List of effects provided by this building
     */
    public Building(String name, GEmoji emoji, Color color, Blueprint blueprint, List<Effect> effects) {
        this.name = name;
        this.emoji = emoji;
        this.color = color;
        this.blueprint = blueprint;
        this.effects = effects;

        if (!buildings.containsKey(name)) {
            buildings.put(name, this);
        }
    }

    /**
     * Returns the building with the given name.
     *
     * @param name the name of the building
     * @return the building with the given name
     */
    public static Building of(String name) {
        return buildings.get(name);
    }

    /**
     * Returns all buildings.
     *
     * @return a map of all buildings
     */
    public static HashMap<String, Building> getBuildings() {
        return buildings;
    }

    /**
     * Gets the name of the building.
     *
     * @return The name of the building
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the emoji representation of the building.
     *
     * @return The emoji representation
     */
    public GEmoji getEmoji() {
        return emoji;
    }

    /**
     * Gets the color of the building.
     *
     * @return The color of the building
     */
    public Color getColor() {
        return color;
    }

    /**
     * Gets the blueprint required to construct this building.
     *
     * @return The blueprint object
     */
    public Blueprint getBlueprint() {
        return blueprint;
    }

    /**
     * Gets the list of effects provided by this building.
     *
     * @return List of effects
     */
    public List<Effect> getEffects() {
        return effects;
    }

    /**
     * Checks if this building is equal to another object.
     *
     * @param obj the object to compare to
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null || obj.getClass() != this.getClass()) {
            return false;
        }
        Building other = (Building) obj;
        return this.name.equals(other.name);
    }
}
