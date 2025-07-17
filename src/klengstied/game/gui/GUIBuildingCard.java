package klengstied.game.gui;

import sag.elements.GGroup;
import sag.elements.shapes.GRect;
import sag.elements.shapes.GLine;
import sag.elements.GEmoji;
import sag.elements.GText;
import kleinestaedte.preset.effects.GEffectText;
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
        name.setPosition(-30f,-60f);
        this.addChild(name);

        //Bild vom Gebäude
        GEmoji em = building.getEmoji();
        em.setScale(0.8f);
        em.setPosition(0f,-40f);
        this.addChild(em);

        //Bild vom Bauplan
        List<ResourceAt> plan = building.getBlueprint().getRequiredResources();
        for (ResourceAt res : plan){
            Resource r = res.getResource();
            Position p = res.getPosition();
            GRect resRect = new GRect(p.getX()*13, p.getY()*13,13,13,true);
            resRect.setFill(r.getColor());
            this.addChild(resRect);
            try{
                GEmoji emo = new GEmoji(r.getEmoji().toString());
                emo.setScale(0.2f);
                emo.setPosition((float)(p.getX()*13), (float)(p.getY()*13));
                this.addChild(emo);
            } catch (EmojiNotFoundException e){
                System.err.println("Emoji not found: " + e.getMessage());
            }
        }

        //Trennlinie zum Text
        GLine line = new GLine(-40f,30f,40f,30f);
        line.setStroke(new Color(200,200,200),4f);
        this.addChild(line);

        //Beschreibung
        List<Effect> effects = building.getEffects();
        String e = "";
        for(Effect ef : effects){
            e += ef.toString() + "\n";
        }
        /*
        GEffectText deText = new GText("Dies ist ein sehr langer Text mit mehreren Wörtern die automatisch umbrechen sollten");   //e);
        deText.setFontSize(6f);
        GTextBlock descri = new GTextBlock(0f,200f,20f);
        descri.appendText(deText);
        descri.setPosition(-40f,50f);
        this.addChild(descri);
        descri.realignTextLater();
        */
        GEffectText textEffects = new GEffectText(effects, 8f, 90f);
        textEffects.setPosition(-45f,30f);
        this.addChild(textEffects);
        
    }

}
