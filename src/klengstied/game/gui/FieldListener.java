package klengstied.game.gui;

import sag.events.MouseEventListener;
import sag.elements.GElement;
import sag.events.*;
import kleinestaedte.preset.*;

/**
 * @author Julia Eisele
 */
public class FieldListener implements MouseEventListener{
    private GUI mainGui;
    private Position pos;
    private int boardNr;
    /**
     * Constructor
     * @param mainGui the GUI
     * @param pos the field's position
     * @param boardNr the number of the board the field is on
     */
    public FieldListener(GUI mainGui, Position pos, int boardNr){
        this.mainGui = mainGui;
        this.pos = pos;
        this.boardNr = boardNr;
    }

    public void mouseClicked(MouseButtonEvent event, GElement self) {
        mainGui.FieldClicked(pos, boardNr);
        System.out.println("Field pressed: " + pos.getX() + pos.getY() );
    }

    public void mousePressed(MouseButtonEvent event, GElement self) {}

    public void mouseReleased(MouseButtonEvent event, GElement self) {}

    public void mouseEntered(MouseMotionEvent event, GElement self) {}

    public void mouseExited(MouseMotionEvent event, GElement self) {}

    public void mouseMoved(MouseMotionEvent event, GElement self) {}

    public void mouseWheelMoved(MouseWheelEvent event, GElement self) {}

}