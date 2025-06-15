package klengstied.game;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class BoardSetup {
    
    private int width;
    private int height;
    private List<BuildingAt> buildings;
    private List<ResourceAt> resources;

    public BoardSetup(int width, int height, List<BuildingAt> buildings, List<ResourceAt> resources) {
        this.width = width;
        this.height = height;
        this.buildings = buildings;
        this.resources = resources;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public List<BuildingAt> getBuildings() {
        return buildings;
    }

    public List<ResourceAt> getResources() {
        return resources;
    }

    public List<Placement> getPlacements() {
        return Stream.concat(buildings.stream(), resources.stream()).collect(Collectors.toList());
    }
}
