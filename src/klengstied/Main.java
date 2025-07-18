package klengstied;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.io.FileReader;
import java.io.IOException;
import javax.xml.parsers.ParserConfigurationException;
import org.xml.sax.SAXException;

import kleinestaedte.preset.ArgumentParser;
import kleinestaedte.preset.ImmutableList;
import klengstied.config.Config;
import klengstied.config.InvalidConfigException;
import klengstied.game.gui.GUI;
import kleinestaedte.preset.Logger;
import kleinestaedte.preset.Move;
import kleinestaedte.preset.PlayerType;
import klengstied.game.GameBoard;
import klengstied.game.Resource;
import klengstied.game.BoardSetup;
import klengstied.game.Building;
import klengstied.game.player.CheatingAI;
import klengstied.game.player.EPlayer;
import klengstied.game.player.HumanPlayer;
import klengstied.game.player.RandomAI;

/**
 * The main class of the game.
 *
 * @author Alexander Vorwerk
 */
public class Main {

	public static void main(String[] args) {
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

		GameBoard[] boards = new GameBoard[playerCount];
		EPlayer[] players = new EPlayer[playerCount];
		BoardSetup boardSetup = gameConfig.getBoardSetup();

		// Initialize boards before players so that all boards are available for the players
		for (int i = 0 ; i < playerCount ; i++) {
			boards[i] = new GameBoard(boardSetup.getWidth(), boardSetup.getHeight());
			boards[i].initBoard(boardSetup.getResources(), boardSetup.getBuildings());
		}

		GUI gui = null;
		if ( settings.showGUI || settings.playerTypes.contains(PlayerType.HUMAN) ) {
			gui = new GUI(
				gameConfig.getResources().values().toArray(new Resource[0]),
				gameConfig.getBuildings().values().toArray(new Building[0]),
				boards,
				playerCount
			);
		}

		for (int i = 0 ; i < playerCount ; i++) {
			switch (settings.playerTypes.get(i)) {
				case PlayerType.HUMAN:
					try {
						players[i] = new HumanPlayer(
							new FileReader(settings.gameConfigurationFile),
							playerCount,
							i,
							boards,
							settings.playerNames.get(i),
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
							boards,
							settings.playerNames.get(i)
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
							boards,
							settings.playerNames.get(i)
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
		int currentPlayerWithHammer = 0;
		int currentPlayer = 0;

		// Game loop
		do {
			if ( finishedPlayers.contains(currentPlayerWithHammer) ) {
				currentPlayerWithHammer = (currentPlayerWithHammer + 1) % playerCount;
				continue;
			}

			Logger.debug("Player " + currentPlayerWithHammer + " has the hammer");

			for (int i = 0 ; i < playerCount ; i++) {
				players[i].setHammerPlayer(currentPlayerWithHammer);
			}
			if ( gui != null ) {
				gui.updateHammerPlayer(currentPlayerWithHammer);
			}

			for (int i = 0 ; i < playerCount ; i++) {
				currentPlayer = (currentPlayerWithHammer + i) % playerCount;

				if ( finishedPlayers.contains(currentPlayer) ) {
					continue;
				}

				for (int j = 0 ; j < playerCount ; j++) {
					players[j].setCurrentPlayer(currentPlayer);
				}
				if ( gui != null ) {
					gui.updateCurrentPlayer(currentPlayer);
				}

				Move move = null;
				try {
					move = players[currentPlayer].request();
					Logger.debug("Player " + currentPlayer + " made move: " + move);
				} catch (Exception e) {
					Logger.error(e);
					return;
				}

				if ( move == null ) {
					finishedPlayers.add(currentPlayer);
					Logger.info("Player " + currentPlayer + " eliminated");
					if ( i == 0 ) {
						// If the player with the hammer eliminated, the next player gets the hammer
						currentPlayerWithHammer = (currentPlayerWithHammer + 1) % playerCount;
						break;
					}
					continue;
				}

				for (int j = 0 ; j < playerCount ; j++) {
					if ( j != currentPlayer ) {
						try {
							players[j].update(move);
							Logger.debug("Updating player " + j + " with move: " + move);
						} catch (Exception e) {
							Logger.error(e);
							return;
						}
					}
				}

				if ( gui != null ) {
					gui.updateGameBoard(currentPlayer, move);
					Logger.debug("Updating GUI for player " + currentPlayer + " with move: " + move);
				}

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

		ArrayList<Integer> scores = new ArrayList<>();

		for (int i = 0 ; i < playerCount ; i++) {
			try {
				int score = players[i].getScore();
				Logger.info("Player " + i + " has score " + score);
				scores.add(score);
			} catch (Exception e) {
				Logger.error(e);
				return;
			}
		}

		ImmutableList<Integer> scoresImmutable = new ImmutableList<>(scores);

		for ( EPlayer player : players ) {
			try {
				player.verifyGame(scoresImmutable);
			} catch (Exception e) {
				Logger.error(e);
				return;
			}
		}

		int maxScore = Collections.max(scoresImmutable);
		int winner = scoresImmutable.indexOf(maxScore);

		if ( gui != null ) {
			gui.gameEnded(winner, maxScore);
		}

		Logger.info("Player " + winner + " wins with " + maxScore + " points");
	}
}
