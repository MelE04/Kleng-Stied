package klengstied.game;

import java.awt.Color;

import sag.elements.GEmoji;

public class Building {
    
    private String name;
    private GEmoji emoji;
    private Color color;

    public Building(String name, GEmoji emoji, Color color) {
        this.name = name;
        this.emoji = emoji;
        this.color = color;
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
}
