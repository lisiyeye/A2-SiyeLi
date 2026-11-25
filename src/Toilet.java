/**
 * A toilet block: a park facility that must be inspected, but that is not an
 * attraction.
 *
 * <p>The class exists to prove the design of part 2. A toilet has no waiting line,
 * no operator, no cycle and no visit history, and it shares no ancestor with a
 * ride - yet staff can inspect it through exactly the same {@link Inspectable}
 * contract, because the contract only asks for the things every inspectable object
 * can do.</p>
 *
 * <p>It also shows that the inspection state is reusable without inheritance: the
 * toilet owns an {@link InspectionRecord} just as a ride does, so the rules that
 * keep a closure consistent are written once and used by two unrelated classes.</p>
 */
public class Toilet implements Inspectable {

    /** Column layout used by {@link #toString()}. */
    private static final String DETAIL_FORMAT = "%-15s: %s";

    /** Numeric identifier of the facility, unique among the park's facilities. */
    private final int id;

    /** Where the facility is, for example "Main entrance". */
    private final String location;

    /** Safety and cleanliness record of this facility. */
    private final InspectionRecord inspection = new InspectionRecord();

    /**
     * Creates a toilet block.
     *
     * @param id       numeric identifier, must be greater than zero
     * @param location where the facility is, must not be blank
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Toilet(int id, String location) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "A toilet ID must be a positive whole number (digits only) but was " + id + ".");
        }
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("A toilet must have a location so staff can find it.");
        }
        this.id = id;
        this.location = location.trim();
    }

    /**
     * Returns the identifier of this facility.
     *
     * @return the identifier
     */
    public int getId() {
        return id;
    }

    /**
     * Returns where this facility is.
     *
     * @return the location
     */
    public String getLocation() {
        return location;
    }

    /**
     * @return for example "Toilet #901 Main entrance"
     */
    @Override
    public String getInspectionLabel() {
        return "Toilet #" + id + " " + location;
    }

    /**
     * Closes the facility because an inspection has started.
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
     * Records the outcome of the inspection and opens the facility again.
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
     * @return true while the facility is closed for an inspection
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

    /**
     * Prints the facility and its inspection status.
     *
     * @return multi-line description of this facility
     */
    @Override
    public String toString() {
        return String.format(DETAIL_FORMAT, "ID", id)
                + "\n" + String.format(DETAIL_FORMAT, "Location", location)
                + "\n" + String.format(DETAIL_FORMAT, "Kind", "Facility (not an attraction)")
                + "\n" + String.format(DETAIL_FORMAT, "Inspection", inspection.summary());
    }
}
