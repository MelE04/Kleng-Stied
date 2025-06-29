package klengstied.game.players;

import kleinestaedte.preset.*;
import klengstied.game.gui.GUI;
import klengstied.game.GameBoard;

import java.io.Reader;


public class HumanPlayer extends EPlayer {
    private GUI gui;

    public HumanPlayer(Reader gameConfigurationXML, int numplayers, int playerid, GameBoard[] allBoards, String name, GUI gui){
        super(gameConfigurationXML, numplayers, playerid, allBoards, name, players);
        this.gui = gui;
    }

    public Move request(){
        Move moveMade = gui.requestMoveFromCurrentHumanPlayer();
        allBoards[playerid].makeMove(moveMade);
        for(int i = 0; i < players.length; i++){
            if(i != playerid) players[i].allBoards[playerid].update(moveMade);
        }
        return moveMade;
    }
}
