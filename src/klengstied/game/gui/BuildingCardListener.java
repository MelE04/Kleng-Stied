package klengstied.game.gui;

import sag.events.MouseEventListener;
import sag.elements.GElement;
import sag.events.*;

/**
 * @author Julia Eisele
 */
public class BuildingCardListener implements MouseEventListener{
    private GUI mainGui;
    private int i;
    /**
     * Constructor
     * @param mainGui the gui
     * @param i the number the building card has
     */
    public BuildingCardListener(GUI mainGui, int i){
        this.mainGui = mainGui;
    }
    /**
     * when thing clicked, pickedBui in main is updated
     * @param event
     * @param self
     */
    public void mouseClicked(MouseButtonEvent event, GElement self) {
        if(mainGui.pickedRes!=null) mainGui.pickedBui = mainGui.buildings[i];
        System.out.println("MainGUI: " + mainGui.pickedRes!=null);
        System.out.println("new b: " + mainGui.pickedBui.toString());
    }

    public void mousePressed(MouseButtonEvent event, GElement self) {}

    public void mouseReleased(MouseButtonEvent event, GElement self) {}

    public void mouseEntered(MouseMotionEvent event, GElement self) {}

    public void mouseExited(MouseMotionEvent event, GElement self) {}

    public void mouseMoved(MouseMotionEvent event, GElement self) {}

    public void mouseWheelMoved(MouseWheelEvent event, GElement self) {}

}