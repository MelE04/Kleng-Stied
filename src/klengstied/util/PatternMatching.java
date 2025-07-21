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
        List<HashMap<Position, List<PlacementOption>>> results = new ArrayList<>();
        Blueprint[] rotatedBlueprints = getRotatedBlueprints(blueprint);
        Thread[] threads = new Thread[4];

        for (int i = 0; i < 4; i++) {
            final int rotation = i;
            Thread thread = new Thread(() -> {
                HashMap<Position, List<PlacementOption>> foundMatches =
                    findPatterns(board, rotatedBlueprints[rotation], rotation);

                // Store the result in a thread-safe manner
                synchronized (results) {
                    results.add(foundMatches);
                }
            });

            thread.start();
            threads[rotation] = thread;
        }

        // Wait for all threads to complete
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Pattern matching was interrupted", e);
            }
        }

        HashMap<Position, List<PlacementOption>> allMatches = new HashMap<>();

        results.forEach(rotationMatches -> {
            rotationMatches.forEach((position, placementOptions) -> {
                allMatches.putIfAbsent(position, new ArrayList<>());
                allMatches.get(position).addAll(placementOptions);
            });
        });

        return allMatches;
    }

    /**
     * Preprocesses the pattern to create a bad character shift table for Boyer-Moore algorithm.
     *
     * @param pattern The pattern to preprocess
     * @return A map containing the rightmost occurrence of each field in the pattern
     */
    private static Map<Field, Integer> buildBadCharTable(Field[][] pattern) {
        Map<Field, Integer> badChar = new HashMap<>();
        // Process pattern from right to left, keeping only the rightmost positions
        for (int i = 0; i < pattern.length; i++) {
            for (int j = 0; j < pattern[0].length; j++) {
                if (pattern[i][j] != null) {
                    // Store the rightmost occurrence of each field
                    badChar.put(pattern[i][j], j);
                }
            }
        }
        return badChar;
    }

    /**
     * Finds all occurrences of the blueprint pattern in the game board using Boyer-Moore algorithm.
     *
     * @param board The game board to search in
     * @param blueprint The blueprint pattern to search for
     * @param rotation The rotation of the pattern (unused in this implementation)
     * @return A map of positions to lists of placement options
     */
    private static HashMap<Position, List<PlacementOption>> findPatterns(GameBoard board, Blueprint blueprint, int rotation) {
        HashMap<Position, List<PlacementOption>> matches = new HashMap<>();

        // Get pattern dimensions
        int patternWidth = blueprint.getWidth();
        int patternHeight = blueprint.getHeight();
        int boardWidth = board.getWidth();
        int boardHeight = board.getHeight();

        // Get field array from cache or compute it
        Pair<Field[][], Position> blueprintPair = fieldArrayCache.computeIfAbsent(blueprint, b -> b.toFieldArray());
        Field[][] pattern = blueprintPair.getFirst();
        Position anchor = blueprintPair.getSecond();

        // Preprocess the pattern for bad character rule
        Map<Field, Integer> badChar = buildBadCharTable(pattern);

        // Iterate through each row of the board
        for (int y = 0; y <= boardHeight - patternHeight; y++) {
            int x = 0;

            // Process each potential starting position in the row
            while (x <= boardWidth - patternWidth) {
                int j;

                // Check the pattern from right to left
                for (j = patternWidth - 1; j >= 0; j--) {
                    // For each column in the pattern, check all rows
                    boolean columnMatch = true;
                    for (int py = 0; py < patternHeight; py++) {
                        Field patternField = pattern[j][py];
                        if (patternField != null) {
                            Field boardField = board.getGrid()[x + j][y + py];
                            if (!patternField.equals(boardField)) {
                                columnMatch = false;
                                break;
                            }
                        }
                    }

                    if (!columnMatch) {
                        // Mismatch found, calculate shift
                        int shift = 1;
                        if (j < patternWidth - 1) {
                            // Check the character in the board that caused the mismatch
                            Field mismatchChar = board.getGrid()[x + patternWidth - 1][y];
                            shift = Math.max(1, j - badChar.getOrDefault(mismatchChar, -1));
                        }
                        x += shift;
                        break;
                    }
                }

                // If we checked all columns and found a match
                if (j < 0) {
                    // Match found at position (x, y)
                    Position anchorPos = new Position(x + anchor.getX(), y + anchor.getY());

                    // Calculate the absolute positions of the resources in the pattern
                    List<Position> resourcePositions = new ArrayList<>();
                    for (ResourceAt resourceAt : blueprint.getRequiredResources()) {
                        resourcePositions.add(new Position(
                            anchorPos.getX() + resourceAt.getPosition().getX(),
                            anchorPos.getY() + resourceAt.getPosition().getY()
                        ));
                    }

                    // Add the placement option to the matches list for each resource position
                    for (Position resourcePos : resourcePositions) {
                        matches.putIfAbsent(resourcePos, new ArrayList<>());
                        matches.get(resourcePos).add(new PlacementOption(anchorPos, resourcePositions));
                    }

                    // Move to next potential match position
                    x++;
                }
            }
        }

        return matches;
    }
}
