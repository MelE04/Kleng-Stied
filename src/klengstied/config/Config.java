package klengstied.config;

import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.SAXException;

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
import klengstied.game.Point;
import klengstied.game.Resource;
import klengstied.game.ResourceAt;
import sag.EmojiNotFoundException;
import sag.elements.GEmoji;

/**
 * Config class responsible for parsing and validating a game configuration XML file.
 *
 * The configuration file must follow this structure:
 * 1. Root element: <KleineStaedteGameConfiguration version="1">
 * 2. Sections loaded in this order:
 *    - Description: Game description text
 *    - Resources: Defines available game resources with name, emoji, and color
 *    - Buildings: Defines building types with:
 *      * Name, emoji, and color
 *      * Blueprint (relative positions of resources/buildings)
 *      * Effects (scoring rules)
 *    - Board: Initial game board setup with dimensions and initial placements
 *
 * Loading Process Functions:
 *
 * 1. Document Parsing:
 *    - parseDocument():
 *      * Validates XML encoding (must be UTF-8)
 *      * Validates XML version (must be 1.0)
 *      * Parses the XML file into a Document object
 *      * Enables secure processing features
 *
 * 2. Root Element Validation:
 *    - validateRootElement():
 *      * Checks for root element <KleineStaedteGameConfiguration>
 *      * Validates version attribute (must match the value of the constant VERSION)
 *
 * 3. Section Loading:
 *    - loadDescription():
 *      * Loads game description text
 *      * Validates description element presence
 *      * Stores description content
 *
 *    - loadResources():
 *      * Loads all resource definitions
 *      * Validates resource attributes (name, emoji, color)
 *      * Checks for duplicate resource names
 *      * Creates Resource objects
 *      * Stores resources in map
 *
 *    - loadBuildings():
 *      * Loads all building definitions
 *      * Validates building attributes (name, emoji, color)
 *      * Loads blueprints and effects
 *      * Checks for duplicate building names
 *      * Creates Building objects
 *      * Stores buildings in map
 *
 *    - loadBoard():
 *      * Validates board dimensions (width, height)
 *      * Loads initial building placements
 *      * Loads initial resource placements
 *      * Checks for overlapping placements
 *      * Creates BoardSetup object
 *
 * 4. Post-Loading Validation:
 *    - validateResourceEmojis():
 *      * Ensures unique emoji-color combinations for resources
 *
 *    - validateBuildingEmojis():
 *      * Ensures unique emoji-color combinations for buildings
 *      * Prevents emoji conflicts with resources
 *
 *    - validateEffectTargets():
 *      * Validates all effect target buildings exist
 *
 *    - checkForExtraConfig():
 *      * Ensures no unexpected configuration sections remain
 *
 * The class provides access to parsed configuration through:
 * - getDescription(): Game description
 * - getResources(): Map of resource definitions
 * - getBuildings(): Map of building definitions
 * - getBoardSetup(): Initial board configuration
 */
public class Config {

    /**
     * The version of the game configuration XML supported by this class.
     */
    private static final String VERSION = "1";

    // Description of the game configuration
    private String description;
    // Maps to store resources and buildings indexed by their names
    private HashMap<String, Resource> resources;
    private HashMap<String, Building> buildings;
    // Represents the setup of the game board
    private BoardSetup boardSetup;

    /**
     * Constructs a Config object by parsing the provided game configuration XML file.
     * This constructor loads and validates all configuration sections (description, resources,
     * buildings, board setup) and ensures the configuration is consistent and correct.
     *
     * @param gameConfigurationFile the file containing the game configuration
     * @throws InvalidConfigException if the configuration is invalid
     * @throws ParserConfigurationException if the XML parser configuration is invalid
     * @throws IOException if an I/O error occurs
     * @throws SAXException if a parsing error occurs
     */
    public Config(File gameConfigurationFile) throws InvalidConfigException, ParserConfigurationException, SAXException, IOException {
        if (gameConfigurationFile == null) {
            throw new InvalidConfigException("Game configuration file not provided.");
        }

        Logger.info("Loading game configuration from " + gameConfigurationFile);

        this.resources = new HashMap<>();
        this.buildings = new HashMap<>();

        // Parse and normalize the XML document
        Document document = parseDocument(gameConfigurationFile);
        Element root = document.getDocumentElement();
        root.normalize();

        // Validate the root element and version
        validateRootElement(root);

        // Create an iterator over the main configuration sections
        ElementIterator it = new ElementIterator(root.getChildNodes());

        // Load and validate each configuration section in order
        Element element = it.hasNext() ? it.next() : null;
        if (element == null) {
            throw new InvalidConfigException("No configuration sections found.");
        }

        element = loadDescription(it, element);
        element = loadResources(it, element);
        element = loadBuildings(it, element);
        element = loadBoardSection(element);

        // Ensure no unexpected additional configuration sections
        checkForExtraConfig(it);

        // Validate resources and buildings for unique emojis and colors
        validateResourceEmojis();
        validateBuildingEmojis();

        // Validate effect targets for valid buildings
        validateEffectTargets();

        Logger.info("Game configuration loaded and validated successfully");
    }

    /**
     * Parses the XML configuration file into a Document object.
     *
     * @param file the XML file to parse
     * @return the parsed Document
     * @throws ParserConfigurationException if the parser is misconfigured
     * @throws SAXException if parsing fails
     * @throws IOException if an I/O error occurs
     */
    private Document parseDocument(File file) throws ParserConfigurationException, SAXException, IOException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(file);
        String encoding = document.getInputEncoding();
        if (encoding == null || !encoding.equals("UTF-8")) {
            throw new InvalidConfigException("Encoding must be UTF-8. Found: " + encoding);
        }
        String xmlVersion = document.getXmlVersion();
        if (xmlVersion == null || !xmlVersion.equals("1.0")) {
            throw new InvalidConfigException("XML version must be 1.0. Found: " + xmlVersion);
        }
        return document;
    }

    /**
     * Validates the root element and version of the configuration XML.
     *
     * @param root the root XML element
     * @throws InvalidConfigException if the root element or version is invalid
     */
    private void validateRootElement(Element root) {
        if (!root.getNodeName().equals("KleineStaedteGameConfiguration")) {
            throw new InvalidConfigException("Root element not found.");
        }
        if (!root.getAttribute("version").equals(VERSION)) {
            throw new InvalidConfigException("Version not supported.");
        }
    }

    /**
     * Loads the description section from the configuration XML.
     *
     * @param it the iterator positioned at the first element
     * @param element the first element
     * @return the next element in the iterator after Description
     * @throws InvalidConfigException if the element is not a Description
     */
    private Element loadDescription(ElementIterator it, Element element) throws InvalidConfigException {
        if (element == null || !element.getNodeName().equals("Description")) {
            throw new InvalidConfigException("Description not found.");
        }
        this.description = element.getTextContent();
        Logger.info("Description loaded: \"" + this.description + "\"");
        return it.hasNext() ? it.next() : null;
    }

    /**
     * Loads all resource definitions from the configuration XML.
     *
     * @param it the iterator positioned at the first Resource element
     * @param element the first Resource element
     * @return the next element in the iterator after all resources
     * @throws InvalidConfigException if the section is malformed
     */
    private Element loadResources(ElementIterator it, Element element) throws InvalidConfigException {
        if (element == null || !element.getNodeName().equals("Resource")) {
            if (element.getNodeName().equals("Description")) {
                throw new InvalidConfigException("More than one description provided.");
            }
            throw new InvalidConfigException("Resources not found.");
        }
        do {
            loadResource(element);
            element = it.hasNext() ? it.next() : null;
        } while (element != null && element.getNodeName().equals("Resource"));
        Logger.info("Loaded " + this.resources.size() + " resources");
        return element;
    }

    /**
     * Loads a resource from the provided XML element into the configuration.
     *
     * @param element the XML element representing the resource
     * @throws InvalidConfigException if the resource is invalid
     */
    private void loadResource(Element element) {
        String name = getAttribute(element, "name");
        String emojiStr = getAttribute(element, "emoji");
        String colorStr = getAttribute(element, "color");

        if (!colorStr.matches("^#([A-Fa-f0-9]{6})$")) {
            throw new InvalidConfigException("Invalid color format for resource " + name + ": " + colorStr);
        }

        GEmoji emoji;
        Color color;
        try {
            emoji = new GEmoji(emojiStr);
            color = Color.decode(colorStr);
        } catch (EmojiNotFoundException e) {
            throw new InvalidConfigException("Invalid emoji for resource " + name + ": " + emojiStr);
        } catch (NumberFormatException e) {
            throw new InvalidConfigException("Invalid color format for resource " + name + ": " + colorStr);
        }

        Resource r = new Resource(name, emoji, color);

        if (this.resources.containsKey(name)) {
            throw new InvalidConfigException("Resource " + name + " defined multiple times.");
        }

        this.resources.put(name, r);
    }

    /**
     * Loads all building definitions from the configuration XML.
     *
     * @param it the iterator positioned at the first Building element
     * @param element the first Building element
     * @return the next element in the iterator after all buildings
     * @throws InvalidConfigException if the section is malformed
     */
    private Element loadBuildings(ElementIterator it, Element element) throws InvalidConfigException {
        if (element == null || !element.getNodeName().equals("Building")) {
            throw new InvalidConfigException("Buildings not found.");
        }
        do {
            loadBuilding(element);
            element = it.hasNext() ? it.next() : null;
        } while (element != null && element.getNodeName().equals("Building"));
        Logger.info("Loaded " + this.buildings.size() + " buildings");
        return element;
    }

    /**
     * Loads a building from the provided XML element into the configuration.
     *
     * @param element the XML element representing the building
     * @throws InvalidConfigException if the building is invalid
     */
    private void loadBuilding(Element element) {
        String name = getAttribute(element, "name");
        String emojiStr = getAttribute(element, "emoji");
        String colorStr = getAttribute(element, "color");

        if (name.isEmpty()) {
            throw new InvalidConfigException("Building name cannot be empty");
        }

        // Check for name conflicts with resources
        if (this.resources.containsKey(name)) {
            throw new InvalidConfigException("Building " + name + " has the same name as a resource.");
        }

        if (!colorStr.matches("^#([A-Fa-f0-9]{6})$")) {
            throw new InvalidConfigException("Invalid color format for building " + name + ": " + colorStr);
        }

        GEmoji emoji;
        Color color;
        try {
            emoji = new GEmoji(emojiStr);
            color = Color.decode(colorStr);
        } catch (EmojiNotFoundException e) {
            throw new InvalidConfigException("Invalid emoji for building " + name + ": " + emojiStr);
        } catch (NumberFormatException e) {
            throw new InvalidConfigException("Invalid color format for building " + name + ": " + colorStr);
        }

        ElementIterator it = new ElementIterator(element.getChildNodes());
        Element e;

        // Load Blueprint
        e = it.hasNext() ? it.next() : null;
        if (e == null || !e.getNodeName().equals("Blueprint")) {
            throw new InvalidConfigException("Blueprint for building " + name + " not found.");
        }
        Blueprint blueprint = getBlueprintFromConfig(e, name);

        // Load Effects
        e = it.hasNext() ? it.next() : null;
        if (e == null || !e.getNodeName().equals("Effects")) {
            throw new InvalidConfigException("Effects for building " + name + " not found.");
        }
        List<Effect> effects = loadEffectFromConfig(e, name);

        if (it.hasNext()) {
            throw new InvalidConfigException("More configuration settings provided than expected for building " + name + ".");
        }

        Building b = new Building(name, emoji, color, blueprint, effects);

        if (this.buildings.containsKey(b.getName())) {
            throw new InvalidConfigException("Building " + name + " defined multiple times.");
        }

        this.buildings.put(b.getName(), b);
    }

    /**
     * Extracts a blueprint configuration from the provided XML element.
     *
     * @param element the XML element containing blueprint data
     * @return a Blueprint object populated with the specified required resources
     * @throws InvalidConfigException if the blueprint is invalid
     */
    private Blueprint getBlueprintFromConfig(Element element, String buildingName) {
        ElementIterator it = new ElementIterator(element.getChildNodes());
        Element resourceElement;
        Set<Point> usedPositions = new HashSet<>();

        if (!it.hasNext()) {
            throw new InvalidConfigException("Blueprint for building " + buildingName + " is empty.");
        }

        Blueprint blueprint = new Blueprint();
        while (it.hasNext()) {
            resourceElement = it.next();

            if (!resourceElement.getNodeName().equals("ResourceAt")) {
                throw new InvalidConfigException("Expected ResourceAt, but found " + resourceElement.getNodeName() + " in blueprint for building " + buildingName);
            }

            String resourceName = getAttribute(resourceElement, "resource");
            Resource baseResource = resources.get(resourceName);
            if (baseResource == null) {
                throw new InvalidConfigException("Unknown resource " + resourceName + " in blueprint for building " + buildingName);
            }

            int x = getIntegerAttribute(resourceElement, "x");
            int y = getIntegerAttribute(resourceElement, "y");
            Point position = new Point(x, y);

            // Check if position is already used
            if (!usedPositions.add(position)) {
                throw new InvalidConfigException("Duplicate resource position " + position + " for resource " + resourceName + " in blueprint for building " + buildingName);
            }

            ResourceAt resourceAt = new ResourceAt(baseResource, position);
            blueprint.addResource(resourceAt);
        }

        // Validate that there is a building at (0,0)
        if (!usedPositions.contains(new Point(0, 0))) {
            throw new InvalidConfigException("Blueprint for building " + buildingName + " must contain a building at relative position (0,0)");
        }

        return blueprint;
    }

    /**
     * Extracts a list of effects from the provided XML element.
     *
     * @param element the XML element containing effects data
     * @return a list of effects specified in the configuration
     * @throws InvalidConfigException if the effects are invalid
     */
    private List<Effect> loadEffectFromConfig(Element element, String buildingName) {
        ElementIterator it = new ElementIterator(element.getChildNodes());
        Element effectElement;
        List<Effect> effects = new ArrayList<>();

        while (it.hasNext()) {
            effectElement = it.next();

            int points = getIntegerAttribute(effectElement, "points");

            switch (effectElement.getNodeName()) {
                case "FlatPointsEffect":
                    effects.add(new FlatPointsEffect(points));
                    break;
                case "PointsForEachEffect":
                    effects.add(new PointsForEachEffect(points, getArea(effectElement, buildingName), getTargetBuildingNames(effectElement)));
                    break;
                case "PointsIfAnyEffect":
                    effects.add(new PointsIfAnyEffect(points, getArea(effectElement, buildingName), getTargetBuildingNames(effectElement)));
                    break;
                case "PointsIfInRangeEffect":
                    String targetBuilding = getAttribute(effectElement, "targetBuilding");
                    int minAmount = getIntegerAttribute(effectElement, "minAmount");
                    int maxAmount = getIntegerAttribute(effectElement, "maxAmount");
                    if (minAmount > maxAmount) {
                        throw new InvalidConfigException("minAmount must be less than or equal to maxAmount for PointsIfInRangeEffect in building " + buildingName);
                    }
                    effects.add(new PointsIfInRangeEffect(points, getArea(effectElement, buildingName), targetBuilding, minAmount, maxAmount));
                    break;
                default:
                    break;
            }

        }

        return effects;
    }

    /**
     * Retrieves an area specification from the provided XML element.
     *
     * @param effectElement the XML element specifying an area
     * @return an Area enumeration value
     * @throws InvalidConfigException if the area is invalid
     */
    private Area getArea(Element effectElement, String buildingName) {
        String area = getAttribute(effectElement, "area");
        try {
            return Area.valueOf(area);
        } catch (IllegalArgumentException iae) {
            throw new InvalidConfigException("Invalid area for effect " + effectElement.getNodeName() + " in building " + buildingName);
        }
    }

    /**
     * Parses a comma-separated list of target building names from an XML element.
     *
     * @param effectElement the XML element containing the target buildings attribute
     * @return a list of target building names
     */
    private List<String> getTargetBuildingNames(Element effectElement) {
        String targetBuildings = getAttribute(effectElement, "targetBuildings");
        return Arrays.asList(targetBuildings.split(","));
    }

    /**
     * Loads the board setup section from the configuration XML.
     *
     * @param element the XML element containing the board configuration
     * @return null since Board is the last element in the configuration
     * @throws InvalidConfigException if the board configuration is invalid
     */
    private Element loadBoardSection(Element element) {
        if (element == null || !element.getNodeName().equals("Board")) {
            throw new InvalidConfigException("Board not found.");
        }
        loadBoard(element);
        Logger.info("Board loaded: " + boardSetup.getWidth() + "x" + boardSetup.getHeight() + ", " +
            boardSetup.getBuildings().size() + " buildings, " + boardSetup.getResources().size() + " resources placed");
        return null;
    }

    /**
     * Loads the initial board setup from the provided XML element.
     * Validates board dimensions, element types, positions, and ensures no overlapping placements.
     *
     * @param element the XML element specifying the board setup
     * @throws InvalidConfigException if the board setup is invalid
     */
    private void loadBoard(Element element) {
        // Parse board dimensions
        int width = getIntegerAttribute(element, "width");
        int height = getIntegerAttribute(element, "height");

        // Ensure board dimensions are valid
        if (width < 2 || height < 2) {
            throw new InvalidConfigException("The dimensions of the board must be at least 2x2.");
        }

        // Lists to hold resources and buildings on the board
        List<ResourceAt> resources = new ArrayList<>();
        List<BuildingAt> buildings = new ArrayList<>();
        Set<Point> placedPositions = new HashSet<>(); // Track all placed positions to prevent duplicates

        ElementIterator it = new ElementIterator(element.getChildNodes());
        Element e;

        while (it.hasNext()) {
            e = it.next();
            String elementName = e.getNodeName();

            // Validate element type
            if (!elementName.equals("ResourceAt") && !elementName.equals("BuildingAt")) {
                throw new InvalidConfigException("Expected ResourceAt or BuildingAt, but found: " + elementName);
            }

            // Parse placement coordinates
            int x = getIntegerAttribute(e, "x");
            int y = getIntegerAttribute(e, "y");
            Point position = new Point(x, y);

            // Validate position bounds
            if (x < 0 || x >= width || y < 0 || y >= height) {
                throw new InvalidConfigException("Position out of bounds: (" + x + ", " + y + ") for " + elementName);
            }

            // Check for duplicate placements
            if (!placedPositions.add(position)) {
                throw new InvalidConfigException("Duplicate placement at position: (" + x + ", " + y + ")");
            }

            if (elementName.equals("ResourceAt")) {
                // Process resource placement
                String resourceName = getAttribute(e, "resource");
                Resource resource = this.resources.get(resourceName);
                if (resource == null) {
                    throw new InvalidConfigException("Unknown resource in board setup: " + resourceName + " at position (" + x + ", " + y + ")");
                }
                resources.add(new ResourceAt(resource, position));
            } else {
                // Process building placement
                String buildingName = getAttribute(e, "building");
                Building building = this.buildings.get(buildingName);
                if (building == null) {
                    throw new InvalidConfigException("Unknown building in board setup: " + buildingName + " at position (" + x + ", " + y + ")");
                }
                buildings.add(new BuildingAt(building, position));
            }
        }

        // Ensure at least one field is left empty
        if (placedPositions.size() >= width * height) {
            throw new InvalidConfigException("At least one field must be left empty for the board setup.");
        }

        this.boardSetup = new BoardSetup(width, height, buildings, resources);
    }

    /**
     * Checks for unexpected extra configuration sections after parsing.
     *
     * @param it the iterator positioned after the last expected section
     * @throws InvalidConfigException if extra configuration is found
     */
    private void checkForExtraConfig(ElementIterator it) {
        if (it.hasNext()) {
            throw new InvalidConfigException("More configuration settings provided than expected.");
        }
    }

    /**
     * Retrieves and validates an attribute value from an XML element.
     *
     * @param e the XML element
     * @param attributeName the name of the attribute to retrieve
     * @return the validated attribute value
     * @throws InvalidConfigException if the attribute is not found, is null, or empty
     * @throws IllegalArgumentException if attributeName is null or empty
     */
    private String getAttribute(Element e, String attributeName) {
        if (attributeName == null || attributeName.trim().isEmpty()) {
            throw new IllegalArgumentException("Attribute name cannot be null or empty");
        }

        String value = e.getAttribute(attributeName);

        if (value == null || value.trim().isEmpty()) {
            throw new InvalidConfigException(
                String.format("Required attribute '%s' not found or empty in element '%s'",
                             attributeName, e.getNodeName()));
        }

        return value.trim(); // Return trimmed value to remove any whitespace
    }

    /**
     * Retrieves and validates an integer attribute value from an XML element.
     *
     * @param e the XML element
     * @param attributeName the name of the attribute to retrieve
     * @return the parsed integer value
     * @throws InvalidConfigException if the attribute is not found, is empty, or cannot be parsed as an integer
     * @throws IllegalArgumentException if attributeName is null or empty
     */
    private int getIntegerAttribute(Element e, String attributeName) {
        String value = getAttribute(e, attributeName);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException nfe) {
            throw new InvalidConfigException(
                String.format("Invalid integer value for attribute '%s' in element '%s': %s",
                             attributeName, e.getNodeName(), value));
        }
    }

    /**
     * Validates that each resource has a unique emoji and color combination.
     *
     * @throws InvalidConfigException if any resources have duplicate emojis or colors
     */
    private void validateResourceEmojis() {
        for (Resource resource : this.resources.values()) {
            for (Resource otherResource : this.resources.values()) {
                if (resource == otherResource) {
                    continue;
                }

                // Check if the emoji and color are unique across resources
                if (resource.getEmoji().getEmoji().equals(otherResource.getEmoji().getEmoji())
                    && resource.getColor().equals(otherResource.getColor())) {
                    throw new InvalidConfigException("Emoji " + resource.getEmoji().getEmoji() + " and color " + resource.getColor() + " used multiple times for resource " + resource.getName() + " and " + otherResource.getName() + ".");
                }
            }
        }
    }

    /**
     * Validates that each building has a unique emoji and color combination and its emoji doesn't match any resource emoji.
     *
     * @throws InvalidConfigException if any buildings have duplicate emojis or colors or if any building has an emoji that matches a resource emoji
     */
    private void validateBuildingEmojis() {
        for (Building building : this.buildings.values()) {
            for (Building otherBuilding : this.buildings.values()) {
                if (building == otherBuilding) {
                    continue;
                }

                // Check if the emoji and color are unique among buildings
                if (building.getEmoji().getEmoji().equals(otherBuilding.getEmoji().getEmoji())
                    && building.getColor().equals(otherBuilding.getColor())) {
                    throw new InvalidConfigException("Emoji " + building.getEmoji().getEmoji() + " and color " + building.getColor() + " used multiple times for building " + building.getName() + " and " + otherBuilding.getName() + ".");
                }
            }

            // Ensure building emojis do not duplicate resource emojis
            for (Resource resource : this.resources.values()) {
                if (building.getEmoji().getEmoji().equals(resource.getEmoji().getEmoji())) {
                    throw new InvalidConfigException("Emoji " + building.getEmoji().getEmoji() + " used multiple times for building " + building.getName() + " and resource " + resource.getName() + ".");
                }
            }
        }
    }

    /**
     * Validates effect target buildings exist in configuration.
     *
     * @throws InvalidConfigException if any effect target building does not exist
     */
    private void validateEffectTargets() {
        for (Building building : this.buildings.values()) {
            for (Effect effect : building.getEffects()) {
                if (effect instanceof PointsForEachEffect) {
                    PointsForEachEffect pointsForEachEffect = (PointsForEachEffect) effect;
                    for (String targetBuildingName : pointsForEachEffect.targetBuildings) {
                        if (!this.buildings.containsKey(targetBuildingName)) {
                            throw new InvalidConfigException("Unknown building as target for PointsForEachEffect for building " + building.getName() + ": " + targetBuildingName);
                        }
                    }
                } else if (effect instanceof PointsIfAnyEffect) {
                    PointsIfAnyEffect pointsIfAnyEffect = (PointsIfAnyEffect) effect;
                    for (String targetBuildingName : pointsIfAnyEffect.targetBuildings) {
                        if (!this.buildings.containsKey(targetBuildingName)) {
                            throw new InvalidConfigException("Unknown building as target for PointsIfAnyEffect for building " + building.getName() + ": " + targetBuildingName);
                        }
                    }
                } else if (effect instanceof PointsIfInRangeEffect) {
                    PointsIfInRangeEffect pointsIfInRangeEffect = (PointsIfInRangeEffect) effect;
                    if (!this.buildings.containsKey(pointsIfInRangeEffect.targetBuilding)) {
                        throw new InvalidConfigException("Unknown building as target for PointsIfInRangeEffect for building " + building.getName() + ": " + pointsIfInRangeEffect.targetBuilding);
                    }
                }
            }
        }
    }

    /**
     * Returns the description of the game configuration.
     *
     * @return the description of the configuration
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the map of resources defined in the configuration.
     *
     * @return a map of resource names to Resource objects
     */
    public HashMap<String, Resource> getResources() {
        return resources;
    }

    /**
     * Returns the map of buildings defined in the configuration.
     *
     * @return a map of building names to Building objects
     */
    public HashMap<String, Building> getBuildings() {
        return buildings;
    }

    /**
     * Returns the setup of the game board as defined in the configuration.
     *
     * @return the board setup object
     */
    public BoardSetup getBoardSetup() {
        return boardSetup;
    }
}