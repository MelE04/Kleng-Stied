package klengstied.game.player;

import kleinestaedte.preset.*;
import klengstied.game.gui.GUI;
import klengstied.game.GameBoard;

import java.io.Reader;

/**
 * @author Julia Eisele
 */
public class HumanPlayer extends EPlayer {
    private GUI gui;

    /**
     * constructor 
     * @param gameConfigurationXML the game config
     * @param numplayers number of players
     * @param playerid ID of this player
     * @param allBoards start setup of each board sorted by playerIDs
     * @param name Playername
     * @param gui the gui
     */
    public HumanPlayer(Reader gameConfigurationXML, int numplayers, int playerid, GameBoard[] allBoards, String name, GUI gui) throws Exception{
        super(gameConfigurationXML, numplayers, playerid, allBoards, name);
        this.gui = gui;
    }

    /**
     * requests the player to make a move
     * @return the move made
     */
    public Move request() throws Exception{
        if(allBoards[playerid].validMoves1().isEmpty()) return null;
        Move moveMade = gui.requestMoveFromCurrentHumanPlayer();
        allBoards[playerid].makeMove(moveMade);
        updateHammerResourceOnAllBoards(moveMade.getHammerSelectedResource());
        return moveMade;
    }
}
