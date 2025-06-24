package klengstied.game;

import sag.elements.*;
import sag.elements.GGroup;

import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

import java.awt.Dimension;
import java.awt.Toolkit;

public class GUIBoard extends GGroup {
    private Field[][] grid;
    private GUIField[][] drawGrid;
    Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();

    /**
     * Konstruktor
     * @param board übergebenes Spielfeld
     * @param space wie groß das Feld sein soll
     */
    public GUIBoard(GameBoard board, int space, int player){
        grid = board.getGrid();
        int size = grid.length;
        for(int i = 0; i < size; i++){
            for(int j = 0; j < size; j++){
                Field currentField = grid[i][j];
                drawGrid[i][j] = new GUIField(currentField.getResource(), currentField.getBuilding(), (int)((screen.height*0.2)/grid.length));
                drawGrid[i][j].setPosition((int)((screen.height*0.2)/grid.length)*i, (int)((screen.height*0.2)/grid.length)*j);
                drawGrid[i][j].setMouseEventListener(new MouseEventListener() {
                @Override
                public void mouseClicked(MouseButtonEvent event, GElement self) {
                    GUI.FieldClicked(new Position(i,j), player);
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
                
                this.addChild(drawGrid[i][j]);
            }
        }
    }

    /**
     * Gibt GUIField zurück
     * @return GUIField
     */
    public GUIField[][] getGUIField(){
        return drawGrid;
    }

    /**
     * Setzt ein Kästchen im Spielfeld neu
     * @param x x-Koordinate
     * @param y y-Koordinate
     * @param newField neues Kästchen zum Überschreiben
     */
    public void updateField(int x, int y, Field newField){
        drawGrid[x][y] = new GUIField(newField.getResource(), newField.getBuilding(), (int)((screen.height*0.2)/grid.length));
        this.addChild(drawGrid[x][y]);
    }

}