package klengstied.game;

public class BuildingAt implements Placement {

    private Building building;
    private Point position;

    public BuildingAt(Building building, Point position) {
        this.building = building;
        this.position = position;
    }

    public Building getBuilding() {
        return building;
    }

    @Override
    public Point getPosition() {
        return position;
    }
}
