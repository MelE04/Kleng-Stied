package klengstied.game;

import sag.*;

import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

public class GUIField extends GGroup {


    public GUIField(int res, int bui){
        GRect rect = new GRect(0,0,size,size,true);
        rect.setFill(219,255,172);
        rect.setStroke(new Color(132,255,38), size*0.2); 
        this.addChild(rect);
        if(res!=null){
            this.addChild(res.getEmoji());
        } else if(bui != null){
            this.addChild(bui.getEmoji());
        }
    }

}