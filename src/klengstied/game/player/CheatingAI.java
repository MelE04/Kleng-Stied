package klengstied.game.players;

import kleinestaedte.preset.*;
import klengstied.game.gui.GUI;
import klengstied.game.GameBoard;

import java.io.Reader;


public class CheatingAI extends EPlayer {
    private GUI gui;

    public HumanPlayer(Reader gameConfigurationXML, int numplayers, int playerid, GameBoard[] allBoards, String name, GUI gui){
        super(gameConfigurationXML, numplayers, playerid, allBoards, name);
        this.gui = gui;
    }

    public Move request(){
        Move moveMade = gui.requestMoveFromCurrentHumanPlayer();
        for(int i = 0; i < allBoards.length; i++){
            allBoards[i].update(moveMade);
        }
        return moveMade;
    }
}