package klengstied.config;

import java.awt.Color;
import java.io.File;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import kleinestaedte.preset.Logger;
import kleinestaedte.preset.effects.Area;
import kleinestaedte.preset.effects.Effect;
import kleinestaedte.preset.effects.FlatPointsEffect;
import kleinestaedte.preset.effects.PointsForEachEffect;
import kleinestaedte.preset.effects.PointsIfAnyEffect;
import kleinestaedte.preset.effects.PointsIfInRangeEffect;
import klengstied.game.Blueprint;
import klengstied.game.BoardSetup;
import klengstied.game.Building;
import klengstied.game.BuildingAt;
import klengstied.game.Placement;
import klengstied.game.Point;
import klengstied.game.Resource;
import klengstied.game.ResourceAt;
import sag.EmojiNotFoundException;
import sag.elements.GEmoji;

public class Config {

    private String description;
    private HashMap<String, Resource> resources;
    private HashMap<String, Building> buildings;
    private BoardSetup boardSetup;

    public Config(File gameConfigurationFile) {
        this.resources = new HashMap<>();
        this.buildings = new HashMap<>();

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = null;
        Document document = null;

        try {
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            builder = factory.newDocumentBuilder();
            document = builder.parse(gameConfigurationFile);
        } catch (Exception e) {
            Logger.error(e);
            System.exit(1);
        }

        Element root = document.getDocumentElement();
        root.normalize();

        if ( !root.getNodeName().equals("KleineStaedteGameConfiguration") ) {
            throw new InvalidConfigException();
        }
        if ( !root.getAttribute("version").equals("1") ) {
            throw new InvalidConfigException("Version not supported.");
        }

        ElementIterator it = new ElementIterator(root.getChildNodes());
        Element element = it.next();

        // Description
        if ( !element.getNodeName().equals("Description") ) {
            throw new InvalidConfigException("Description not found.");
        }
        this.description = element.getTextContent();

        // Resources
        element = it.next();
        if ( element.getNodeName().equals("Description") ) {
            throw new InvalidConfigException("More than one description provided");
        } else if ( !element.getNodeName().equals("Resource") ) {
            throw new InvalidConfigException("Resources not found.");
        }
        do {
            loadResource(element);
            element = it.next();
        } while ( element.getNodeName().equals("Resource") );

        // Buildings
        if ( !element.getNodeName().equals("Building") ) {
            throw new InvalidConfigException("Buildings not found.");
        }
        do {
            loadBuilding(element);
            element = it.next();
        } while ( element.getNodeName().equals("Building") );

        // Board
        if ( !element.getNodeName().equals("Board") ) {
            throw new InvalidConfigException("Board not found.");
        }
        loadBoard(element);

        if ( it.hasNext() ) {
            throw new InvalidConfigException("More configuration settings provided than expected.");
        }

        validateResourceEmojis();
        validateBuildingEmojis();

        validateEffectTargets();

        validateBoard();
    }

    private void loadResource(Element element) {
        GEmoji emoji;
        Color color;
        try {
            emoji = new GEmoji(getAttribute(element, "emoji"));
            color = Color.decode(getAttribute(element, "color"));
        } catch (EmojiNotFoundException | NumberFormatException e) {
            throw new InvalidConfigException(e.getMessage());
        }

        Resource r = new Resource(
            getAttribute(element, "name"), 
            emoji,
            color
        );

        if ( this.resources.containsKey(r.getName()) ) {
            throw new InvalidConfigException("Resource " + r.getName() + " defined multiple times.");
        }

        this.resources.put(r.getName(), r);
    }

    private void loadBuilding(Element element) {
        String name = getAttribute(element, "name");

        if ( this.resources.get(name) != null ) {
            throw new InvalidConfigException("Building " + name + " has the same name as a resource.");
        }

        GEmoji emoji;
        Color color;
        try {
            emoji = new GEmoji(getAttribute(element, "emoji"));
            color = Color.decode(getAttribute(element, "color"));
        } catch (EmojiNotFoundException | NumberFormatException e) {
            throw new InvalidConfigException(e.getMessage());
        }

        ElementIterator it = new ElementIterator(element.getChildNodes());

        Element e = it.next();
        if ( !e.getNodeName().equals("Blueprint") ) {
            throw new InvalidConfigException("Blueprint for building " + name + " not found.");
        }
        Blueprint blueprint = getBlueprintFromConfig(e);

        e = it.next();
        if ( !e.getNodeName().equals("Effects") ) {
            throw new InvalidConfigException("Effects for building " + name + " not found.");
        }
        List<Effect> effects = loadEffectFromConfig(e);

        if ( it.hasNext() ) {
            throw new InvalidConfigException("More configuration settings provided than expected for building " + name + ".");
        }

        Building b = new Building(
            name,
            emoji,
            color,
            blueprint,
            effects
        );

        if ( this.buildings.containsKey(b.getName()) ) {
            throw new InvalidConfigException("Building " + b.getName() + " defined multiple times.");
        }

        this.buildings.put(b.getName(), b);
    }

    private Blueprint getBlueprintFromConfig(Element element) {
        ElementIterator it = new ElementIterator(element.getChildNodes());
        Element e;

        if ( !it.hasNext() ) {
            throw new InvalidConfigException("Blueprint is empty.");
        }

        Blueprint blueprint = new Blueprint();
        while ( it.hasNext() ) {
            e = it.next();

            if ( !e.getNodeName().equals("ResourceAt") ) {
                throw new InvalidConfigException("Expected ResourceAt, but found " + e.getNodeName());
            }

            String resourceName = getAttribute(e, "resource");
            Resource baseResource = resources.get(resourceName);
            if (baseResource == null) {
                throw new InvalidConfigException("Unknown resource: " + resourceName);
            }

            int x, y;
            try {
                x = Integer.parseInt(getAttribute(e, "x"));
                y = Integer.parseInt(getAttribute(e, "y"));
            } catch (NumberFormatException nfe) {
                throw new InvalidConfigException("Invalid coordinates for resource " + resourceName);
            }
            Point position = new Point(x, y);

            ResourceAt resourceAt = new ResourceAt(baseResource, position);
            blueprint.addResource(resourceAt);
        }

        return blueprint;
    }

    private List<Effect> loadEffectFromConfig(Element element) {
        ElementIterator it = new ElementIterator(element.getChildNodes());
        Element e;
        List<Effect> effects = new ArrayList<>();

        while ( it.hasNext() ) {
            e = it.next();

            int points;
            try {
                points = Integer.parseInt(getAttribute(e, "points"));
            } catch (NumberFormatException nfe) {
                throw new InvalidConfigException("Invalid points for effect " + e.getNodeName());
            }

            switch (e.getNodeName()) {
                case "FlatPointsEffect":
                    effects.add(new FlatPointsEffect(points));
                    break;
                case "PointsForEachEffect":
                    effects.add(new PointsForEachEffect(points, getArea(e), getTargetBuildingNames(e)));
                    break;
                case "PointsIfAnyEffect":
                    effects.add(new PointsIfAnyEffect(points, getArea(e), getTargetBuildingNames(e)));
                    break;
                case "PointsIfInRangeEffect":
                    String targetBuilding = getAttribute(e, "targetBuilding");
                    int minAmount, maxAmount;
                    try {
                        minAmount = Integer.parseInt(getAttribute(e, "minAmount"));
                        maxAmount = Integer.parseInt(getAttribute(e, "maxAmount"));
                    } catch (NumberFormatException nfe) {
                        throw new InvalidConfigException("Invalid minAmount or maxAmount for effect " + e.getNodeName());
                    }
                    effects.add(new PointsIfInRangeEffect(points, getArea(e), targetBuilding, minAmount, maxAmount));
                    break;
                default:
                    break;
            }

        }

        return effects;
    }

    private Area getArea(Element element) {
        String area = getAttribute(element, "area");
        try {
            return Area.valueOf(area);
        } catch (IllegalArgumentException iae) {
            throw new InvalidConfigException("Invalid area for effect " + element.getNodeName());
        }
    }

    private List<String> getTargetBuildingNames(Element element) {
        String targetBuildings = getAttribute(element, "targetBuildings");
        return Arrays.asList(targetBuildings.split(","));
    }

    private void loadBoard(Element element) {
        int width, height;
        try {
            width = Integer.parseInt(getAttribute(element, "width"));
            height = Integer.parseInt(getAttribute(element, "height"));
        } catch (NumberFormatException nfe) {
            throw new InvalidConfigException("Invalid width or height for initial board.");
        }

        if ( width < 2 || height < 2 ) {
            throw new InvalidConfigException("Width or height for initial board must be at least 2.");
        }

        List<ResourceAt> resources = new ArrayList<>();
        List<BuildingAt> buildings = new ArrayList<>();

        ElementIterator it = new ElementIterator(element.getChildNodes());
        Element e;

        while ( it.hasNext() ) {
            e = it.next();

            if ( !e.getNodeName().equals("ResourceAt") && !e.getNodeName().equals("BuildingAt") ) {
                throw new InvalidConfigException("Expected ResourceAt or BuildingAt, but found " + e.getNodeName());
            }

            int x, y;
            try {
                x = Integer.parseInt(getAttribute(e, "x"));
                y = Integer.parseInt(getAttribute(e, "y"));
                if ( x < 0 || x >= width || y < 0 || y >= height ) {
                    throw new InvalidConfigException("Invalid coordinates for building or resource in board setup.");
                }
            } catch (NumberFormatException nfe) {
                throw new InvalidConfigException("Invalid coordinates for building or resource in board setup.");
            }
            Point position = new Point(x, y);

            if ( e.getNodeName().equals("ResourceAt") ) {
                String resourceName = getAttribute(e, "resource");
                Resource resource = this.resources.get(resourceName);
                if (resource == null) {
                    throw new InvalidConfigException("Unknown resource in board setup: " + resourceName);
                }
                resources.add(new ResourceAt(resource, position));
            } else {
                String buildingName = getAttribute(e, "building");
                Building building = this.buildings.get(buildingName);
                if (building == null) {
                    throw new InvalidConfigException("Unknown building in board setup: " + buildingName);
                }
                buildings.add(new BuildingAt(building, position));
            }
        }

        this.boardSetup = new BoardSetup(width, height, buildings, resources);
    }

    private String getAttribute(Element e, String attributeName) {
        String value = e.getAttribute(attributeName);

        if ( value == "" ) {
            throw new InvalidConfigException("Attribute " + attributeName + " not set for element " + e.getNodeName() + ".");
        }

        return value;
    }

    private void validateResourceEmojis() {
        for (Resource resource : this.resources.values()) {
            for (Resource otherResource : this.resources.values()) {
                if (resource == otherResource) {
                    continue;
                }

                if ( resource.getEmoji().getEmoji().equals(otherResource.getEmoji().getEmoji()) 
                    && resource.getColor().equals(otherResource.getColor())
                ) {
                    throw new InvalidConfigException("Emoji " + resource.getEmoji().getEmoji() + " and color " + resource.getColor() + " used multiple times for resource " + resource.getName() + " and " + otherResource.getName() + ".");
                }
            }
        }
    }

    private void validateBuildingEmojis() {
        for (Building building : this.buildings.values()) {
            for (Building otherBuilding : this.buildings.values()) {
                if (building == otherBuilding) {
                    continue;
                }

                if ( building.getEmoji().getEmoji().equals(otherBuilding.getEmoji().getEmoji()) 
                    && building.getColor().equals(otherBuilding.getColor())
                ) {
                    throw new InvalidConfigException("Emoji " + building.getEmoji().getEmoji() + " and color " + building.getColor() + " used multiple times for building " + building.getName() + " and " + otherBuilding.getName() + ".");
                }
            }

            for (Resource resource : this.resources.values()) {
                if ( building.getEmoji().getEmoji().equals(resource.getEmoji().getEmoji()) ) {
                    throw new InvalidConfigException("Emoji " + building.getEmoji().getEmoji() + " used multiple times for building " + building.getName() + " and resource " + resource.getName() + ".");
                }
            }
        }
    }

    private void validateEffectTargets() {
        for (Building building : this.buildings.values()) {
            for (Effect effect : building.getEffects()) {
                if ( effect instanceof PointsForEachEffect ) {
                    PointsForEachEffect pointsForEachEffect = (PointsForEachEffect) effect;
                    for (String targetBuildingName : pointsForEachEffect.targetBuildings) {
                        if ( !this.buildings.containsKey(targetBuildingName) ) {
                            throw new InvalidConfigException("Unknown building as target for PointsForEachEffect for building " + building.getName() + ": " + targetBuildingName);
                        }
                    }
                } else if ( effect instanceof PointsIfAnyEffect ) {
                    PointsIfAnyEffect pointsIfAnyEffect = (PointsIfAnyEffect) effect;
                    for (String targetBuildingName : pointsIfAnyEffect.targetBuildings) {
                        if ( !this.buildings.containsKey(targetBuildingName) ) {
                            throw new InvalidConfigException("Unknown building as target for PointsIfAnyEffect for building " + building.getName() + ": " + targetBuildingName);
                        }
                    }
                } else if ( effect instanceof PointsIfInRangeEffect ) {
                    PointsIfInRangeEffect pointsIfInRangeEffect = (PointsIfInRangeEffect) effect;
                    if ( !this.buildings.containsKey(pointsIfInRangeEffect.targetBuilding) ) {
                        throw new InvalidConfigException("Unknown building as target for PointsIfInRangeEffect for building " + building.getName() + ": " + pointsIfInRangeEffect.targetBuilding);
                    }
                }
            }
        }
    }

    private void validateBoard() {
        for (Placement placement : this.boardSetup.getPlacements()) {
            Point position = placement.getPosition();
            for (Placement otherPlacement : this.boardSetup.getPlacements()) {
                if (placement == otherPlacement) {
                    continue;
                }

                Point otherPosition = otherPlacement.getPosition();
                if (position.equals(otherPosition)) {
                    throw new InvalidConfigException("Placement " + placement + " and " + otherPlacement + " overlap.");
                }
            }
        }

        if ( this.boardSetup.getPlacements().size() >= this.boardSetup.getWidth() * this.boardSetup.getHeight() ) {
            throw new InvalidConfigException("Too many placements for board setup.");
        }
    }

    public String getDescription() {
        return description;
    }

    public HashMap<String, Resource> getResources() {
        return resources;
    }

    public HashMap<String, Building> getBuildings() {
        return buildings;
    }

    public BoardSetup getBoardSetup() {
        return boardSetup;
    }
}
