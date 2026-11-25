import java.io.File;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * The whole park: the collection of attractions that management works with.
 *
 * <p>Part 6 needs four things from this class, and each one is answered by a
 * different kind of collection:</p>
 * <ul>
 *   <li><b>Hold many attractions, find one by its identifier.</b> A
 *       {@link Map} keyed by the identifier gives that in a single step, without
 *       walking a list. A {@code HashMap} would be enough; a
 *       {@code LinkedHashMap} is used so reports still read in the order the
 *       attractions were registered, which makes the console output follow the
 *       story of the demonstration.</li>
 *   <li><b>Report the seats served by each attraction.</b> An attraction already
 *       keeps that in its visit history, so the park only has to ask for the size
 *       of it.</li>
 *   <li><b>Report the distinct visitors of the park.</b> A {@link Set} unites all
 *       the histories and drops duplicates. Whether two entries are duplicates is
 *       decided by {@code Visitor.equals}/{@code hashCode}, which compare the ID,
 *       so a visitor who attended three attractions is counted once. This is
 *       deliberately different from an attraction's history, where the same
 *       visitor may legitimately appear several times.</li>
 *   <li><b>Run every attraction's work at the same time.</b> The park owns the
 *       single {@link ParkTally} that all attractions report to (part 8).</li>
 * </ul>
 *
 * <p>The park is also the natural home for backing the whole thing up: it knows
 * every attraction, and therefore every waiting line and every history that has to
 * be saved. The file work itself is delegated to {@link ParkBackup} so that this
 * class stays about the collection.</p>
 */
public class Park {

    /** Name of the park, used as the tag of every log line this class writes. */
    private final String name;

    /** Attractions by identifier: the one structure that makes a lookup a single step. */
    private final Map<Integer, Attraction> attractions = new LinkedHashMap<>();

    /** The single park-wide total of visitors served (part 8). */
    private final ParkTally tally = new ParkTally();

    /**
     * Creates an empty park.
     *
     * @param name name of the park, must not be blank
     * @throws IllegalArgumentException if the name is null or blank
     */
    public Park(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("A park must have a name.");
        }
        this.name = name.trim();
    }

    /**
     * Returns the name of the park.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the tally that every attraction of this park reports to.
     *
     * @return the park-wide total
     */
    public ParkTally getTally() {
        return tally;
    }

    /**
     * Adds an attraction to the park.
     *
     * <p>The identifier is the key of the map, so a second attraction with an
     * identifier that is already used is rejected: the park could never answer a
     * lookup for that identifier otherwise.</p>
     *
     * @param attraction attraction to register
     * @return true when the attraction was registered
     * @throws IllegalArgumentException if the attraction is null
     */
    public boolean register(Attraction attraction) {
        if (attraction == null) {
            throw new IllegalArgumentException("Only an attraction can be registered; null was given.");
        }
        Attraction existing = attractions.get(attraction.getId());
        if (existing != null) {
            ConsoleLog.warning(name, "cannot register " + attraction.tag() + ": ID " + attraction.getId()
                    + " is already used by " + existing.tag() + ".");
            return false;
        }
        attractions.put(attraction.getId(), attraction);
        // Part 8: from now on every cycle this attraction runs is added to the
        // single park-wide total.
        attraction.attachTally(tally);
        ConsoleLog.success(name, "registered " + attraction.tag() + " ("
                + attraction.getSeatsPerCycle() + " seat(s) per cycle).");
        return true;
    }

    /**
     * Looks an attraction up by its identifier.
     *
     * @param id identifier to look for
     * @return the attraction, or null when no attraction uses that identifier
     */
    public Attraction findById(int id) {
        Attraction found = attractions.get(id);
        if (found == null) {
            ConsoleLog.warning(name, "no attraction with ID " + id + " is registered.");
            return null;
        }
        ConsoleLog.info(name, "found ID " + id + " -> " + found.tag() + ", " + found.historySize()
                + " seat(s) served in " + found.getCyclesRun() + " cycle(s).");
        return found;
    }

    /**
     * Returns every attraction, in the order they were registered. The collection
     * is read-only: the park stays the owner of its map.
     *
     * @return read-only view of the registered attractions
     */
    public Collection<Attraction> getAttractions() {
        return Collections.unmodifiableCollection(attractions.values());
    }

    /**
     * Returns how many attractions the park holds.
     *
     * @return number of registered attractions
     */
    public int size() {
        return attractions.size();
    }

    /**
     * Reports the seats each attraction has served and the park-wide total, so
     * management can see how busy every attraction has been.
     */
    public void reportVisitorCounts() {
        ConsoleLog.info(name, "seats served per attraction (a visitor served twice counts twice):");
        int seats = 0;
        for (Attraction attraction : attractions.values()) {
            System.out.println(ConsoleLog.INDENT + attraction.tag() + " -> " + attraction.historySize()
                    + " seat(s) over " + attraction.getCyclesRun() + " cycle(s), "
                    + attraction.lineSize() + " visitor(s) still waiting");
            seats += attraction.historySize();
        }
        ConsoleLog.info(name, "total seats served across the park: " + seats + ".");
    }

    /**
     * Counts how many different visitors the park has admitted today.
     *
     * <p>Every history is added to a single {@link HashSet}, so a visitor who
     * attended several attractions is stored once. The duplicates are found by
     * {@code Visitor.equals}/{@code hashCode}, which compare the ID.</p>
     *
     * @return number of distinct visitors served across all attractions
     */
    public int countDistinctVisitors() {
        Set<Visitor> distinct = new HashSet<>();
        int seats = 0;
        for (Attraction attraction : attractions.values()) {
            for (Visitor visitor : attraction.getServedVisitors()) {
                distinct.add(visitor);
                seats++;
            }
        }
        ConsoleLog.info(name, "distinct visitors admitted today: " + distinct.size()
                + " (out of " + seats + " seat(s) served).");
        if (distinct.size() < seats) {
            ConsoleLog.info(name, "fewer people than seats, so some visitors attended more than one attraction.");
        }
        return distinct.size();
    }

    /**
     * Saves the whole park to one file. Delegated to {@link ParkBackup}.
     *
     * @param file file to write
     * @return true when the park was saved
     * @throws IllegalArgumentException if the file is null
     */
    public boolean saveToFile(File file) {
        return ParkBackup.save(this, file);
    }

    /**
     * Reads a park back from a file. Delegated to {@link ParkBackup}.
     *
     * @param file file to read
     * @return the restored park, never null
     * @throws IllegalArgumentException if the file is null
     */
    public static Park loadFromFile(File file) {
        return ParkBackup.load(file);
    }

    /**
     * Prints the park and the attractions it holds.
     *
     * @return multi-line description of this park
     */
    @Override
    public String toString() {
        StringBuilder text = new StringBuilder("Park: ").append(name)
                .append(" (").append(attractions.size()).append(" attraction(s))");
        for (Attraction attraction : attractions.values()) {
            text.append("\n  ").append(attraction.tag());
        }
        return text.toString();
    }
}
