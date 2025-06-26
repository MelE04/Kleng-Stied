package klengstied.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

import kleinestaedte.preset.Position;

import klengstied.game.Blueprint;
import klengstied.game.Field;
import klengstied.game.GameBoard;

/**
 * Class providing methods for finding occurrences of a blueprint pattern on a game board.
 *
 * The algorithm checks for the blueprint pattern on the game board by iterating through
 * all possible starting positions on the board and checking if the pattern matches at
 * that position. The pattern is checked in all four possible rotations.
 */
public class PatternMatching {

    /**
     * Finds all occurrences of the blueprint pattern on the game board.
     * Rotations of the pattern are also checked.
     *
     * @param board The game board to search on
     * @param blueprint The pattern to search for
     * @return List of root points where the pattern matches
     */
    public static List<Position> findPatterns(GameBoard board, Blueprint blueprint) {
        Set<Position> matches = new HashSet<>();
        Pair<Field[][], Position> blueprintPair = blueprint.toFieldArray();
        Field[][] blueprintArray = blueprintPair.getFirst();
        Position root = blueprintPair.getSecond();
        System.out.println("Blueprint root: " + root);

        for (int i = 0; i < 4; i++) {
            System.out.println("Rotation " + i + ":");
            for (int y = 0; y < blueprintArray[0].length; y++) {
                for (int x = 0; x < blueprintArray.length; x++) {
                    if (blueprintArray[x][y] == null) {
                        System.out.print("  ");
                    } else {
                        System.out.print(blueprintArray[x][y].toString());
                    }
                }
                System.out.println();
            }
            System.out.println();
            System.out.println("Blueprint root: " + root);

            Set<Position> foundMatches = findPatterns(board, blueprintArray, root);
            System.out.println("Matches: " + foundMatches.size());
            System.out.println();
            matches.addAll(foundMatches);
            blueprintPair = rotateBlueprintArray(blueprintPair);
            blueprintArray = blueprintPair.getFirst();
            root = blueprintPair.getSecond();
        }

        return new ArrayList<>(matches);
    }

    /**
     * Finds all occurrences of the blueprint pattern on the game board.
     * Rotations of the pattern are not checked.
     *
     * @param board The game board to search on
     * @param blueprintArray The pattern to search for
     * @param root The root position of the pattern in the blueprint array
     * @return Set of root points where the pattern matches
     */
    private static Set<Position> findPatterns(GameBoard board, Field[][] blueprintArray, Position root) {
        Set<Position> matches = new HashSet<>();
        int patternWidth = blueprintArray.length;
        int patternHeight = blueprintArray[0].length;
        int boardWidth = board.getWidth();
        int boardHeight = board.getHeight();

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
                    matches.add(new Position(x + root.getX(), y + root.getY()));
                }
            }
        }

        return matches;
    }

    /**
     * Rotates the blueprint array by 90 degrees clockwise.
     *
     * @param array The blueprint array to rotate
     * @return The rotated blueprint array and the new root position
     */
    private static Pair<Field[][], Position> rotateBlueprintArray(Pair<Field[][], Position> array) {
        Field[][] rotated = new Field[array.getFirst()[0].length][array.getFirst().length];
        for (int i = 0; i < array.getFirst().length; i++) {
            for (int j = 0; j < array.getFirst()[i].length; j++) {
                rotated[j][array.getFirst().length - 1 - i] = array.getFirst()[i][j];
            }
        }
        Position root = array.getSecond();
        Position rotatedRoot = new Position(root.getY(), array.getFirst().length - 1 - root.getX());
        return new Pair<Field[][], Position>(rotated, rotatedRoot);
    }
}
