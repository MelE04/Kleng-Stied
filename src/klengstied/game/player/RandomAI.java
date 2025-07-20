package klengstied.game.player;

import kleinestaedte.preset.*;
import klengstied.game.GameBoard;
import klengstied.game.Resource;
import klengstied.game.Building;
import klengstied.game.PlacementOption;
import klengstied.game.gui.GUI;

import java.io.Reader;
import java.util.Random;
import java.util.ArrayList;
import java.util.Map;
import java.util.List;
import java.awt.Color;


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
    public RandomAI(Reader gameConfigurationXML, int numplayers, int playerid, GameBoard[] allBoards, String name, GUI gui, Color color) throws Exception{
        super(gameConfigurationXML, numplayers, playerid, allBoards, name, gui, color);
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
            List <Position> resourcePositions = pickedPlacementBui.getRelativeResourcePositions();
            Position pickedPos = resourcePositions.get(rand.nextInt(resourcePositions.size()));
            if(hamPlay){
                Move moveMade = new Move(hammerRes.getName(), randomResPos, randomBui.getName(), pickedPos, resourcePositions);
                updateHammerResourceOnAllBoards(moveMade.getHammerSelectedResource());
                allBoards[playerid].makeMove(moveMade);
                gui.hamPlayRes(hammerRes.getName());
                return moveMade;
            } else {
                Move moveMade = new Move(randomResPos, randomBui.getName(), pickedPos, resourcePositions);
                updateHammerResourceOnAllBoards(moveMade.getHammerSelectedResource());
                allBoards[playerid].makeMove(moveMade);
                return moveMade;
            }
        }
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
            gui.hamPlayRes(hammerRes.getName());
            return moveMade;
        } else {
            Move moveMade = new Move(randomResPos);
            updateHammerResourceOnAllBoards(moveMade.getHammerSelectedResource());
            allBoards[playerid].makeMove(moveMade);
            return moveMade;
        }
    }
}
