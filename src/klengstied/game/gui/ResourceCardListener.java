package klengstied.game.gui;

import sag.elements.GElement;

import sag.events.MouseButtonEvent;
import sag.events.MouseEventListener;
import sag.events.MouseMotionEvent;
import sag.events.MouseWheelEvent;

/**
 * @author Julia Eisele
 */
public class ResourceCardListener implements MouseEventListener{
    private GUI mainGui;
    private int i;
    /**
     * Constructor
     * @param mainGui the GUI
     * @param i the number of the resource card
     */
    public ResourceCardListener(GUI mainGui, int i){
        this.mainGui = mainGui;
        this.i = i;
    }
    /**
     * when clicked, updates pickedRes in mainGui
     * @param event
     * @param self
     */
    public void mouseClicked(MouseButtonEvent event, GElement self) {
        if(mainGui.getCurrentPlayer == mainGui.getHammerPlayer) mainGui.pickedRes = mainGui.resources[i];
    }
    public void mousePressed(MouseButtonEvent event, GElement self) {}
    public void mouseReleased(MouseButtonEvent event, GElement self) {}
    public void mouseEntered(MouseMotionEvent event, GElement self) {}
    public void mouseExited(MouseMotionEvent event, GElement self) {}
    public void mouseMoved(MouseMotionEvent event, GElement self) {}
    public void mouseWheelMoved(MouseWheelEvent event, GElement self) {}

}
