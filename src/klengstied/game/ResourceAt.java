package klengstied.game;

import java.awt.Color;

import sag.elements.GEmoji;

public class ResourceAt extends Resource {

    private Point position;

    public ResourceAt(String name, GEmoji emoji, Color color, Point position) {
        super(name, emoji, color);

        this.position = position;
    }

    public Point getPosition() {
        return position;
    }
}
