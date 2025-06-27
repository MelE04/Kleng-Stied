package klengstied.game;

import kleinestaedte.preset.*;

import sag.*;
import sag.elements.GText;
import sag.elements.GTextBlock;
import sag.elements.shapes.GLine;
import sag.elements.shapes.GCircle;
import sag.elements.shapes.GRect;
import sag.elements.*;
import sag.elements.shapes.*;
import sag.elements.GEmoji;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

public class GUI implements PlayerGUIAccess {
    private Resource[] resources;
    private GUIResourceCard[] resCards;
    private Building[] buildings;
    private GUIBuildingCard[] buiCards;
    private GameBoard[] boards;
    private GUIBoard[] GUIBoards;
    private Resource pickedRes = null;
    private Resource selectedRes = null;
    private Position selectedResPos = null;
    private Building pickedBui = null;
    private Resource selectedBui = null;
    private Position selectedBuiPos = null;
    private int currentPlayer = 0;

    protected Object sync = new Object();

    /**
     * Konstruktor
     * @param res Ressourcen
     * @param buil Gebäude
     * @param boards Spielfelder aller Spieler
     */
    public GUI(Resource[] res, Building[] buil, GameBoard[] boards, Player[] players){
        this.resources = res;
        this.buildings = buil;
        this.boards = boards;
        this.players = players;

        resCards = new GUIResourceCard[res.length];
        buiCards = new GUIBuildingCard[bui.length];
        draw();
    }

    /**
     * Hilfsmethode zum Zeichnen
     */
    private synchronized void draw(){
        sag.SAGFrame.enableHardwareAcceleration(true);
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        SAGFrame frame = new SAGFrame("KlengStied", 30, screen.width, screen.height);
        SAGPanel panel = new SAGPanel();
        frame.setSAGPanel(panel);
        frame.setVisible(true);
        GGroup group = panel.addLayer(0.5f,0.5f);

        //Spielbretter
        GUIBoards = new GUIBoard[boards.length];
        for(int i = 0; i < boards.length; i++){
            GUIBoards[i] = new GUIBoard(boards[i], (int)(0.2*screen.height),i);
            group.addChild(GUIBoards[i]);
        }
        switch(boards.length) {
            case 1:
                GUIBoards[0].setPosition(0f,(float)(screen.height*0.5-screen.height*0.25));
                break;
            case 2:
                GUIBoards[0].setPosition(0f,(float)(screen.height*0.5-screen.height*0.25));
                GUIBoards[1].setPosition(0f,(float)(-screen.height*0.5+screen.height*0.25));
                break;
            case 3:
                GUIBoards[0].setPosition((float)(screen.height*0.5-screen.height*0.25),0f);
                GUIBoards[1].setPosition(0f,(float)(-screen.height*0.5+screen.height*0.25));
                GUIBoards[2].setPosition((float)(-screen.width*0.5+screen.width*0.21),0f);
                break;
            case 4:
                GUIBoards[0].setPosition((float)(screen.height*0.5-screen.height*0.25),0f);
                GUIBoards[1].setPosition(0f,(float)(-screen.height*0.5+screen.height*0.25));
                GUIBoards[2].setPosition((float)(-screen.width*0.5+screen.width*0.21),0f);
                GUIBoards[3].setPosition(0f,(float)(screen.width*0.5-screen.width*0.21));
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
            resCards[i].setPosition((float)(screen.width*(-0.16)+screen.width*i*0.04*(9.2/l)),(float)(-screen.height*0.5+screen.height*0.41));
            resCards[i].setMouseEventListener(new MouseEventListener() {
                @Override
                public void mouseClicked(MouseButtonEvent event, GElement self) {
                    pickedRes = resources[i];
                }
                @Override
                public void mousePressed(MouseButtonEvent event, GElement self) {}
                @Override
                public void mouseReleased(MouseButtonEvent event, GElement self) {}
                @Override
                public void mouseEntered(MouseMotionEvent event, GElement self) {}
                @Override
                public void mouseExited(MouseMotionEvent event, GElement self) {}
                @Override
                public void mouseMoved(MouseMotionEvent event, GElement self) {}
                @Override
                public void mouseWheelMoved(MouseWheelEvent event, GElement self) {}
            });
            group.addChild(resCards[i]);
        }

        //Gebäude
        for(int i = 0; i < buildings.length; i++){
            buiCards[i] = new GUIBuildingCard(buildings[i]);
            buiCards[i].setScale((float)(screen.height*0.00082));
            if (buiCards.length>6) buiCards[i].setScale((float)(screen.height*0.0045/buiCards.length));
        	else buiCards[i].setScale((float)(screen.height*0.00082));
            buiCards[i].setMouseEventListener(new MouseEventListener() {
                @Override
                public void mouseClicked(MouseButtonEvent event, GElement self) {
                    if(pickedRes!=null) pickedBui = buildings[i];
                }
                @Override
                public void mousePressed(MouseButtonEvent event, GElement self) {}
                @Override
                public void mouseReleased(MouseButtonEvent event, GElement self) {}
                @Override
                public void mouseEntered(MouseMotionEvent event, GElement self) {}
                @Override
                public void mouseExited(MouseMotionEvent event, GElement self) {}
                @Override
                public void mouseMoved(MouseMotionEvent event, GElement self) {}
                @Override
                public void mouseWheelMoved(MouseWheelEvent event, GElement self) {}
            });
            group.addChild(buiCards[i]);
        }
    }

    public void FieldClicked(Position pos, int boardNr){
        if(pickedRes!=null && boardNr = getCurrentPlayer){  //woher weiß ich den aktuellen Spieler?
            selectedRes = pickedRes;
            selectedResPos = pos;
        } else if(pickedBui!=null && boardNr = getCurrentPlayer){
            selectedBui = pickedBui;
            selectedBuiPos = pos;
            synchronized(sync){
                sync.notify();
            }
        }
    }

    public Move requestMoveFromCurrentHumanPlayer() throws InterruptedException {
        synchronized(sync){
            sync.wait();
        }
        //Alles nach dem Notify
        if(getCurrentPlayer == getHammerPlayer){                        //Woher welcher Spieler hammer hat?
            if(pickedBui != null) return Move(selectedRes.getName(), selectedResPos, selectedBui.getName(), selectedBuiPos, );   //woher weiß ich Pos der genutzten Res für Gebäudebau?
            else return Move(selectedRes.getName(), selectedResPos);
        }
        if(pickedBui != null) return Move(selectedResPos, selectedBui.getName(), selectedBuiPos, ); //genutzte Res?
        return Move(selectedResPos);

    }
}