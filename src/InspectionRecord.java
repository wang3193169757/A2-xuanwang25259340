/**
 * The inspection state of one inspectable item: whether it is closed right
 * now, what the last inspection found and how many inspections it has had.
 *
 * <p>Design note: this is composition rather than inheritance. A ride is an
 * attraction <em>and</em> has an inspection record; a toilet simply has one.
 * Keeping the state in its own object means the rules for closing, recording
 * and reopening are written once instead of being copied into every class that
 * needs them.</p>
 *
 * <p>The methods are {@code synchronized} because Part 8 runs attractions on
 * several threads at once, and an inspection could in principle overlap with a
 * cycle being run.</p>
 *
 * @author Xuan Wang
 */
public final class InspectionRecord {

    private static final String NEVER = "NEVER INSPECTED";

    private boolean underInspection;
    private String lastOutcome = NEVER;
    private int inspections;

    /** Marks the item closed and under inspection. */
    public synchronized void begin() {
        underInspection = true;
    }

    /**
     * Stores the result of the inspection that just happened.
     *
     * @param outcome the result, for example {@code "PASSED"}
     */
    public synchronized void recordOutcome(String outcome) {
        lastOutcome = (outcome == null || outcome.isBlank()) ? "UNKNOWN" : outcome.trim();
        inspections++;
    }

    /** Marks the inspection finished, so the item may be used again. */
    public synchronized void end() {
        underInspection = false;
    }

    /** @return true while the item is closed for an inspection */
    public synchronized boolean isUnderInspection() {
        return underInspection;
    }

    /** @return the outcome of the most recent inspection, or a "never" marker */
    public synchronized String getLastOutcome() {
        return lastOutcome;
    }

    /** @return how many inspections this item has had */
    public synchronized int getCount() {
        return inspections;
    }
}

