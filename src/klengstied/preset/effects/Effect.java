package klengstied.preset.effects;

/**
 * Abstract base class for all effects.
 */
public abstract class Effect {

	/**
	 * The amount of points the effect grants either if the effect
	 * condition is met or for every instance the effect
	 * condition is met, depending on the effect.
	 */
	public final int points;

	/**
	 * Construct an Effect.
	 *
	 * @param points See {@link #points}.
	 */
	public Effect(int points) {
		this.points = points;
	}

	/**
	 * This method should return a human readable description of the effect that can
	 * be used for displaying the effect in the GUI.
	 */
	@Override
	public String toString() {
		return "Missing toString() implementation!";
	}
}
