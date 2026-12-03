import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The park as a whole: the collection of attractions it runs and the totals
 * that are reported across all of them.
 *
 * <p>Design note: attractions are held in a {@link HashMap} keyed by their
 * identifier. Management looks an attraction up by its id, so the structure has
 * to find it in a single step instead of walking a list and comparing ids one
 * by one - that is what a hash map does.</p>
 *
 * <p>The number of distinct visitors is not stored as a count. It is worked out
 * by collecting every visitor in every history into a {@link HashSet}: a set
 * refuses duplicates, and because {@link Visitor} defines equality by
 * identifier, somebody who visited three attractions this morning is still one
 * person. Note the deliberate contrast with an attraction's history, which is a
 * list and may hold the same visitor many times.</p>
 *
 * @author Xuan Wang
 */
public class Park {

    private final Map<String, Attraction> attractions = new HashMap<>();
    private final ParkStatistics statistics = new ParkStatistics();
    private String name;

    /**
     * @param name the name of the park
     */
    public Park(String name) {
        this.name = requireName(name);
    }

    public String getName() {
        return name;
    }

    /**
     * @param name the new park name, cannot be blank
     */
    public void setName(String name) {
        this.name = requireName(name);
    }

    private static String requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A park must have a name.");
        }
        return name.trim();
    }

    /** @return the shared counter every attraction in this park reports seats to */
    public ParkStatistics getStatistics() {
        return statistics;
    }

    /**
     * Adds an attraction to the park.
     *
     * @param attraction the attraction to register
     * @return true if it was added, false if its identifier is already taken
     */
    public boolean registerAttraction(Attraction attraction) {
        if (attraction == null) {
            System.out.println("  [park] There is no attraction to register.");
            return false;
        }
        if (attractions.containsKey(attraction.getId())) {
            System.out.println("  [park] An attraction with the identifier " + attraction.getId()
                    + " is already registered, so it was not added again.");
            return false;
        }
        attractions.put(attraction.getId(), attraction);
        attraction.attachStatistics(statistics);
        System.out.println("  [park] " + attraction.getKind() + " " + attraction.getId() + " ("
                + attraction.getName() + ") is registered with " + name + ".");
        return true;
    }

    /**
     * Looks an attraction up directly from its identifier.
     *
     * @param id the identifier to look for
     * @return the attraction, or null if the park has none with that id
     */
    public Attraction findAttraction(String id) {
        Attraction found = attractions.get(id);
        if (found == null) {
            System.out.println("  [park] Lookup '" + id + "': no attraction in " + name + " has that identifier.");
        } else {
            System.out.println("  [park] Lookup '" + id + "': found " + found.getKind() + " " + found.getName() + ".");
        }
        return found;
    }

    /** @return every attraction in the park, in a stable order for reporting */
    public List<Attraction> getAttractions() {
        List<Attraction> ordered = new ArrayList<>(attractions.values());
        ordered.sort(Comparator.comparing(Attraction::getId));
        return Collections.unmodifiableList(ordered);
    }

    /**
     * Reports how many seats each attraction has served. A visitor who rode
     * three times is three seats, because this counts visits, not people.
     */
    public void reportSeatsServed() {
        System.out.println("  [park] Seats served per attraction:");
        int total = 0;
        for (Attraction attraction : getAttractions()) {
            System.out.println("      " + attraction.getId() + " " + attraction.getName()
                    + " (" + attraction.getKind() + "): " + attraction.getHistoryCount());
            total += attraction.getHistoryCount();
        }
        System.out.println("      total visits served: " + total);
    }

    /**
     * Works out how many different people the park has admitted today.
     *
     * @return the number of distinct visitors across every history
     */
    public int countDistinctVisitors() {
        Set<Visitor> distinct = new HashSet<>();
        for (Attraction attraction : attractions.values()) {
            distinct.addAll(attraction.getHistorySnapshot());
        }
        System.out.println("  [park] " + distinct.size()
                + " distinct visitor(s) have been admitted across all attractions.");
        return distinct.size();
    }

    /** @return the same distinct visitors as a collection, for further use */
    public Set<Visitor> distinctVisitors() {
        Set<Visitor> distinct = new HashSet<>();
        for (Attraction attraction : attractions.values()) {
            distinct.addAll(attraction.getHistorySnapshot());
        }
        return distinct;
    }

    /** @return how many attractions the park manages */
    public int getAttractionCount() {
        return attractions.size();
    }

    /** @return the sum of every attraction's history, used to check the shared total */
    public int totalVisitsServed() {
        int total = 0;
        for (Attraction attraction : attractions.values()) {
            total += attraction.getHistoryCount();
        }
        return total;
    }

    /** @return every attraction whose operator is the given staff member */
    public Collection<Attraction> attractionsOperatedBy(Staff staff) {
        Collection<Attraction> operated = new ArrayList<>();
        for (Attraction attraction : getAttractions()) {
            if (staff.equals(attraction.getOperator())) {
                operated.add(attraction);
            }
        }
        return operated;
    }

    /** {@inheritDoc} */
    @Override
    public String toString() {
        return "Park[name=" + name + ", attractions=" + attractions.size()
                + ", seatsServed=" + statistics.getTotalSeatsServed() + "]";
    }
}
