package klengstied.game;

import sag.*;

import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

public class GUIBuildingCard extends GGroup {

    public GUIBuildingCard(Building building){
        GRect rect = new GRect(0,0,100,150,true);
        rect.setStroke(new Color(0,0,0), 5); 
        rect.setFill(new Color(255,242,211));
        this.addChild(rect);

        //Name des Gebäudes
        GText name = new GText(building.getString());
        name.setFontSize(10);
        name.setPosition(5,10);
        this.addChild(name);

        //Bild vom Gebäude
        GEmoji em = building.getEmoji();
        em.setScale(0.8);
        em.setPosition(7.5,20);
        this.addChild(em);

        //Bild vom Bauplan
        List<ResourceAt> plan = building.getBlueprint().getRequiredResources();
        for (ResourceAt res : plan){
            Resource r = res.getResource();
            Point p = getPosition();
            GRect resRect = new GRect(60+p.getX()*13, 60+p.getY()*13,13,13,true);
            resRect.setFill(res.getColor);
            this.addChild(resRect);
            GEmoji emo = res.getEmoji();
            emo.setScale(0.2);
            emo.setPosition(60+p.getX()*13, 60+p.getY()*13);
            this.addChild(emo);
        }

        //Trennlinie zum Text
        GLine line = new GLine(10,70,90,70);
        this.addChild(line);

        //Beschreibung
        List<Effect> effects = getEffects();
        GTextBlock textBlock = new GTextBlock(1, 1, 130);
        for(Effect ef : effects){
            e += ef.getString() + "\n";
        }
        GText descri = new GText(e);
        descri.setFontSize(8);
        descri.setPosition(5,70);

        
    }

}