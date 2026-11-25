/**
 * A show: the kind of attraction that performs whether or not anybody is waiting.
 *
 * <p>The show inherits the waiting line, the visit history, the operator, the
 * cycle counter and the whole cycle algorithm from {@link Attraction}. It supplies
 * only its own part of the cycle rule: a show needs an operator and nothing else.
 * It deliberately does not check the waiting line, because a performance goes
 * ahead in front of an empty house and that empty performance still counts as a
 * cycle.</p>
 *
 * <p>A show is <em>not</em> {@link Inspectable}: there is no machinery on a stage
 * that has to be checked for safety, so it does not honour the contract and
 * {@code staff.performInspection(show, ...)} does not compile. That is the point
 * of the interface in part 2 - the capability is added to the types that need it
 * instead of to every attraction.</p>
 */
public class Show extends Attraction {

    /**
     * Creates a show.
     *
     * @param id            numeric identifier, must be greater than zero
     * @param name          name of the show, must not be blank
     * @param seatsPerCycle visitors admitted to one performance, must be greater than zero
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Show(int id, String name, int seatsPerCycle) {
        super(id, name, seatsPerCycle);
    }

    /**
     * @return "Show"
     */
    @Override
    public String getKind() {
        return "Show";
    }

    /**
     * @return "admitted", the word the cycle report uses
     */
    @Override
    protected String getCycleAction() {
        return "admitted";
    }

    /**
     * A show runs whenever an operator is assigned. The waiting line is
     * deliberately not inspected: an empty performance is still a performance.
     *
     * @return null when a cycle may run, otherwise the reason why not
     */
    @Override
    protected String reasonCycleMayNotRun() {
        return checkOperator();
    }
}
