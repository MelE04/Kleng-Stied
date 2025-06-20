package klengstied.game;

import java.util.Objects;

/**
 * Encapsulates a point with x and y coordinates.
 */
public class Point {
    private int x;
    private int y;

    /**
     * Constructs a point with the given coordinates.
     * 
     * @param x the x-coordinate
     * @param y the y-coordinate
     */
    public Point(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /** Returns the x-coordinate. */
    public int getX() {
        return x;
    }

    /** Sets the x-coordinate. */
    public void setX(int x) {
        this.x = x;
    }

    /** Returns the y-coordinate. */
    public int getY() {
        return y;
    }

    /** Sets the y-coordinate. */
    public void setY(int y) {
        this.y = y;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Point other = (Point) obj;
        return x == other.x && y == other.y;
    }

    // TODO: Brauchen wir das jemals?
    @Override
    public String toString() {
        return "Point(" + x + ", " + y + ")";
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
}
