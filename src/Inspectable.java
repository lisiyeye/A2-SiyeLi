/**
 * Something a member of staff can inspect for safety, whatever else it is.
 *
 * <p>The park has to inspect rides, but also toilets, and later car parks or
 * first-aid stations. Those things share no ancestor: a toilet is not an
 * attraction and never will be, so inheritance cannot express the shared idea.
 * Java's answer is an interface: a reusable contract that unrelated types can
 * honour. {@link Staff#performInspection(Inspectable, InspectionOutcome)} accepts
 * this interface, so one method inspects a ride and a toilet alike.</p>
 *
 * <p>The contract holds only what every inspectable thing must be able to do:</p>
 * <ul>
 *   <li>say what it is, for the log ({@link #getInspectionLabel()});</li>
 *   <li>be closed while an inspection is under way
 *       ({@link #beginInspection(Staff)}, {@link #isClosedForInspection()});</li>
 *   <li>record the outcome of the inspection and open again
 *       ({@link #completeInspection(Staff, InspectionOutcome)});</li>
 *   <li>report its current status ({@link #getInspectionSummary()}).</li>
 * </ul>
 *
 * <p>Nothing about running an attraction belongs here: a toilet has no waiting
 * line, no operator and no cycle, so a method such as {@code runCycle()} in this
 * interface would force every future inspectable type to pretend it is a ride.</p>
 */
public interface Inspectable {

    /**
     * Short label used in the console log and in messages about this object.
     *
     * @return for example "Ride #101 Cyclone Coaster" or "Toilet #901 Main entrance"
     */
    String getInspectionLabel();

    /**
     * Closes this object because an inspection has started, so that it cannot be
     * used until the inspection is finished.
     *
     * @param inspector member of staff who carries out the inspection
     * @throws IllegalArgumentException if the inspector is null
     * @throws IllegalStateException    if an inspection is already under way
     */
    void beginInspection(Staff inspector);

    /**
     * Records the outcome of the inspection that is under way and opens the object
     * again.
     *
     * @param inspector member of staff who carried out the inspection
     * @param outcome   result of the inspection
     * @throws IllegalArgumentException if the inspector or the outcome is null
     * @throws IllegalStateException    if no inspection is under way
     */
    void completeInspection(Staff inspector, InspectionOutcome outcome);

    /**
     * Tells whether the object is currently closed for an inspection.
     *
     * @return true while an inspection is under way
     */
    boolean isClosedForInspection();

    /**
     * Reports the current status, including the last inspection that was recorded.
     *
     * @return for example "OPEN - last inspection PASSED by Dan [101]"
     */
    String getInspectionSummary();
}
