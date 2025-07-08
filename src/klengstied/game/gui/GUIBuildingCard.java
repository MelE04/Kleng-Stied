package klengstied.game.gui;

import sag.elements.GGroup;
import sag.elements.shapes.GRect;
import sag.elements.shapes.GLine;
import sag.elements.GEmoji;
import sag.elements.GText;
import sag.elements.GTextBlock;
import sag.EmojiNotFoundException;

import kleinestaedte.preset.effects.Effect;
import kleinestaedte.preset.Position;

import java.awt.Color;
import java.util.List;

import klengstied.game.Building;
import klengstied.game.Resource;
import klengstied.game.ResourceAt;

public class GUIBuildingCard extends GGroup {

    /**
     * Constructor
     * @param building Building to be displayed on that card
     */
    public GUIBuildingCard(Building building){
        GRect rect = new GRect(0,0,100,150,true);
        rect.setStroke(new Color(0,0,0), 5); 
        rect.setFill(new Color(255,242,211));
        this.addChild(rect);

        //Name des Gebäudes
        GText name = new GText(building.getName());
        name.setFontSize(10);
        name.setPosition(5,10);
        this.addChild(name);

        //Bild vom Gebäude
        GEmoji em = building.getEmoji();
        em.setScale(0.8f);
        em.setPosition(7.5f,20f);
        this.addChild(em);

        //Bild vom Bauplan
        List<ResourceAt> plan = building.getBlueprint().getRequiredResources();
        for (ResourceAt res : plan){
            Resource r = res.getResource();
            Position p = res.getPosition();
            GRect resRect = new GRect(60+p.getX()*13, 60+p.getY()*13,13,13,true);
            resRect.setFill(r.getColor());
            this.addChild(resRect);
            try{
                GEmoji emo = new GEmoji(r.getEmoji().toString());
                emo.setScale(0.2f);
                emo.setPosition((float)(60+p.getX()*13), (float)(60+p.getY()*13));
                this.addChild(emo);
            } catch (EmojiNotFoundException e){
                System.err.println("Emoji not found: " + e.getMessage());
            }
        }

        //Trennlinie zum Text
        GLine line = new GLine(10,70,90,70);
        this.addChild(line);

        //Beschreibung
        List<Effect> effects = building.getEffects();
        GTextBlock textBlock = new GTextBlock(1, 1, 130);
        String e = "";
        for(Effect ef : effects){
            e += ef.toString() + "\n";
        }
        GText descri = new GText(e);
        descri.setFontSize(8);
        descri.setPosition(5,70);

        
    }

}
