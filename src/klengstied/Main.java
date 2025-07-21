package klengstied;

import java.awt.Color;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import javax.xml.parsers.ParserConfigurationException;

import klengstied.config.BoardSetup;
import klengstied.config.Config;
import klengstied.config.InvalidConfigException;

import klengstied.game.Building;
import klengstied.game.GameBoard;
import klengstied.game.Resource;

import klengstied.game.gui.GUI;

import klengstied.game.player.CheatingAI;
import klengstied.game.player.EPlayer;
import klengstied.game.player.HumanPlayer;
import klengstied.game.player.RandomAI;

import kleinestaedte.preset.ArgumentParser;
import kleinestaedte.preset.ImmutableList;
import kleinestaedte.preset.Logger;
import kleinestaedte.preset.Move;
import kleinestaedte.preset.PlayerType;

import org.xml.sax.SAXException;

/**
 * The main class of the Kleng Stied game application.
 * This class initializes the game environment, sets up players, and manages the game loop.
 * It handles the core game logic including player turns, move processing, and game state management.
 * The game supports multiple player types including human players and various AI opponents.
 *
 * @author Alexander Vorwerk
 */
public class Main {

	/**
	 * The main entry point for the Kleng Stied game.
	 *
	 * <p>This method initializes the game with the following steps:
	 * <ol>
	 *   <li>Parse command line arguments and initialize game settings</li>
	 *   <li>Load game configuration from file</li>
	 *   <li>Set up game boards and initialize player instances</li>
	 *   <li>Initialize the GUI (if enabled)</li>
	 *   <li>Run the main game loop</li>
	 *   <li>Handle game end conditions and determine the winner</li>
	 * </ol>
	 *
	 * @param args Command line arguments passed to the program
	 */
	public static void main(String[] args) {
		// Initialize argument parser with program information
		// This handles command line arguments and provides default settings
		ArgumentParser settings = new ArgumentParser(
			args,
			"Kleng Stied",
			"0.0.1",
			Arrays.asList("Melina Eckert", "Julia Eisele", "Alexander Vorwerk"),
			Arrays.asList()
		);

		Config gameConfig = null;
		try {
			gameConfig = new Config(new FileReader(settings.gameConfigurationFile));
		} catch (InvalidConfigException | ParserConfigurationException | SAXException | IOException e) {
			Logger.error(e);
			System.exit(1);
		}

		int playerCount = settings.playerTypes.size();
		Logger.info("Starting game with " + playerCount + " players");

		GameBoard[] boards;
		EPlayer[] players = new EPlayer[playerCount];
		BoardSetup boardSetup = gameConfig.getBoardSetup();

		// Initialize the GUI if needed (either explicitly enabled or if there are human players)
		GUI gui = null;
		if ( settings.showGUI || settings.playerTypes.contains(PlayerType.HUMAN) ) {
			boards = new GameBoard[playerCount];

			for (int i = 0 ; i < playerCount ; i++) {
				boards[i] = new GameBoard(boardSetup.getWidth(), boardSetup.getHeight());
				boards[i].initBoard(boardSetup.getResources(), boardSetup.getBuildings());
			}

			gui = new GUI(
				gameConfig.getResources().values().toArray(Resource[]::new),
				gameConfig.getBuildings().values().toArray(Building[]::new),
				boards,
				playerCount
			);
		}

		String[] playerNames = new String[playerCount];
		for (int i = 0 ; i < settings.playerNames.size() && i < playerCount ; i++) {
			playerNames[i] = settings.playerNames.get(i);
		}
		for (int i = settings.playerNames.size() ; i < playerCount ; i++) {
			playerNames[i] = "Player " + (i + 1);
		}

		Color[] playerColors = new Color[playerCount];
		for (int i = 0 ; i < settings.playerColors.size() && i < playerCount ; i++) {
			playerColors[i] = settings.playerColors.get(i);
		}
		for (int i = settings.playerColors.size() ; i < playerCount ; i++) {
			playerColors[i] = Color.getHSBColor((float) i / playerCount, 1, 1);
		}

		// Initialize each player based on their specified type
		for (int i = 0 ; i < playerCount ; i++) {
			boards = new GameBoard[playerCount];

			// Initialize game boards for each player
			// Each player gets their own board with the same initial setup
			for (int j = 0 ; j < playerCount ; j++) {
				boards[j] = new GameBoard(boardSetup.getWidth(), boardSetup.getHeight());
				boards[j].initBoard(boardSetup.getResources(), boardSetup.getBuildings());
			}

			switch (settings.playerTypes.get(i)) {
				case PlayerType.HUMAN:
					try {
						players[i] = new HumanPlayer(
							new FileReader(settings.gameConfigurationFile),
							playerCount,
							i,
							playerNames[i],
							playerColors[i],
							boards,
							gui
						);
					} catch (Exception e) {
						Logger.error(e);
						System.exit(1);
					}
					break;
				case PlayerType.RANDOM_AI:
					try {
						players[i] = new RandomAI(
							new FileReader(settings.gameConfigurationFile),
							playerCount,
							i,
							playerNames[i],
							playerColors[i],
							boards,
							gui
						);
					} catch (Exception e) {
						Logger.error(e);
						System.exit(1);
					}
					break;
				case PlayerType.CHEATING_AI:
					try {
						players[i] = new CheatingAI(
							new FileReader(settings.gameConfigurationFile),
							playerCount,
							i,
							playerNames[i],
							playerColors[i],
							boards,
							gui
						);
					} catch (Exception e) {
						Logger.error(e);
						System.exit(1);
					}
					break;

				case PlayerType.SIMPLE_AI:
					Logger.error("Simple AI player type not supported");
					System.exit(1);
					break;
				case PlayerType.ADVANCED_AI:
					Logger.error("Advanced AI player type not supported");
					System.exit(1);
					break;
				case PlayerType.REMOTE:
					Logger.error("Remote player type not supported");
					System.exit(1);
					break;

				default:
					Logger.error("Invalid player type: " + settings.playerTypes.get(i).toString());
					System.exit(1);
			}
		}

		if ( gui != null ) {
			gui.setPlayers(players);
		}

		Set<Integer> finishedPlayers = new HashSet<>();
		Set<Integer> playersCaughtCheating = new HashSet<>();
		int currentPlayerWithHammer = 0;
		int currentPlayer = 0;

		// Main game loop - continues until all players are eliminated
		do {
			// Skip players who have been eliminated from the hammer passing
			if ( finishedPlayers.contains(currentPlayerWithHammer) ) {
				currentPlayerWithHammer = (currentPlayerWithHammer + 1) % playerCount;
				continue;
			}

			Logger.debug("Player '" + playerNames[currentPlayerWithHammer] + "' has the hammer");

			for (int i = 0 ; i < playerCount ; i++) {
				players[i].setHammerPlayer(currentPlayerWithHammer);
			}
			if ( gui != null ) {
				gui.updateHammerPlayer(currentPlayerWithHammer);
			}

			// Process each player's turn in hammer order (starting with hammer player)
			for (int i = 0 ; i < playerCount ; i++) {
				currentPlayer = (currentPlayerWithHammer + i) % playerCount;

				// Skip eliminated players
				if ( finishedPlayers.contains(currentPlayer) ) {
					continue;
				}

				for (int j = 0 ; j < playerCount ; j++) {
					players[j].setCurrentPlayer(currentPlayer);
				}
				if ( gui != null ) {
					gui.updateCurrentPlayer(currentPlayer);
				}

				// Get the current player's move
				Move move = null;
				try {
					move = players[currentPlayer].request();
				} catch (Exception e) {
					Logger.error(e);
					return;
				}

				// Handle the case where a player gets eliminated (null move)
				// If a player gets eliminated, they are marked as finished/eliminated
				// and no longer participate in the game
				if ( move == null ) {
					finishedPlayers.add(currentPlayer);
					Logger.info("Player '" + playerNames[currentPlayer] + "' eliminated");

					// Special handling if the player with the hammer is eliminated
					// In this case, the next player gets the hammer
					if ( i == 0 ) {
						currentPlayerWithHammer = (currentPlayerWithHammer + 1) % playerCount;
						break;
					}

					continue;
				}

				Logger.info("Player '" + playerNames[currentPlayer] + "' made move: " + move);

				// Update all other players with the current player's move
				for (int j = 0 ; j < playerCount ; j++) {
					if ( j != currentPlayer ) {
						try {
							players[j].update(move);
							Logger.debug("Updating player '" + playerNames[j] + "' with move: " + move);
						} catch (Exception e) {
							Logger.info("Player '" + playerNames[j] + "' caught player '" + playerNames[currentPlayer] + "' making an invalid move");
							playersCaughtCheating.add(currentPlayer);
							finishedPlayers.add(currentPlayer);
							break;
						}
					}
				}

				// Update the GUI to reflect the move
				if ( gui != null ) {
					try {
						gui.updateGameBoard(currentPlayer, move);
						Logger.debug("Updating GUI for player '" + playerNames[currentPlayer] + "' with move: " + move);
					} catch (Exception e) {
						// ignore
					}
				}

				// Add a small delay for AI players to make the game more watchable
				if (!(players[currentPlayer] instanceof HumanPlayer)) {
					try {
						Thread.sleep(settings.delay);
					} catch (InterruptedException e) {
						Logger.warn(e);
					}
				}
			}

			currentPlayerWithHammer = (currentPlayerWithHammer + 1) % playerCount;
		} while (finishedPlayers.size() < playerCount);

		// Initialize a list to store final scores for all players
		// Each player's score is calculated by their respective Player instance
		// and represents their performance in the game (higher is better)
		ArrayList<Integer> scores = new ArrayList<>();

		// Calculate and verify each player's score
		// This loop ensures all players have a valid score before determining the winner
		for (int i = 0 ; i < playerCount ; i++) {
			try {
				int score = players[i].getScore();

				if ( playersCaughtCheating.contains(i) ) {
					Logger.info("Player '" + playerNames[i] + "' would have score " + score + " but was caught cheating");
				} else {
					Logger.info("Player '" + playerNames[i] + "' has score " + score);
				}

				scores.add(score);
			} catch (Exception e) {
				Logger.error("Unable to calculate score for player '" + playerNames[i] + "': " + e.getMessage());
				return;
			}
		}

		ImmutableList<Integer> scoresImmutable = new ImmutableList<>(scores);

		// Verify each player's score
		// This ensures that all players' scores are consistent with the game state
		for ( EPlayer player : players ) {
			try {
				player.verifyGame(scoresImmutable);
			} catch (Exception e) {
				Logger.error("Player '" + playerNames[player.playerid] + "' is unable to verify scores: " + e.getMessage());
				return;
			}
		}

		int maxScore = Collections.max(scoresImmutable);
		Set<Integer> winners = new HashSet<>();
		for (int i = 0 ; i < playerCount ; i++) {
			if ( scoresImmutable.get(i) == maxScore ) {
				winners.add(i);
			}
		}

		if ( gui != null ) {
			gui.gameEnded(winners, maxScore, playersCaughtCheating);
		}

		if ( winners.size() == 1 ) {
			Logger.info("Player '" + playerNames[winners.iterator().next()] + "' wins with " + maxScore + " points");
		} else {
			String winnerNames = "";
			for (int winner : winners) {
				winnerNames += playerNames[winner] + ", ";
			}
			winnerNames = winnerNames.substring(0, winnerNames.length() - 2);
			int lastComma = winnerNames.lastIndexOf(", ");
			if (lastComma != -1) {
				winnerNames = winnerNames.substring(0, lastComma) + " and " + winnerNames.substring(lastComma + 2);
			}
			Logger.info("Players '" + winnerNames + "' win with " + maxScore + " points");
		}
	}
}
