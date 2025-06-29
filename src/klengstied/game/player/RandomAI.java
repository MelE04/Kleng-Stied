package klengstied.game.players;

import kleinestaedte.preset.*;
import klengstied.game.gui.GUI;
import klengstied.game.GameBoard;

import java.io.Reader;
import java.util.Random;


public class RandomAI extends EPlayer {
    private Resource[] res;
    private Random rand = new Random();
    private Resource hammerRes;
    private Building[] bui;

        /**
     * constructor 
     * @param gameConfigurationXML the game config
     * @param numplayers number of players
     * @param playerid ID of this player
     * @param allBoards start setup of each board sorted by playerIDs
     * @param name Playername
     * @param res all resources
     * @param hammerRes the resource picked by the hammer player
     */
    public RandomAI(Reader gameConfigurationXML, int numplayers, int playerid, GameBoard[] allBoards, String name, Resource[] res, Resource hammerRes){
        super(gameConfigurationXML, numplayers, playerid, allBoards, name);
        this.res = res;
        this.hammerRes = hammerRes;
    }

    /**
     * requests player to make move
     * @return random legal move
     */
    public Move request(){
        //Resource
        List<Position> emptyFields = allBoards[playerid].validMoves1();
        boolean hamPlay = (getHammerPlayer == playerid);
        if(hamPlay){
            int randomRes = rand.nextInt(res.length);
            hammerRes = res[randomRes];
        }
        int randResPos = rand.nextInt(emptyFields.length);
        Position randomResPos = emptyFields.get(randomResPos);

        //Building
        int r = rand.nextInt(1);
        if(r == 0){
            return noBuilding();
        } else {
            List<PlacementOption> two = allBoards[playerid].validMoves2;
            if(two.length == 0) return noBuilding(hamPlay, randomResPos);
            int randomBuiNum = rand.nextInt(two.length);
            PlacementOption buil = two[randomBuiNum];
            if(hamPlay){
                Move moveMade = new Move(hammerRes.getName(), randomResPos, );
                updateOthers(moveMade);
                return moveMade;
            } else {
                Move movemade = new Move();
                updateOthers(moveMade);
                return makeMove;
            }

        }
    }

    /**
     * help method
     * @param hamPlay whether the player has the hammer
     * @param ramdomResPos picked position for the resource
     * @return move made
     */
    private Move noBuilding(boolean hamPlay, Position randomResPos){
        if(hamPlay){
            Move moveMade = new Move(hammerRes.getName(), randomResPos);
            updateOthers(moveMade);
            return moveMade;
        } else {
            Move moveMade = new Move(randomResPos);
            updateOthers(moveMade);
            return moveMade;
        }
    }

    /**
     * updates the other players
     * @param moveMade the move made by that player
     */
    private void updateOthers(Move moveMade){
        allBoards[playerid].makeMove(moveMade);
        for(int i = 0; i < players.length; i++){
            if(i != playerid) players[i].allBoards[playerid].update(moveMade);
        }
        return moveMade;
    }
}