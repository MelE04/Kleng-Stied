package klengstied.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import kleinestaedte.preset.Position;

import kleinestaedte.preset.effects.*;
import klengstied.util.PatternMatching;

/**
 * The game board for the game "Kleine Städte".
 */
public class GameBoard {

    private Field[][] grid;
    private int width;
    private int height;

    /**
     * Gets the grid.
     *
     * @return The grid, or null if none
     */
    public Field[][] getGrid() {
        return this.grid;
    }

    /**
     * Gets the width of the grid.
     *
     * @return The width, or null if none
     */
    public int getWidth() {
        return this.width;
    }

    /**
     * Gets the height of the grid.
     *
     * @return The height, or null if none
     */
    public int getHeight() {
        return this.height;
    }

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
    public void initBoard(List<ResourceAt> resources, List<BuildingAt> buildings) {
        for (ResourceAt res : resources) {
            Position pos = res.getPosition();
            int x = pos.getX();
            int y = pos.getY();
            if (isInside(x, y) && grid[x][y].isEmpty()) {
                grid[x][y].setResource(res.getResource());
            }
        }
        for (BuildingAt bld : buildings) {
            Position pos = bld.getPosition();
            int x = pos.getX();
            int y = pos.getY();
            if (isInside(x, y) && grid[x][y].isEmpty()) {
                grid[x][y].setBuilding(bld.getBuilding());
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
    public void placeResource(int x, int y, Resource resource) {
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
    public void placeBuilding(int x, int y, Building building, Blueprint pattern) {
        if (!isInside(x, y)) {
            throw new IllegalArgumentException("Position is outside the board.");
        }
        if (!grid[x][y].isEmpty()) {
            throw new IllegalStateException("Target cell is not empty.");
        }

        // Check if pattern matching finds a match starting at (x, y).
        Map<Position, List<PlacementOption>> matchMap = PatternMatching.findPatterns(this, pattern);
        List<Position> matching = new ArrayList<>(matchMap.keySet());
        boolean match = false;

        List<ResourceAt> matchToRemove = new ArrayList<>();

        for (Position p : matching) {
            if (p.getX() == x && p.getY() == y) {
                match = true;
                matchToRemove = pattern.getRequiredResources();
                break;
            }
        }

        if (!match) {
            throw new IllegalStateException("Pattern does not match at this location.");
        }

        // Remove matching resources
        for (ResourceAt r : matchToRemove) {
            grid[r.getPosition().getX()][r.getPosition().getY()].setResource(null);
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





    /**
     * Determines all possible placement moves for phase 1:
     * placing a new resource on an empty field.
     * 
     * @return A list of points (x, y) representing empty fields.
     */
    public List<Position> validMoves1() {
        List<Position> moves = new ArrayList<>();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (grid[x][y].isEmpty()) {
                    moves.add(new Position(x, y)); // Point is your class for (x, y)
                }
            }
        }
        return moves;
    }

    /**
     * Determines all possible building moves for phase 2:
     * placing a new building by matching blueprints against the board.
     * 
     * @param blueprints List of available blueprints.
     * @return List of possible building moves. Each move includes a Blueprint and its anchor point.
     */
    // TODO: Sehr viele Annahmen again...
    public List<PlacementOption> validMoves2(List<Blueprint> blueprints) {
        List<PlacementOption> moves = new ArrayList<>();
        for (Blueprint bp : blueprints) {
            Map<Position, List<PlacementOption>> matchMap = PatternMatching.findPatterns(this, bp);
            List<Position> matching = new ArrayList<>(matchMap.keySet());
            for (Position p : matching) {
                moves.add(new PlacementOption(bp, p)); // PlacementOption holds a Blueprint and a Point
            }
        }
        return moves;
    }




    /**
     * Verifies if placing the given resource at the specified position is valid
     * and executes the move if valid.
     * 
     * @param resource The resource to place.
     * @param pos The position where the resource should be placed.
     * @throws IllegalArgumentException if the move is invalid.
     */
    public void verifyMove1(Resource resource, Position pos) {
        if (validMoves1().contains(pos)) {
            placeResource(pos.getX(), pos.getY(), resource);
        } else {
            throw new IllegalArgumentException("Invalid move: position is not empty or out of range.");
        }
    }

    /**
     * Verifies if placing the given building at the specified placement option is valid
     * and executes the move if valid.
     *
     * @param building The building to place.
     * @param pos The placement option (blueprint + anchor point).
     * @param blueprints List of blueprints to validate the move.
     * @throws IllegalArgumentException if the move is invalid.
     */
    public void verifyMove2(Building building, PlacementOption pos, List<Blueprint> blueprints) {
        if (validMoves2(blueprints).contains(pos)) {
            placeBuilding(pos.getAnchor().getX(), pos.getAnchor().getY(), building, pos.getBlueprint());
        } else {
            throw new IllegalArgumentException("Invalid move: building placement not allowed at this position.");
        }
    }
    
    public List <Position> getPlacementOption(Building building, Position pos) {
        Blueprint blueprint = building.getBlueprint();

        Map<Position, List<PlacementOption>> patternMatches = PatternMatching.findPatterns(this, blueprint);
        List<PlacementOption> options = patternMatches.get(pos);
	
	if (options != null && !options.isEmpty()) {
	    PlacementOption option = options.get(0);
	    List <ResourceAt> reat = option.getBlueprint().getRequiredResources();
	    List <Position> posli = new ArrayList<Position>();
	    for (ResourceAt ra : reat) {
	        Position p = ra.getPosition();
	        posli.add(new Position(p.getX()+pos.getX(),p.getY()+pos.getY()));
	    }
	    return posli;
	} 

	return null;
    }




    /**
     * Calculates the total score for a player by iterating through all fields 
     * in the grid and summing up the points provided by the effects of buildings 
     * placed on those fields.
     *
     * @return the total score accumulated from all building effects on the grid
     */
    public int calculatePointsForPlayer() {
        int score = 0;
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Field field = grid[x][y];
                Building building = field.getBuilding();
                List<Effect> effects = building.getEffects();
                for (Effect effect : effects) {
                    score += effect.points;
                }
            }
        }
        return score;
    }
}
