package klengstied.game.player;

import kleinestaedte.preset.*;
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

/**
 * @author Julia Eisele
 */
public class RandomAI extends EPlayer {
    public Random rand = new Random();
    public Resource hammerRes;
    public List<Resource> res;
    public List<Building> bui;

    /**
     * constructor 
     * @param gameConfigurationXML the game config
     * @param numplayers number of players
     * @param playerid ID of this player
     * @param allBoards start setup of each board sorted by playerIDs
     * @param name Playername
     */
    public RandomAI(Reader gameConfigurationXML, int numplayers, int playerid, GameBoard[] allBoards, String name) throws Exception{
        super(gameConfigurationXML, numplayers, playerid, allBoards, name);
        this.res = new ArrayList<>(this.config.getResources().values());
        this.bui = new ArrayList<>(this.config.getBuildings().values());
    }

    /**
     * requests player to make move
     * @return random legal move
     */
    public Move request() throws Exception{
        //Resource
        List<Position> emptyFields = allBoards[playerid].validMoves1();
        if(emptyFields.isEmpty()) return null;
        boolean hamPlay = (getHammerPlayer == playerid);
        if(hamPlay){
            int randomRes = rand.nextInt(res.size());
            hammerRes = res.get(randomRes);
        }
        int randResPos = rand.nextInt(emptyFields.size());
        Position randomResPos = emptyFields.get(randResPos);

        //Building
        int r = rand.nextInt(2);
        if(r == 0){
            return noBuilding(hamPlay, randomResPos);
        } else {
            Map<Building, List<PlacementOption>> two = allBoards[playerid].validMoves2(bui);
            if(two.isEmpty()) return noBuilding(hamPlay, randomResPos);
            List<Building> buildings = new ArrayList<>(two.keySet());
            Building randomBui = buildings.get(rand.nextInt(buildings.size()));
            List<PlacementOption> option = two.get(randomBui);
            PlacementOption pickedPlacementBui = option.get(rand.nextInt(option.size()));
            if(hamPlay){
                Move moveMade = new Move(hammerRes.getName(), randomResPos, randomBui.getName(), pickedPlacementBui.getAnchor(), getPositions(pickedPlacementBui));
                updateHammerResourceOnAllBoards(moveMade.getHammerSelectedResource());
                allBoards[playerid].makeMove(moveMade);
                return moveMade;
            } else {
                Move moveMade = new Move(randomResPos, randomBui.getName(), pickedPlacementBui.getAnchor(), getPositions(pickedPlacementBui));
                updateHammerResourceOnAllBoards(moveMade.getHammerSelectedResource());
                allBoards[playerid].makeMove(moveMade);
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
            System.out.println("Rotation: "+rotation + " " +x + " "+ y);
            switch(rotation){
                case 0:
                    rx = -x;
                    ry = y;
                    break;
                case 1:
                    rx = y;
                    ry = x;
                    break;
                case 2:
                    rx = x;
                    ry = y;
                    break;
                case 3:
                    rx = y;
                    ry = x;
                    break;
            }
            end.add(new Position(anchor.getX()+rx, anchor.getY() + ry));
        }
        return end;
    }

    /**
     * help method
     * @param hamPlay whether the player has the hammer
     * @param randomResPos picked position for the resource
     * @return move made
     */
    private Move noBuilding(boolean hamPlay, Position randomResPos) throws Exception{
        if(hamPlay){
            Move moveMade = new Move(hammerRes.getName(), randomResPos);
            updateHammerResourceOnAllBoards(moveMade.getHammerSelectedResource());
            allBoards[playerid].makeMove(moveMade);
            return moveMade;
        } else {
            Move moveMade = new Move(randomResPos);
            updateHammerResourceOnAllBoards(moveMade.getHammerSelectedResource());
            allBoards[playerid].makeMove(moveMade);
            return moveMade;
        }
    }
}
