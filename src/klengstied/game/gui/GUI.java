package klengstied.game.gui;

import kleinestaedte.preset.*;
import kleinestaedte.preset.Move;
import klengstied.game.Building;
import klengstied.game.GameBoard;
import klengstied.game.Resource;
import klengstied.game.player.*;
import sag.*;
import sag.elements.GText;
import sag.elements.shapes.GRect;
import sag.elements.*;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.Color;
import java.util.List;

public class GUI implements PlayerGUIAccess {
    public Resource[] resources;
    private GUIResourceCard[] resCards;
    public Building[] buildings;
    private GUIBuildingCard[] buiCards;
    private GameBoard[] boards;
    private GUIBoard[] GUIBoards;
    public Resource pickedRes = null;
    public Resource selectedRes = null;
    private Position selectedResPos = null;
    public Building pickedBui = null;
    public Building selectedBui = null;
    public Position selectedBuiPos = null;
    private Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();

    public int player;
    private int getCurrentPlayer;
    private int getHammerPlayer;
    private EPlayer[] players;

    protected Object sync = new Object();
    private GGroup group;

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

        resCards = new GUIResourceCard[res.length];
        buiCards = new GUIBuildingCard[buil.length];
        draw();
    }

    /**
     * sets Players
     * @param players array with players
     */
    public void setPlayers(EPlayer[] players){
        this.players = players;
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

        //Spielbretter
        GUIBoards = new GUIBoard[boards.length];
        for(int i = 0; i < boards.length; i++){
            GUIBoards[i] = new GUIBoard(boards[i], (int)(0.2*screen.height), i, this);
            group.addChild(GUIBoards[i]);
        }
        switch(boards.length) {
            case 1:
                GUIBoards[0].setPosition((float)(0-0.1*screen.height),(float)(screen.height*0.5-screen.height*0.25));
                break;
            case 2:
                GUIBoards[0].setPosition((float)(0-0.1*screen.height),(float)(screen.height*0.5-screen.height*0.33));
                GUIBoards[1].setPosition((float)(0-0.1*screen.height),(float)(-screen.height*0.5+screen.height*0.17));
                break;
            case 3:
                GUIBoards[0].setPosition((float)(screen.height*0.5-screen.height*0.17),(float)(0-0.1*screen.height));
                GUIBoards[1].setPosition((float)(0-0.1*screen.height),(float)(-screen.height*0.5+screen.height*0.17));
                GUIBoards[2].setPosition((float)(-screen.width*0.5+screen.width*0.17),(float)(0-0.1*screen.height));
                break;
            case 4:
                GUIBoards[0].setPosition((float)(screen.height*0.5-screen.height*0.17),(float)(0-0.1*screen.height));
                GUIBoards[1].setPosition((float)(0-0.1*screen.height),(float)(-screen.height*0.5+screen.height*0.17));
                GUIBoards[2].setPosition((float)(-screen.width*0.5+screen.width*0.17),(float)(0-0.1*screen.height));
                GUIBoards[3].setPosition((float)(0-0.1*screen.height),(float)(screen.height*0.5-screen.height*0.33));
                break;
            default:
                System.exit(1);
        }

        //Ressourcen
        for(int i = 0; i < resources.length; i++){
            resCards[i] = new GUIResourceCard(resources[i]);
            if (resCards.length>7) resCards[i].setScale((float)(screen.height*0.005/resCards.length));
        	else resCards[i].setScale((float)(screen.height*0.005/8));
            resCards[i].setScale((float)(screen.height*0.0006));
            resCards[i].setPosition((float)(screen.width*(-0.16)+screen.width*i*0.04*(9.2/resCards.length)),(float)(-screen.height*0.5+screen.height*0.41));
            resCards[i].setMouseEventListener(new ResourceCardListener(this, i));
            group.addChild(resCards[i]);
        }

        //Gebäude
        for(int i = 0; i < buildings.length; i++){
            buiCards[i] = new GUIBuildingCard(buildings[i]);
            buiCards[i].setScale((float)(screen.height*0.0006));
            if (buiCards.length>6) buiCards[i].setScale((float)(screen.height*0.0045/buiCards.length));
        	else buiCards[i].setScale((float)(screen.height*0.00062));
            buiCards[i].setPosition((float)(screen.width*(-0.16)+screen.width*i*0.035*(9.2/resCards.length)),(float)(screen.height*0.5-screen.height*0.45));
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
        if(pickedRes!=null && boardNr == getCurrentPlayer){                  
            selectedRes = pickedRes;
            selectedResPos = pos;
            player = boardNr;
            GRect next = new GRect(0,0,100,150,true);
            next.setFill(new Color(20,25,47));
            next.setPosition((float)(screen.height*0.5-200), (float)(screen.width*0.5-300));
            group.addChild(next);
            synchronized(sync){
                next.setMouseEventListener(new NextListener(this));
            }
            GText textNext = new GText("No Building");
            textNext.setPosition((float)(screen.height*0.5-200), (float)(screen.width*0.5-300));
            group.addChild(textNext);
        } else if(pickedBui!=null && boardNr == getCurrentPlayer){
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
        synchronized(sync){
            try {
                sync.wait();
            } catch (InterruptedException e) {
                Logger.error(e);
            }
        }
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

    public void updateCurrentPlayer(int playerid){
        this.getCurrentPlayer = playerid;
        for(EPlayer p: players){
            p.setCurrentPlayer(playerid);
        }
        GRect curPla = new GRect(0f, 0f, (float)(screen.height*0.22), (float)(screen.height*0.22), true);
        curPla.setOpacity(1);
        curPla.setStroke(new Color(220,25,47), (float)(screen.width*0.3));
        if(getCurrentPlayer == 1) curPla.setPosition(0f,(float)(screen.height*0.5-screen.height*0.25));
        else{
            switch (boards.length){
                case 1:
                    curPla.setPosition(0f,(float)(screen.height*0.5-screen.height*0.25));
                    break;
                case 2:
                    curPla.setPosition(0f,(float)(-screen.height*0.5+screen.height*0.25));
                case 3:
                    if(getCurrentPlayer == 2) curPla.setPosition(0f,(float)(-screen.height*0.5+screen.height*0.25));
                    else curPla.setPosition(0f,(float)(-screen.height*0.5+screen.height*0.25));
                case 4:
                    if(getCurrentPlayer == 2) curPla.setPosition(0f,(float)(-screen.height*0.5+screen.height*0.25));
                    else if(getCurrentPlayer == 3) curPla.setPosition((float)(-screen.width*0.5+screen.width*0.21),0f);
                    else curPla.setPosition(0f,(float)(screen.width*0.5-screen.width*0.21));
            }
        }
    }

    public void updateHammerPlayer(int playerid){
        this.getHammerPlayer = playerid;
        for(EPlayer p: players){
            p.setHammerPlayer(playerid);
        }
        GRect hamPla = new GRect(0f, 0f, (float)(screen.height*0.21), (float)(screen.height*0.21), true);
        hamPla.setOpacity(1);
        hamPla.setStroke(new Color(21,171,225), (float)(screen.width*0.3));
        if(getHammerPlayer == 1) hamPla.setPosition(0f,(float)(screen.height*0.5-screen.height*0.25));
        else{
            switch (boards.length){
                case 1:
                    hamPla.setPosition(0f,(float)(screen.height*0.5-screen.height*0.25));
                    break;
                case 2:
                    hamPla.setPosition(0f,(float)(-screen.height*0.5+screen.height*0.25));
                case 3:
                    if(getCurrentPlayer == 2) hamPla.setPosition(0f,(float)(-screen.height*0.5+screen.height*0.25));
                    else hamPla.setPosition(0f,(float)(-screen.height*0.5+screen.height*0.25));
                case 4:
                    if(getCurrentPlayer == 2) hamPla.setPosition(0f,(float)(-screen.height*0.5+screen.height*0.25));
                    else if(getCurrentPlayer == 3) hamPla.setPosition((float)(-screen.width*0.5+screen.width*0.21),0f);
                    else hamPla.setPosition(0f,(float)(screen.width*0.5-screen.width*0.21));
            }
        }
    }
}
