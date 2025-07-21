package klengstied.game.gui;

import java.awt.Color;

import klengstied.game.Building;
import klengstied.game.Resource;

import sag.EmojiNotFoundException;

import sag.elements.GEmoji;
import sag.elements.GGroup;

import sag.elements.shapes.GRect;

/**
 * @author Julia Eisele
 */
public class GUIField extends GGroup {

    /**
     * Constructor
     * @param res Resource on that field
     * @param bui Building on that field
     * @param sizeX Size in x-direction of the field
     * @param sizeY Size in y-diection of the field
     */
    public GUIField(Resource res, Building bui, int sizeX, int sizeY){
        GRect rect = new GRect(0,0,sizeX,sizeY,true);
        //zeichnet Feld
        rect.setFill(new Color(219,255,172));
        rect.setStroke(new Color(132,255,38), (float)(Math.min(sizeX,sizeY)*0.2)); 
        this.addChild(rect);
        try {
            if (res != null) {
                GRect r = new GRect( 0f, 0f, (float)(sizeX * 0.6), (float)(sizeY * 0.6), true);
                r.setFill(new Color(120,120,120));
                this.addChild(r);
                this.addChild(new GEmoji(res.getEmoji().toString())); 
            } else if (bui != null) {
                GEmoji em = new GEmoji(bui.getEmoji().toString());
                em.setScale((float)(Math.min(sizeX,sizeY)*0.7/40),(float)(Math.min(sizeX,sizeY)*0.7/40));
                this.addChild(em); 
            }
        } catch (EmojiNotFoundException e) {
            System.err.println("Emoji not found: " + e.getMessage());

        }
    }

}
