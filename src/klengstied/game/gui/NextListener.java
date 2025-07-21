package klengstied.game.gui;

import sag.elements.GElement;

import sag.events.MouseButtonEvent;
import sag.events.MouseEventListener;
import sag.events.MouseMotionEvent;
import sag.events.MouseWheelEvent;

/**
 * @author Julia Eisele
 */
public class NextListener implements MouseEventListener{
    private GUI mainGui;

    /**
     * Constructor
     * @param mainGui the gui
     */
    public NextListener(GUI mainGui){
        this.mainGui = mainGui;
    }

    /**
     * When this thing is clicked, the sync in the GUI is notified
     * @param event
     * @param self 
     */
    public void mouseClicked(MouseButtonEvent event, GElement self) {
        if(mainGui.selectedResPos!= null){
            synchronized(mainGui.sync){
                mainGui.sync.notify();
            }
        }
    }

    public void mousePressed(MouseButtonEvent event, GElement self) {}

    public void mouseReleased(MouseButtonEvent event, GElement self) {}

    public void mouseEntered(MouseMotionEvent event, GElement self) {}

    public void mouseExited(MouseMotionEvent event, GElement self) {}

    public void mouseMoved(MouseMotionEvent event, GElement self) {}

    public void mouseWheelMoved(MouseWheelEvent event, GElement self) {}

}
