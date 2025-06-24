package klengstied.preset.effects;

import java.util.List;

/**
 * An effect that grants the amount of points for every cell
 * in the specified area that contains any of the given buildings.
 */
public class PointsForEachEffect extends Effect {

	/**
	 * The area this effect is looking at.
	 */
	public final Area area;
	/**
	 * The names of the buildings the effect is looking for.
	 */
	public final List<String> targetBuildings;

	/**
	 * Constructor.
	 *
	 * @param points          The amount of points to grant for every instance the
	 *                        condition is met.
	 * @param area            See {@link #area}.
	 * @param targetBuildings See {@link #targetBuildings}.
	 *
	 * @see #points
	 */
	public PointsForEachEffect(int points, Area area, List<String> targetBuildings) {
		super(points);
		this.area = area;
		this.targetBuildings = targetBuildings;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public String toString() {
		StringBuilder res = new StringBuilder();
		if (this.points > 0) {
			res.append("+");
		}
		res.append(this.points);
		res.append(" ");
		res.append(this.points == 1 || this.points == -1 ? "Punkt" : "Punkte");
		res.append(", für jedes ");
		for (int i = 0; i < targetBuildings.size(); i++) {
			res.append(targetBuildings.get(i));
			if (i < targetBuildings.size() - 2) {
				res.append(", ");
			} else if (i < targetBuildings.size() - 1) {
				res.append(" und/oder ");
			}
		}
		res.append(" ");
		res.append(area.displayText);
		res.append(".");
		return res.toString();
	}
}
