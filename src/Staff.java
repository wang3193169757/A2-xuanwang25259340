/**
 * A person employed by the park to operate its attractions and inspect what
 * needs inspecting.
 *
 * <p>Design note: a staff member adds a role, and - importantly - the ability
 * to inspect. {@link #performInspection(Inspectable)} accepts the
 * {@link Inspectable} interface rather than a concrete class, so the same
 * method works for a ride today and, as the park grows, for a car park or a
 * first aid station, without changing this class at all.</p>
 *
 * @author Xuan Wang
 */
public class Staff extends Person {

    private String role;

    /**
     * @param id   digits-only identifier
     * @param name the staff member's name
     * @param age  the staff member's age
     * @param role what the staff member does, for example {@code "Ride operator"}
     */
    public Staff(String id, String name, int age, String role) {
        super(id, name, age);
        this.role = requireRole(role);
    }

    public String getRole() {
        return role;
    }

    /**
     * @param role the new role, cannot be blank
     */
    public void setRole(String role) {
        this.role = requireRole(role);
    }

    private static String requireRole(String role) {
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("A staff member must have a role.");
        }
        return role.trim();
    }

    /**
     * Inspects an item and records a pass. Convenience overload of
     * {@link #performInspection(Inspectable, String)}.
     *
     * @param target the item to inspect
     */
    public void performInspection(Inspectable target) {
        performInspection(target, Inspectable.PASSED);
    }

    /**
     * Inspects an item: closes it, records the outcome and reopens it. The
     * item cannot be used while the inspection is under way because the
     * attraction checks {@link Inspectable#isUnderInspection()} before it runs
     * a cycle.
     *
     * @param target  the item to inspect
     * @param outcome the result to record, for example {@link Inspectable#PASSED}
     */
    public void performInspection(Inspectable target, String outcome) {
        if (target == null) {
            System.out.println("  [inspect] " + getName() + " has nothing to inspect.");
            return;
        }
        System.out.println("  [inspect] " + getName() + " (" + role + ") starts inspecting "
                + target.getName() + " [" + target.getId() + "].");
        target.closeForInspection();
        System.out.println("  [inspect] " + target.getName() + " is closed while the inspection is under way (closed="
                + target.isUnderInspection() + ").");
        target.recordInspectionResult(outcome);
        System.out.println("  [inspect] " + getName() + " records the result for " + target.getName() + ": " + outcome + ".");
        target.reopenAfterInspection();
        System.out.println("  [inspect] " + target.getName() + " is reopened (closed=" + target.isUnderInspection()
                + "), last outcome: " + target.getLastInspectionOutcome() + ".");
    }

    /** {@inheritDoc} */
    @Override
    public String toString() {
        return "Staff[id=" + getId() + ", name=" + getName() + ", age=" + getAge() + ", role=" + role + "]";
    }
}
