package klengstied.preset.effects;

/**
 * An effect that just grants a flat amount of points without any
 * condition.
 */
public class FlatPointsEffect extends Effect {

	/**
	 * Constructor.
	 *
	 * @param points The flat amount of points to grant.
	 *
	 * @see #points
	 */
	public FlatPointsEffect(int points) {
		super(points);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public String toString() {
		StringBuilder res = new StringBuilder();
		res.append(this.points);
		res.append(" ");
		res.append(this.points == 1 || this.points == -1 ? "Punkt" : "Punkte");
		res.append(".");

		return res.toString();
	}
}
