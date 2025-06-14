package klengstied.game;

import java.util.ArrayList;
import java.util.List;

/**
 * The game board for the game "Kleine Städte".
 */
public class GameBoard {

    private Field[][] grid;

    private int width;

    private int height;

    /**
     * Initializes the game board with the specified dimensions.
     * All fields are initially empty.
     * 
     * @param width The width of the board
     * @param height The height of the board
     */
    public GameBoard(int width, int height) {
        this.width = width;
        this.height = height;

        grid = new Field[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                grid[x][y] = new Field();
            }
        }
    }

    /**
     * Initializes the board with resources and buildings.
     * 
     * @param resources List of resources with their positions
     * @param buildings List of buildings with their positions
     */
    // TODO: List oder Array? Wie werden die implementiert sein?
    public void initBoard(List<ResourceAt> resources, List<BuildingAt> buildings) {
        for (ResourceAt res : resources) {
            if (isInside(res.x, res.y) && grid[res.x][res.y].isEmpty()) {
                grid[res.x][res.y].setResource(res.resource);
            }
        }
        for (BuildingAt bld : buildings) {
            if (isInside(bld.x, bld.y) && grid[bld.x][bld.y].isEmpty()) {
                grid[bld.x][bld.y].setBuilding(bld.building);
            }
        }
    }

    /**
     * Places a resource at a specified location.
     * 
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @param resource The resource to place
     */
    public void placeResource(int x, int y, String resource) {
        if (isInside(x, y) && grid[x][y].isEmpty()) {
            grid[x][y].setResource(resource);
        }
    }

    /**
     * Places a building at a specified location after removing matching resources.
     * 
     * @param x The x-coordinate (anchor)
     * @param y The y-coordinate (anchor)
     * @param building The building to place
     * @param pattern The pattern to match and consume
     * 
     * @throws IllegalStateException if pattern cannot be placed here
     */
    // TODO: Sehr wonky, viele Annahmen über Datentypen
    public void placeBuilding(int x, int y, String building, Blueprint pattern) {
        if (!isInside(x, y)) {
            throw new IllegalArgumentException("Position is outside the board.");
        }
        if (!grid[x][y].isEmpty()) {
            throw new IllegalStateException("Target cell is not empty.");
        }

        // Check if pattern matching finds a match starting at (x, y).
        List<Point> matching = patternMatcher.findPatterns(this, pattern);
        boolean match = false;

        List<Point> matchToRemove = new ArrayList<>();
        for (Point p : matching) {
            if (p.x == x && p.y == y) {
                match = true;
                matchToRemove = pattern.getResourcesAt(this, p);
                break;
            }
        }

        if (!match) {
            throw new IllegalStateException("Pattern does not match at this location.");
        }

        // Remove matching resources
        for (Point p : matchToRemove) {
            grid[p.x][p.y].setResource(null);
        }

        // Finally, place the building
        grid[x][y].setBuilding(building);
    }

    /**
     * Checks if the specified field is empty.
     * 
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @return true if empty
     */
    public boolean isEmpty(int x, int y) {
        return isInside(x, y) && grid[x][y].isEmpty();
    }

    /**
     * Check if the specified coordinates are within the board.
     * 
     * @param x The x-coordinate
     * @param y The y-coordinate
     * @return true if within bounds
     */
    private boolean isInside(int x, int y) {
        return x >= 0 && y >= 0 && x < width && y < height;
    }
}