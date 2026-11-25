/**
 * The inspection state of one inspectable object.
 *
 * <p>A ride and a toilet are not related by inheritance, yet both must remember
 * whether an inspection is under way and what the last outcome was. Writing those
 * fields into both classes would duplicate the rules that keep them consistent
 * (an inspection cannot start twice, an outcome cannot be recorded without an
 * inspection, and so on). Instead both classes <em>own</em> one of these records
 * and delegate to it - composition rather than inheritance, which is the only
 * option here because the two classes have nothing else in common.</p>
 *
 * <p>The record also decides what "open" means: an object is open when no
 * inspection is under way. That way a ride cannot accidentally be left closed,
 * because the record is the single source of truth for
 * {@link Inspectable#isClosedForInspection()}.</p>
 */
public class InspectionRecord {

    /** Member of staff whose inspection is under way, or null when the object is open. */
    private Staff inspector;

    /** Member of staff who carried out the last finished inspection. */
    private Staff lastInspector;

    /** Outcome of the last finished inspection. */
    private InspectionOutcome lastOutcome;

    /**
     * Closes the object for an inspection that is starting.
     *
     * @param inspector member of staff who carries out the inspection
     * @throws IllegalArgumentException if the inspector is null
     * @throws IllegalStateException    if an inspection is already under way
     */
    public void begin(Staff inspector) {
        if (inspector == null) {
            throw new IllegalArgumentException("An inspection needs the member of staff who carries it out.");
        }
        if (this.inspector != null) {
            throw new IllegalStateException(
                    "An inspection by " + this.inspector.summary() + " is already under way.");
        }
        this.inspector = inspector;
    }

    /**
     * Records the outcome of the inspection that is under way and reopens the
     * object.
     *
     * @param inspector member of staff who carried out the inspection
     * @param outcome   result of the inspection
     * @throws IllegalArgumentException if the inspector or the outcome is null
     * @throws IllegalStateException    if no inspection is under way
     */
    public void complete(Staff inspector, InspectionOutcome outcome) {
        if (inspector == null) {
            throw new IllegalArgumentException("An inspection needs the member of staff who carried it out.");
        }
        if (outcome == null) {
            throw new IllegalArgumentException("An inspection must record an outcome (PASSED or FAILED).");
        }
        if (this.inspector == null) {
            throw new IllegalStateException("There is no inspection under way, so there is no outcome to record.");
        }
        this.lastInspector = inspector;
        this.lastOutcome = outcome;
        this.inspector = null;
    }

    /**
     * Tells whether an inspection is currently under way.
     *
     * @return true while the object is closed for inspection
     */
    public boolean isInProgress() {
        return inspector != null;
    }

    /**
     * Returns the member of staff whose inspection is under way.
     *
     * @return the inspector, or null when no inspection is under way
     */
    public Staff getInspector() {
        return inspector;
    }

    /**
     * Returns the outcome of the last finished inspection.
     *
     * @return the last outcome, or null when the object has never been inspected
     */
    public InspectionOutcome getLastOutcome() {
        return lastOutcome;
    }

    /**
     * Describes the current state in one readable line.
     *
     * @return for example "CLOSED for inspection by Dan [101]",
     *         "OPEN - last inspection PASSED by Dan [101]" or "OPEN - never inspected"
     */
    public String summary() {
        if (inspector != null) {
            return "CLOSED for inspection by " + inspector.summary();
        }
        if (lastOutcome == null) {
            return "OPEN - never inspected";
        }
        return "OPEN - last inspection " + lastOutcome + " by " + lastInspector.summary();
    }
}
