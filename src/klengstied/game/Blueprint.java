package klengstied.game;

import java.util.ArrayList;
import java.util.List;

import kleinestaedte.preset.effects.Effect;

public class Blueprint {
    
    private List<ResourceAt> requiredResources;
    private List<Effect> effects;

    public Blueprint() {
        this.requiredResources = new ArrayList<>();
        this.effects = new ArrayList<>();
    }

    public void addResource(ResourceAt resource) {
        this.requiredResources.add(resource);
    }

    public void addEffect(Effect effect) {
        this.effects.add(effect);
    }

    public List<ResourceAt> getRequiredResources() {
        return this.requiredResources;
    }

    public List<Effect> getEffects() {
        return this.effects;
    }
}
