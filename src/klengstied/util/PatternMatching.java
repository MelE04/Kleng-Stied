package klengstied.util;

import java.util.ArrayList;
import java.util.List;

import kleinestaedte.preset.Position;

import klengstied.game.Blueprint;
import klengstied.game.Field;
import klengstied.game.GameBoard;
import klengstied.game.ResourceAt;

public class PatternMatching {

    /**
     * Finds all occurrences of the blueprint pattern on the game board using the Baker-Bird algorithm.
     * @param board The game board to search on
     * @param blueprint The pattern to search for
     * @return List of top-left points where the pattern matches
     */
    public static List<Position> findPatterns(GameBoard board, Blueprint blueprint) {
        List<Position> matches = new ArrayList<>();
        Field[][] blueprintArray = convertBlueprintToFieldArray(blueprint);

        for (int i = 0; i < 4; i++) {
            matches.addAll(findPatterns(board, blueprintArray));
            blueprintArray = rotateBlueprintArray(blueprintArray);
        }

        return matches;
    }

    private static List<Position> findPatterns(GameBoard board, Field[][] blueprintArray) {
        List<Position> matches = new ArrayList<>();

        return matches;
    }

    /**
     * Converts a blueprint to a 2D array of fields.
     * @param blueprint The blueprint to convert
     * @return The 2D array of fields
     */
    private static Field[][] convertBlueprintToFieldArray(Blueprint blueprint) {
        Field[][] fields = new Field[blueprint.getWidth()][blueprint.getHeight()];

        for (ResourceAt resourceAt : blueprint.getRequiredResources()) {
            Position pos = resourceAt.getPosition();
            int x = pos.getX();
            int y = pos.getY();
            Field field = new Field();
            field.setResource(resourceAt.getResource());
            Position min = blueprint.getMinCoordinates();
            fields[x - min.getX()][y - min.getY()] = field;
        }

        return fields;
    }

    /**
     * Rotates the blueprint array by 90 degrees clockwise.
     * @param array The blueprint array to rotate
     * @return The rotated blueprint array
     */
    private static Field[][] rotateBlueprintArray(Field[][] array) {
        Field[][] rotated = new Field[array[0].length][array.length];
        for (int i = 0; i < array.length; i++) {
            for (int j = 0; j < array[i].length; j++) {
                rotated[j][array.length - 1 - i] = array[i][j];
            }
        }
        return rotated;
    }
}