import java.util.concurrent.atomic.AtomicInteger;

/**
 * The park-wide count of how many visitors have been served, across every
 * attraction.
 *
 * <p>Design note: in Part 8 several attractions run at the same time, so this
 * counter is written to by more than one thread. A plain {@code int} would lose
 * updates, because {@code total = total + 1} is not one indivisible step - two
 * threads can read the same value and both write back the same total. An
 * {@link AtomicInteger} makes the read-modify-write one atomic operation, so
 * the final total is always correct without locking the whole simulation.</p>
 *
 * @author Xuan Wang
 */
public final class ParkStatistics {

    private final AtomicInteger seatsServed = new AtomicInteger();

    /**
     * Adds to the park-wide total.
     *
     * @param count how many visitors were just served
     */
    public void addSeatsServed(int count) {
        if (count > 0) {
            seatsServed.addAndGet(count);
        }
    }

    /** @return the number of visitors served across the whole park so far */
    public int getTotalSeatsServed() {
        return seatsServed.get();
    }

    /** Sets the total back to zero, used when a demonstration section starts. */
    public void reset() {
        seatsServed.set(0);
    }
}
