package klengstied.game.player;

import kleinestaedte.preset.*;
import klengstied.game.GameBoard;
import klengstied.game.Resource;

import java.io.Reader;


public class CheatingAI extends RandomAI {
    /**
     * constructor 
     * @param gameConfigurationXML the game config
     * @param numplayers number of players
     * @param playerid ID of this player
     * @param allBoards start setup of each board sorted by playerIDs
     * @param name Playername
     * @param gui the gui
     */
    public CheatingAI(Reader gameConfigurationXML, int numplayers, int playerid, GameBoard[] allBoards, String name, Resource[] res, Resource hammerRes) throws Exception{
        super(gameConfigurationXML, numplayers, playerid, allBoards, name, res, hammerRes);
    }

    /**
     * requests player to make a move, with 80% chance the move is random and legal, with 20% chance the move is random and might be illegal
     * @return the move made
     */
    public Move request() throws Exception{
        int r = rand.nextInt(5);
        if(r<4) return super.request();
        boolean hamPlay = (super.getHammerPlayer == playerid);
        if(hamPlay){
            int randomRes = rand.nextInt(res.length);
            hammerRes = res[randomRes];
        }
        int rx = rand.nextInt(allBoards[playerid].getGrid().length);
        int ry = rand.nextInt(allBoards[playerid].getGrid().length);
        Position p = new Position(rx,ry);
        if(hamPlay){
            super.updateOthers(new Move(hammerRes.getName(), p));
            return new Move(hammerRes.getName(), p);
        }
        super.updateOthers(new Move(p));
        return new Move(p);
    }
}