/**
 * Anything in the park that a staff member can inspect before it is used.
 *
 * <p>Design note: a ride and a toilet have nothing else in common, so they
 * cannot share a superclass. What they <em>can</em> share is a contract: an
 * inspection needs an identity to report on, a way to record the outcome, a
 * current status and the ability to be closed while the inspection is under
 * way. That contract is this interface.</p>
 *
 * <p>Nothing about running an attraction belongs here - a toilet is not an
 * attraction - and everything specific to attractions stays in
 * {@link Attraction}. The shared implementation (the actual boolean and the
 * outcome text) is delegated to one small {@link InspectionRecord} object that
 * both kinds of inspectable item own, so the behaviour is written once.</p>
 *
 * @author Xuan Wang
 */
public interface Inspectable {

    /** Outcome recorded when an item passes its inspection. */
    String PASSED = "PASSED";

    /** Outcome recorded when an item fails its inspection. */
    String FAILED = "FAILED";

    /** @return the identifier this item is known by in the park */
    String getId();

    /** @return the human readable name of this item */
    String getName();

    /** @return the object that actually holds the inspection state */
    InspectionRecord inspectionRecord();

    /** @return true while an inspection is under way and the item is closed */
    default boolean isUnderInspection() {
        return inspectionRecord().isUnderInspection();
    }

    /** Closes the item so it cannot be used while the inspection is under way. */
    default void closeForInspection() {
        inspectionRecord().begin();
    }

    /**
     * @param outcome what the inspection found, for example {@link #PASSED}
     */
    default void recordInspectionResult(String outcome) {
        inspectionRecord().recordOutcome(outcome);
    }

    /** Reopens the item once the inspection has finished. */
    default void reopenAfterInspection() {
        inspectionRecord().end();
    }

    /** @return the outcome of the most recent inspection */
    default String getLastInspectionOutcome() {
        return inspectionRecord().getLastOutcome();
    }

    /** @return how many inspections this item has had */
    default int getInspectionCount() {
        return inspectionRecord().getCount();
    }
}

