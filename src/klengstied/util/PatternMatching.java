package klengstied.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import klengstied.game.Blueprint;
import klengstied.game.Field;
import klengstied.game.GameBoard;
import klengstied.game.PlacementOption;
import klengstied.game.ResourceAt;

import kleinestaedte.preset.Position;

/**
 * Class providing methods for finding occurrences of a blueprint pattern on a game board.
 *
 * The algorithm checks for the blueprint pattern on the game board by iterating through
 * all possible starting positions on the board and checking if the pattern matches at
 * that position. The pattern is checked in all four possible rotations.
 *
 * @author Alexander Vorwerk
 */
public class PatternMatching {
    /**
     * Cache for rotated blueprints to avoid repeated cloning and rotation
     */
    private static final Map<Blueprint, Blueprint[]> rotatedBlueprintsCache = new WeakHashMap<>();

    /**
     * Cache for pattern field arrays to avoid repeated computation
     */
    private static final Map<Blueprint, Pair<Field[][], Position>> fieldArrayCache = new WeakHashMap<>();

    /**
     * Gets all rotations of a blueprint, using cache if available.
     * @param blueprint The blueprint to get rotations for
     * @return Array of 4 rotated blueprints (0°, 90°, 180°, 270°)
     */
    private static Blueprint[] getRotatedBlueprints(Blueprint blueprint) {
        return rotatedBlueprintsCache.computeIfAbsent(blueprint, b -> {
            Blueprint[] rotations = new Blueprint[4];
            Blueprint current = (Blueprint) blueprint.clone();
            for (int i = 0; i < 4; i++) {
                rotations[i] = (Blueprint) current.clone();
                // Pre-cache the field array for this rotation
                fieldArrayCache.putIfAbsent(rotations[i], rotations[i].toFieldArray());
                if (i < 3) {
                    current.rotate();
                }
            }
            return rotations;
        });
    }

    /**
     * Finds all occurrences of the blueprint pattern on the game board.
     * Rotations of the pattern are also checked.
     *
     * @param board The game board to search on
     * @param blueprint The pattern to search for
     * @return HashMap of anchor points where the pattern matches
     */
    public static HashMap<Position, List<PlacementOption>> findPatterns(GameBoard board, Blueprint blueprint) {
        HashMap<Position, List<PlacementOption>> matches = new HashMap<>();

        // Get all rotations from cache or create them if not present
        Blueprint[] rotatedBlueprints = getRotatedBlueprints(blueprint);

        for (int i = 0; i < 4; i++) {
            HashMap<Position, List<PlacementOption>> foundMatches = findPatterns(board, rotatedBlueprints[i], i);

            // Merge the found matches with existing ones, combining lists for duplicate keys
            foundMatches.forEach((key, value) -> {
                matches.putIfAbsent(key, new ArrayList<>());
                matches.get(key).addAll(value);
            });
        }

        return matches;
    }

    /**
     * Finds all occurrences of the blueprint pattern on the game board.
     * Rotations of the pattern are not checked.
     *
     * @param board The game board to search on
     * @param blueprint The pattern to search for
     * @param rotation The rotation of the pattern
     * @return HashMap of anchor points where the pattern matches
     */
    private static HashMap<Position, List<PlacementOption>> findPatterns(GameBoard board, Blueprint blueprint, int rotation) {
        HashMap<Position, List<PlacementOption>> matches = new HashMap<>();
        int patternWidth = blueprint.getWidth();
        int patternHeight = blueprint.getHeight();
        int boardWidth = board.getWidth();
        int boardHeight = board.getHeight();

        // Get field array from cache or compute it
        Pair<Field[][], Position> blueprintPair = fieldArrayCache.computeIfAbsent(blueprint, b -> b.toFieldArray());
        Field[][] blueprintArray = blueprintPair.getFirst();
        Position anchor = blueprintPair.getSecond();

        // Iterate through all possible starting positions on the board
        for (int x = 0; x <= boardWidth - patternWidth; x++) {
            for (int y = 0; y <= boardHeight - patternHeight; y++) {
                // Check if the pattern matches at this position
                boolean matchesAtPosition = true;
                for (int px = 0; px < patternWidth; px++) {
                    for (int py = 0; py < patternHeight; py++) {
                        Field patternField = blueprintArray[px][py];
                        Field boardField = board.getGrid()[x + px][y + py];

                        // If pattern field is not null and doesn't match board field
                        if (patternField != null && !patternField.equals(boardField)) {
                            matchesAtPosition = false;
                            break;
                        }
                    }
                    if (!matchesAtPosition) break;
                }

                // If pattern matches, add the position to the matches list
                if (matchesAtPosition) {
                    Position anchorPos = new Position(x + anchor.getX(), y + anchor.getY());

                    // Calculate the absolute positions of the resources in the pattern
                    List<Position> resourcePositions = new ArrayList<>();
                    for (ResourceAt resourceAt : blueprint.getRequiredResources()) {
                        resourcePositions.add(new Position(anchorPos.getX() + resourceAt.getPosition().getX(), anchorPos.getY() + resourceAt.getPosition().getY()));
                    }

                    // Add the placement option to the matches list for each resource position
                    for (Position resourcePos : resourcePositions) {
                        matches.putIfAbsent(resourcePos, new ArrayList<>());
                        matches.get(resourcePos).add(new PlacementOption(anchorPos, resourcePositions));
                    }
                }
            }
        }

        return matches;
    }
}
