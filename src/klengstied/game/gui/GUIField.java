package klengstied.game.gui;

import sag.elements.GGroup;
import sag.elements.*;
import sag.elements.shapes.GRect;
import sag.elements.GElement;

import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

import klengstied.game.Building;
import klengstied.game.Resource;

public class GUIField extends GGroup {

    /**
     * Constructor
     * @param res Resource on that field
     * @param bui Building on that field
     * @param size Size of the field
     */
    public GUIField(Resource res, Building bui, int size){
        GRect rect = new GRect(0,0,size,size,true);
        rect.setFill(new Color(219,255,172));
        rect.setStroke(new Color(132,255,38), (float)(size*0.2)); 
        this.addChild(rect);
        if(res!=null){
            this.addChild(new GRect((float)(size*0.2),(float)(size*0.2),(float)(size*0.6),(float)(size*0.6),true));
            this.addChild(res.getEmoji());
        } else if(bui != null){
            this.addChild(bui.getEmoji());
        }
    }

}