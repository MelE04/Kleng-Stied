package klengstied.game.gui;

import java.awt.Dimension;
import java.awt.Toolkit;

import sag.elements.GElement;

import sag.events.MouseButtonEvent;
import sag.events.MouseEventListener;
import sag.events.MouseMotionEvent;
import sag.events.MouseWheelEvent;

/**
 * @author Julia Eisele
 */
public class BuildingCardListener implements MouseEventListener{
    private GUI mainGui;
    private int i;
    private Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();

    /**
     * Constructor
     * @param mainGui the gui
     * @param i the number the building card has
     */
    public BuildingCardListener(GUI mainGui, int i){
        this.mainGui = mainGui;
        this.i = i;
    }
    /**
     * when thing clicked, pickedBui in main is updated
     * @param event
     * @param self
     */
    public void mouseClicked(MouseButtonEvent event, GElement self) {
        if(mainGui.selectedResPos!=null) mainGui.pickedBui = mainGui.buildings[i];
    }

    public void mousePressed(MouseButtonEvent event, GElement self) {}

    public void mouseReleased(MouseButtonEvent event, GElement self) {}

    /** 
     * When mouse over card, card is getting bigger
     */
    public void mouseEntered(MouseMotionEvent event, GElement self) {
        mainGui.buiCards[i].setScale((float)(screen.height*0.0015));
        mainGui.group.renderChildLast(mainGui.buiCards[i]);
    }
    /**
     * When mouse leaves card, card is set back to normal size
     */
    public void mouseExited(MouseMotionEvent event, GElement self) {
        if (mainGui.buiCards.length>6) mainGui.buiCards[i].setScale((float)(screen.height*0.0045/mainGui.buiCards.length));
        else mainGui.buiCards[i].setScale((float)(screen.height*0.00062));
    }

    public void mouseMoved(MouseMotionEvent event, GElement self) {}

    public void mouseWheelMoved(MouseWheelEvent event, GElement self) {}

}
