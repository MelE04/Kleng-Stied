package klengstied.game;

public class ResourceAt implements Placement {

    private Resource resource;
    private Point position;

    public ResourceAt(Resource resource, Point position) {
        this.resource = resource;
        this.position = position;
    }

    public Resource getResource() {
        return resource;
    }

    @Override
    public Point getPosition() {
        return position;
    }
}
