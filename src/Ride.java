/**
 * A ride: the kind of attraction that only runs when somebody is waiting, and
 * that must be inspected for technical reasons from time to time.
 *
 * <p>Everything a ride shares with a show is inherited from {@link Attraction}.
 * This class contributes exactly the two things that make a ride a ride:</p>
 * <ul>
 *   <li>its own part of the cycle rule - a ride needs an operator, must not be
 *       closed for inspection, and needs at least one visitor waiting
 *       ({@link #reasonCycleMayNotRun()});</li>
 *   <li>its own part of the inspection contract - a ride is
 *       {@link Inspectable}, so staff can close it, inspect it and record the
 *       outcome through the same interface they use for a toilet
 *       ({@link #beginInspection(Staff)},
 *       {@link #completeInspection(Staff, InspectionOutcome)}).</li>
 * </ul>
 *
 * <p>The inspection state itself lives in an {@link InspectionRecord} owned by
 * this class. A ride and a toilet share no ancestor, so the shared behaviour is
 * reused by composition rather than by inheritance.</p>
 */
public class Ride extends Attraction implements Inspectable {

    /** Safety record of this ride: whether an inspection is under way and how the last one ended. */
    private final InspectionRecord inspection = new InspectionRecord();

    /**
     * Creates a ride.
     *
     * @param id            numeric identifier, must be greater than zero
     * @param name          name of the ride, must not be blank
     * @param seatsPerCycle visitors dispatched per cycle, must be greater than zero
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Ride(int id, String name, int seatsPerCycle) {
        super(id, name, seatsPerCycle);
    }

    /**
     * @return "Ride"
     */
    @Override
    public String getKind() {
        return "Ride";
    }

    /**
     * @return "dispatched", the word the cycle report uses
     */
    @Override
    protected String getCycleAction() {
        return "dispatched";
    }

    /**
     * A ride runs a cycle only when it has an operator, is not closed for
     * inspection and has somebody waiting.
     *
     * <p>The operator check is shared with the show and is delegated to the base
     * class; only the two ride-specific tests are written here. That is the whole
     * difference between running a ride and running a show, and it is the only
     * decision {@link Attraction#runCycle()} leaves to this class.</p>
     *
     * @return null when a cycle may run, otherwise the reason why not
     */
    @Override
    protected String reasonCycleMayNotRun() {
        String noOperator = checkOperator();
        if (noOperator != null) {
            return noOperator;
        }
        if (inspection.isInProgress()) {
            return "it is closed for inspection";
        }
        return checkSomebodyWaiting();
    }

    /**
     * A ride that is closed for inspection cannot take new visitors either, so the
     * closure really does stop it from being used.
     *
     * @return the reason a visitor cannot join, or null when the ride is open
     */
    @Override
    protected String reasonVisitorCannotJoin() {
        if (inspection.isInProgress()) {
            return "the ride is closed for inspection";
        }
        return null;
    }

    /**
     * Adds the inspection status to the details printed by
     * {@link Attraction#toString()}.
     *
     * @return the inspection line, starting with a line separator
     */
    @Override
    protected String describeAdditionalDetails() {
        return "\n" + detailLine("Inspection", inspection.summary());
    }

    /**
     * @return for example "Ride #101 Cyclone Coaster"
     */
    @Override
    public String getInspectionLabel() {
        return tag();
    }

    /**
     * Closes the ride because an inspection has started.
     *
     * @param inspector member of staff who carries out the inspection
     * @throws IllegalArgumentException if the inspector is null
     * @throws IllegalStateException    if an inspection is already under way
     */
    @Override
    public void beginInspection(Staff inspector) {
        inspection.begin(inspector);
    }

    /**
     * Records the outcome of the inspection and reopens the ride. The member of
     * staff reports the result in the console log.
     *
     * @param inspector member of staff who carried out the inspection
     * @param outcome   result of the inspection
     * @throws IllegalArgumentException if the inspector or the outcome is null
     * @throws IllegalStateException    if no inspection is under way
     */
    @Override
    public void completeInspection(Staff inspector, InspectionOutcome outcome) {
        inspection.complete(inspector, outcome);
    }

    /**
     * @return true while the ride is closed for an inspection
     */
    @Override
    public boolean isClosedForInspection() {
        return inspection.isInProgress();
    }

    /**
     * @return for example "OPEN - last inspection PASSED by Dan [101]"
     */
    @Override
    public String getInspectionSummary() {
        return inspection.summary();
    }
}
