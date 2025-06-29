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

    public RandomAI(Reader gameConfigurationXML, int numplayers, int playerid, GameBoard[] allBoards, String name, Resource[] res, Resource hammerRes){
        super(gameConfigurationXML, numplayers, playerid, allBoards, name);
        this.res = res;
        this.hammerRes = hammerRes;
    }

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
                update(moveMade);
                return moveMade;
            } else {
                Move movemade = new Move();
                update(moveMade);
                return makeMove;
            }

        }
    }

    private Move noBuilding(boolean hamPlay, Position randomResPos){
        if(hamPlay){
            Move moveMade = new Move(hammerRes.getName(), randomResPos);
            update(moveMade);
            return moveMade;
        } else {
            Move moveMade = new Move(randomResPos);
            update(moveMade);
            return moveMade;
        }
    }


    private void update(Move moveMade){
        allBoards[playerid].makeMove(moveMade);
        for(int i = 0; i < players.length; i++){
            if(i != playerid) players[i].allBoards[playerid].update(moveMade);
        }
        return moveMade;
    }
}