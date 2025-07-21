package klengstied.game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import klengstied.util.PatternMatching;

import kleinestaedte.preset.ImmutableList;
import kleinestaedte.preset.Move;
import kleinestaedte.preset.Position;

import kleinestaedte.preset.effects.*;

/**
 * The game board for the game "Kleine Städte".
 * 
 * @author Melina Eckert
 */
public class GameBoard {

    protected Field[][] grid;
    private int width;
    private int height;
    private Resource hammerResource;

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
     * Sets the resource that is currently selected by the hammer.
     *
     * @param resource The resource to set
     */
    public void setHammerResource(Resource resource) {
        this.hammerResource = resource;
    }
    
    /**
     * Gets the hammer resource.
     *
     * @return The resource, or null if none
     */
    public Resource getHammerResource() {
        return this.hammerResource;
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
        if (isInside(x, y)){           //&& grid[x][y].isEmpty()) {
            grid[x][y].setBuilding(null);
            grid[x][y].setResource(resource);
        } else {
            throw new IllegalArgumentException("Invalid coordinates or cell already occupied at (" + x + ", " + y + ")");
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
    public void placeBuilding(int x, int y, Building building, List<Position> resources) {
        // Remove resources
        boolean match = false;
        int rx, ry;
        for (Position pos : resources) {
            rx = pos.getX();
            ry = pos.getY();
            if (rx == x && ry == y) {
                match = true;
            }
            grid[rx][ry].setResource(null);
        }
        if (!match) {
            throw new IllegalArgumentException("Building anchor outside of the blueprint");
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
     * Executes a full player move on this game board, consisting of two sequential phases:
     *
     * <p>
     * <strong>Phase 1:</strong> Places a single resource on the board at a position selected by the player.
     * The resource type is selected using the hammer and must be specified in the move.
     * </p>
     *
     * <p>
     * <strong>Phase 2 (optional):</strong> If provided, places a building on the board at the specified position,
     * consuming a set of matched resources. This phase is only executed if all required building data is present.
     * </p>
     *
     * <p>
     * The actual game logic and validation for placing resources and buildings is handled by
     * {@link #placeResource(int, int, Resource)} and {@link #placeBuilding(int, int, Building, List)} respectively.
     * </p>
     *
     * @param move the {@link Move} object representing the player's action, including:
     *             <ul>
     *               <li>Resource type selected by the hammer</li>
     *               <li>Position for placing the resource</li>
     *               <li>Optional: building type, position, and matched resources for placement</li>
     *             </ul>
     *
     * @throws IllegalArgumentException if required fields for either phase are missing or malformed.
     * @throws IllegalStateException if the move violates game rules or the board state is inconsistent.
     */
    public void makeMove(Move move) {

        // ---------- Phase 1: Place resource ----------
        Position resPos = move.getPhaseOneResourcePlacementPosition();

        if (resPos == null || hammerResource == null) {
            throw new IllegalArgumentException("Phase 1 data is missing in the move.");
        }
        placeResource(resPos.getX(), resPos.getY(), hammerResource);

        // ---------- Phase 2: Place building (optional) ----------
        String buildingName = move.getPhaseTwoBuilding();
        Position buildingPos = move.getPhaseTwoBuildingPosition();
        ImmutableList<Position> usedRes = move.getPhaseTwoUsedResources();

        // Only proceed if Phase 2 was actually triggered
        if (buildingName != null && buildingPos != null) {
            if (usedRes == null || usedRes.isEmpty()) {
                throw new IllegalArgumentException("Used resources must be provided for Phase 2.");
            }

            // Create Building instance from string
            Building building = Building.of(buildingName);
            placeBuilding(buildingPos.getX(), buildingPos.getY(), building, usedRes);
        }
    }

    /**
     * checks whether move is valid
     * @param move der gemachte Zug
     * @return ob der Zug legal ist
     */
    //author: Julia
    public boolean checkMoveValid(Move move, List<Building> buildings, int hamPlay, int curPlay){
        if(hamPlay != curPlay && move.getHammerSelectedResource() != null) return false;    //Spieler hat Hammerressource gesetzt obwohl er keinen Hammer hat
        Position resPos = move.getPhaseOneResourcePlacementPosition();
        if(!grid[resPos.getX()][resPos.getY()].isEmpty()) return false; //Feld nicht leer für Ressource
        if(move.getPhaseTwoBuilding()== null && move.getPhaseTwoBuildingPosition()== null) return true;     //Ressource richtig, kein Gebäude
        Position buiPos = move.getPhaseTwoBuildingPosition();
        if(grid[buiPos.getX()][buiPos.getY()].getResource()==null) return false; //Feld leer für Gebäudebau
        boolean inList = false;
        for(Building x : validMoves2(buildings).keySet()){
            if(x.getName().equals(move.getPhaseTwoBuilding())) inList = true;
        }
        if(!inList)return false;   //Gebäude kann nirgends platziert werden
        Building b = Building.of(move.getPhaseTwoBuilding());
        List<Building> temp = new ArrayList<>();
        temp.add(b);
        List<PlacementOption> options = validMoves2(temp).get(b);
        for(PlacementOption option : options){                                  //Platzierung ist Option für das Gebäude
            for(Position p : option.getRelativeResourcePositions()){
                if(p.getX() == buiPos.getX() && p.getY() == buiPos.getY()) return true;
            }
            
        }
        return false;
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
                    moves.add(new Position(x, y));
                }
            }
        }
        return moves;
    }


    /**
     * Computes all valid placement options for a list of buildings on the current game board.
     *
     * <p>
     * For each building in the provided list, this method attempts to match the building's
     * blueprint pattern onto the game board using {@link PatternMatching#findPatterns}.
     * If valid anchor positions are found for a building, they are wrapped in {@link PlacementOption}
     * instances and associated with the building in the result map.
     * </p>
     *
     * @param buildings a list of {@link Building} objects to evaluate for possible placement.
     * @return a map where each key is a building from the input list, and the value is a list
     *         of {@link PlacementOption}s representing valid placement anchors for that building.
     *         Only buildings with at least one valid placement are included in the returned map.
     */
    public Map<Building, List<PlacementOption>> validMoves2(List<Building> buildings) {
        Map<Building, List<PlacementOption>> moves = new HashMap<>();
        
        for (Building building : buildings) {
            Blueprint bp = building.getBlueprint();
            Map<Position, List<PlacementOption>> matchMap = PatternMatching.findPatterns(this, bp);
            List<PlacementOption> placements = new ArrayList<>();
            for (List<PlacementOption> list : matchMap.values()) {
                placements.addAll(list);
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
     * Verifies whether a specific building placement is valid, and applies it if allowed.
     *
     * <p>
     * This method checks if the given {@link PlacementOption} for the specified {@link Building}
     * is among the valid placement options generated by {@link #validMoves2(List)} using the provided
     * list of candidate buildings. If the move is valid, the building is placed on the board using
     * {@link #placeBuilding(int, int, Building, List)}. If not, an exception is thrown.
     * </p>
     *
     * @param building the {@link Building} to be placed.
     * @param pos the {@link PlacementOption} specifying where the building is to be placed.
     * @param buildings the list of buildings to check against for valid placement options.
     *
     * @throws IllegalArgumentException if the placement option is not valid for the given building.
     */
    public void verifyMove2(Building building, PlacementOption pos, List<Building> buildings) {
        boolean isValid = validMoves2(buildings).values().stream()
            .anyMatch(list -> list.contains(pos));

        if (isValid) {
            placeBuilding(
                pos.getAnchor().getX(),
                pos.getAnchor().getY(),
                building,
                new ImmutableList<>()
            );
        } else {
            throw new IllegalArgumentException("Invalid move: building placement not allowed at this position.");
        }
    }
    
    /**
     * Retrieves the absolute positions of required resources for a given building placement.
     *
     * <p>
     * This method checks whether the specified {@link Building} can be placed with its anchor at the
     * given board {@link Position}. If a valid {@link PlacementOption} exists at that anchor, the method
     * calculates and returns the absolute positions of all required resources defined in the building's
     * {@link Blueprint}, relative to the anchor position.
     * </p>
     *
     * @param building the {@link Building} whose blueprint defines the required resource pattern.
     * @param pos the anchor {@link Position} on the board where the building is intended to be placed.
     * @return a list of {@link Position}s representing the absolute board coordinates of required resources,
     *         or {@code null} if the given position is not a valid anchor for the building.
     */
    public List <Position> getPlacementOption(Building building, Position pos) {
        Blueprint blueprint = building.getBlueprint();

        Map<Position, List<PlacementOption>> patternMatches = PatternMatching.findPatterns(this, blueprint);
        List<PlacementOption> options = patternMatches.get(pos);

        if (options != null && !options.isEmpty()) {
            PlacementOption option = options.get(0);
            return option.getRelativeResourcePositions();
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
                
                if (building != null) {
                    List<Effect> effects = building.getEffects();
                    
                    if (effects != null) {
                        
                        for (Effect effect : effects) {
                            
                            // FLAT POINTS
                            if (effect instanceof FlatPointsEffect flatEffect) {
                                score += flatEffect.points;

                            }
                            
                            // POINTS IF ANY
                            else if (effect instanceof PointsIfAnyEffect anyEffect) {
                                List<Building> targetsInArea = getBuildingsInArea(x, y, anyEffect.area);
                                boolean found = false;
                                
                                for (Building b : targetsInArea) {
                                    if (anyEffect.targetBuildings.contains(b.getName())) {
                                        found = true;
                                        break;
                                    }
                                }
                                
                                if (found) {
                                    score += anyEffect.points;
                                }

                            }
                            
                            // POINTS FOR EACH
                            else if (effect instanceof PointsForEachEffect eachEffect) {
                                List<Building> targetsInArea = getBuildingsInArea(x, y, eachEffect.area);
                                
                                for (Building target : targetsInArea) {
                                    if (eachEffect.targetBuildings.contains(target.getName())) {
                                        score += eachEffect.points;
                                    }
                                }

                            } 
                            
                            // POINTS IF IN RANGE
                            else if (effect instanceof PointsIfInRangeEffect rangeEffect) {
                                List<Building> targetsInArea = getBuildingsInArea(x, y, rangeEffect.area);
                                int count = 0;
                                for (Building b : targetsInArea) {
                                    if (b.getName() == rangeEffect.targetBuilding) {
                                        count++;
                                    }
                                }
                                if (count >= rangeEffect.minAmount && count <= rangeEffect.maxAmount) {
                                    score += rangeEffect.points;
                                }
                            }
                        }
                    }
                }
            }
        }

        return score;
    }

    /**
     * Returns a list of all non-null buildings located within a specific area
     * around the given (x, y) position, based on the provided {@link Area} type.
     *
     * The area defines the spatial region to consider relative to the position (x, y),
     * such as adjacent fields, entire row or column, the whole board, etc.
     *
     * Only valid and non-null buildings are included in the result.
     *
     * @param x the x-coordinate of the reference position on the board
     * @param y the y-coordinate of the reference position on the board
     * @param area the area type that determines which fields to include
     * @return a list of buildings found in the specified area; never null
     */
    public List<Building> getBuildingsInArea(int x, int y, Area area) {
        List<Building> buildings = new ArrayList<>();

        switch (area) {
            case ADJACENT:
                addIfValidAndNotNull(buildings, x - 1, y); // oben
                addIfValidAndNotNull(buildings, x + 1, y); // unten
                addIfValidAndNotNull(buildings, x, y - 1); // links
                addIfValidAndNotNull(buildings, x, y + 1); // rechts
                break;

            case BOARDCORNERS:
                addIfValidAndNotNull(buildings, 0, 0);
                addIfValidAndNotNull(buildings, 0, height - 1);
                addIfValidAndNotNull(buildings, width - 1, 0);
                addIfValidAndNotNull(buildings, width - 1, height - 1);
                break;

            case COLUMN:
                for (int row = 0; row < height; row++) {
                    addIfValidAndNotNull(buildings, x, row);
                }
                break;

            case ROW:
                for (int col = 0; col < width; col++) {
                    addIfValidAndNotNull(buildings, col, y);
                }
                break;

            case ROWANDCOLUMN:
                for (int col = 0; col < width; col++) {
                    addIfValidAndNotNull(buildings, col, y);
                }
                for (int row = 0; row < height; row++) {
                    if (row != y) {
                        addIfValidAndNotNull(buildings, x, row);
                    }
                }
                break;

            case ENTIREBOARD:
                for (int col = 0; col < width; col++) {
                    for (int row = 0; row < height; row++) {
                        addIfValidAndNotNull(buildings, col, row);
                    }
                }
                break;

            case SURROUNDING:
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        if (!(dx == 0 && dy == 0)) {
                            addIfValidAndNotNull(buildings, x + dx, y + dy);
                        }
                    }
                }
                break;
        }

        return buildings;
    }

    /**
     * Adds the building at the specified board position (x, y) to the given list,
     * only if the position is within the board boundaries and contains a non-null building.
     *
     * This method prevents index out-of-bounds errors and avoids adding null entries.
     *
     * @param buildings the list to which the building should be added
     * @param x the x-coordinate of the field to check
     * @param y the y-coordinate of the field to check
     */
    private void addIfValidAndNotNull(List<Building> buildings, int x, int y) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            Building b = grid[x][y].getBuilding();
            if (b != null) {
                buildings.add(b);
            }
        }
    }
}
