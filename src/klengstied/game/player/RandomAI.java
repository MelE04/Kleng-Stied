package klengstied.game.player;

import kleinestaedte.preset.*;
import klengstied.game.gui.GUI;
import klengstied.game.GameBoard;
import klengstied.game.Resource;
import klengstied.game.Building;
import klengstied.game.PlacementOption;
import klengstied.game.Blueprint;
import klengstied.game.ResourceAt;

import java.io.Reader;
import java.util.Random;
import java.util.ArrayList;
import java.util.Map;
import java.util.List;


public class RandomAI extends EPlayer {
    public Resource[] res;
    public Random rand = new Random();
    public Resource hammerRes;
    public Building[] bui;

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
    public RandomAI(Reader gameConfigurationXML, int numplayers, int playerid, GameBoard[] allBoards, String name, Resource[] res, Resource hammerRes) throws Exception{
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
        int randResPos = rand.nextInt(emptyFields.size());
        Position randomResPos = emptyFields.get(randResPos);

        //Building
        int r = rand.nextInt(1);
        if(r == 0){
            return noBuilding(hamPlay, randomResPos);
        } else {
            List<Blueprint> blueprints = new ArrayList<>();
            for(Building b: bui){
                blueprints.add(b.getBlueprint());
            }
            Map<Building, List<PlacementOption>> two = allBoards[playerid].validMoves2(blueprints);
            if(two.isEmpty()) return noBuilding(hamPlay, randomResPos);
            List<Building> buildings = new ArrayList<>(two.keySet());
            Building randomBui = buildings.get(rand.nextInt(buildings.size()));
            List<PlacementOption> option = two.get(randomBui);
            PlacementOption pickedPlacementBui = option.get(rand.nextInt(option.size()));
            if(hamPlay){
                Move moveMade = new Move(hammerRes.getName(), randomResPos, randomBui.getName(), pickedPlacementBui.getAnchor(), getPositions(pickedPlacementBui));
                updateOthers(moveMade);
                return moveMade;
            } else {
                Move moveMade = new Move(randomResPos, randomBui.getName(), pickedPlacementBui.getAnchor(), getPositions(pickedPlacementBui));
                updateOthers(moveMade);
                return moveMade;
            }

        }
    }

    /**
     * Help method
     * @param placement the placement of a building
     * @return the fields needed for that
     */
    private List<Position> getPositions(PlacementOption placement){
        Position anchor = placement.getAnchor();
        int rotation = placement.getRotation();
        Blueprint bluepr = placement.getBlueprint();
        List<Position> end = new ArrayList<>();

        for(ResourceAt ra: bluepr.getRequiredResources()){
            Position p = ra.getPosition(); 
            int x = p.getX();
            int y = p.getY();
            int rx = 0;
            int ry = 0;
            switch(rotation){
                case 0:
                    rx = x;
                    ry = y;
                    break;
                case 1:
                    rx = -y;
                    ry = x;
                    break;
                case 2:
                    rx = -x;
                    ry = -y;
                    break;
                case 3:
                    rx = y;
                    ry = -x;
                    break;
            }
            end.add(new Position(anchor.getX()+rx, anchor.getY() + ry));
        }
        return end;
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
    protected Move updateOthers(Move moveMade){
        allBoards[playerid].makeMove(moveMade);
        for(int i = 0; i < players.length; i++){
            if(i != playerid) players[i].update(moveMade);
        }
        return moveMade;
    }
}