package klengstied;

import java.util.Arrays;
import java.io.IOException;
import javax.xml.parsers.ParserConfigurationException;
import org.xml.sax.SAXException;

import kleinestaedte.preset.ArgumentParser;
import kleinestaedte.preset.ImmutableList;
import klengstied.config.Config;
import klengstied.config.InvalidConfigException;
import klengstied.game.gui.GUI;
import kleinestaedte.preset.Logger;
import kleinestaedte.preset.PlayerType;
import klengstied.game.GameBoard;
import klengstied.game.Resource;
import klengstied.game.BoardSetup;
import klengstied.game.Building;
import kleinestaedte.preset.Player;

public class Main {

	public static void main(String[] args) {
		ArgumentParser settings = new ArgumentParser(
			args,
			"Kleng Stied",
			"0.0.1",
			Arrays.asList("Melina Eckert", "Julia Eisele", "Alexander Vorwerk"),
			Arrays.asList()
		);

		Config config = null;
		try {
			config = new Config(settings.gameConfigurationFile);
		} catch (InvalidConfigException | ParserConfigurationException | SAXException | IOException e) {
			Logger.error(e);
			System.exit(1);
		}

		int nPlayers = settings.playerTypes.size();

		GameBoard[] boards = new GameBoard[nPlayers];
		Player[] players = new Player[nPlayers];

		BoardSetup boardSetup = config.getBoardSetup();

		for (int i = 0 ; i < nPlayers; i++) {
			boards[i] = new GameBoard(boardSetup.getWidth(), boardSetup.getHeight());
			boards[i].initBoard(boardSetup.getResources(), boardSetup.getBuildings());

			switch (settings.playerTypes.get(i)) {
				case PlayerType.HUMAN:
					// TODO new HumanPlayer
					break;
				case PlayerType.RANDOM_AI:
					// TODO new RandomAIPlayer
					break;
				case PlayerType.CHEATING_AI:
					// TODO new CheatingAIPlayer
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

		if ( settings.showGUI || settings.playerTypes.contains(PlayerType.HUMAN) ) {
			GUI gui = new GUI(
				config.getResources().values().toArray(new Resource[0]),
				config.getBuildings().values().toArray(new Building[0]),
				boards,
				players
			);
		}

		boolean gameFinished = false;
		int currentPlayerWithHammer = 0;

		do {
			// Game loop

			currentPlayerWithHammer = (currentPlayerWithHammer + 1) % nPlayers;
		} while (!gameFinished);

		ImmutableList<Integer> scores = null;

		for ( Player player : players ) {
			try {
				player.verifyGame(scores);
			} catch (Exception e) {
				Logger.error(e);
				System.exit(1);
			}
		}
	}
}