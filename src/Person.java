/**
 * Abstract superclass of everybody the park knows about: the staff who operate
 * attractions and the visitors who use them.
 *
 * <p>Everything a person has in common lives here once: the numeric ID, the name,
 * the age, the validation of those three values, the identity rule
 * ({@link #equals(Object)}) and the layout of {@link #toString()}. A concrete
 * subclass only adds the information that belongs to its own role.</p>
 *
 * <p>Design decisions (part 1 of the brief):</p>
 * <ul>
 *   <li><b>Encapsulation.</b> All three fields are {@code private final} and every
 *       argument is validated in the constructor, so an invalid person cannot be
 *       created and an existing one cannot be changed. Access is read-only
 *       through the public getters.</li>
 *   <li><b>Abstraction.</b> The class is {@code abstract}: the park has no
 *       "generic person", only staff and visitors. A subclass must state its role
 *       through {@link #getRoleDescription()} and may add detail lines through
 *       {@link #describeAdditionalDetails()}.</li>
 *   <li><b>Printing.</b> {@link #toString()} is {@code final} and prints every
 *       stored value on its own labelled line, which is what
 *       {@code System.out.println(visitorA)} uses.</li>
 *   <li><b>Identity.</b> Two objects represent the same person when their IDs
 *       match, so {@link #equals(Object)} and {@link #hashCode()} use the ID (and
 *       the exact class, so a staff member is never "equal" to a visitor that
 *       happens to carry the same number). The park relies on this in parts 4
 *       and 6, where collections decide whether they already hold a visitor.</li>
 * </ul>
 */
public abstract class Person {

    /** Youngest age accepted for a person. */
    public static final int MIN_AGE = 0;

    /** Oldest age accepted for a person. */
    public static final int MAX_AGE = 120;

    /** Column layout shared by {@link #toString()} and every detail line. */
    private static final String DETAIL_FORMAT = "%-15s: %s";

    /** Numeric identifier, unique inside the park (digits only, greater than zero). */
    private final int id;

    /** Name shown to the rest of the park. */
    private final String name;

    /** Age in whole years. */
    private final int age;

    /**
     * Creates a person and validates every argument before storing it.
     *
     * @param id   numeric identifier, must be greater than zero
     * @param name name of the person, must not be blank
     * @param age  age in whole years, between {@link #MIN_AGE} and {@link #MAX_AGE}
     * @throws IllegalArgumentException if any argument is invalid
     */
    protected Person(int id, String name, int age) {
        this.id = requirePositiveId(id);
        this.name = requireName(name);
        this.age = requireAge(age);
    }

    /**
     * Checks that the identifier is a positive whole number, which is the only
     * kind of ID the brief allows ("an ID consisting of numbers only").
     *
     * @param id candidate identifier
     * @return the same identifier, so it can be used in an assignment
     * @throws IllegalArgumentException if the identifier is zero or negative
     */
    private static int requirePositiveId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "A person's ID must be a positive whole number (digits only) but was " + id + ".");
        }
        return id;
    }

    /**
     * Trims and validates a person's name.
     *
     * @param name candidate name
     * @return the trimmed name
     * @throws IllegalArgumentException if the name is null or blank
     */
    private static String requireName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("A person's name must not be blank.");
        }
        return name.trim();
    }

    /**
     * Validates the age.
     *
     * @param age candidate age
     * @return the same age, so it can be used in an assignment
     * @throws IllegalArgumentException if the age is outside the accepted range
     */
    private static int requireAge(int age) {
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new IllegalArgumentException(
                    "A person's age must be between " + MIN_AGE + " and " + MAX_AGE + " but was " + age + ".");
        }
        return age;
    }

    /**
     * Returns the numeric identifier of this person.
     *
     * @return the numeric identifier
     */
    public final int getId() {
        return id;
    }

    /**
     * Returns the name of this person.
     *
     * @return the name
     */
    public final String getName() {
        return name;
    }

    /**
     * Returns the age of this person.
     *
     * @return the age in whole years
     */
    public final int getAge() {
        return age;
    }

    /**
     * Every concrete type must say what it is, so a variable declared as
     * {@code Person} can still tell the reader which kind of person it holds.
     *
     * @return short label of the role, for example "Visitor" or "Staff"
     */
    public abstract String getRoleDescription();

    /**
     * Builds the extra detail lines that belong to the concrete role. It is
     * called by {@link #toString()}, so a subclass only writes its own lines.
     *
     * @return zero or more lines, each starting with a line separator
     */
    protected abstract String describeAdditionalDetails();

    /**
     * Short label used at the start of every log line about this person.
     *
     * @return for example "Visitor #2001 Tom"
     */
    public final String tag() {
        return getRoleDescription() + " #" + id + " " + name;
    }

    /**
     * Compact one-line form used inside lists and messages.
     *
     * @return for example "Tom [2001]"
     */
    public String summary() {
        return name + " [" + id + "]";
    }

    /**
     * Prints every stored value: the shared data from this class plus the detail
     * lines contributed by the concrete role.
     *
     * <p>The method is {@code final} on purpose: a subclass must not be able to
     * break the shared layout, it only fills in its own lines through
     * {@link #describeAdditionalDetails()}.</p>
     *
     * @return multi-line description of this person
     */
    @Override
    public final String toString() {
        return detailLine("ID", id)
                + "\n" + detailLine("Name", name)
                + "\n" + detailLine("Age", age)
                + "\n" + detailLine("Role", getRoleDescription())
                + describeAdditionalDetails();
    }

    /**
     * Two people are the same person when their IDs match. The check also
     * requires the exact same class: IDs are unique within the staff and within
     * the visitors, so a staff member can never be the same person as a visitor.
     *
     * @param other object to compare with
     * @return true when the other object is a person of the same class and ID
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || other.getClass() != getClass()) {
            return false;
        }
        return id == ((Person) other).id;
    }

    /**
     * @return hash code derived from the ID, consistent with {@link #equals(Object)}
     */
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    /**
     * Formats one "label : value" line with the shared column layout.
     *
     * @param label short field name
     * @param value value to display
     * @return formatted line without a trailing line separator
     */
    protected static String detailLine(String label, Object value) {
        return String.format(DETAIL_FORMAT, label, value);
    }
}
