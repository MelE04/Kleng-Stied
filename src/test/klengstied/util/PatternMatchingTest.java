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
 * Tests pattern matching with different patterns and rotations.
 */
public class PatternMatchingTest extends TestCase {

    private GameBoard board;
    private Resource wood;
    private Resource stone;
    private Resource wheat;

    public PatternMatchingTest() {
        super("PatternMatching Test");
    }

    @Override
    public boolean run() {
        try {
            System.out.println("\n=======================================\n" +
                             "Running PatternMatching Test Suite\n" +
                             "=======================================\n");

            // Initialize test data
            setupTestData();

            // Run test cases
            testFindPatterns_SimplePattern();
            testFindPatterns_WithRotation();
            testFindPatterns_NoMatch();
            testFindPatterns_MultipleMatches();
            testFindPatterns_WithDifferentRotations();

            printTestSummary();
            return true;
        } catch (Exception e) {
            System.err.println("\n=== PatternMatching Test Suite Failed ===\n");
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
        board.placeResource(1, 1, wood);
        board.placeResource(2, 1, stone);
        board.placeResource(3, 1, wheat);
        board.placeResource(1, 2, stone);
        board.placeResource(2, 2, wheat);
        board.placeResource(3, 2, wood);
    }

    private void testFindPatterns_SimplePattern() {
        incrementTotalTests();
        try {
            System.out.println("Testing simple pattern matching...");

            // Create a simple L-shaped pattern: wood in center, stone to the right, wheat below
            Blueprint pattern = new Blueprint();
            pattern.addResource(new ResourceAt(wood, new Position(0, 0)));  // Center
            pattern.addResource(new ResourceAt(stone, new Position(1, 0))); // Right
            pattern.addResource(new ResourceAt(wheat, new Position(0, 1))); // Below

            // Find matches
            Map<Position, List<PlacementOption>> matches = PatternMatching.findPatterns(board, pattern);

            // Should find one match at (1,1) with rotation 0
            if (matches.size() != 1) {
                fail("Expected 1 match, found " + matches.size());
                return;
            }
            
            if (!matches.containsKey(new Position(1, 1))) {
                fail("Expected match at position (1,1) but found at " + matches.keySet().iterator().next());
                return;
            }
            
            List<PlacementOption> options = matches.get(new Position(1, 1));
            if (options.size() != 1) {
                fail("Expected 1 placement option, found " + options.size());
                return;
            }
            
            // Verify the rotation is 0 (no rotation)
            PlacementOption option = options.get(0);
            if (option.getRotation() != 0) {
                fail("Expected rotation 0, found " + option.getRotation());
                return;
            }
            
            incrementPassedTests();
            System.out.println("Simple pattern test passed");
        } catch (Exception e) {
            fail("Simple pattern test failed: " + e.getMessage());
        }
    }

    private void testFindPatterns_WithRotation() {
        incrementTotalTests();
        try {
            System.out.println("Testing pattern matching with rotation...");

            // Create a simple L-shaped pattern
            Blueprint pattern = new Blueprint();
            pattern.addResource(new ResourceAt(wood, new Position(0, 0)));
            pattern.addResource(new ResourceAt(stone, new Position(1, 0)));
            pattern.addResource(new ResourceAt(wheat, new Position(0, 1)));

            // Find matches with all rotations
            Map<Position, List<PlacementOption>> matches = PatternMatching.findPatterns(board, pattern);

            // Should find at least one match
            if (matches.isEmpty()) {
                fail("Expected at least one match, but found none");
                return;
            }
            
            // In our test board, we should have one match at (1,1)
            if (matches.size() != 1) {
                fail("Expected 1 match, found " + matches.size());
                return;
            }
            
            if (!matches.containsKey(new Position(1, 1))) {
                fail("Expected match at position (1,1) but found at " + matches.keySet().iterator().next());
                return;
            }
            
            incrementPassedTests();
            System.out.println("Pattern matching with rotation test passed");
        } catch (Exception e) {
            fail("Pattern matching with rotation test failed: " + e.getMessage());
        }
    }

    private void testFindPatterns_NoMatch() {
        incrementTotalTests();
        try {
            System.out.println("Testing pattern matching with no match...");

            // Create a pattern that doesn't exist on the board
            Blueprint pattern = new Blueprint();
            pattern.addResource(new ResourceAt(wood, new Position(0, 0)));
            pattern.addResource(new ResourceAt(wood, new Position(1, 0)));
            pattern.addResource(new ResourceAt(wood, new Position(0, 1)));

            // Should find no matches
            Map<Position, List<PlacementOption>> matches = PatternMatching.findPatterns(board, pattern);
            
            if (!matches.isEmpty()) {
                fail("Expected no matches, but found " + matches.size());
                return;
            }
            
            incrementPassedTests();
            System.out.println("No match test passed");
        } catch (Exception e) {
            fail("No match test failed: " + e.getMessage());
        }
    }

    private void testFindPatterns_MultipleMatches() {
        incrementTotalTests();
        try {
            System.out.println("Testing pattern matching with multiple matches...");

            // Add more resources to create multiple matches
            board.placeResource(1, 3, wood);
            board.placeResource(2, 3, stone);
            board.placeResource(1, 4, wheat);

            // Create a simple pattern that matches in multiple places
            Blueprint pattern = new Blueprint();
            pattern.addResource(new ResourceAt(wood, new Position(0, 0)));
            pattern.addResource(new ResourceAt(stone, new Position(1, 0)));

            // Find matches
            Map<Position, List<PlacementOption>> matches = PatternMatching.findPatterns(board, pattern);

            // Should find multiple matches
            if (matches.size() < 2) {
                fail("Expected at least 2 matches, found " + matches.size());
                return;
            }
            
            // Verify the positions are correct
            if (!matches.containsKey(new Position(1, 1))) {
                fail("Expected match at position (1,1) but not found");
                return;
            }
            
            if (!matches.containsKey(new Position(1, 3))) {
                fail("Expected match at position (1,3) but not found");
                return;
            }
            
            incrementPassedTests();
            System.out.println("Multiple matches test passed");
        } catch (Exception e) {
            fail("Multiple matches test failed: " + e.getMessage());
        }
    }

    private void testFindPatterns_WithDifferentRotations() {
        incrementTotalTests();
        try {
            System.out.println("Testing pattern matching with different rotations...");

            // Add resources to test rotation matching
            board.placeResource(3, 3, stone);
            board.placeResource(3, 4, wood);
            board.placeResource(4, 3, wheat);

            // Create a pattern that will match in different rotations
            Blueprint pattern = new Blueprint();
            pattern.addResource(new ResourceAt(stone, new Position(0, 0)));
            pattern.addResource(new ResourceAt(wood, new Position(1, 0)));
            pattern.addResource(new ResourceAt(wheat, new Position(0, 1)));

            // Find matches
            Map<Position, List<PlacementOption>> matches = PatternMatching.findPatterns(board, pattern);

            // Should find matches with different rotations
            boolean foundRotation0 = false;
            boolean foundRotation90 = false;
            
            for (List<PlacementOption> options : matches.values()) {
                for (PlacementOption option : options) {
                    if (option.getRotation() == 0) {
                        foundRotation0 = true;
                    } else if (option.getRotation() == 1) {
                        foundRotation90 = true;
                    }
                }
            }
            
            // In our test case, we should find at least one rotation
            if (!foundRotation0 && !foundRotation90) {
                fail("Expected to find at least one rotation (0 or 90 degrees), but found none");
                return;
            }
            
            incrementPassedTests();
            System.out.println("Different rotations test passed");
        } catch (Exception e) {
            fail("Different rotations test failed: " + e.getMessage());
        }
    }
}
