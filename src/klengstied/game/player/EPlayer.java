package klengstied.game.players;

import kleinestaedte.preset.*;
import klengstied.game.GameBoard;


import java.util.List;
import java.io.Reader;

public abstract class EPlayer implements Player {
    private final String name;
    private int playerId;
    private int numPlayers;
    private int score;
    public GameBoard[] allBoards;
    public EPlayer[] players;


    public EPlayer(Reader gameConfigurationXML, int numplayers, int playerid, GameBoard[] allBoards, String name){
        this.allBoards = allBoards;
        this.name = name;
        init(gameConfigurationXML, numPlayers, playerid);
    }

    public void getPlayers(EPlayer[] players){
        this.players = players;
    }

    @Override
    public String getName() throws Exception{
        return name;
    }

    @Override
    public void init(Reader gameConfigurationXML, int numplayers, int playerid) throws Exception{
        if(numplayers < 1 || playerid > numplayers) throw new Exception("Invalid initialisation!");
        this.numPlayers = numplayers;
        this.playerId = playerid;
        Config parser = new Config(gameConfigurationXML);
    }


    public abstract Move request();

    public void update(Move opponentMove) throws Exception {
        allBoards[getCurrentPlayer].makeMove(opponentMove);
    }

    public int getScore() throws Exception{
        return allBoards[playerId].calculatePointsForPlayer();
    }

    public void verifyGame(ImmutableList<Integer> scores) throws Exception{
        for(int i = 0; i<allBoards.length; i++){
            int givenScore = scores.get(i);
            int trackedScore = allBoards[i].calculatePointsForPlayer();
            if(givenScore != trackedScore) throw new Exception("Tracked score does not equal given score!");
        }
    }
}