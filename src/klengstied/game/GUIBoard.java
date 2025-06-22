package klengstied.game;

import sag.*;

import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

public class GUIBoard extends GGroup {
    private Field[] grid;
    private GUIField[] drawGrid;

    public GUIBoard(GameBoard board, space){
        grid = board.getGrid();
        int size = grid.length;
        for(int i = 0; i < size; i++){
            for(int j = 0; j < size; j++){
                Field currentField = grid[i][j];
                drawGrid[i][j] = new GUIField(i, j, currentField.getResource(), currentField.getBuilding);
                this.addChild(drawGrid[i][j]);
            }
        }
    }

    public GUIBoard getGUIBoard(){
        return drawGrid;
    }

    public void updateField(int x, int y, Field newField){
        drawGrid[x][y] = new GUIField(x, y, newField.getResource(), newField.getBuilding());
        this.addChild(drawGrid[x][y]);
    }

}