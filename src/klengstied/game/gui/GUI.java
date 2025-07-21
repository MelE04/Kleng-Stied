package klengstied.game.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.util.List;
import java.util.Set;

import klengstied.game.Building;
import klengstied.game.GameBoard;
import klengstied.game.Resource;

import klengstied.game.player.*;

import kleinestaedte.preset.*;

import sag.EmojiNotFoundException;
import sag.SAGFrame;
import sag.SAGPanel;

import sag.elements.GEmoji;
import sag.elements.GGroup;
import sag.elements.GText;

import sag.elements.shapes.GRect;

/**
 * @author Julia Eisele
 */
public class GUI implements PlayerGUIAccess {
    public Resource[] resources;
    private GUIResourceCard[] resCards;
    public Building[] buildings;
    protected GUIBuildingCard[] buiCards;
    private GameBoard[] boards;
    private GUIBoard[] GUIBoards;
    public Resource pickedRes = null;
    public Resource selectedRes = null;
    protected Position selectedResPos = null;
    public Building pickedBui = null;
    public Building selectedBui = null;
    public Position selectedBuiPos = null;
    private Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();

    public int player;
    protected int getCurrentPlayer;
    protected int getHammerPlayer;
    private EPlayer[] players;

    private GText[] playerinfo;
    private GText[] playerscores;

    protected Object sync = new Object();
    protected GGroup group;

    private GRect curPla = null;
    private GEmoji hamPla = null;
    private GRect next = null;
    private GText nextText = null;

    /**
     * Constructor
     * @param res Resourcen
     * @param buil Buildings
     * @param boards Playerboards of all players
     */
    public GUI(Resource[] res, Building[] buil, GameBoard[] boards, int playerCount){
        this.resources = res;
        this.buildings = buil;
        this.boards = boards;
        this.players = new EPlayer[playerCount];
        this.playerinfo = new GText[playerCount];
        this.playerscores = new GText[playerCount];
        resCards = new GUIResourceCard[res.length];
        buiCards = new GUIBuildingCard[buil.length];
        draw();
    }

    /**
     * sets Players, draws playerinfo
     * @param players array with players
     */
    public void setPlayers(EPlayer[] players){
        this.players = players;

        //displays players names and scores 
        for(int i = 0; i< players.length; i++){
            String playername = "";
            int playerscore = -1;
            try{
                playername = players[i].getName();
            } catch (Exception e){
                e.printStackTrace();
                playername = "??";
            }
            try {
                playerscore = players[i].getScore();
            } catch (Exception e){
                e.printStackTrace();
            }
            if(playername.length() <= 15) playerinfo[i] = new GText(playername);
            else playerinfo[i] = new GText(playername.substring(0,12) + "...");
            playerinfo[i].setFill(players[i].getColor());
            playerinfo[i].setStroke(new Color(0,0,0));
            playerinfo[i].setStrokeWidth(0.4f);
            playerscores[i] = new GText(""+playerscore);
            playerscores[i].setFill(players[i].getColor());
            playerscores[i].setStroke(new Color(0,0,0));
            playerscores[i].setStrokeWidth(0.4f);
            group.addChild(playerinfo[i]);
            group.addChild(playerscores[i]);
        }
        //sets positions
        switch(players.length) {
            case 1:
                playerinfo[0].setPosition((float)(0.08*screen.width),(float)(screen.height*0.5-screen.height*0.28));
                playerscores[0].setPosition((float)(0.08*screen.width),(float)(screen.height*0.5-screen.height*0.24));
                break;
            case 2:
                playerinfo[0].setPosition((float)(0.08*screen.width),(float)(screen.height*0.5-screen.height*0.28));
                playerscores[0].setPosition((float)(0.08*screen.width),(float)(screen.height*0.5-screen.height*0.24));
                playerinfo[1].setPosition((float)(screen.width*0.5-screen.width*0.28),(float)(0.13*screen.height));
                playerscores[1].setPosition((float)(screen.width*0.5-screen.width*0.28),(float)(0.17*screen.height));
                break;
            case 3:
                playerinfo[0].setPosition((float)(0.08*screen.width),(float)(screen.height*0.5-screen.height*0.28));
                playerscores[0].setPosition((float)(0.08*screen.width),(float)(screen.height*0.5-screen.height*0.24));
                playerinfo[1].setPosition((float)(screen.width*0.5-screen.width*0.28),(float)(0.13*screen.height));
                playerscores[1].setPosition((float)(screen.width*0.5-screen.width*0.28),(float)(0.17*screen.height));
                playerinfo[2].setPosition((float)(0.09*screen.width),(float)(-screen.height*0.5+screen.height*0.25));
                playerscores[2].setPosition((float)(0.09*screen.width),(float)(-screen.height*0.5+screen.height*0.29));
                break;
            case 4:
                playerinfo[0].setPosition((float)(0.08*screen.width),(float)(screen.height*0.5-screen.height*0.28));
                playerscores[0].setPosition((float)(0.08*screen.width),(float)(screen.height*0.5-screen.height*0.24));
                playerinfo[1].setPosition((float)(screen.width*0.5-screen.width*0.28),(float)(0.13*screen.height));
                playerscores[1].setPosition((float)(screen.width*0.5-screen.width*0.28),(float)(0.17*screen.height));
                playerinfo[2].setPosition((float)(0.09*screen.width),(float)(-screen.height*0.5+screen.height*0.25));
                playerscores[2].setPosition((float)(0.09*screen.width),(float)(-screen.height*0.5+screen.height*0.29));
                playerinfo[3].setPosition((float)(0-0.3*screen.width),(float)(screen.height*0.5-screen.height*0.37));
                playerscores[3].setPosition((float)(0-0.3*screen.width),(float)(screen.height*0.5-screen.height*0.33));
                break;
            default:
                System.exit(1);
        }
    }

    /**
     * Help for drawing
     */
    private synchronized void draw(){
        sag.SAGFrame.enableHardwareAcceleration(true);
        SAGFrame frame = new SAGFrame("KlengStied", 30, screen.width, screen.height);
        SAGPanel panel = new SAGPanel();
        frame.setSAGPanel(panel);
        frame.setVisible(true);
        group = panel.addLayer(0.5f,0.5f);

        //Spielbretter und Spielerinfo
        GUIBoards = new GUIBoard[boards.length];
        for(int i = 0; i < boards.length; i++){
            GUIBoards[i] = new GUIBoard(boards[i], (int)(0.2*screen.height), i, this);
            group.addChild(GUIBoards[i]);
        }
        switch(boards.length) {
            case 1:
                GUIBoards[0].setPosition((float)(0-0.05*screen.width),(float)(screen.height*0.5-screen.height*0.33));
                break;
            case 2:
                GUIBoards[0].setPosition((float)(0-0.05*screen.width),(float)(screen.height*0.5-screen.height*0.33));
                GUIBoards[1].setPosition((float)(screen.width*0.5-screen.width*0.28),(float)(0-0.1*screen.height));
                break;
            case 3:
                GUIBoards[0].setPosition((float)(0-0.05*screen.width),(float)(screen.height*0.5-screen.height*0.33));
                GUIBoards[2].setPosition((float)(0-0.05*screen.width),(float)(-screen.height*0.5+screen.height*0.17));
                GUIBoards[1].setPosition((float)(screen.width*0.5-screen.width*0.28),(float)(0-0.1*screen.height));
                break;
            case 4:
                GUIBoards[0].setPosition((float)(0-0.05*screen.width),(float)(screen.height*0.5-screen.height*0.36));
                GUIBoards[2].setPosition((float)(0-0.05*screen.width),(float)(-screen.height*0.5+screen.height*0.2));
                GUIBoards[1].setPosition((float)(screen.width*0.5-screen.width*0.33),(float)(-0.1*screen.height));
                GUIBoards[3].setPosition((float)(-screen.width*0.5+screen.width*0.2),(float)(-0.1*screen.height));
                break;
            default:
                System.exit(1);
        }


        //Ressourcenkarten
        for(int i = 0; i < resources.length; i++){
            resCards[i] = new GUIResourceCard(resources[i]);
            if (resCards.length>7) resCards[i].setScale((float)(screen.height*0.005/resCards.length));
            else resCards[i].setScale((float)(screen.height*0.005/8));
            resCards[i].setScale((float)(screen.height*0.0006));
            resCards[i].setOpacity(0.85f);
            resCards[i].setPosition((float)(screen.width*(-0.14)+screen.width*i*0.035*(9.2/resCards.length)),(float)(-screen.height*0.5+screen.height*0.43));
            resCards[i].setMouseEventListener(new ResourceCardListener(this, i));
            group.addChild(resCards[i]);
        }

        //Gebäudekarten
        for(int i = 0; i < buildings.length; i++){
            buiCards[i] = new GUIBuildingCard(buildings[i]);
            buiCards[i].setScale((float)(screen.height*0.0006));
            if (buiCards.length>6) buiCards[i].setScale((float)(screen.height*0.0045/buiCards.length));
            else buiCards[i].setScale((float)(screen.height*0.00062));
            buiCards[i].setPosition((float)(screen.width*(-0.14)+screen.width*i*0.027*(9.2/resCards.length)),(float)(screen.height*0.5-screen.height*0.47));
            buiCards[i].setMouseEventListener(new BuildingCardListener(this, i));
            group.addChild(buiCards[i]);
        }

    }

    /**
     * saves which field is clicked and what action is connected to that
     * @param pos the field's position
     * @param boardNr the number of the board the field was clicked on
     */
    public synchronized void FieldClicked(Position pos, int boardNr){
        //falls Spieler am Zug ist, Hammer hat, eine Ressource ausgewählt hat und dann ein leeres Feld klickt: next button und Position/Ressource werden gespeichert
        if(getHammerPlayer == getCurrentPlayer && pickedRes!=null && boardNr == getCurrentPlayer && boards[boardNr].getGrid()[pos.getX()][pos.getY()].isEmpty()){               
            selectedRes = pickedRes;
            selectedResPos = pos;
            player = boardNr;
            if(next == null){
                next = new GRect(0,0,150,100,true);
                next.setFill(new Color(20,25,47));
                next.setOpacity(0.7f);
                next.setPosition((float)(0.3*screen.height),(float)(screen.height*0.5-screen.height*0.2));
                group.addChild(next);
                nextText = new GText("next");
                nextText.setPosition((float)(0.29*screen.height),(float)(screen.height*0.5-screen.height*0.2));
                nextText.setStroke(new Color(255,255,255));
                nextText.setFill(new Color(255,255,255));
                group.addChild(nextText);
                synchronized(sync){
                    next.setMouseEventListener(new NextListener(this));
                }
            }
        //analog wenn Spieler nicht Hammer hat und leeres Feld klickt
        } else if(getCurrentPlayer != getHammerPlayer && boardNr == getCurrentPlayer && boards[boardNr].getGrid()[pos.getX()][pos.getY()].isEmpty()){
            selectedResPos = pos;
            player = boardNr;
            if(next == null){
                next = new GRect(0,0,150,100,true);
                next.setFill(new Color(20,25,47));
                next.setOpacity(0.7f);
                next.setPosition((float)(0.3*screen.height),(float)(screen.height*0.5-screen.height*0.2));
                group.addChild(next);
                nextText = new GText("next");
                nextText.setPosition((float)(0.29*screen.height),(float)(screen.height*0.5-screen.height*0.2));
                nextText.setStroke(new Color(255,255,255));
                nextText.setFill(new Color(255,255,255));
                group.addChild(nextText);
                synchronized(sync){
                    next.setMouseEventListener(new NextListener(this));
                }
            }
        }
        //falls Spieler nicht Hammer hat, Ressource schon gesetzt ist, Gebäude ausgewählt hat: werte werden entsprechend gespeichert, sync benachrichtigt
        if(getCurrentPlayer != getHammerPlayer && selectedResPos != null && pickedBui!=null && boardNr == getCurrentPlayer){
            player = boardNr;
            selectedBui = pickedBui;
            selectedBuiPos = pos;
            synchronized(sync){
                sync.notify();
            }
        //analog aber mit Hammer und Ressource schon ausgewählt
        } else if(getCurrentPlayer == getHammerPlayer && selectedRes != null && selectedResPos != null && pickedBui!=null && boardNr == getCurrentPlayer){
            player = boardNr;
            selectedBui = pickedBui;
            selectedBuiPos = pos;
            synchronized(sync){
                sync.notify();
            }
        }
    }

    /**
     * can be used by human player, creates the moves played after everything has been clicked/selected
     * @return Move the player made
     */
    public Move requestMoveFromCurrentHumanPlayer() {
        //wartet bis Spielzug gemacht
        synchronized(sync){
            try {
                sync.wait();
            } catch (InterruptedException e) {
                Logger.error(e);
            }
        }
        //Move wird erstellt, zurückgegeben
        if(getCurrentPlayer == getHammerPlayer){        
            if(selectedBui != null) {
                List<Position> positions = boards[getCurrentPlayer].getPlacementOption(selectedBui, selectedBuiPos);
                if(positions!= null) return new Move(selectedRes.getName(), selectedResPos, selectedBui.getName(), selectedBuiPos, positions); 
                return new Move(selectedRes.getName(), selectedResPos);
            }
            else return new Move(selectedRes.getName(), selectedResPos);
        }
        if(selectedBui != null){
            List<Position> positions = boards[getCurrentPlayer].getPlacementOption(selectedBui, selectedBuiPos);
                if(positions!= null) return new Move(selectedResPos, selectedBui.getName(), selectedBuiPos, positions);
                return new Move(selectedResPos);
        }
        return new Move(selectedResPos);
    }
    /**
     * markiert, welche Ressource von Spieler mit Hammer ausgewählt wurde
     * @param hamRes Name der ausgewählten Ressource
     */
    public void hamPlayRes(String hamRes){
        for(int i = 0; i < resources.length; i++){
            System.out.println(resources[i].getName() + " " + hamRes);
            if(resources[i].getName().equals(hamRes)){
                System.out.println("got in here");
                resCards[i].setOpacity(1f);
            } else {
                System.out.println("the other");
                resCards[i].setOpacity(0.2f);
            }
        }
    }
    /**
     * updates the grafics of a game board and the displayed score of the player
     * @param player the player that made the move
     * @param move the move that was made
     */
    public void updateGameBoard(int player, Move move){
        boards[player].makeMove(move);
        GUIBoards[player].draw(boards[player]);
        int playerscore = -1;
        try {
            playerscore = players[player].getScore();
        } catch (Exception e){
            e.printStackTrace();
        }
        playerscores[player].setText(""+playerscore);
    }

    /**
     * updates the hammer resource on all boards if it is not null
     * @param resName the name of the resource to update
     */
    public void updateHammerResourceOnAllBoards(String resName){
        for(int i = 0; i < boards.length; i++){
            boards[i].setHammerResource(Resource.of(resName));
        }
    }

    /**
     * updates the box showing the current player, removes the next button
     * @param playerid the id of the current player
     */
    public void updateCurrentPlayer(int playerid){
        //alles zurücksetzen
        this.getCurrentPlayer = playerid;
        pickedBui = null;
        selectedRes = null;
        pickedRes = null;
        selectedResPos = null;
        //next-Button entfernen
        if(next != null){
            group.removeChild(next);
            next = null;
        }
        if(nextText!= null){
            group.removeChild(nextText);
            nextText = null;
        }
        //Box, die anzeigt wer aktuell am Zug ist, bewegen
        if(curPla==null){
            curPla = new GRect(0f, 0f, (float)(screen.height*0.03), (float)(screen.height*0.03), true);
            curPla.setFill(new Color(0,0,0));
            curPla.setOpacity(0.5f);
            curPla.setStroke(new Color(220,25,47), 5f);
            group.addChild(curPla);
        }
        
        switch (getCurrentPlayer){
            case 0:
                curPla.setPosition((float)(0.13*screen.height),(float)(screen.height*0.5-screen.height*0.33));
                break;
            case 2:
                curPla.setPosition((float)(0.13*screen.height),(float)(-screen.height*0.5+screen.height*0.17));
                break;
            case 1:
                curPla.setPosition((float)(screen.height*0.5-screen.height*0.17),(float)(0-0.17*screen.height));
                break;
            case 3:
                curPla.setPosition((float)(-screen.height*0.5+screen.height*0.17),(float)(-0.17*screen.height));
                break;

        }
        
    }
    /**
     * updates the hammer showing the hammer player
     * @param playerid the id of the hammer player
     */
    public void updateHammerPlayer(int playerid){
        this.getHammerPlayer = playerid;
        if(hamPla == null){
            try{
                hamPla = new GEmoji("hammer");
            } catch (EmojiNotFoundException e){
                System.err.println("Emoji hammer not found: " + e.getMessage());
            }
            group.addChild(hamPla);
        }
        for(int i = 0; i < resources.length; i++){
            resCards[i].setOpacity(0.85f);
        }
        
        switch (getHammerPlayer){
            case 0:
                hamPla.setPosition((float)(0.13*screen.height),(float)(screen.height*0.5-screen.height*0.33));
                break;
            case 2:
                hamPla.setPosition((float)(0.13*screen.height),(float)(-screen.height*0.5+screen.height*0.17));
                break;
            case 1:
                hamPla.setPosition((float)(screen.height*0.5-screen.height*0.17),(float)(0-0.17*screen.height));
                break;
            case 3:
                hamPla.setPosition((float)(-screen.height*0.5+screen.height*0.17),(float)(-0.17*screen.height));
                break;
        }
    }

    /**
     * shows winning player and points
     * @param winners playerids of the winners
     * @param points points the winners have achieved at the end
     */
    public void gameEnded(Set<Integer> winners, int points, Set<Integer> playersCaughtCheating){
        //packt Krone und score an Gewinner (evtl mehrere)
        for (int winner : winners) {
            GEmoji w = null;
            GText p = new GText("P: "+points);
            try{
                w = new GEmoji("crown");
            } catch (EmojiNotFoundException e){
                System.out.println("Emoji crown not found" + e.getMessage());
            }
            switch (winner){
                case 0:
                    w.setPosition((float)(0-0.15*screen.height),(float)(screen.height*0.5-screen.height*0.33));
                    p.setPosition((float)(0-0.19*screen.height),(float)(screen.height*0.5-screen.height*0.31));
                    break;
                case 1:
                    w.setPosition((float)(screen.height*0.5-screen.height*0.19),(float)(0-0.1*screen.height));
                    p.setPosition((float)(screen.height*0.5-screen.height*0.23),(float)(0-0.08*screen.height));
                    break;
                case 2:
                    w.setPosition((float)(0-0.15*screen.height),(float)(-screen.height*0.5+screen.height*0.2));
                    p.setPosition((float)(0-0.19*screen.height),(float)(-screen.height*0.5+screen.height*0.22));
                    break;
                case 3:
                    w.setPosition((float)(-screen.height*0.5+screen.height*0.16),(float)(0-0.1*screen.height));
                    p.setPosition((float)(-screen.height*0.5+screen.height*0.12),(float)(0-0.08*screen.height));
                    break;
            }
            w.setScale(4f);
            group.addChild(w);
            group.addChild(p);
        }
        //packt rote Ausrufezeichen an Spieler, die geschummelt haben (evtl mehrere)
        for (int cheater : playersCaughtCheating) {
            GEmoji c = null;
            try{
                c = new GEmoji("double exclamation mark");
            } catch (EmojiNotFoundException e){
                System.out.println("Emoji double exclamation mark not found" + e.getMessage());
            }
            switch (cheater){
                case 0:
                    c.setPosition((float)(0-0.15*screen.height),(float)(screen.height*0.5-screen.height*0.33));
                    break;
                case 1:
                    c.setPosition((float)(screen.height*0.5-screen.height*0.19),(float)(0-0.1*screen.height));
                    break;
                case 2:
                    c.setPosition((float)(0-0.15*screen.height),(float)(-screen.height*0.5+screen.height*0.2));
                    break;
                case 3:
                    c.setPosition((float)(-screen.height*0.5+screen.height*0.16),(float)(0-0.1*screen.height));
                    break;
            }
            c.setScale(4f);
            group.addChild(c);
        }
    }
}
