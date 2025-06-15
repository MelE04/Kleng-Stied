package klengstied.game;

import java.awt.Color;
import java.util.List;

import kleinestaedte.preset.effects.Effect;
import sag.elements.GEmoji;

public class Building {

    private String name;
    private GEmoji emoji;
    private Color color;
    
    private Blueprint blueprint;
    private List<Effect> effects;

    public Building(String name, GEmoji emoji, Color color, Blueprint blueprint, List<Effect> effects) {
        this.name = name;
        this.emoji = emoji;
        this.color = color;
        this.blueprint = blueprint;
        this.effects = effects;
    }

    public String getName() {
        return name;
    }

    public GEmoji getEmoji() {
        return emoji;
    }

    public Color getColor() {
        return color;
    }

    public Blueprint getBlueprint() {
        return blueprint;
    }

    public List<Effect> getEffects() {
        return effects;
    }
}
