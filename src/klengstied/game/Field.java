package klengstied.game;

/**
 * A single field on the game board.
 * Stores a resource or a building, or both may be empty.
 * 
 * @author Melina Eckert
 */
public class Field {

    private Resource resource;
    private Building building;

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
     * @param resource The resource object
     */
    public void setResource(Resource resource) {
        if ( resource != null && this.building != null ) {
            throw new IllegalArgumentException("Field already has a building, it needs to be removed first");
        }

        this.resource = resource;
    }

    /**
     * Sets a building on this field.
     * 
     * @param building The building object
     */
    public void setBuilding(Building building) {
        if ( building != null && this.resource != null ) {
            throw new IllegalArgumentException("Field already has a resource, it needs to be removed first");
        }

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
    public Resource getResource() {
        return resource;
    }

    /**
     * Gets the building placed on this field.
     * 
     * @return The building, or null if none
     */
    public Building getBuilding() {
        return building;
    }

    /**
     * Returns a string representation of the field.
     *
     * @return a string representation of the field
     */
    @Override
    public String toString() {
        String out;
        if (this.resource != null) {
            out = this.resource.getEmoji().getEmoji();
        } else if (this.building != null) {
            out = this.building.getEmoji().getEmoji();
        } else {
            out = " ";
        }
        return out;
    }

    /**
     * Checks if this field is equal to another object.
     *
     * @param obj the object to compare to
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null || obj.getClass() != this.getClass()) {
            return false;
        }
        Field other = (Field) obj;
        if (this.resource == null) {
            return other.resource == null && this.building.equals(other.building);
        }
        if (this.building == null) {
            return other.building == null && this.resource.equals(other.resource);
        }
        return false;
    }
}
