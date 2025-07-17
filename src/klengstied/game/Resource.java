package klengstied.game;

import java.awt.Color;
import java.util.HashMap;

import sag.elements.GEmoji;

/**
 * Represents a resource in the game.
 */
public class Resource {

    /**
     * A map of one instance of each resource, indexed by their names.
     */
    private static HashMap<String, Resource> resources = new HashMap<>();

    /**
     * Clears all static state in Resource class for test isolation.
     */
    public static void clearStaticState() {
        resources.clear();
    }
    
    /**
     * The name of the resource.
     */
    private final String name;
    
    /**
     * The emoji displaying the resource.
     */
    private final GEmoji emoji;
    
    /**
     * The color of the resource.
     */
    private final Color color;

    /**
     * Constructs a new Resource object with the given name, emoji, and color.
     *
     * @param name the name of the resource
     * @param emoji the emoji associated with the resource
     * @param color the color of the resource
     */
    public Resource(String name, GEmoji emoji, Color color) {
        this.name = name;
        this.emoji = emoji;
        this.color = color;

        if (!resources.containsKey(name)) {
            resources.put(name, this);
        }
    }

    /**
     * Returns the resource with the given name.
     *
     * @param name the name of the resource
     * @return the resource with the given name
     */
    public static Resource of(String name) {
        return resources.get(name);
    }

    /**
     * Returns all resources.
     *
     * @return a map of all resources
     */
    public static HashMap<String, Resource> getResources() {
        return resources;
    }

    /**
     * Returns the name of the resource.
     *
     * @return the name of the resource
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the emoji associated with the resource.
     *
     * @return the emoji associated with the resource
     */
    public GEmoji getEmoji() {
        return emoji;
    }

    /**
     * Returns the color of the resource.
     *
     * @return the color of the resource
     */
    public Color getColor() {
        return color;
    }

    public String toString() {
        return "Resource{" + "name=" + name + ", emoji=" + emoji + ", color=" + color + '}';
    }
}