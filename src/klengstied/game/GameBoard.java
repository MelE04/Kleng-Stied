package klengstied.game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import kleinestaedte.preset.ImmutableList;
import kleinestaedte.preset.Move;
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
     * @param resources The positions of resources to remove (already matched externally)
     *
     * @throws IllegalStateException if the anchor cell is not empty or if a resource position is invalid
     */
    public void placeBuilding(int x, int y, Building building, ImmutableList<Position> resources) {
        if (!isInside(x, y)) {
            throw new IllegalArgumentException("Position is outside the board.");
        }
        if (!grid[x][y].isEmpty()) {
            throw new IllegalStateException("Target cell is not empty.");
        }

        // Validate resource positions
        for (Position pos : resources) {
            if (!isInside(pos.getX(), pos.getY())) {
                throw new IllegalStateException("Resource position " + pos + " is outside the board.");
            }
            if (grid[pos.getX()][pos.getY()].getResource() == null) {
                throw new IllegalStateException("No resource at position " + pos + " to remove.");
            }
        }

        // Remove resources
        for (Position pos : resources) {
            grid[pos.getX()][pos.getY()].setResource(null);
        }

        // Place building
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
     * Executes a full player move on this game board.
     *
     * <p>
     * A move consists of two phases:
     * <ol>
     *   <li><strong>Phase 1</strong> – placing a single resource selected by the hammer.</li>
     *   <li><strong>Phase 2</strong> – optionally placing a building and consuming matched resources.</li>
     * </ol>
     * 
     * The actual validation and effect logic is delegated to
     * {@link #placeResource(int, int, Resource)} and
     * {@link #placeBuilding(int, int, Building, ImmutableList)}.
     *
     * @param move The move object submitted by the player.
     * @throws IllegalArgumentException or IllegalStateException if the move is invalid.
     */
    public void makeMove(Move move) {

        // ---------- Phase 1: Place resource ----------
        Position resPos = move.getPhaseOneResourcePlacementPosition();
        String resName = move.getHammerSelectedResource();

        if (resPos == null || resName == null) {
            throw new IllegalArgumentException("Phase 1 data is missing in the move.");
        }

        // Create Resource instance from string (adjust if using a factory)
        Resource resource = Resource.of(resName);  // or new Resource(resName), depending on your implementation
        placeResource(resPos.getX(), resPos.getY(), resource);


        // ---------- Phase 2: Place building (optional) ----------
        String buildingName = move.getPhaseTwoBuilding();
        Position buildingPos = move.getPhaseTwoBuildingPosition();
        ImmutableList<Position> usedRes = move.getPhaseTwoUsedResources();

        // Only proceed if Phase 2 was actually triggered
        if (buildingName != null && buildingPos != null) {
            if (usedRes == null || usedRes.isEmpty()) {
                throw new IllegalArgumentException("Used resources must be provided for Phase 2.");
            }

            // Create Building instance from string (adjust if using a factory)
            Building building = Building.of(buildingName);  // or new Building(buildingName)
            placeBuilding(buildingPos.getX(), buildingPos.getY(), building, usedRes);
        }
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
     * Determines all possible building moves for phase 2:
     * placing a new building by matching blueprints against the board.
     *
     * @param blueprints List of available blueprints.
     * @return Map that links each possible Building to all of its valid PlacementOptions.
     */
    public Map<Building, List<PlacementOption>> validMoves2(List<Blueprint> blueprints) {
        Map<Building, List<PlacementOption>> moves = new HashMap<>();

        for (Blueprint bp : blueprints) {
            Building building = new Building(bp); 
            Map<Position, List<PlacementOption>> matchMap = PatternMatching.findPatterns(this, bp);
            List<PlacementOption> placements = new ArrayList<>();
            for (Position anchor : matchMap.keySet()) {
                placements.add(new PlacementOption(bp, anchor));
            }
            if (!placements.isEmpty()) {
                moves.put(building, placements);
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
