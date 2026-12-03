/**
 * State and behaviour that every person in the park has in common.
 *
 * <p>Design note: this class exists so that the two kinds of people the park
 * knows about (staff and visitors) do not duplicate the identifier, name and
 * age fields. It is abstract because the park never creates a "generic
 * person" - only the concrete kinds make sense. All fields are private and are
 * only reachable through getters and validated setters, so no caller can put a
 * person into an invalid state (for example an age of -3, or an identifier
 * containing letters).</p>
 *
 * <p>Identity: two people are the same person when they are of the same kind
 * and carry the same identifier. {@link #equals(Object)} and
 * {@link #hashCode()} express that rule, which is what allows a
 * {@code HashSet} to recognise a repeat visitor later (Part 6).</p>
 *
 * @author Xuan Wang
 */
public abstract class Person {

    /** The identifier is digits only, as required by the brief. */
    private static final String DIGITS_ONLY = "\\d+";

    private final String id;
    private String name;
    private int age;

    /**
     * @param id   identifier made of digits only, e.g. {@code "2001"}
     * @param name the person's name
     * @param age  the person's age in years, must be zero or more
     * @throws IllegalArgumentException if any argument is not acceptable
     */
    protected Person(String id, String name, int age) {
        this.id = requireId(id);
        this.name = requireName(name);
        this.age = requireAge(age);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    /**
     * @param name the new name, cannot be null or blank
     */
    public void setName(String name) {
        this.name = requireName(name);
    }

    /**
     * @param age the new age, cannot be negative
     */
    public void setAge(int age) {
        this.age = requireAge(age);
    }

    /**
     * Validates an identifier: it must be present and consist of digits only.
     *
     * @param id the identifier to check
     * @return the same identifier, so callers can assign and validate in one line
     */
    private static String requireId(String id) {
        if (id == null || !id.matches(DIGITS_ONLY)) {
            throw new IllegalArgumentException("A person's id must be digits only but was: " + id);
        }
        return id;
    }

    private static String requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A person must have a name.");
        }
        return name.trim();
    }

    private static int requireAge(int age) {
        if (age < 0) {
            throw new IllegalArgumentException("A person's age cannot be negative but was: " + age);
        }
        return age;
    }

    /** {@inheritDoc} */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Person that = (Person) other;
        return id.equals(that.id);
    }

    /** {@inheritDoc} */
    @Override
    public int hashCode() {
        return id.hashCode();
    }

    /** {@inheritDoc} */
    @Override
    public String toString() {
        return getClass().getSimpleName() + "[id=" + id + ", name=" + name + ", age=" + age + "]";
    }
}
