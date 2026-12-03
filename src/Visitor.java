import java.util.Comparator;

/**
 * A person who comes to the park to enjoy its attractions.
 *
 * <p>Design note: a visitor adds the one thing that only visitors have - a
 * ticket type - and it implements {@link Comparable} so that visitors can be
 * ordered by age directly, without the caller knowing how that order is
 * worked out. A second, independent order (name, then ticket type) is offered
 * as a reusable {@link Comparator} constant, because a class can only have one
 * natural ordering but any number of external ones.</p>
 *
 * <p>A no-ticket constructor overload is provided so a caller who does not
 * know the ticket type can still create a visitor; the default is a day pass.
 * This keeps object creation convenient without allowing an invalid object:
 * the id, name and age are still validated by {@link Person}.</p>
 *
 * @author Xuan Wang
 */
public class Visitor extends Person implements Comparable<Visitor> {

    /** Default ticket used when the caller does not supply one. */
    public static final String DEFAULT_TICKET = "Day pass";

    /**
     * A second way of ordering visitors: by name, and where two visitors share
     * a name the ticket type decides. It is deliberately independent of age so
     * that the two orderings used in Part 4 are genuinely different.
     */
    public static final Comparator<Visitor> BY_NAME_THEN_TICKET =
            Comparator.comparing(Visitor::getName, String.CASE_INSENSITIVE_ORDER)
                      .thenComparing(Visitor::getTicketType, String.CASE_INSENSITIVE_ORDER)
                      .thenComparing(Visitor::getId);

    private String ticketType;

    /**
     * Creates a visitor with the default ticket type.
     *
     * @param id   digits-only identifier
     * @param name the visitor's name
     * @param age  the visitor's age
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, DEFAULT_TICKET);
    }

    /**
     * @param id         digits-only identifier
     * @param name       the visitor's name
     * @param age        the visitor's age
     * @param ticketType the kind of ticket the visitor holds
     */
    public Visitor(String id, String name, int age, String ticketType) {
        super(id, name, age);
        this.ticketType = requireTicket(ticketType);
    }

    public String getTicketType() {
        return ticketType;
    }

    /**
     * @param ticketType the new ticket type, cannot be blank
     */
    public void setTicketType(String ticketType) {
        this.ticketType = requireTicket(ticketType);
    }

    private static String requireTicket(String ticketType) {
        if (ticketType == null || ticketType.isBlank()) {
            throw new IllegalArgumentException("A ticket type cannot be blank.");
        }
        return ticketType.trim();
    }

    /**
     * Orders visitors by age, youngest first. Where two visitors are the same
     * age the identifier decides, so the order is always the same for the same
     * data.
     *
     * @param other the visitor to compare against
     * @return a negative number, zero or a positive number
     */
    @Override
    public int compareTo(Visitor other) {
        int byAge = Integer.compare(getAge(), other.getAge());
        if (byAge != 0) {
            return byAge;
        }
        return getId().compareTo(other.getId());
    }

    /** {@inheritDoc} */
    @Override
    public String toString() {
        return "Visitor[id=" + getId() + ", name=" + getName() + ", age=" + getAge()
                + ", ticket=" + ticketType + "]";
    }
}
