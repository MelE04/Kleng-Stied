package klengstied.util;

import java.util.ArrayList;
import java.util.List;

import klengstied.game.Blueprint;
import klengstied.game.Field;
import klengstied.game.GameBoard;
import klengstied.game.Point;
import klengstied.game.ResourceAt;

public class PatternMatching {

    /**
     * Finds all occurrences of the blueprint pattern on the game board using the Baker-Bird algorithm.
     * @param board The game board to search on
     * @param blueprint The pattern to search for
     * @return List of top-left points where the pattern matches
     */
    public static List<Point> findPatterns(GameBoard board, Blueprint blueprint) {
        Field[][] blueprintArray = convertBlueprintToFieldArray(blueprint);
        List<Point> matches = new ArrayList<>();

        return matches;
    }

    private static Field[][] convertBlueprintToFieldArray(Blueprint blueprint) {
        Field[][] fields = new Field[blueprint.getWidth()][blueprint.getHeight()];

        for (ResourceAt resourceAt : blueprint.getRequiredResources()) {
            Point pos = resourceAt.getPosition();
            int x = pos.getX();
            int y = pos.getY();
            Field field = new Field();
            field.setResource(resourceAt.getResource());
            Point min = blueprint.getMinCoordinates();
            fields[x - min.getX()][y - min.getY()] = field;
        }

        return fields;
    }
}