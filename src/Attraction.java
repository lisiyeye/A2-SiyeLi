import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Abstract superclass of everything in the park that serves visitors in cycles: a
 * ride and a show.
 *
 * <p>Parts 3 to 5 of the brief describe machinery that is identical for both
 * kinds of attraction, so it is written once here:</p>
 * <ul>
 *   <li>an identifier, a name and the number of visitors served per cycle;</li>
 *   <li>the waiting line ({@link #joinLine(Visitor)}, {@link #serveNextVisitor()},
 *       {@link #showWaitingLine()});</li>
 *   <li>the visit history ({@link #recordInHistory(Visitor)},
 *       {@link #historyContains(Visitor)}, {@link #showHistoryByAge()},
 *       {@link #showHistoryByNameThenId()});</li>
 *   <li>the link to the member of staff who operates it;</li>
 *   <li>the cycle counter and the rule that a cycle needs an operator.</li>
 * </ul>
 *
 * <p>What differs is only the rule for running a cycle, and that is why the class
 * is abstract. {@link #runCycle()} is {@code final}: the order of the steps
 * (check the rule, take a batch, count the cycle, report it) is the same for
 * every attraction, and the subclass supplies just its own rule through
 * {@link #reasonCycleMayNotRun()} plus the wording of what it did through
 * {@link #getCycleAction()}. This is the template method pattern: the shared
 * algorithm lives in one place, the decision that varies is pushed down to the
 * subtype. Nobody can create a "generic attraction" either, because the class
 * cannot be instantiated.</p>
 *
 * <p>The identifier is an {@code int} that lives in this class, so ride 101 and
 * show 101 cannot both exist: the park's identifier space is shared by every kind
 * of attraction, which is what lets part 6 look an attraction up by its ID
 * without caring which kind it is.</p>
 *
 * <p>Collections:</p>
 * <ul>
 *   <li>the waiting line is a {@link Queue} implemented by {@code LinkedList}:
 *       visitors are served in arrival order, and adding at the tail and removing
 *       at the head are both constant time. An {@code ArrayList} would shift every
 *       element on each removal, and a priority queue would reorder the line,
 *       which the brief forbids.</li>
 *   <li>the visit history is an {@link ArrayList}: it grows without a limit, it
 *       keeps the order in which visitors were served, the same visitor may
 *       legitimately appear several times (one entry per seat, not per person),
 *       and a copy of it can be sorted in two different ways.</li>
 * </ul>
 */
public abstract class Attraction {

    /** Column layout used by {@link #toString()}. */
    private static final String DETAIL_FORMAT = "%-15s: %s";

    /**
     * Second ordering for the history, independent of age: the name first and the
     * identifier deciding between visitors who share a name.
     *
     * <p>A class can only implement {@link Comparable} once, and {@link Visitor}
     * already uses its one natural ordering for age, so the second order is
     * expressed as a separate {@link Comparator} instead of a second
     * {@code compareTo}.</p>
     */
    private static final Comparator<Visitor> NAME_THEN_ID = new Comparator<Visitor>() {
        @Override
        public int compare(Visitor first, Visitor second) {
            int byName = first.getName().compareToIgnoreCase(second.getName());
            if (byName != 0) {
                return byName;
            }
            return Integer.compare(first.getId(), second.getId());
        }
    };

    /** Numeric identifier, unique across every kind of attraction in the park. */
    private final int id;

    /** Name of the attraction, for example "Cyclone Coaster". */
    private final String name;

    /** How many visitors one cycle serves. */
    private final int seatsPerCycle;

    /** Visitors waiting for this attraction, first in is first served. */
    private final Queue<Visitor> waitingLine = new LinkedList<>();

    /** Visitors already served, one entry per seat (a visitor may appear twice). */
    private final List<Visitor> visitHistory = new ArrayList<>();

    /** Member of staff who operates this attraction, or null when nobody does. */
    private Staff operator;

    /** Number of cycles this attraction has run today. */
    private int cyclesRun;

    /** Park-wide tally this attraction reports to; null when it is not in a park. */
    private ParkTally tally;

    /**
     * Creates an attraction and validates everything it needs.
     *
     * @param id            numeric identifier, must be greater than zero
     * @param name          name of the attraction, must not be blank
     * @param seatsPerCycle visitors served per cycle, must be greater than zero
     * @throws IllegalArgumentException if any argument is invalid
     */
    protected Attraction(int id, String name, int seatsPerCycle) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "An attraction ID must be a positive whole number (digits only) but was " + id + ".");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("An attraction name must not be blank.");
        }
        if (seatsPerCycle <= 0) {
            throw new IllegalArgumentException(
                    "An attraction must serve at least one visitor per cycle but the seats were " + seatsPerCycle + ".");
        }
        this.id = id;
        this.name = name.trim();
        this.seatsPerCycle = seatsPerCycle;
    }

    /**
     * Returns the identifier, unique across every kind of attraction.
     *
     * @return the identifier
     */
    public final int getId() {
        return id;
    }

    /**
     * Returns the name of the attraction.
     *
     * @return the name
     */
    public final String getName() {
        return name;
    }

    /**
     * Returns how many visitors one cycle serves.
     *
     * @return visitors served per cycle
     */
    public final int getSeatsPerCycle() {
        return seatsPerCycle;
    }

    /**
     * Returns how many cycles this attraction has run today.
     *
     * @return the cycle counter
     */
    public final int getCyclesRun() {
        return cyclesRun;
    }

    /**
     * Every concrete kind of attraction must say what it is, so a variable
     * declared as {@code Attraction} can still tell the reader which kind it holds.
     *
     * @return "Ride" or "Show"
     */
    public abstract String getKind();

    /**
     * The verb used in the cycle report, for example "dispatched" for a ride.
     *
     * @return what this kind of attraction does with the visitors of a cycle
     */
    protected abstract String getCycleAction();

    /**
     * The rule that decides whether this kind of attraction may run a cycle right
     * now. This is the one decision the shared {@link #runCycle()} leaves to the
     * subtype.
     *
     * @return null when a cycle may run, otherwise a short reason why it may not
     */
    protected abstract String reasonCycleMayNotRun();

    /**
     * Checks the part of the rule that every attraction shares: a cycle needs an
     * operator.
     *
     * @return null when an operator is assigned, otherwise the reason
     */
    protected final String checkOperator() {
        if (operator == null) {
            return "no operator is assigned";
        }
        return null;
    }

    /**
     * Checks that somebody is waiting, which only the ride's rule uses.
     *
     * @return null when at least one visitor is waiting, otherwise the reason
     */
    protected final String checkSomebodyWaiting() {
        if (waitingLine.isEmpty()) {
            return "nobody is waiting";
        }
        return null;
    }

    /**
     * Hook that lets a kind of attraction add its own reason to turn a visitor
     * away. A ride overrides it while it is closed for inspection; a show has no
     * reason to refuse, so the base version allows everybody in.
     *
     * @return null when a visitor may join the line, otherwise the reason why not
     */
    protected String reasonVisitorCannotJoin() {
        return null;
    }

    /**
     * Short label used at the start of every log line about this attraction.
     *
     * @return for example "Ride #101 Cyclone Coaster"
     */
    public final String tag() {
        return getKind() + " #" + id + " " + name;
    }

    /* ------------------------------------------------------------------ */
    /* Part 2 - the member of staff who operates the attraction            */
    /* ------------------------------------------------------------------ */

    /**
     * Returns the member of staff who operates this attraction.
     *
     * @return the operator, or null when nobody is assigned
     */
    public final Staff getOperator() {
        return operator;
    }

    /**
     * Tells whether an operator is assigned.
     *
     * @return true when this attraction has an operator
     */
    public final boolean hasOperator() {
        return operator != null;
    }

    /**
     * Assigns the member of staff who operates this attraction, replacing any
     * previous operator.
     *
     * @param staff member of staff who will operate the attraction
     * @throws IllegalArgumentException if the staff member is null
     */
    public final void assignOperator(Staff staff) {
        if (staff == null) {
            throw new IllegalArgumentException("An attraction needs a member of staff; null was given.");
        }
        if (operator != null && operator.equals(staff)) {
            ConsoleLog.warning(tag(), "is already operated by " + staff.summary() + ".");
            return;
        }
        Staff previous = operator;
        operator = staff;
        if (previous == null) {
            ConsoleLog.success(tag(), "operator assigned: " + staff.summary() + " (" + staff.getJobTitle() + ").");
        } else {
            ConsoleLog.success(tag(), "operator replaced: " + previous.summary() + " -> " + staff.summary() + ".");
        }
    }

    /**
     * Removes the operator, so the attraction can no longer run a cycle.
     */
    public final void removeOperator() {
        if (operator == null) {
            ConsoleLog.warning(tag(), "has no operator to remove.");
            return;
        }
        Staff previous = operator;
        operator = null;
        ConsoleLog.success(tag(), "operator removed: " + previous.summary() + ".");
    }

    /* ------------------------------------------------------------------ */
    /* Part 3 - the waiting line                                           */
    /* ------------------------------------------------------------------ */

    /**
     * Puts a visitor at the back of the waiting line.
     *
     * @param visitor visitor who joins the line
     * @throws IllegalArgumentException if the visitor is null
     */
    public void joinLine(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("Only a visitor can join a waiting line; null was given.");
        }
        String refusal = reasonVisitorCannotJoin();
        if (refusal != null) {
            ConsoleLog.refused(tag(), visitor.summary() + " cannot join the line - " + refusal + ".");
            return;
        }
        waitingLine.offer(visitor);
        ConsoleLog.info(tag(), visitor.summary() + " joined the line (position " + waitingLine.size() + ").");
    }

    /**
     * Removes and returns the visitor who has been waiting longest.
     *
     * <p>This is the single step used to show the line in part 3. A whole cycle
     * (part 5) takes a batch of the front visitors instead, and records them in
     * the history as it does so.</p>
     *
     * @return the visitor at the front of the line, or null when nobody is waiting
     */
    public Visitor serveNextVisitor() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            ConsoleLog.warning(tag(), "cannot serve the next visitor: nobody is waiting.");
            return null;
        }
        ConsoleLog.info(tag(), "served next: " + next.summary() + " left the line ("
                + waitingLine.size() + " still waiting).");
        return next;
    }

    /**
     * Prints every waiting visitor in the order they will be served.
     */
    public final void showWaitingLine() {
        if (waitingLine.isEmpty()) {
            ConsoleLog.info(tag(), "the waiting line is empty.");
            return;
        }
        ConsoleLog.info(tag(), "waiting line, first in first served (" + waitingLine.size() + " visitor(s)):");
        printNumbered(waitingLine);
    }

    /**
     * Returns how many visitors are waiting.
     *
     * @return the size of the waiting line
     */
    public final int lineSize() {
        return waitingLine.size();
    }

    /**
     * Tells whether nobody is waiting.
     *
     * @return true when the waiting line is empty
     */
    public final boolean isWaitingLineEmpty() {
        return waitingLine.isEmpty();
    }

    /**
     * Returns a read-only copy of the waiting line, in serving order.
     *
     * @return snapshot of the waiting visitors
     */
    public final List<Visitor> getWaitingVisitors() {
        return Collections.unmodifiableList(new ArrayList<>(waitingLine));
    }

    /* ------------------------------------------------------------------ */
    /* Part 4 - the visit history                                          */
    /* ------------------------------------------------------------------ */

    /**
     * Records that this attraction served a visitor.
     *
     * <p>The same visitor may be recorded more than once: the history is a list of
     * seats served, not of people, so a visitor who rides three times appears
     * three times. Part 6 counts those seats, and separately counts the distinct
     * people behind them.</p>
     *
     * @param visitor visitor who was served
     * @throws IllegalArgumentException if the visitor is null
     */
    public void recordInHistory(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("Only a visitor can be recorded in a visit history; null was given.");
        }
        visitHistory.add(visitor);
        ConsoleLog.info(tag(), "history recorded " + visitor.summary() + " (history now holds "
                + visitHistory.size() + " seat(s)).");
    }

    /**
     * Tells whether a particular visitor already appears in the history.
     *
     * <p>The list asks {@code Visitor.equals} whether it holds the visitor, and
     * that compares the ID, so a different object describing the same person is
     * still found.</p>
     *
     * @param visitor visitor to look for
     * @return true when the history contains that visitor
     */
    public boolean historyContains(Visitor visitor) {
        boolean found = visitor != null && visitHistory.contains(visitor);
        String who = visitor == null ? "null" : visitor.summary();
        ConsoleLog.info(tag(), "does the history contain " + who + "? " + (found ? "yes" : "no"));
        return found;
    }

    /**
     * Returns how many seats the history holds, counting a visitor who was served
     * several times several times.
     *
     * @return the number of entries in the history
     */
    public final int historySize() {
        return visitHistory.size();
    }

    /**
     * Prints how many seats this attraction has served so far.
     */
    public final void reportHistorySize() {
        ConsoleLog.info(tag(), "visit history holds " + visitHistory.size() + " seat(s) served today.");
    }

    /**
     * Returns a read-only copy of the visit history, in the order visitors were
     * served.
     *
     * @return snapshot of the served visitors
     */
    public final List<Visitor> getServedVisitors() {
        return Collections.unmodifiableList(new ArrayList<>(visitHistory));
    }

    /**
     * Prints the history in the order the visitors were served.
     */
    public final void showHistory() {
        ConsoleLog.info(tag(), "visit history in the order visitors were served ("
                + visitHistory.size() + " seat(s)):");
        printNumbered(visitHistory);
    }

    /**
     * Prints the history ordered by the visitors' age.
     *
     * <p>The list is sorted, not the stored history, so the history keeps the
     * order in which visitors were actually served. {@code Collections.sort} uses
     * {@code Visitor.compareTo}, the natural ordering implemented in part 1.</p>
     */
    public final void showHistoryByAge() {
        List<Visitor> byAge = new ArrayList<>(visitHistory);
        Collections.sort(byAge);
        ConsoleLog.info(tag(), "visit history ordered by visitor age (Comparable):");
        printNumbered(byAge);
    }

    /**
     * Prints the history ordered by the visitors' name, with the identifier
     * deciding between visitors who share a name.
     *
     * <p>A second, completely independent order: it cannot be expressed with
     * {@code Visitor.compareTo}, so it is supplied as a {@link Comparator}.</p>
     */
    public final void showHistoryByNameThenId() {
        List<Visitor> byName = new ArrayList<>(visitHistory);
        Collections.sort(byName, NAME_THEN_ID);
        ConsoleLog.info(tag(), "visit history ordered by name then ID (Comparator):");
        printNumbered(byName);
    }

    /* ------------------------------------------------------------------ */
    /* Part 5 - operating the attraction                                   */
    /* ------------------------------------------------------------------ */

    /**
     * Runs one cycle, if the rule of this kind of attraction allows it.
     *
     * <p>The sequence is fixed here for every attraction: ask the subtype whether a
     * cycle may run, take the next batch out of the line, put those visitors into
     * the history, count the cycle and report it. Only
     * {@link #reasonCycleMayNotRun()} differs between a ride and a show.</p>
     *
     * @return true when a cycle ran, false when it was refused
     */
    public final boolean runCycle() {
        String refusal = reasonCycleMayNotRun();
        if (refusal != null) {
            ConsoleLog.refused(tag(), "cycle " + (cyclesRun + 1) + " not run - " + refusal + ".");
            return false;
        }
        List<Visitor> served = takeNextBatch();
        cyclesRun++;
        StringBuilder message = new StringBuilder("cycle ").append(cyclesRun)
                .append(" completed - ").append(getKind()).append(' ').append(getCycleAction())
                .append(' ').append(served.size()).append(" visitor(s)");
        if (served.isEmpty()) {
            message.append(": the house was empty and the cycle still counts.");
        } else {
            message.append(": ").append(names(served)).append('.');
        }
        ConsoleLog.info(tag(), message.toString());
        if (tally != null) {
            // Part 8: every attraction reports what it served to the park-wide
            // total. ParkTally is the only shared, mutable state in the system.
            tally.recordServed(served.size());
        }
        return true;
    }

    /**
     * Moves up to {@code seatsPerCycle} visitors from the front of the line into
     * the history.
     *
     * @return the visitors that were served, in serving order
     */
    private List<Visitor> takeNextBatch() {
        List<Visitor> served = new ArrayList<>();
        while (served.size() < seatsPerCycle && !waitingLine.isEmpty()) {
            Visitor next = waitingLine.poll();
            served.add(next);
            visitHistory.add(next);
        }
        return served;
    }

    /**
     * Joins the visitors of one batch into a single readable list.
     *
     * @param visitors visitors to describe
     * @return for example "Tom [2001], Lily [2002]"
     */
    private static String names(List<Visitor> visitors) {
        StringBuilder text = new StringBuilder();
        for (Visitor visitor : visitors) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append(visitor.summary());
        }
        return text.toString();
    }

    /**
     * Prints a numbered list of visitors underneath the log line that introduced it.
     *
     * @param visitors visitors to print, in the order they should be read
     */
    private void printNumbered(Iterable<Visitor> visitors) {
        int position = 1;
        for (Visitor visitor : visitors) {
            System.out.println(ConsoleLog.INDENT + position++ + ". " + visitor.summary()
                    + " (age " + visitor.getAge() + ", " + visitor.getTicketType() + ")");
        }
    }

    /* ------------------------------------------------------------------ */
    /* Part 8 - the park-wide tally                                        */
    /* ------------------------------------------------------------------ */

    /**
     * Links this attraction to the park-wide tally, so that every cycle it runs is
     * added to the single total the park keeps.
     *
     * <p>Called by {@link Park#register(Attraction)}; package-private because
     * registration is the only sensible moment to make that link.</p>
     *
     * @param tally the tally of the park this attraction belongs to
     */
    void attachTally(ParkTally tally) {
        this.tally = tally;
    }

    /* ------------------------------------------------------------------ */
    /* Restoring a saved park (part 7)                                     */
    /* ------------------------------------------------------------------ */

    /**
     * Puts a saved operator back without reporting it as a new assignment.
     *
     * @param staff the operator that was saved
     */
    void restoreOperator(Staff staff) {
        this.operator = staff;
    }

    /**
     * Puts a saved waiting visitor back into the line without reporting a join that
     * never happened today.
     *
     * @param visitor the waiting visitor that was saved
     */
    void restoreWaitingVisitor(Visitor visitor) {
        if (visitor != null) {
            waitingLine.offer(visitor);
        }
    }

    /**
     * Puts a saved served visitor back into the history without reporting a visit
     * that happened before the restart.
     *
     * @param visitor the served visitor that was saved
     */
    void restoreServedVisitor(Visitor visitor) {
        if (visitor != null) {
            visitHistory.add(visitor);
        }
    }

    /**
     * Puts the saved cycle counter back.
     *
     * @param cycles number of cycles the attraction had run when it was saved
     * @throws IllegalArgumentException if the number is negative
     */
    void restoreCyclesRun(int cycles) {
        if (cycles < 0) {
            throw new IllegalArgumentException("A cycle counter cannot be negative but was " + cycles + ".");
        }
        this.cyclesRun = cycles;
    }

    /* ------------------------------------------------------------------ */
    /* Printing                                                            */
    /* ------------------------------------------------------------------ */

    /**
     * Extra lines for the concrete kind of attraction. The base class has nothing
     * to add, a ride adds its inspection status.
     *
     * @return zero or more lines, each starting with a line separator
     */
    protected String describeAdditionalDetails() {
        return "";
    }

    /**
     * Prints every stored value, including the details of the concrete kind.
     *
     * @return multi-line description of this attraction
     */
    @Override
    public final String toString() {
        return detailLine("ID", id)
                + "\n" + detailLine("Name", name)
                + "\n" + detailLine("Kind", getKind())
                + "\n" + detailLine("Seats per cycle", seatsPerCycle)
                + "\n" + detailLine("Operator", operator == null ? "none assigned" : operator.summary())
                + "\n" + detailLine("Waiting line", waitingLine.size() + " visitor(s)")
                + "\n" + detailLine("Visit history", visitHistory.size() + " seat(s)")
                + "\n" + detailLine("Cycles run", cyclesRun)
                + describeAdditionalDetails();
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
