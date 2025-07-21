package klengstied.game.player;

import java.awt.Color;
import java.io.Reader;

import klengstied.config.Config;

import java.io.Reader;
import java.awt.Color;
import java.util.List;
import java.util.ArrayList;

import klengstied.game.GameBoard;
import klengstied.game.Resource;
import klengstied.game.Building;

import klengstied.game.gui.GUI;

import kleinestaedte.preset.ImmutableList;
import kleinestaedte.preset.Move;
import kleinestaedte.preset.Player;

/**
 * @author Julia Eisele
 */
public abstract class EPlayer implements Player {
    private final String name;
    public int playerid;
    private int numPlayers;
    private int score;
    protected Config config;
    protected GUI gui;
    public GameBoard[] allBoards;
    public EPlayer[] players;
    protected int getHammerPlayer = 0;
    protected int getCurrentPlayer = 0;
    protected Color color;
    private boolean updated = false;
    protected boolean requested = false;
    private boolean initdone = false;

    /**
     * constructor
     * @param gameConfigurationXML the game config
     * @param numplayers how many players are playing
     * @param playerid ID of the player
     * @param name player name
     * @param color player color
     * @param allBoards the start setup each board has
     * @param gui the gui
     */
    public EPlayer(Reader gameConfigurationXML, int numplayers, int playerid, String name, Color color, GameBoard[] allBoards, GUI gui) throws Exception{
        this.allBoards = allBoards;
        this.name = name;
        this.color = color;
        this.gui = gui;
        this.color = color;
        init(gameConfigurationXML, numplayers, playerid);
    }

    /**
     * passes on all players
     * @param players array with all players sorted by playerID
     */
    public void setPlayers(EPlayer[] players){
        this.players = players;
    }

    /**
     * sets hammer player
     * @param idHammerPlayer the id of the player with the hammer
     */
    public void setHammerPlayer(int idHammerPlayer){
        this.getHammerPlayer = idHammerPlayer;
    }

    /**
     * sets current player
     * @param idCurPlayer id of the current player
     */
    public void setCurrentPlayer(int idCurPlayer){
        this.getCurrentPlayer = idCurPlayer;
        this.updated = false;
        this.requested = false;
       }

    /**
     * returns name throws Exception if no name
     * @return Player name
     */
    @Override
    public String getName() throws Exception{
        if(name != null) return name;
        else throw new Exception("player " + playerid + " has no name");
    }

    /**
     * returns color
     * @return Color of Player
     */
    public Color getColor(){
        return color;
    }

    /**
     * initialiser, throws Exception if invalid initialisation or call
     * @param gameConfigurationXML the game config
     * @param numplayers Number of players
     * @param playerid the player id
     */
    @Override
    public void init(Reader gameConfigurationXML, int numplayers, int playerid) throws Exception {
        if(initdone) throw new Exception("invalid call of init in Player");
        initdone = true;
        if(numplayers < 1 || playerid > numplayers) throw new Exception("Invalid initialisation in EPlayer!, numpl: " + numplayers + ", playerid: " + playerid);
        this.numPlayers = numplayers;
        this.playerid = playerid;
        this.config = new Config(gameConfigurationXML);
    }

    /**
     * requests Move from player, individuall to each player type
     * @return Move made
     * @throws Exception
     */
    public abstract Move request() throws Exception;

    /**
     * updates the move made by the current player on the board saved by this player, throws Exception if call or move invalid
     * @param opponentMove move made by opponent
     */
    public void update(Move opponentMove) throws Exception {
        if(getCurrentPlayer==playerid) throw new Exception("update was called illegally");
        if(updated == true) throw new Exception("update was called too often");
        //checkt, ob Move legal
        List<Building> buildingsList = new ArrayList<>(this.config.getBuildings().values());
        if(!allBoards[getCurrentPlayer].checkMoveValid(opponentMove, buildingsList, getHammerPlayer, getCurrentPlayer)) throw new Exception("Move is not valid");
        //speichert Move auf Board zum Tracken der Züge des Spielers
        updateHammerResourceOnAllBoards(opponentMove.getHammerSelectedResource());
        allBoards[getCurrentPlayer].makeMove(opponentMove);
        updated = true;
    }

    /**
     * updates the hammer resource on all boards if it is not null
     * @param resName the name of the resource to update
     */
    protected void updateHammerResourceOnAllBoards(String resName) throws Exception {
        if (resName != null) {
            for (int i = 0; i < numPlayers; i++) {
                allBoards[i].setHammerResource(Resource.of(resName));
            }

            gui.updateHammerResourceOnAllBoards(resName);
        }
    }

    /**
     * returns Score
     * @param Score
     */
    public int getScore() throws Exception{
        return allBoards[playerid].calculatePointsForPlayer();
    }

    /**
     * verifies game: checks whether all saved scores match the scores passed to it, throws Exception if not
     * @param scores the scores to compare
     */
    public void verifyGame(ImmutableList<Integer> scores) throws Exception{

        for(int i = 0; i<allBoards.length; i++){
            int givenScore = scores.get(i);
            int trackedScore = allBoards[i].calculatePointsForPlayer();
            if(givenScore != trackedScore) throw new Exception("Tracked score does not equal given score!");
        }
    }
}
