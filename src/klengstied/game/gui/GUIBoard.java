package klengstied.game.gui;

import kleinestaedte.preset.*;
import klengstied.game.Field;
import klengstied.game.GameBoard;
import sag.*;
import sag.elements.GText;
import sag.elements.GTextBlock;
import sag.elements.shapes.GLine;
import sag.elements.shapes.GCircle;
import sag.elements.shapes.GRect;
import sag.elements.*;
import sag.elements.shapes.*;
import sag.elements.*;
import sag.elements.shapes.*;
import sag.elements.GEmoji;
import sag.events.*;
import sag.elements.GElement;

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
     * Constructor
     * @param board Gameboard
     * @param space size of the board
     */
    public GUIBoard(GameBoard board, int space, int player, GUI maingui){
        grid = board.getGrid();
        int size = grid.length;
        for(int i = 0; i < size; i++){
            for(int j = 0; j < size; j++){
                Field currentField = grid[i][j];
                drawGrid[i][j] = new GUIField(currentField.getResource(), currentField.getBuilding(), (int)((screen.height*0.2)/grid.length));
                drawGrid[i][j].setPosition((int)((screen.height*0.2)/grid.length)*i, (int)((screen.height*0.2)/grid.length)*j);
                drawGrid[i][j].setMouseEventListener(new FieldListener(maingui, new Position(i,j), player));    
                this.addChild(drawGrid[i][j]);
            }
        }
    }
    

    /**
     * Returns GUIField
     * @return GUIField
     */
    public GUIField[][] getGUIField(){
        return drawGrid;
    }

    /**
     * Updates a field on the gameboard
     * @param x x-Coordinate
     * @param y y-Coordinate
     * @param newField new field it is updated on
     */
    public void updateField(int x, int y, Field newField){
        drawGrid[x][y] = new GUIField(newField.getResource(), newField.getBuilding(), (int)((screen.height*0.2)/grid.length));
        this.addChild(drawGrid[x][y]);
    }

}