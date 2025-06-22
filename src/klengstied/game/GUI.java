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
        switch boards.length() {
            case 1:
                GUIBoard b1 = new GUIBoard(boards[i], 0, screen.height*0.5-30, 0.3*screen.height);
        }

        }
    }
}