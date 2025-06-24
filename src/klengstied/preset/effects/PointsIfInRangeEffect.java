package klengstied.preset.effects;

/**
 * An effect that grants the amount of points if and only if the
 * number of occurrences of the given building in the specified area is in a
 * given range.
 */
public class PointsIfInRangeEffect extends Effect {

	/**
	 * The area this effect is looking at.
	 */
	public final Area area;
	/**
	 * The name of the building the effect is looking for.
	 */
	public final String targetBuilding;
	/**
	 * The minimum number of occurrences the effect is looking for.
	 */
	public final int minAmount;
	/**
	 * The maximum number of occurrences the effect is looking for.
	 */
	public final int maxAmount;

	/**
	 * Constructor.
	 *
	 * @param points         The amount of points to grant if the condition is met.
	 * @param area           See {@link #area}.
	 * @param targetBuilding See {@link #targetBuilding}.
	 * @param minAmount      See {@link #minAmount}.
	 * @param maxAmount      See {@link #maxAmount}.
	 *
	 * @see #points
	 */
	public PointsIfInRangeEffect(int points, Area area, String targetBuilding, int minAmount, int maxAmount) {
		super(points);
		this.area = area;
		this.targetBuilding = targetBuilding;
		this.minAmount = minAmount;
		this.maxAmount = maxAmount;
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
		res.append(", wenn ");

		if (minAmount == maxAmount) {
			res.append("genau ");
			res.append(minAmount);
		} else if (minAmount == 0) {
			res.append("max. ");
			res.append(maxAmount);
		} else if (maxAmount == Integer.MAX_VALUE) {
			res.append("mind. ");
			res.append(minAmount);
		} else {
			res.append("mind. ");
			res.append(minAmount);
			res.append(" aber max. ");
			res.append(maxAmount);
		}
		res.append(" ");
		res.append(targetBuilding);
		res.append(" ");
		res.append(area.displayText);
		res.append(".");
		return res.toString();
	}
}
