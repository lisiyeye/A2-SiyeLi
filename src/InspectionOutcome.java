/**
 * The outcome of a safety inspection.
 *
 * <p>The park only needs two outcomes, and an enum expresses exactly that: a
 * caller cannot invent a third one, and the value prints as {@code PASSED} or
 * {@code FAILED} in the console log and in the summary of the object that was
 * inspected.</p>
 */
public enum InspectionOutcome {

    /** The object is safe and may be used. */
    PASSED,

    /** The object is not safe and needs attention. */
    FAILED
}
