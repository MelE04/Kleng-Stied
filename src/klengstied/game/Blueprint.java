package klengstied.game;

import java.util.ArrayList;
import java.util.List;

public class Blueprint {
    
    private List<ResourceAt> requiredResources;

    public Blueprint() {
        this.requiredResources = new ArrayList<>();
    }

    public void addResource(ResourceAt resource) {
        this.requiredResources.add(resource);
    }

    public List<ResourceAt> getRequiredResources() {
        return this.requiredResources;
    }
}
