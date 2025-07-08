package klengstied.game.gui;

import sag.events.MouseEventListener;
import sag.elements.GElement;
import sag.events.*;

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
        System.out.println("ResCardListener für " + i);
    }
    /**
     * when clicked, updates pickedRes in mainGui
     * @param event
     * @param self
     */
    public void mouseClicked(MouseButtonEvent event, GElement self) {
        mainGui.pickedRes = mainGui.resources[i];
        System.out.println("res pressed: "+i);
    }
    public void mousePressed(MouseButtonEvent event, GElement self) {}
    public void mouseReleased(MouseButtonEvent event, GElement self) {}
    public void mouseEntered(MouseMotionEvent event, GElement self) {}
    public void mouseExited(MouseMotionEvent event, GElement self) {}
    public void mouseMoved(MouseMotionEvent event, GElement self) {}
    public void mouseWheelMoved(MouseWheelEvent event, GElement self) {}

}