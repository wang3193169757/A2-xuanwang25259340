import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * The behaviour every attraction in the park shares: an identity, a waiting
 * line, a record of who it has served, an operator and the machinery for
 * running one cycle.
 *
 * <p>Design note: this class is abstract and it does <em>not</em> implement
 * {@link Inspectable}. A show is inspected by nobody, a toilet is inspected but
 * is not an attraction, and a ride is both - so "is an attraction" and "can be
 * inspected" are two separate ideas and only {@link Ride} joins them. Making
 * the shared class inspectable would have forced that ability onto shows that
 * must not have it.</p>
 *
 * <p>{@link #runCycle()} is deliberately {@code final}: the sequence (check
 * that the attraction may run, take visitors from the line, record them, count
 * the cycle) is identical for every kind of attraction, so it is written once
 * here. What differs is only the rule that decides whether the attraction may
 * run, and each subclass supplies that through
 * {@link #availabilityProblem()} - a template method.</p>
 *
 * @author Xuan Wang
 */
public abstract class Attraction {

    private final String id;
    private final String name;
    private final int visitorsPerCycle;

    /**
     * The waiting line is a {@link LinkedList} used as a queue: visitors join
     * at the tail and are served from the head, which is exactly first in,
     * first served. No fixed limit is applied, because visitors decide for
     * themselves whether to join.
     */
    private final LinkedList<Visitor> waitingLine = new LinkedList<>();

    /**
     * The visit history is an {@link ArrayList}: it grows as visitors are
     * served, it keeps the order in which they were served and it allows the
     * same visitor to appear more than once, which is correct here because a
     * visitor may ride the same ride several times in a day.
     */
    private final List<Visitor> history = new ArrayList<>();

    private Staff operator;
    private int cyclesRun;
    private ParkStatistics statistics;

    /**
     * @param id               a unique identifier, for example {@code "R1"}
     * @param name             the name of the attraction
     * @param visitorsPerCycle how many visitors one cycle can take
     */
    protected Attraction(String id, String name, int visitorsPerCycle) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("An attraction needs an identifier.");
        }
        if (visitorsPerCycle < 1) {
            throw new IllegalArgumentException("An attraction must serve at least one visitor per cycle.");
        }
        this.id = id.trim();
        this.name = (name == null || name.isBlank()) ? "Unnamed attraction" : name.trim();
        this.visitorsPerCycle = visitorsPerCycle;
    }

    /** @return the kind of attraction, used in log messages */
    public abstract String getKind();

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getVisitorsPerCycle() {
        return visitorsPerCycle;
    }

    public int getWaitingCount() {
        return waitingLine.size();
    }

    public int getHistoryCount() {
        return history.size();
    }

    public int getCyclesRun() {
        return cyclesRun;
    }

    public Staff getOperator() {
        return operator;
    }

    /**
     * Links this attraction to the park-wide counter it reports seats to. Called
     * by {@link Park} when the attraction is registered.
     *
     * @param statistics the shared counter, may be null for a standalone attraction
     */
    void attachStatistics(ParkStatistics statistics) {
        this.statistics = statistics;
    }

    // ------------------------------------------------------------------
    // Part 2: operating staff
    // ------------------------------------------------------------------

    /**
     * Assigns a staff member to run this attraction, replacing whoever was
     * there before.
     *
     * @param staff the new operator
     */
    public void assignOperator(Staff staff) {
        if (staff == null) {
            System.out.println("  [staff] " + id + ": no staff member was supplied, so nobody was assigned.");
            return;
        }
        if (staff.equals(operator)) {
            System.out.println("  [staff] " + staff.getName() + " already operates " + id + "; nothing changed.");
            return;
        }
        if (operator == null) {
            operator = staff;
            System.out.println("  [staff] " + staff.getName() + " (" + staff.getRole() + ") starts operating " + id + ".");
        } else {
            System.out.println("  [staff] " + staff.getName() + " (" + staff.getRole() + ") takes over " + id
                    + " from " + operator.getName() + ".");
            operator = staff;
        }
    }

    /**
     * Removes the current operator, leaving the attraction unstaffed.
     *
     * @return the staff member who was removed, or null if there was none
     */
    public Staff removeOperator() {
        if (operator == null) {
            System.out.println("  [staff] " + id + " has no operator to remove.");
            return null;
        }
        Staff removed = operator;
        operator = null;
        System.out.println("  [staff] " + removed.getName() + " no longer operates " + id + ".");
        return removed;
    }

    // ------------------------------------------------------------------
    // Part 3: the waiting line
    // ------------------------------------------------------------------

    /**
     * Adds a visitor to the end of the line.
     *
     * @param visitor the visitor joining the queue
     * @return true if the visitor joined
     */
    public boolean addToLine(Visitor visitor) {
        if (visitor == null) {
            System.out.println("  [line] " + id + " cannot add an empty visitor.");
            return false;
        }
        waitingLine.addLast(visitor);
        System.out.println("  [line] " + visitor.getName() + " joins the line at " + id
                + " and is now at position " + waitingLine.size() + " (" + waitingLine.size() + " waiting).");
        return true;
    }

    /**
     * Removes and returns the visitor who has waited longest.
     *
     * @return the next visitor, or null if nobody is waiting
     */
    public Visitor serveNext() {
        if (waitingLine.isEmpty()) {
            System.out.println("  [line] " + id + " has nobody waiting, so there is no next visitor to serve.");
            return null;
        }
        Visitor next = waitingLine.removeFirst();
        System.out.println("  [line] " + next.getName() + " leaves the front of the line at " + id
                + " (" + waitingLine.size() + " still waiting).");
        return next;
    }

    /** Prints the waiting visitors in the order they are waiting. */
    public void displayWaitingLine() {
        if (waitingLine.isEmpty()) {
            System.out.println("  [line] " + id + " queue: empty.");
            return;
        }
        StringBuilder text = new StringBuilder("  [line] " + id + " queue (" + waitingLine.size() + " waiting): ");
        int position = 1;
        for (Visitor visitor : waitingLine) {
            text.append(position++).append(". ").append(visitor.getName())
                .append(" (#").append(visitor.getId()).append(")  ");
        }
        System.out.println(text.toString().trim());
    }

    // ------------------------------------------------------------------
    // Part 4: the visit history
    // ------------------------------------------------------------------

    /**
     * Records that a visitor has just been served, which is what makes the
     * park-wide seat counter go up. Any number of visits can be recorded for
     * the same visitor, because the history is a list rather than a set.
     *
     * @param visitor the visitor who was served
     */
    public void recordVisit(Visitor visitor) {
        if (visitor == null) {
            System.out.println("  [history] " + id + " cannot record an empty visitor.");
            return;
        }
        history.add(visitor);
        if (statistics != null) {
            statistics.addSeatsServed(1);
        }
        System.out.println("  [history] " + id + " records " + visitor.getName()
                + " as served (" + history.size() + " visits recorded).");
    }

    /**
     * @param visitor the visitor to look for
     * @return true if this visitor already appears in the history
     */
    public boolean hasServed(Visitor visitor) {
        boolean found = history.contains(visitor);
        System.out.println("  [history] " + id + (found ? " has" : " has not") + " served "
                + (visitor == null ? "nobody" : visitor.getName()) + " before.");
        return found;
    }

    /** Prints the history in the order the visitors were served. */
    public void displayHistory() {
        if (history.isEmpty()) {
            System.out.println("  [history] " + id + " has served nobody yet.");
            return;
        }
        System.out.println("  [history] " + id + " order served (" + history.size() + " visits):");
        for (Visitor visitor : history) {
            System.out.println("      - " + visitor);
        }
    }

    /** Prints the history ordered by age, youngest first. */
    public void displayHistoryByAge() {
        List<Visitor> ordered = new ArrayList<>(history);
        Collections.sort(ordered);
        System.out.println("  [history] " + id + " ordered by age, youngest first:");
        printOrdered(ordered);
    }

    /** Prints the history ordered by name and then ticket type. */
    public void displayHistoryByNameThenTicket() {
        List<Visitor> ordered = new ArrayList<>(history);
        ordered.sort(Visitor.BY_NAME_THEN_TICKET);
        System.out.println("  [history] " + id + " ordered by name, then ticket type:");
        printOrdered(ordered);
    }

    private void printOrdered(List<Visitor> ordered) {
        if (ordered.isEmpty()) {
            System.out.println("      (nobody has been served yet)");
            return;
        }
        for (Visitor visitor : ordered) {
            System.out.println("      - " + visitor);
        }
    }

    /** @return a copy of the history, safe for the caller to keep */
    public List<Visitor> getHistorySnapshot() {
        return Collections.unmodifiableList(new ArrayList<>(history));
    }

    /** @return a copy of the waiting line, in waiting order */
    public List<Visitor> getWaitingSnapshot() {
        return Collections.unmodifiableList(new ArrayList<>(waitingLine));
    }

    // ------------------------------------------------------------------
    // Part 5: running one cycle
    // ------------------------------------------------------------------

    /**
     * Runs a single cycle using the rule the concrete kind of attraction
     * supplies. Shared here: the check-then-serve-then-record-then-count
     * sequence. Supplied by the subclass: what counts as "may run".
     */
    public final void runCycle() {
        System.out.println("  [cycle] " + getKind() + " " + id + " (" + name + ") checks whether it may run.");
        String problem = availabilityProblem();
        if (problem != null) {
            System.out.println("  [cycle] " + id + " refuses to run: " + problem + ".");
            return;
        }
        List<Visitor> served = takeVisitorsForCycle();
        for (Visitor visitor : served) {
            recordVisit(visitor);
        }
        cyclesRun++;
        if (served.isEmpty()) {
            System.out.println("  [cycle] " + id + " ran cycle " + cyclesRun
                    + " to an empty house: nobody was served, but the performance still counts as a cycle.");
        } else {
            System.out.println("  [cycle] " + id + " completed cycle " + cyclesRun + " serving "
                    + served.size() + " visitor(s): " + describeVisitors(served) + ".");
        }
    }

    /**
     * The rule that decides whether this attraction may run a cycle. The
     * default is that an attraction cannot run without an operator; a ride
     * adds its own extra conditions on top.
     *
     * @return a description of the problem, or null when the cycle may run
     */
    protected String availabilityProblem() {
        if (operator == null) {
            return "no staff member is operating it";
        }
        return null;
    }

    /**
     * Takes up to {@link #getVisitorsPerCycle()} visitors from the front of the
     * line. The number is stored on the attraction itself, so a ride that takes
     * two people and a show that seats thirty behave the same way here.
     *
     * @return the visitors who will be served by this cycle
     */
    protected List<Visitor> takeVisitorsForCycle() {
        List<Visitor> taken = new ArrayList<>();
        while (taken.size() < visitorsPerCycle && !waitingLine.isEmpty()) {
            taken.add(waitingLine.removeFirst());
        }
        return taken;
    }

    private static String describeVisitors(List<Visitor> visitors) {
        StringBuilder text = new StringBuilder();
        for (Visitor visitor : visitors) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append(visitor.getName());
        }
        return text.toString();
    }

    // ------------------------------------------------------------------
    // Support for Part 7: restoring a saved park
    // ------------------------------------------------------------------

    /**
     * Puts a visitor back into the waiting line without printing a message.
     * Used only when a saved park is being restored.
     *
     * @param visitor the visitor to restore
     */
    void restoreWaitingVisitor(Visitor visitor) {
        waitingLine.addLast(visitor);
    }

    /**
     * Puts a visitor back into the history without printing a message. Used
     * only when a saved park is being restored.
     *
     * @param visitor the visitor to restore
     */
    void restoreHistoryVisitor(Visitor visitor) {
        history.add(visitor);
    }

    /**
     * Restores the cycle count of a saved attraction.
     *
     * @param cycles the number of cycles it had run before the restart
     */
    void restoreCycleCount(int cycles) {
        this.cyclesRun = Math.max(0, cycles);
    }

    /**
     * Puts a saved operator back in place without printing a message, because
     * the restore as a whole reports what it did once it has finished.
     *
     * @param staff the operator read from the backup
     */
    void restoreOperator(Staff staff) {
        this.operator = staff;
    }

    /** {@inheritDoc} */
    @Override
    public String toString() {
        return getKind() + "[id=" + id + ", name=" + name + ", perCycle=" + visitorsPerCycle
                + ", waiting=" + waitingLine.size() + ", served=" + history.size()
                + ", cycles=" + cyclesRun + ", operator=" + (operator == null ? "none" : operator.getName()) + "]";
    }
}
