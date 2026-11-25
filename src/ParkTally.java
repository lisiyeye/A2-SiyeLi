/**
 * The single, park-wide total of visitors served today.
 *
 * <p>Part 8 runs several attractions at the same time and every one of them adds
 * what it served to this total. That makes the counter shared mutable state, and
 * shared mutable state is where concurrency goes wrong:</p>
 *
 * <pre>
 * Thread A: read total (40)          Thread B: read total (40)
 * Thread A: add 3  -&gt; write 43       Thread B: add 2  -&gt; write 42
 *                                    the two seats B served are lost
 * </pre>
 *
 * <p>{@code total += seats} is not one step: it reads the field, adds and writes it
 * back, and a second thread can slip in between. Two ways to make the update
 * atomic are an {@code AtomicInteger} or a lock; the unit's approach is
 * {@code synchronized}, which is used here. Both methods are
 * {@code synchronized}, so only one worker can be inside the class at a time: the
 * read-add-write sequence of one attraction cannot be interleaved with another's,
 * and every seat is counted exactly once.</p>
 *
 * <p>The same method also guards the read, so a caller can never see a value that
 * belongs to a half-finished update.</p>
 */
public final class ParkTally {

    /** Visitors served across every attraction of the park today. */
    private int totalServed;

    /**
     * Adds the seats served by one cycle to the park-wide total.
     *
     * @param seats number of visitors that were served, zero or more
     * @throws IllegalArgumentException if the number is negative
     */
    public synchronized void recordServed(int seats) {
        if (seats < 0) {
            throw new IllegalArgumentException("A cycle cannot serve a negative number of visitors: " + seats + ".");
        }
        totalServed += seats;
    }

    /**
     * Returns the park-wide total.
     *
     * @return visitors served across every attraction so far
     */
    public synchronized int getTotalServed() {
        return totalServed;
    }

    /**
     * Sets the total back to zero, so one demonstration does not inherit the count
     * of the previous one.
     */
    public synchronized void reset() {
        totalServed = 0;
    }

    /**
     * @return the park-wide total in one readable line
     */
    @Override
    public synchronized String toString() {
        return "park-wide total: " + totalServed + " visitor(s) served";
    }
}
