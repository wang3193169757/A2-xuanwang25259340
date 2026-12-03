/**
 * A park toilet: a facility that is inspected but is not an attraction.
 *
 * <p>Design note: this class is deliberately not part of the attraction
 * hierarchy. A toilet has no waiting line, no operator and runs no cycles, so
 * inheriting from {@link Attraction} would give it behaviour it must not have.
 * What it does need - an identity, an inspection record and the ability to be
 * closed while an inspection is under way - comes from implementing
 * {@link Inspectable}, which is the only thing it shares with a ride.</p>
 *
 * @author Xuan Wang
 */
public class Toilet implements Inspectable {

    private final String id;
    private final String name;
    private final String location;
    private final InspectionRecord inspection = new InspectionRecord();

    /**
     * @param id       unique identifier, for example {@code "T1"}
     * @param name     a name for the facility
     * @param location where in the park it is
     */
    public Toilet(String id, String name, String location) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("A toilet needs an identifier.");
        }
        this.id = id.trim();
        this.name = (name == null || name.isBlank()) ? "Toilet" : name.trim();
        this.location = (location == null || location.isBlank()) ? "unrecorded location" : location.trim();
    }

    /** {@inheritDoc} */
    @Override
    public String getId() {
        return id;
    }

    /** {@inheritDoc} */
    @Override
    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    /** {@inheritDoc} */
    @Override
    public InspectionRecord inspectionRecord() {
        return inspection;
    }

    /**
     * A facility is usable when it is not closed for an inspection. The
     * console output makes that status visible, because a closed toilet would
     * otherwise be an invisible state.
     */
    public void reportStatus() {
        System.out.println("  [facility] " + name + " [" + id + "] at " + location
                + " is " + (isUnderInspection() ? "CLOSED for inspection" : "open")
                + " (inspections: " + getInspectionCount() + ", last outcome: " + getLastInspectionOutcome() + ").");
    }

    /** {@inheritDoc} */
    @Override
    public String toString() {
        return "Toilet[id=" + id + ", name=" + name + ", location=" + location
                + ", closed=" + isUnderInspection() + "]";
    }
}
