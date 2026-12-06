import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * The scripted simulation that exercises the whole theme park system.
 *
 * <p>There is no user interface, so this class stands in for the park's real
 * staff and visitors: it creates the objects and calls the methods whose
 * behaviour needs to be shown. The main method is divided into eight commented
 * sections, one per part of the brief.</p>
 *
 * @author Xuan Wang (25259340)
 */
public class AssignmentTwo {

    /**
     * Runs the whole demonstration.
     *
     * @param args not used
     * @throws InterruptedException if the main thread is interrupted while
     *                              waiting for the concurrent park to finish
     */
    public static void main(String[] args) throws InterruptedException {
        System.out.println("PROG2004 Assessment 2 - theme park attraction and visitor management system");
        System.out.println("Xuan Wang (25259340)");
        System.out.println("Every method that changes something prints what it did, because the console is the only view of the running system.");

        // =====================================================================
        // PART 1 - Modelling the park's people
        // =====================================================================
        System.out.println("\n===== PART 1: MODELLING THE PARK'S PEOPLE =====");

        List<Visitor> visitors = new ArrayList<>();
        visitors.add(new Visitor("2001", "Ava Chen", 28, "Day pass"));
        visitors.add(new Visitor("2002", "Ben Okafor", 19, "Day pass"));
        visitors.add(new Visitor("2003", "Chloe Martin", 34, "Season pass"));
        visitors.add(new Visitor("2004", "Dev Patel", 12, "Child pass"));
        visitors.add(new Visitor("2005", "Ella Novak", 41, "Season pass"));
        visitors.add(new Visitor("2006", "Farid Haddad", 25));

        Staff marco = new Staff("1001", "Marco Ruiz", 34, "Ride operator");
        Staff priya = new Staff("1002", "Priya Nair", 41, "Safety inspector");
        Staff tom = new Staff("1003", "Tom Whitfield", 23, "Show steward");

        System.out.println("Everyone the park knows about:");
        for (Visitor visitor : visitors) {
            System.out.println("  " + visitor);
        }
        System.out.println("  " + marco);
        System.out.println("  " + priya);
        System.out.println("  " + tom);

        System.out.println("Visitors ordered by age, using Visitor's own ordering:");
        List<Visitor> byAge = new ArrayList<>(visitors);
        Collections.sort(byAge);
        for (Visitor visitor : byAge) {
            System.out.println("  " + visitor.getAge() + " - " + visitor.getName());
        }

        System.out.println("The objects refuse invalid data:");
        try {
            new Visitor("20A1", "Broken id", 20);
        } catch (IllegalArgumentException problem) {
            System.out.println("  rejected an id containing letters: " + problem.getMessage());
        }
        try {
            new Visitor("2007", "Negative age", -4);
        } catch (IllegalArgumentException problem) {
            System.out.println("  rejected a negative age: " + problem.getMessage());
        }

        Visitor avaAgain = new Visitor("2001", "Ava Chen", 28, "Day pass");
        System.out.println("  a second object for Ava has the same identity: equals=" + visitors.get(0).equals(avaAgain)
                + ", same hash=" + (visitors.get(0).hashCode() == avaAgain.hashCode()));

        // =====================================================================
        // PART 2 - Modelling the park's attractions
        // =====================================================================
        System.out.println("\n===== PART 2: MODELLING THE PARK'S ATTRACTIONS =====");

        Ride thunder = new Ride("R1", "Thunder Loop", 2, 120);
        Show puppet = new Show("S1", "Puppet Theatre", 30, 6);
        Toilet gateToilet = new Toilet("T1", "Main gate toilet", "beside the main gate");

        System.out.println("Facilities and attractions created:");
        System.out.println("  " + thunder);
        System.out.println("  " + puppet);
        System.out.println("  " + gateToilet);

        thunder.assignOperator(marco);
        puppet.assignOperator(tom);
        System.out.println("Breaking and remaking the link between an attraction and its operator:");
        thunder.removeOperator();
        thunder.assignOperator(marco);

        System.out.println("One inspection method serves a ride and a toilet alike:");
        priya.performInspection(thunder);
        priya.performInspection(gateToilet);
        gateToilet.reportStatus();
        System.out.println("  a show cannot be inspected at all - priya.performInspection(puppet) would not compile,"
                + " because Show is not an Inspectable.");

        // =====================================================================
        // PART 3 - The waiting line
        // =====================================================================
        System.out.println("\n===== PART 3: THE WAITING LINE =====");

        for (int i = 0; i < 5; i++) {
            thunder.addToLine(visitors.get(i));
        }
        thunder.displayWaitingLine();
        thunder.serveNext();
        thunder.displayWaitingLine();

        // =====================================================================
        // PART 4 - The visit history
        // =====================================================================
        System.out.println("\n===== PART 4: THE VISIT HISTORY =====");

        Ride rapids = new Ride("R2", "River Rapids", 3, 110);
        rapids.recordVisit(visitors.get(0));
        rapids.recordVisit(visitors.get(2));
        rapids.recordVisit(visitors.get(0));
        rapids.recordVisit(visitors.get(4));
        rapids.recordVisit(visitors.get(1));

        rapids.displayHistory();
        rapids.hasServed(visitors.get(2));
        rapids.hasServed(visitors.get(5));
        System.out.println("  visits recorded at R2 so far: " + rapids.getHistoryCount());
        rapids.displayHistoryByAge();
        rapids.displayHistoryByNameThenTicket();

        // =====================================================================
        // PART 5 - Operating an attraction
        // =====================================================================
        System.out.println("\n===== PART 5: OPERATING AN ATTRACTION =====");
        System.out.println("Before any cycle: " + thunder);
        System.out.println("Before any cycle: " + puppet);

        System.out.println("A ride with an operator and four people waiting:");
        thunder.runCycle();
        thunder.runCycle();
        System.out.println("A ride with an empty queue:");
        thunder.runCycle();

        System.out.println("A ride that is closed for an inspection:");
        thunder.closeForInspection();
        thunder.addToLine(visitors.get(3));
        thunder.runCycle();
        thunder.reopenAfterInspection();
        System.out.println("After the inspection the same ride runs again:");
        thunder.runCycle();

        System.out.println("A show performs to an empty house:");
        puppet.runCycle();
        System.out.println("A show without an operator refuses to perform:");
        puppet.removeOperator();
        puppet.runCycle();
        puppet.assignOperator(tom);
        for (int i = 1; i < visitors.size(); i++) {
            puppet.addToLine(visitors.get(i));
        }
        puppet.runCycle();

        System.out.println("After the cycles: " + thunder);
        System.out.println("After the cycles: " + puppet);
        thunder.displayWaitingLine();
        thunder.displayHistory();

        // =====================================================================
        // PART 6 - Managing the park
        // =====================================================================
        System.out.println("\n===== PART 6: MANAGING THE PARK =====");

        Park park = new Park("Dream Harbour Park");
        park.registerAttraction(thunder);
        park.registerAttraction(puppet);
        park.registerAttraction(rapids);
        park.registerAttraction(thunder);

        System.out.println("Looking attractions up directly by identifier:");
        park.findAttraction("S1");
        park.findAttraction("R9");

        Staff lena = new Staff("1004", "Lena Fischer", 29, "Ride operator");
        rapids.assignOperator(lena);
        for (int i = 1; i < visitors.size(); i++) {
            rapids.addToLine(visitors.get(i));
        }
        rapids.runCycle();
        rapids.runCycle();

        park.reportSeatsServed();
        System.out.println("The park has recorded " + park.totalVisitsServed()
                + " visits in total, but Ava rode R2 twice, so she is one person and not two:");
        park.countDistinctVisitors();

        // =====================================================================
        // PART 7 - Backing up and restoring the park
        // =====================================================================
        System.out.println("\n===== PART 7: BACKING UP AND RESTORING THE PARK =====");

        Path backup = Path.of("data", "park_data.txt");
        System.out.println("Leaving a few visitors in the lines so the backup has queues worth restoring:");
        thunder.addToLine(visitors.get(0));
        thunder.addToLine(visitors.get(5));
        puppet.addToLine(visitors.get(1));
        rapids.addToLine(visitors.get(2));
        rapids.addToLine(visitors.get(3));
        rapids.addToLine(visitors.get(4));

        Map<String, Integer> waitingBefore = new LinkedHashMap<>();
        Map<String, Integer> historyBefore = new LinkedHashMap<>();
        for (Attraction attraction : park.getAttractions()) {
            waitingBefore.put(attraction.getId(), attraction.getWaitingCount());
            historyBefore.put(attraction.getId(), attraction.getHistoryCount());
        }

        try {
            ParkStorage.save(park, backup);
            System.out.println("  [save] The park was saved to " + backup.toAbsolutePath());
        } catch (IOException problem) {
            System.out.println("  [save] The park could not be saved: " + problem.getMessage());
        }

        Park restored = ParkStorage.load(backup);
        boolean everythingMatches = true;
        for (Attraction attraction : park.getAttractions()) {
            Attraction copy = restored.findAttraction(attraction.getId());
            boolean operatorMatches = attraction.getOperator() == null
                    ? (copy != null && copy.getOperator() == null)
                    : (copy != null && copy.getOperator() != null
                        && copy.getOperator().getId().equals(attraction.getOperator().getId())
                        && copy.getOperator().getName().equals(attraction.getOperator().getName()));
            boolean matches = copy != null
                    && copy.getWaitingCount() == waitingBefore.get(attraction.getId())
                    && copy.getHistoryCount() == historyBefore.get(attraction.getId())
                    && operatorMatches;
            System.out.println("  [check] " + attraction.getId() + " waiting " + waitingBefore.get(attraction.getId())
                    + " -> " + (copy == null ? "missing" : copy.getWaitingCount())
                    + ", history " + historyBefore.get(attraction.getId())
                    + " -> " + (copy == null ? "missing" : copy.getHistoryCount())
                    + ", operator " + (matches ? "restored" : "DIFFERENT"));
            everythingMatches = everythingMatches && matches;
        }
        System.out.println("  [check] Backup and restore agree on every waiting line, history and operator: " + everythingMatches);

        System.out.println("A backup file that does not exist:");
        ParkStorage.load(Path.of("data", "no-such-backup.txt"));

        System.out.println("A backup file with one damaged line:");
        Path damaged = Path.of("data", "damaged-park.txt");
        try {
            Files.writeString(damaged,
                    "PARK|Damaged test park\n"
                            + "ATTRACTION|R7|Ride|Half written ride\n"
                            + "NOT-A-RECORD|something|else\n", StandardCharsets.UTF_8);
            ParkStorage.load(damaged);
        } catch (IOException problem) {
            System.out.println("  [save] The damaged file could not be created: " + problem.getMessage());
        }

        System.out.println("Trying to save onto a folder instead of a file:");
        try {
            ParkStorage.save(park, Path.of("data"));
            System.out.println("  [save] Unexpectedly succeeded.");
        } catch (IOException problem) {
            System.out.println("  [save] Saving onto a folder failed, and the program carried on: "
                    + problem.getClass().getSimpleName() + " (" + problem.getMessage() + ")");
        }

        // =====================================================================
        // PART 8 - Running the park concurrently
        // =====================================================================
        System.out.println("\n===== PART 8: RUNNING THE PARK CONCURRENTLY =====");

        ParkStatistics statistics = park.getStatistics();
        Map<String, Integer> beforeRun = new LinkedHashMap<>();
        for (Attraction attraction : park.getAttractions()) {
            beforeRun.put(attraction.getId(), attraction.getHistoryCount());
        }
        statistics.reset();

        int nextId = 3000;
        for (Attraction attraction : park.getAttractions()) {
            for (int i = 0; i < 6; i++) {
                nextId++;
                attraction.addToLine(new Visitor(Integer.toString(nextId), "Walk-up guest " + nextId,
                        18 + (nextId % 30)));
            }
        }
        System.out.println("Every attraction now has a queue; the park-wide total was reset to "
                + statistics.getTotalSeatsServed() + " so only this run is measured.");

        ExecutorService pool = Executors.newFixedThreadPool(3);
        for (Attraction attraction : park.getAttractions()) {
            pool.submit(() -> {
                for (int cycle = 0; cycle < 4; cycle++) {
                    attraction.runCycle();
                    try {
                        Thread.sleep(25);
                    } catch (InterruptedException stop) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            });
        }
        pool.shutdown();
        if (pool.awaitTermination(20, TimeUnit.SECONDS)) {
            System.out.println("  [threads] Every attraction finished its cycles and the pool shut down cleanly.");
        } else {
            pool.shutdownNow();
            System.out.println("  [threads] The pool did not finish in time and was stopped.");
        }

        int expectedSeats = 0;
        for (Attraction attraction : park.getAttractions()) {
            expectedSeats += attraction.getHistoryCount() - beforeRun.get(attraction.getId());
        }
        int reportedSeats = statistics.getTotalSeatsServed();
        System.out.println("Visitors served during the concurrent run, from the shared counter: " + reportedSeats);
        System.out.println("New history entries recorded by the attractions:                  " + expectedSeats);
        System.out.println(reportedSeats == expectedSeats
                ? "The two agree, so no update to the shared total was lost."
                : "They differ, which would mean the shared total lost an update.");

        park.reportSeatsServed();
        park.countDistinctVisitors();
        System.out.println("\nSimulation complete.");
    }
}

