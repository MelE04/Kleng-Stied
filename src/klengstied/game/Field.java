package klengstied.game;

/**
 * A single field on the game board.
 * Stores a resource or a building, or both may be empty.
 */
public class Field {

    private String resource;
    private String building;

    /**
     * Initializes a field with no resource or building.
     */
    public Field() {
        this.resource = null;
        this.building = null;
    }

    /**
     * Sets a resource on this field.
     * 
     * @param resource Name of the resource
     */
    public void setResource(String resource) {
        this.resource = resource;
    }

    /**
     * Sets a building on this field.
     * 
     * @param building Name of the building
     */
    public void setBuilding(String building) {
        this.building = building;
    }

    /**
     * Checks if the field is empty (has neither a resource nor a building).
     * 
     * @return true if empty
     */
    public boolean isEmpty() {
        return this.resource == null && this.building == null;
    }

    /**
     * Gets the resource placed on this field.
     * 
     * @return The resource, or null if none
     */
    public String getResource() {
        return resource;
    }

    /**
     * Gets the building placed on this field.
     * 
     * @return The building, or null if none
     */
    public String getBuilding() {
        return building;
    }
}