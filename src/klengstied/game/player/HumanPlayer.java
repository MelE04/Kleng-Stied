package klengstied.game.player;

import kleinestaedte.preset.*;
import klengstied.game.gui.GUI;
import klengstied.game.GameBoard;

import java.io.Reader;
import java.awt.Color;


/**
 * @author Julia Eisele
 */
public class HumanPlayer extends EPlayer {
    /**
     * constructor 
     * @param gameConfigurationXML the game config
     * @param numplayers number of players
     * @param playerid ID of this player
     * @param allBoards start setup of each board sorted by playerIDs
     * @param name Playername
     * @param gui the gui
     */
    public HumanPlayer(Reader gameConfigurationXML, int numplayers, int playerid, GameBoard[] allBoards, String name, GUI gui, Color color) throws Exception{
        super(gameConfigurationXML, numplayers, playerid, allBoards, name, gui, color);
    }

    /**
     * requests the player to make a move
     * @return the move made
     */
    public Move request() throws Exception{
        if(allBoards[playerid].validMoves1().isEmpty()) return null;
        Move moveMade = gui.requestMoveFromCurrentHumanPlayer();
        updateHammerResourceOnAllBoards(moveMade.getHammerSelectedResource());
        allBoards[playerid].makeMove(moveMade);
        if(getCurrentPlayer == getHammerPlayer) gui.hamPlayRes(moveMade.getHammerSelectedResource());
        return moveMade;
    }
}
