package test.klengstied.util;

import java.util.List;
import java.util.Map;

import klengstied.game.Blueprint;
import klengstied.game.GameBoard;
import klengstied.game.PlacementOption;
import klengstied.game.Resource;
import klengstied.game.ResourceAt;
import klengstied.util.PatternMatching;
import kleinestaedte.preset.Position;
import sag.elements.GEmoji;
import test.klengstied.TestCase;

import java.awt.Color;

/**
 * Test class for PatternMatching functionality.
 * Tests pattern matching with different patterns and anchor positions.
 */
public class PatternMatchingTest extends TestCase {

    private GameBoard board;
    private Resource wood;
    private Resource stone;
    private Resource wheat;

    public PatternMatchingTest() {
        super("PatternMatching Test");
    }

    /**
     * Runs all tests in this test suite.
     * This method is called by the TestCase framework when running the test.
     * It will run the following tests:
     * - testFindPatterns_SimplePattern(): tests simple pattern matching
     * - testFindPatterns_NoMatch(): tests pattern matching with no match
     * - testFindPatterns_MultipleMatches(): tests pattern matching with multiple matches
     *
     * @return true if all tests pass, false otherwise
     */
    @Override
    public boolean run() {
        try {
            setupTestData();
            testFindPatterns_SimplePattern();
            testFindPatterns_NoMatch();
            testFindPatterns_MultipleMatches();
            return true;
        } catch (Exception e) {
            fail(e.getMessage());
            return false;
        }
    }
    
    private void setupTestData() {
        // Create a 5x5 game board for testing
        board = new GameBoard(5, 5);

        // Initialize some test resources
        try {
            wood = new Resource("wood", new GEmoji("🌲"), new Color(0, 100, 0));
            stone = new Resource("stone", new GEmoji("🪨"), new Color(128, 128, 128));
            wheat = new Resource("wheat", new GEmoji("🌾"), new Color(255, 255, 0));
        } catch (Exception e) {
            throw new RuntimeException("Failed to create test resources", e);
        }

        // Add some resources to the board for testing
        // Create an L-shape pattern at (1,1)
        board.placeResource(1, 1, wood);
        board.placeResource(2, 1, stone);
        board.placeResource(1, 2, wheat);

        // Create another L-shape pattern at (3,3)
        board.placeResource(3, 3, wood);
        board.placeResource(4, 3, stone);
        board.placeResource(3, 4, wheat);
    }

    private void testFindPatterns_SimplePattern() {
        incrementTotalTests();
        try {
            System.out.println("Testing simple pattern matching...");

            // Print the current board state for debugging
            System.out.println("\nCurrent board state:");
            for (int y = 0; y < 5; y++) {
                for (int x = 0; x < 5; x++) {
                    Resource resource = board.getGrid()[x][y].getResource();
                    System.out.print(resource != null ? resource.getName().charAt(0) : ".");
                    System.out.print(" ");
                }
                System.out.println();
            }
            System.out.println();

            // Create a simple L-shaped pattern: wood in center, stone to the right, wheat below
            Blueprint pattern = new Blueprint();
            pattern.addResource(new ResourceAt(wood, new Position(0, 0)));  // Center
            pattern.addResource(new ResourceAt(stone, new Position(1, 0))); // Right
            pattern.addResource(new ResourceAt(wheat, new Position(0, 1))); // Below

            System.out.println("Searching for pattern:");
            System.out.println("  " + wood.getName().charAt(0) + " " + stone.getName().charAt(0));
            System.out.println("  " + wheat.getName().charAt(0) + " .");
            System.out.println();

            // Find matches
            Map<Position, List<PlacementOption>> matches = PatternMatching.findPatterns(board, pattern);

            // Print all matches found
            System.out.println("Matches found: " + matches.size());
            for (Map.Entry<Position, List<PlacementOption>> entry : matches.entrySet()) {
                Position pos = entry.getKey();
                System.out.println("Match at position: (" + pos.getX() + "," + pos.getY() + ")");
            }
            System.out.println();

            // Should find at least one match
            if (matches.isEmpty()) {
                fail("Expected at least one match, but found none");
                return;
            }
            
            // Check if we have a match at (1,1) - the anchor position
            boolean foundMatch = false;
            for (Map.Entry<Position, List<PlacementOption>> entry : matches.entrySet()) {
                Position pos = entry.getKey();
                List<PlacementOption> options = entry.getValue();

                // Check if this is a match at (1,1)
                if (pos.getX() == 1 && pos.getY() == 1) {
                    foundMatch = true;
                    // Verify the placement options
                    if (options.isEmpty()) {
                        fail("Expected at least one placement option for position (1,1)");
                        return;
                    }

                    // Check the first placement option
                    PlacementOption option = options.get(0);
                    Position anchor = option.getAnchor();
                    List<Position> resourcePositions = option.getRelativeResourcePositions();

                    // Verify the anchor position
                    if (anchor.getX() != 1 || anchor.getY() != 1) {
                        fail(String.format("Expected anchor at (1,1) but found at (%d,%d)",
                            anchor.getX(), anchor.getY()));
                        return;
                    }

                    // Verify the resource positions (absolute positions)
                    boolean hasCenter = false, hasRight = false, hasBelow = false;
                    for (Position absPos : resourcePositions) {
                        if (absPos.getX() == 1 && absPos.getY() == 1) hasCenter = true;
                        if (absPos.getX() == 2 && absPos.getY() == 1) hasRight = true;
                        if (absPos.getX() == 1 && absPos.getY() == 2) hasBelow = true;
                    }

                    if (!hasCenter || !hasRight || !hasBelow) {
                        fail("Missing expected resource positions in placement option");
                        return;
                    }
                }
            }
            
            if (!foundMatch) {
                fail("Expected to find a match at position (1,1) but found none");
                return;
            }
            
            incrementPassedTests();
            System.out.println("Simple pattern test passed");
            System.out.println();
        } catch (Exception e) {
            fail("Simple pattern test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void testFindPatterns_NoMatch() {
        incrementTotalTests();
        try {
            System.out.println("Testing pattern matching with no match...");

            // Create a pattern that doesn't exist on the board
            // This pattern has three wood resources in an L-shape, which we don't have on the board
            Blueprint pattern = new Blueprint();
            pattern.addResource(new ResourceAt(wood, new Position(0, 0)));
            pattern.addResource(new ResourceAt(wood, new Position(1, 0)));
            pattern.addResource(new ResourceAt(wood, new Position(0, 1)));

            // Should find no matches
            Map<Position, List<PlacementOption>> matches = PatternMatching.findPatterns(board, pattern);
            
            if (!matches.isEmpty()) {
                StringBuilder found = new StringBuilder("Found matches at: ");
                for (Position pos : matches.keySet()) {
                    found.append(String.format("(%d,%d) ", pos.getX(), pos.getY()));
                }
                fail("Expected no matches, but found " + matches.size() + " " + found);
                return;
            }

            incrementPassedTests();
            System.out.println("No match test passed");
            System.out.println();
        } catch (Exception e) {
            fail("No match test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void testFindPatterns_MultipleMatches() {
        incrementTotalTests();
        try {
            System.out.println("Testing pattern matching with multiple matches...");

            // Create a simple pattern that matches in multiple places
            // This pattern matches two adjacent resources: wood and stone
            Blueprint pattern = new Blueprint();
            pattern.addResource(new ResourceAt(wood, new Position(0, 0)));
            pattern.addResource(new ResourceAt(stone, new Position(1, 0)));

            // Find matches
            Map<Position, List<PlacementOption>> matches = PatternMatching.findPatterns(board, pattern);

            // Should find at least two matches (at (1,1) and (3,3))
            if (matches.size() < 2) {
                StringBuilder found = new StringBuilder("Found matches at: ");
                for (Position pos : matches.keySet()) {
                    found.append(String.format("(%d,%d) ", pos.getX(), pos.getY()));
                }
                fail(String.format("Expected at least 2 matches, found %d %s", matches.size(), found));
                return;
            }

            // Verify the positions are correct
            boolean foundFirstMatch = false;
            boolean foundSecondMatch = false;

            for (Map.Entry<Position, List<PlacementOption>> entry : matches.entrySet()) {
                Position pos = entry.getKey();
                List<PlacementOption> options = entry.getValue();

                if (options.isEmpty()) {
                    fail(String.format("No placement options for position (%d,%d)", pos.getX(), pos.getY()));
                    return;
                }

                // Check if this is one of our expected matches
                if ((pos.getX() == 1 && pos.getY() == 1) ||
                    (pos.getX() == 1 && pos.getY() == 2) ||
                    (pos.getX() == 3 && pos.getY() == 3) ||
                    (pos.getX() == 3 && pos.getY() == 4)) {

                    if (pos.getX() == 1 && (pos.getY() == 1 || pos.getY() == 2)) {
                        foundFirstMatch = true;
                    } else if (pos.getX() == 3 && (pos.getY() == 3 || pos.getY() == 4)) {
                        foundSecondMatch = true;
                    }

                    // Verify the placement option
                    PlacementOption option = options.get(0);
                    // Verify anchor position is as expected
                    Position anchor = option.getAnchor();
                    if (anchor == null) {
                        fail("Placement option has null anchor");
                        return;
                    }

                    List<Position> resourcePositions = option.getRelativeResourcePositions();

                    // Should have exactly 2 resource positions for this pattern
                    if (resourcePositions.size() != 2) {
                        fail(String.format("Expected 2 resource positions, found %d at (%d,%d)",
                            resourcePositions.size(), pos.getX(), pos.getY()));
                        return;
                    }
                }
            }

            if (!foundFirstMatch) {
                fail("Expected to find a match in the first position (1,1 or 1,2) but found none");
                return;
            }

            if (!foundSecondMatch) {
                fail("Expected to find a match in the second position (3,3 or 3,4) but found none");
                return;
            }

            incrementPassedTests();
            System.out.println("Multiple matches test passed");
        } catch (Exception e) {
            fail("Multiple matches test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
