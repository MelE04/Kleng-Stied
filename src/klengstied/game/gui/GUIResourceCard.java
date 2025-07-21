package klengstied.game.gui;

import java.awt.Color;

import klengstied.game.Resource;

import sag.EmojiNotFoundException;

import sag.elements.GEmoji;
import sag.elements.GGroup;
import sag.elements.GText;

import sag.elements.shapes.GRect;

/**
 * @author Julia Eisele
 */
public class GUIResourceCard extends GGroup {

    /**
     * Konstruktor
     * @param res Ressource, die auf der Karte dargestellt werden soll
     */
    public GUIResourceCard(Resource res){
        //Karte selbst
        GRect rect = new GRect(0,0,100,150,true);
        rect.setStroke(new Color(0,0,0), 5); 
        rect.setFill(res.getColor());
        rect.setOpacity(0.3f);
        this.addChild(rect);

        //Bild der Ressource
        try{
            GEmoji em = new GEmoji(res.getEmoji().toString());
            em.setScale(1.2f);
            em.setPosition(0f,20f);
            this.addChild(em);
        } catch (EmojiNotFoundException e){
            System.err.println("Emoji not found: " + e.getMessage());
        }

        //Name der Ressource
        GText name = new GText(res.getName());
        name.setFontSize(15);
        name.setPosition(-30f,-20f);
        this.addChild(name);
       
    }

}
