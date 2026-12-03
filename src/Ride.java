/**
 * A ride: an attraction that carries its visitors, and the one kind of
 * attraction that must also pass safety inspections.
 *
 * <p>Design note: a ride is the place where "is an attraction" and "can be
 * inspected" meet, so this is the only attraction class that implements
 * {@link Inspectable}. Its rule for running a cycle is the strict one - it
 * needs an operator, it must not be closed for an inspection, and somebody has
 * to be waiting - and that rule is supplied by overriding
 * {@link #availabilityProblem()} rather than by rewriting
 * {@link #runCycle()}.</p>
 *
 * @author Xuan Wang
 */
public class Ride extends Attraction implements Inspectable {

    private final int minimumHeightCm;
    private final InspectionRecord inspection = new InspectionRecord();

    /**
     * @param id              unique identifier, for example {@code "R1"}
     * @param name            the ride's name
     * @param visitorsPerCycle how many visitors one cycle carries
     * @param minimumHeightCm the height a visitor must be to ride
     */
    public Ride(String id, String name, int visitorsPerCycle, int minimumHeightCm) {
        super(id, name, visitorsPerCycle);
        if (minimumHeightCm < 0) {
            throw new IllegalArgumentException("A minimum height cannot be negative.");
        }
        this.minimumHeightCm = minimumHeightCm;
    }

    public int getMinimumHeightCm() {
        return minimumHeightCm;
    }

    /** {@inheritDoc} */
    @Override
    public String getKind() {
        return "Ride";
    }

    /**
     * A ride refuses to run when it has no operator (the inherited rule), when
     * it is closed for an inspection, or when nobody is waiting.
     *
     * @return the reason it cannot run, or null if it can
     */
    @Override
    protected String availabilityProblem() {
        String inherited = super.availabilityProblem();
        if (inherited != null) {
            return inherited;
        }
        if (isUnderInspection()) {
            return "it is closed for a safety inspection";
        }
        if (getWaitingCount() == 0) {
            return "nobody is waiting in its queue";
        }
        return null;
    }

    /** {@inheritDoc} */
    @Override
    public InspectionRecord inspectionRecord() {
        return inspection;
    }

    /** {@inheritDoc} */
    @Override
    public String toString() {
        return "Ride[id=" + getId() + ", name=" + getName() + ", perCycle=" + getVisitorsPerCycle()
                + ", minHeight=" + minimumHeightCm + "cm, waiting=" + getWaitingCount()
                + ", served=" + getHistoryCount() + ", cycles=" + getCyclesRun()
                + ", operator=" + (getOperator() == null ? "none" : getOperator().getName())
                + ", inspections=" + getInspectionCount() + "]";
    }
}
