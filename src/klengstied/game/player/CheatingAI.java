package klengstied.game.player;

import java.awt.Color;
import java.io.Reader;
import java.util.List;

import klengstied.game.GameBoard;

import klengstied.game.gui.GUI;
import klengstied.game.Building;

import java.io.Reader;
import java.awt.Color;

import kleinestaedte.preset.Logger;
import kleinestaedte.preset.Move;
import kleinestaedte.preset.Position;

/**
 * @author Julia Eisele
 */
public class CheatingAI extends RandomAI {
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
    public CheatingAI(Reader gameConfigurationXML, int numplayers, int playerid, String name, Color color, GameBoard[] allBoards, GUI gui) throws Exception{
        super(gameConfigurationXML, numplayers, playerid, name, color, allBoards, gui);
    }

    /**
     * requests player to make a move, with 80% chance the move is random and legal, with 20% chance the move is random and might be illegal
     * @return the move made
     */
    public Move request() throws Exception{
        if(requested) throw new Exception("requested called too often cheatingAI");
        if(getCurrentPlayer!=playerid) throw new Exception("requested called illegally");
        requested = true;
        if(allBoards[playerid].validMoves1().isEmpty()) return null;

        //schummelt nur manchmal
        int r = rand.nextInt(5);
        if(r<4) return super.request();
        Logger.debug("CheatingAI: " + playerid + " is cheating (trying to place a resource potentially illegally)");
        //falls Spieler Hammer hat, wird irgendeine Ressource ausgesucht
        boolean hamPlay = (super.getHammerPlayer == playerid);
        if(hamPlay){
            int randomRes = rand.nextInt(res.size());
            gui.hamPlayRes(res.get(randomRes).getName());
            super.hammerRes = res.get(randomRes);
        }
        //manchmal auch ohne Hammer
        boolean cheatedHammer = false;
        r = rand.nextInt(5);
        if(r<4) {
            cheatedHammer = true;
            int randomRes = rand.nextInt(res.size());
            gui.hamPlayRes(res.get(randomRes).getName());
            super.hammerRes = res.get(randomRes);
        }
        //zufällige Position wird gewählt. Kann legal sein oder illegal
        int rx = rand.nextInt(allBoards[playerid].getGrid().length);
        int ry = rand.nextInt(allBoards[playerid].getGrid()[0].length);
        Position p = new Position(rx,ry);
        Move moveMade;
        if(hamPlay || cheatedHammer){
            moveMade = new Move(super.hammerRes.getName(), p);
        } else {
            moveMade = new Move(p);
        }
        updateHammerResourceOnAllBoards(moveMade.getHammerSelectedResource());
        allBoards[playerid].makeMove(moveMade);
        return moveMade;
    }
}
