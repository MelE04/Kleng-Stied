package klengstied.game;

import sag.*;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

public class GUI {
    private Resource[] resources;
    private Building[] buildings;
    private GameBoard[] boards;
    private GUIBoard[] GUIBoards;

    public GUI(Resource[] res, Building[] buil, GameBoard[] boards){
        this.resources = res;
        this.buildings = buil;
        this.boards = boards;
    }

    private void draw(){
        sag.SAGFrame.enableHardwareAcceleration(true);
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        SAGFrame frame = new SAGFrame("KlengStied", 30, screen.width, screen.height);
        SAGPanel panel = new SAGPanel();
        frame.setSAGPanel(panel);
        frame.setVisible(true);
        GGroup gruppe = panel.addLayer(0.5f,0.5f);

        //Spielbretter
        GUIBoards = new GUIBoard[boards.length()];
        for(int i = 0; i < boards.length(); i++){
            GUIBoards[i] = new GUIBoard(boards[i], 0.2*screen.height)
        }
        switch boards.length() {
            case 1:
                b1.setPosition(0,screen.height*0.5-screen.height*0.25-40);
                break;
            case 2:
                GUIBoards[0].setPosition(0,screen.height*0.5-screen.height*0.25);
                GUIBoards[1].setPosition(0,-screen.height*0.5+screen.height*0.25);
                break;
            case 3:
                GUIBoards[0].setPosition(screen.height*0.5-screen.height*0.25,0);
                GUIBoards[1].setPosition(0,-screen.height*0.5+screen.height*0.25);
                GUIBoards[2].setPosition(-screen.width*0.5+screen.width*0.21,0);
                break;
            case 4:
                GUIBoards[0].setPosition(screen.height*0.5-screen.height*0.25,0);
                GUIBoards[1].setPosition(0,-screen.height*0.5+screen.height*0.25);
                GUIBoards[2].setPosition(-screen.width*0.5+screen.width*0.21,0);
                GUIBoards[3].setPosition(screen.width*0.5-screen.width*0.21,0);
                break;
            default:
                System.exit(1);
        }

        //Ressourcen
        
    }
}