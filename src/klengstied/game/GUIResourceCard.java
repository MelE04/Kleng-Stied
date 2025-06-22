package klengstied.game;

import sag.*;

import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

public class GUIRescourceCard extends GGroup {

    public GUIBuildingGUIRescourceCard(Resource res){
        GRect rect = new GRect(0,0,100,150,true);
        rect.setStroke(new Color(0,0,0), 5); 
        rect.setFill(new Color(255,242,211));
        this.addChild(rect);

        //Bild der Ressource
        GEmoji em = res.getEmoji();
        em.setScale(1.2);
        em.setPosition(10,20);
        this.addChild(em);


        //Name der Ressource
        GText name = new GText(res.getString());
        name.setFontSize(15);
        name.setPosition(5,10);
        this.addChild(name);
       
    }

}