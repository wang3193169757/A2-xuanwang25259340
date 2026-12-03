/**
 * A show: an attraction that is performed rather than ridden.
 *
 * <p>Design note: a show shares the waiting line, the history and the cycle
 * machinery with a ride, but its rule is different - a performance goes ahead
 * even when the house is empty, and a show is not inspected. Both differences
 * are expressed by simply <em>not</em> adding anything: this class inherits the
 * default rule (an operator is required) and does not implement
 * {@link Inspectable}, so the compiler itself stops anyone from trying to
 * inspect a show.</p>
 *
 * @author Xuan Wang
 */
public class Show extends Attraction {

    private final int castSize;

    /**
     * @param id               unique identifier, for example {@code "S1"}
     * @param name             the show's name
     * @param visitorsPerCycle how many visitors are admitted per performance
     * @param castSize         how many performers are on stage
     */
    public Show(String id, String name, int visitorsPerCycle, int castSize) {
        super(id, name, visitorsPerCycle);
        if (castSize < 0) {
            throw new IllegalArgumentException("A cast size cannot be negative.");
        }
        this.castSize = castSize;
    }

    public int getCastSize() {
        return castSize;
    }

    /** {@inheritDoc} */
    @Override
    public String getKind() {
        return "Show";
    }

    /** {@inheritDoc} */
    @Override
    public String toString() {
        return "Show[id=" + getId() + ", name=" + getName() + ", perCycle=" + getVisitorsPerCycle()
                + ", cast=" + castSize + ", waiting=" + getWaitingCount()
                + ", served=" + getHistoryCount() + ", cycles=" + getCyclesRun()
                + ", operator=" + (getOperator() == null ? "none" : getOperator().getName()) + "]";
    }
}
