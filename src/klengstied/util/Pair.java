package klengstied.util;

import java.util.Objects;

/**
 * A generic container class to hold a pair of objects.
 * This class provides methods to access the first and second elements of the pair.
 *
 * @param <T1> the type of the first element
 * @param <T2> the type of the second element
 *
 * @author Alexander Vorwerk
 */
public class Pair<T1, T2> {
    /**
     * The first element of the pair
     */
    private T1 first;

    /**
     * The second element of the pair
     */
    private T2 second;

    /**
     * Creates a new Pair instance with the specified first and second elements.
     *
     * @param first the first element
     * @param second the second element
     */
    public Pair(T1 first, T2 second) {
        this.first = first;
        this.second = second;
    }

    /**
     * Gets the first element of the pair.
     *
     * @return the first element
     */
    public T1 getFirst() {
        return first;
    }

    /**
     * Gets the second element of the pair.
     *
     * @return the second element
     */
    public T2 getSecond() {
        return second;
    }

    /**
     * Returns a string representation of the pair.
     *
     * @return a string representation of the pair
     */
    @Override
    public String toString() {
        return "Pair{" + "first=" + first + ", second=" + second + '}';
    }

    /**
     * Compares this pair with the specified object for equality.
     *
     * @param o the object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Pair<?, ?> pair = (Pair<?, ?>) o;
        return Objects.equals(first, pair.getFirst()) && Objects.equals(second, pair.getSecond());
    }

    /**
     * Returns a hash code value for the pair.
     *
     * @return a hash code value for the pair
     */
    @Override
    public int hashCode() {
        return Objects.hash(first, second);
    }
}
