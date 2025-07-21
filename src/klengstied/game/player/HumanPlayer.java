package klengstied.game.player;

import java.awt.Color;
import java.io.Reader;

import klengstied.game.GameBoard;

import java.io.Reader;
import java.awt.Color;
import java.util.List;

import klengstied.game.gui.GUI;
import klengstied.game.Building;

import kleinestaedte.preset.Move;

/**
 * @author Julia Eisele
 */
public class HumanPlayer extends EPlayer {
    /**
     * constructor 
     * @param gameConfigurationXML the game config
     * @param numplayers number of players
     * @param playerid ID of this player
     * @param name player name
     * @param color player color
     * @param allBoards start setup of each board sorted by playerIDs
     * @param gui the gui
     */
    public HumanPlayer(Reader gameConfigurationXML, int numplayers, int playerid, String name, Color color, GameBoard[] allBoards, GUI gui, List<Building> buildings) throws Exception{
        super(gameConfigurationXML, numplayers, playerid, name, color, allBoards, gui, buildings);
    }

    /**
     * requests the player to make a move
     * @return the move made
     */
    public Move request() throws Exception{
        if(requested) throw new Exception("requested called too often");
        if(getCurrentPlayer!=playerid) throw new Exception("requested called illegally");
        requested = true;
        if(allBoards[playerid].validMoves1().isEmpty()) return null;
        Move moveMade = gui.requestMoveFromCurrentHumanPlayer();
        updateHammerResourceOnAllBoards(moveMade.getHammerSelectedResource());
        allBoards[playerid].makeMove(moveMade);
        if(getCurrentPlayer == getHammerPlayer) gui.hamPlayRes(moveMade.getHammerSelectedResource());
        return moveMade;
    }
}
