/**
 * A member of the park's staff: the people who operate the attractions and
 * inspect the things that must be kept safe.
 *
 * <p>Staff adds two capabilities to {@link Person}: operating an attraction and
 * inspecting anything that honours the {@link Inspectable} contract.</p>
 *
 * <p>The inspection methods are the point of the interface in part 2. A single
 * method, {@link #performInspection(Inspectable, InspectionOutcome)}, inspects a
 * ride and a toilet without knowing which one it was given, and the two-phase
 * pair {@link #startInspection(Inspectable)} / {@link #finishInspection(Inspectable,
 * InspectionOutcome)} makes the period in between visible: while the inspection
 * is under way the object is closed and refuses to be used.</p>
 */
public class Staff extends Person {

    /** Job title used when the caller does not supply one. */
    public static final String DEFAULT_JOB_TITLE = "Park Attendant";

    /** What this member of staff does, for example "Ride Operator". */
    private final String jobTitle;

    /**
     * Creates a member of staff with a job title.
     *
     * @param id       numeric identifier, must be greater than zero
     * @param name     name of the member of staff, must not be blank
     * @param age      age in whole years, between {@link Person#MIN_AGE} and {@link Person#MAX_AGE}
     * @param jobTitle what the person does, must not be blank
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Staff(int id, String name, int age, String jobTitle) {
        super(id, name, age);
        this.jobTitle = requireJobTitle(jobTitle);
    }

    /**
     * Creates a member of staff with the default job title.
     *
     * <p>The second constructor asked for in part 1: a park attendant is the most
     * common role, so a caller that does not know the exact title can leave it
     * out.</p>
     *
     * @param id   numeric identifier, must be greater than zero
     * @param name name of the member of staff, must not be blank
     * @param age  age in whole years, between {@link Person#MIN_AGE} and {@link Person#MAX_AGE}
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Staff(int id, String name, int age) {
        this(id, name, age, DEFAULT_JOB_TITLE);
    }

    /**
     * Trims and validates the job title.
     *
     * @param jobTitle what the member of staff does
     * @return the trimmed job title
     * @throws IllegalArgumentException if the job title is null or blank
     */
    private static String requireJobTitle(String jobTitle) {
        if (jobTitle == null || jobTitle.trim().isEmpty()) {
            throw new IllegalArgumentException("A staff member's job title must not be blank.");
        }
        return jobTitle.trim();
    }

    /**
     * Returns the job title of this member of staff.
     *
     * @return the job title
     */
    public String getJobTitle() {
        return jobTitle;
    }

    /**
     * @return "Staff"
     */
    @Override
    public String getRoleDescription() {
        return "Staff";
    }

    /**
     * Adds the job title line to the details printed by {@link Person#toString()}.
     *
     * @return the job title line, starting with a line separator
     */
    @Override
    protected String describeAdditionalDetails() {
        return "\n" + detailLine("Job title", jobTitle);
    }

    /**
     * Becomes the operator of an attraction.
     *
     * <p>The attraction keeps the link, not the staff member: replacing an
     * operator only means calling {@code assignOperator} with somebody else, and
     * the attraction can never end up believing it has two operators.</p>
     *
     * @param attraction attraction to operate
     * @throws IllegalArgumentException if the attraction is null
     */
    public void assignTo(Attraction attraction) {
        if (attraction == null) {
            throw new IllegalArgumentException("A member of staff must be given an attraction to operate.");
        }
        attraction.assignOperator(this);
    }

    /**
     * Stops being the operator of an attraction.
     *
     * @param attraction attraction to stop operating
     * @return true when this member of staff operated it and the link was removed
     * @throws IllegalArgumentException if the attraction is null
     */
    public boolean removeFrom(Attraction attraction) {
        if (attraction == null) {
            throw new IllegalArgumentException("A member of staff must be given an attraction to leave.");
        }
        Staff current = attraction.getOperator();
        if (current == null) {
            ConsoleLog.warning(tag(), "cannot leave " + attraction.tag() + ": no operator is assigned.");
            return false;
        }
        if (!current.equals(this)) {
            ConsoleLog.warning(tag(), "cannot leave " + attraction.tag() + ": it is operated by "
                    + current.summary() + ".");
            return false;
        }
        attraction.removeOperator();
        return true;
    }

    /**
     * Closes something for an inspection and reports it. The object stays closed
     * until {@link #finishInspection(Inspectable, InspectionOutcome)} records the
     * outcome.
     *
     * @param target the ride, toilet or other inspectable object
     * @return true when the inspection started, false when the object could not be
     *         closed because another inspection is already under way
     * @throws IllegalArgumentException if the target is null
     */
    public boolean startInspection(Inspectable target) {
        if (target == null) {
            throw new IllegalArgumentException(
                    "Only something that can be inspected can be inspected; null was given.");
        }
        if (target.isClosedForInspection()) {
            ConsoleLog.warning(tag(), "cannot inspect " + target.getInspectionLabel()
                    + ": an inspection is already under way.");
            return false;
        }
        target.beginInspection(this);
        ConsoleLog.success(tag(), "closed " + target.getInspectionLabel() + " for inspection.");
        ConsoleLog.info(target.getInspectionLabel(), "status now: " + target.getInspectionSummary());
        return true;
    }

    /**
     * Records the outcome of an inspection that is under way; the object opens
     * again as soon as the outcome is stored.
     *
     * @param target  the object that was inspected
     * @param outcome result of the inspection
     * @return the outcome that was recorded, or null when nothing was recorded
     * @throws IllegalArgumentException if the target or the outcome is null
     */
    public InspectionOutcome finishInspection(Inspectable target, InspectionOutcome outcome) {
        if (target == null) {
            throw new IllegalArgumentException(
                    "Only something that can be inspected can be inspected; null was given.");
        }
        if (outcome == null) {
            throw new IllegalArgumentException("An inspection must record an outcome (PASSED or FAILED).");
        }
        if (!target.isClosedForInspection()) {
            ConsoleLog.warning(tag(), "cannot record an outcome for " + target.getInspectionLabel()
                    + ": no inspection is under way.");
            return null;
        }
        target.completeInspection(this, outcome);
        ConsoleLog.success(tag(), "recorded the outcome " + outcome + " for " + target.getInspectionLabel() + ".");
        ConsoleLog.info(target.getInspectionLabel(), "status now: " + target.getInspectionSummary());
        return outcome;
    }

    /**
     * Inspects anything that honours the {@link Inspectable} contract in one step:
     * close it, record the outcome, open it again.
     *
     * <p>This is the method part 2 of the brief asks for
     * ({@code staff.performInspection(somethingThatCanBeInspected)}). It works for
     * a ride and for a toilet because both are declared as {@code Inspectable}.</p>
     *
     * @param target  the object to inspect
     * @param outcome result of the inspection
     * @return the outcome that was recorded, or null when the inspection could not start
     * @throws IllegalArgumentException if the target or the outcome is null
     */
    public InspectionOutcome performInspection(Inspectable target, InspectionOutcome outcome) {
        if (!startInspection(target)) {
            return null;
        }
        return finishInspection(target, outcome);
    }
}
