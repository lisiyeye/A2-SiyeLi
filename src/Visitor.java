/**
 * A person who comes to the park to enjoy its attractions.
 *
 * <p>A visitor adds the information that belongs to a guest: the kind of ticket
 * that was bought. The class also answers the two questions part 1 of the brief
 * asks about visitors.</p>
 *
 * <ul>
 *   <li><b>Ordering.</b> A visitor is {@link Comparable}: the natural order is by
 *       age, so {@code Collections.sort(visitors)} puts the youngest first without
 *       any extra code at the call site. The ID breaks a tie between visitors of
 *       the same age, which keeps the order total and makes it consistent with
 *       {@link #equals(Object)} - important, because a sorted collection would
 *       otherwise treat two visitors of the same age as duplicates.</li>
 *   <li><b>Identity.</b> {@code equals()} and {@code hashCode()} come from
 *       {@link Person} and compare the ID only, so two objects that describe the
 *       same person are recognised as one visitor. That is what lets a
 *       {@code HashSet} count a visitor who attended three attractions only once
 *       (part 6), and it makes {@code history.contains(visitor)} work (part 4).</li>
 * </ul>
 */
public class Visitor extends Person implements Comparable<Visitor> {

    /** Ticket type used when the caller does not supply one. */
    public static final String DEFAULT_TICKET_TYPE = "Day Pass";

    /** Kind of ticket this visitor holds, for example "Day Pass" or "Annual Pass". */
    private final String ticketType;

    /**
     * Creates a visitor with the ticket type that was bought.
     *
     * @param id         numeric identifier, must be greater than zero
     * @param name       name of the visitor, must not be blank
     * @param age        age in whole years, between {@link Person#MIN_AGE} and {@link Person#MAX_AGE}
     * @param ticketType kind of ticket, must not be blank
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Visitor(int id, String name, int age, String ticketType) {
        super(id, name, age);
        this.ticketType = requireTicketType(ticketType);
    }

    /**
     * Creates a visitor who holds the default day pass.
     *
     * <p>This overload is the "sensible default" asked for in part 1: most
     * visitors buy a day pass, so a caller that does not care about the ticket
     * does not have to repeat it.</p>
     *
     * @param id   numeric identifier, must be greater than zero
     * @param name name of the visitor, must not be blank
     * @param age  age in whole years, between {@link Person#MIN_AGE} and {@link Person#MAX_AGE}
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Visitor(int id, String name, int age) {
        this(id, name, age, DEFAULT_TICKET_TYPE);
    }

    /**
     * Trims and validates the ticket type.
     *
     * @param ticketType kind of ticket bought
     * @return the trimmed ticket type
     * @throws IllegalArgumentException if the ticket type is null or blank
     */
    private static String requireTicketType(String ticketType) {
        if (ticketType == null || ticketType.trim().isEmpty()) {
            throw new IllegalArgumentException("A visitor's ticket type must not be blank.");
        }
        return ticketType.trim();
    }

    /**
     * Returns the kind of ticket this visitor holds.
     *
     * @return the ticket type
     */
    public String getTicketType() {
        return ticketType;
    }

    /**
     * @return "Visitor"
     */
    @Override
    public String getRoleDescription() {
        return "Visitor";
    }

    /**
     * Adds the ticket line to the details printed by {@link Person#toString()}.
     *
     * @return the ticket line, starting with a line separator
     */
    @Override
    protected String describeAdditionalDetails() {
        return "\n" + detailLine("Ticket type", ticketType);
    }

    /**
     * Orders visitors by age, youngest first.
     *
     * <p>The age decides the order and the ID breaks a tie, so two different
     * visitors never compare as equal. Because of that the order agrees with
     * {@link #equals(Object)}: a {@code TreeSet} or a sorted list can hold two
     * visitors who happen to be the same age.</p>
     *
     * @param other visitor to compare with
     * @return a negative number, zero or a positive number when this visitor is
     *         younger than, the same age as, or older than the other one
     * @throws IllegalArgumentException if the other visitor is null
     */
    @Override
    public int compareTo(Visitor other) {
        if (other == null) {
            throw new IllegalArgumentException("A visitor can only be compared with another visitor.");
        }
        int byAge = Integer.compare(getAge(), other.getAge());
        if (byAge != 0) {
            return byAge;
        }
        return Integer.compare(getId(), other.getId());
    }
}
