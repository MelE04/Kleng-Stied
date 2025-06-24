package klengstied.preset.effects;

/**
 * Possible areas an effect of a building can look at.
 */
public enum Area {
	/**
	 * Every cell on the entire board, including the cell the building itself is on.
	 */
	ENTIREBOARD("in der Stadt"),
	/**
	 * Every cell in the same row as the building, including the cell the building
	 * itself is on.
	 */
	ROW("in der Zeile"),
	/**
	 * Every cell in the same column as the building, including the cell the
	 * building itself is on.
	 */
	COLUMN("in der Spalte"),
	/**
	 * Union of {@link #ROW} and {@link #COLUMN}.
	 */
	ROWANDCOLUMN("in der Zeile oder Spalte"),
	/**
	 * The four cells directly adjacent to the building.
	 */
	ADJACENT("in den angrenzenden Feldern"),
	/**
	 * The eight cells surrounding the building.
	 */
	SURROUNDING("in den umliegenden Feldern"),
	/**
	 * The four corners of the board.
	 */
	BOARDCORNERS("in den Ecken");

	/**
	 * A text that can be used to describe the area in the GUI.
	 */
	public final String displayText;

	private Area(String displayText) {
		this.displayText = displayText;
	}
}
