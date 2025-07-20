package klengstied.config;

import java.util.List;

import klengstied.game.BuildingAt;
import klengstied.game.ResourceAt;

/**
 * Represents the initial setup of the game board, containing all buildings and resources
 * placed on the board with their positions. This class maintains the dimensions of the board
 * and provides methods to access all placed objects.
 *
 * @author Alexander Vorwerk
 */
public class BoardSetup {
    
    /**
     * Width of the game board.
     */
    private final int width;
    /**
     * Height of the game board.
     */
    private final int height;
    /**
     * List of buildings placed on the board, each with its position.
     */
    private final List<BuildingAt> buildings;
    /**
     * List of resources placed on the board, each with its position.
     */
    private final List<ResourceAt> resources;

    /**
     * Creates a new BoardSetup instance with the specified dimensions and placed objects.
     *
     * @param width Width of the board
     * @param height Height of the board
     * @param buildings List of buildings placed on the board
     * @param resources List of resources placed on the board
     */
    public BoardSetup(int width, int height, List<BuildingAt> buildings, List<ResourceAt> resources) {
        this.width = width;
        this.height = height;
        this.buildings = buildings;
        this.resources = resources;
    }

    /**
     * Gets the width of the game board.
     *
     * @return Width of the board
     */
    public int getWidth() {
        return width;
    }

    /**
     * Gets the height of the game board.
     *
     * @return Height of the board
     */
    public int getHeight() {
        return height;
    }

    /**
     * Gets the list of buildings placed on the board.
     *
     * @return List of buildings with their positions
     */
    public List<BuildingAt> getBuildings() {
        return buildings;
    }

    /**
     * Gets the list of resources placed on the board.
     *
     * @return List of resources with their positions
     */
    public List<ResourceAt> getResources() {
        return resources;
    }
}
