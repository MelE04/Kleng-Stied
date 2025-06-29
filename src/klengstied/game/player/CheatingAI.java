package klengstied.game.players;

import kleinestaedte.preset.*;
import klengstied.game.gui.GUI;
import klengstied.game.GameBoard;

import java.io.Reader;


public class CheatingAI extends RandomAI {

    public CheatingAI(Reader gameConfigurationXML, int numplayers, int playerid, GameBoard[] allBoards, String name, Resource[] res, Resource hammerRes){
        super(gameConfigurationXML, numplayers, playerid, allBoards, name, res, hammerRes);
    }

    public Move request(){
        int r = rand.nextInt(5);
        if(r<4) return super.request();
        boolean hamPlay = (getHammerPlayer == playerid);
        if(hamPlay){
            int randomRes = rand.nextInt(res.length);
            hammerRes = res[randomRes];
        }
        int rx = rand.nextInt(allBoards.getGrid().length);
        int ry = rand.nextInt(allBoards.getGrid().length);
        Position p = new Position(rx,ry);
        if(hamPlay) return Move(hammerRes, p);
        return Move(p);
    }
}