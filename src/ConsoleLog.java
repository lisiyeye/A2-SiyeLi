/**
 * The single place where the park writes to the console.
 *
 * <p>The system has no user interface, so the console output is the only window
 * into what the objects are doing. Every class that changes something reports it
 * through this helper, which keeps every line in the same shape:</p>
 *
 * <pre>
 * [Ride #101 Cyclone Coaster] 3 visitor(s) were dispatched: Tom [2001], ...
 * [Sunshine Theme Park] WARNING: no attraction with ID 999 is registered.
 * </pre>
 *
 * <p>Only the formatting lives here; the class that owns the data still decides
 * what to say. {@code System.out} is used in this class and for plain table lines
 * in the demonstration, nowhere else.</p>
 */
public final class ConsoleLog {

    /** Text put in front of a warning, so problems are easy to find in the output. */
    private static final String WARNING = "WARNING: ";

    /** Text put in front of a refused operation: the object reported why it did nothing. */
    private static final String REFUSED = "REFUSED: ";

    /** Text put in front of a completed operation. */
    private static final String OK = "OK: ";

    /** Indent used for the plain listing lines printed underneath a log line. */
    public static final String INDENT = "    ";

    /**
     * Prevents instantiation: this class only offers static helpers.
     */
    private ConsoleLog() {
    }

    /**
     * Prints a line describing something that happened.
     *
     * @param source  short tag of the object that is speaking, e.g. "Ride #101 Cyclone Coaster"
     * @param message what happened
     */
    public static void info(String source, String message) {
        System.out.println("[" + source + "] " + message);
    }

    /**
     * Prints a line describing an operation that completed successfully.
     *
     * @param source  short tag of the object that is speaking
     * @param message what completed
     */
    public static void success(String source, String message) {
        System.out.println("[" + source + "] " + OK + message);
    }

    /**
     * Prints a warning: something was asked for that could not be done, or data
     * was found that cannot be trusted.
     *
     * @param source  short tag of the object that is speaking
     * @param message what is wrong
     */
    public static void warning(String source, String message) {
        System.out.println("[" + source + "] " + WARNING + message);
    }

    /**
     * Prints a refusal: the object was asked to change and explained why it will
     * not (an attraction with no operator, for example).
     *
     * @param source  short tag of the object that is speaking
     * @param message why the operation was refused
     */
    public static void refused(String source, String message) {
        System.out.println("[" + source + "] " + REFUSED + message);
    }
}
