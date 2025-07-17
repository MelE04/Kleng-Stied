package klengstied.game.gui;

import kleinestaedte.preset.*;
import klengstied.game.Field;
import klengstied.game.GameBoard;
import sag.elements.GGroup;

import java.awt.Dimension;
import java.awt.Toolkit;

public class GUIBoard extends GGroup {
    private Field[][] grid;
    private GUIField[][] drawGrid;
    private Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
    private int player;
    private GUI maingui;

    /**
     * Constructor
     * @param board Gameboard
     * @param space size of the board
     */
    public GUIBoard(GameBoard board, int space, int player, GUI maingui){
        grid = board.getGrid();
        this.player = player;
        this.maingui = maingui;
        draw(board);
    }

    /**
     * zeichnet Board, Hilfsmethode
     * @param board das Board, das gezeichnet werden soll
     */
    public void draw(GameBoard board){
        int sizeX = board.getGrid().length;
        int sizeY = board.getGrid()[0].length;
        drawGrid = new GUIField[sizeX][sizeY];
        for(int i = 0; i < sizeX; i++){
            for(int j = 0; j < sizeY; j++){
                Field currentField = grid[i][j];
                drawGrid[i][j] = new GUIField(currentField.getResource(), currentField.getBuilding(), (int)((screen.height*0.2)/grid.length));
                drawGrid[i][j].setPosition((int)((screen.height*0.2)/sizeX)*i, (int)((screen.height*0.2)/sizeY)*j);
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