import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Writes the park to one text file and reads it back after a restart.
 *
 * <p>Part 7 of the brief. The file is a single snapshot of the whole park: one
 * record per line, the values separated by commas, and a comment header that
 * documents the four record types. Each attraction is written as a group - its own
 * record, its operator, the visitors still waiting, then the visitors already
 * served - which keeps the file readable and lets the reader rebuild one
 * attraction at a time.</p>
 *
 * <p>Every line repeats the full details of the visitor or member of staff it
 * describes. The file is therefore self-describing: restoring it needs no second
 * table of people, and a damaged line costs exactly that one record instead of a
 * whole visitor.</p>
 *
 * <p>Failures are part of the job, because storage is not reliable. The class
 * copes with each of them and says what it did:</p>
 * <ul>
 *   <li><b>The file does not exist.</b> The park is reported as missing and an
 *       empty park is returned, so the program starts instead of crashing.</li>
 *   <li><b>The file cannot be opened.</b> A directory, a locked file or a missing
 *       permission is reported in the same way.</li>
 *   <li><b>A line is not in the expected format.</b> The record is skipped with the
 *       line number and the reason, and the rest of the file is still restored: one
 *       bad line must not cost the whole park.</li>
 *   <li><b>An I/O error happens half way through.</b> Whatever was read before the
 *       failure is kept and the error is reported.</li>
 * </ul>
 *
 * <p>Both the writer and the reader are opened in a try-with-resources statement, so
 * the file is closed whether the operation succeeds, fails or throws in between.
 * UTF-8 is named explicitly so the file means the same thing on every machine.</p>
 */
public final class ParkBackup {

    /** Tag used as the source of every log line written by this class. */
    private static final String SOURCE = "Backup";

    /** First character of a comment line; comments are ignored when reading. */
    private static final String COMMENT = "#";

    /** Separator between the values of one record. */
    private static final String DELIMITER = ",";

    /** Number of values in an ATTRACTION record. */
    private static final int ATTRACTION_FIELDS = 6;

    /** Number of values in an OPERATOR record. */
    private static final int OPERATOR_FIELDS = 6;

    /** Number of values in a QUEUE or HISTORY record. */
    private static final int VISITOR_FIELDS = 6;

    /** Record type of a waiting visitor. */
    private static final String QUEUE = "QUEUE";

    /** Record type of a served visitor. */
    private static final String HISTORY = "HISTORY";

    /**
     * Prevents instantiation: this class only offers static file operations.
     */
    private ParkBackup() {
    }

    /**
     * Writes every attraction of the park, its operator, its waiting line and its
     * visit history to one file.
     *
     * @param park park to save
     * @param file file to write
     * @return true when the file was written completely
     * @throws IllegalArgumentException if the park or the file is null
     */
    public static boolean save(Park park, File file) {
        if (park == null) {
            throw new IllegalArgumentException("A park must be given to save.");
        }
        if (file == null) {
            throw new IllegalArgumentException("A file must be given to save the park to.");
        }
        File folder = file.getParentFile();
        if (folder != null && !folder.exists() && !folder.mkdirs()) {
            ConsoleLog.warning(SOURCE, "the folder " + folder.getPath()
                    + " could not be created, so nothing was saved.");
            return false;
        }
        int attractions = 0;
        int waiting = 0;
        int served = 0;
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writeHeader(writer);
            for (Attraction attraction : park.getAttractions()) {
                writeLine(writer, attractionRecord(attraction));
                attractions++;
                if (attraction.getOperator() != null) {
                    writeLine(writer, operatorRecord(attraction));
                }
                for (Visitor visitor : attraction.getWaitingVisitors()) {
                    writeLine(writer, visitorRecord(QUEUE, attraction, visitor));
                    waiting++;
                }
                for (Visitor visitor : attraction.getServedVisitors()) {
                    writeLine(writer, visitorRecord(HISTORY, attraction, visitor));
                    served++;
                }
            }
        } catch (IOException exception) {
            ConsoleLog.warning(SOURCE, "the park could not be saved to " + file.getPath()
                    + ": " + exception.getMessage());
            return false;
        }
        ConsoleLog.success(SOURCE, "saved " + attractions + " attraction(s), " + waiting
                + " waiting visitor record(s) and " + served + " history record(s) to "
                + file.getPath() + ".");
        return true;
    }

    /**
     * Reads a park back from a file and rebuilds its attractions, operators,
     * waiting lines and histories.
     *
     * @param file file to read
     * @return the restored park, never null; an empty park when the file cannot be used
     * @throws IllegalArgumentException if the file is null
     */
    public static Park load(File file) {
        if (file == null) {
            throw new IllegalArgumentException("A file must be given to load the park from.");
        }
        Park park = new Park("Restored park");
        if (!file.exists()) {
            ConsoleLog.warning(SOURCE, "the backup file " + file.getPath()
                    + " does not exist, so an empty park was created.");
            return park;
        }
        if (!file.isFile() || !file.canRead()) {
            ConsoleLog.warning(SOURCE, "the backup file " + file.getPath()
                    + " cannot be opened for reading, so an empty park was created.");
            return park;
        }
        int records = 0;
        int skipped = 0;
        Map<Integer, Attraction> byId = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            int number = 0;
            while ((line = reader.readLine()) != null) {
                number++;
                String record = line.trim();
                if (record.startsWith("\uFEFF")) {
                    // A byte order mark left by an editor such as Notepad: it is not
                    // part of the record, so it is dropped before the line is read.
                    record = record.substring(1).trim();
                }
                if (record.isEmpty() || record.startsWith(COMMENT)) {
                    continue;
                }
                try {
                    restoreRecord(record, park, byId);
                    records++;
                } catch (IllegalArgumentException | IndexOutOfBoundsException exception) {
                    // A single damaged line is reported and skipped: the rest of the
                    // park is still worth restoring.
                    skipped++;
                    ConsoleLog.warning(SOURCE, "line " + number + " skipped - "
                            + exception.getMessage() + " [line was: " + record + "]");
                }
            }
        } catch (FileNotFoundException exception) {
            ConsoleLog.warning(SOURCE, "the backup file disappeared before it could be read: "
                    + exception.getMessage());
            return park;
        } catch (IOException exception) {
            ConsoleLog.warning(SOURCE, "the backup file could not be read: " + exception.getMessage()
                    + "; the records read so far were kept.");
        }
        if (skipped == 0) {
            ConsoleLog.success(SOURCE, "restored " + park.size() + " attraction(s) from "
                    + records + " record(s); no damaged lines.");
        } else {
            ConsoleLog.success(SOURCE, "restored " + park.size() + " attraction(s) from "
                    + records + " record(s) and skipped " + skipped + " damaged line(s).");
        }
        return park;
    }

    /**
     * Writes the comment header that documents the format of the file.
     *
     * @param writer writer to use
     * @throws IOException if the lines cannot be written
     */
    private static void writeHeader(BufferedWriter writer) throws IOException {
        writeLine(writer, COMMENT + " PROG2004 Assessment 2 - theme park backup, one record per line.");
        writeLine(writer, COMMENT + " ATTRACTION,kind,id,name,seatsPerCycle,cyclesRun");
        writeLine(writer, COMMENT + " OPERATOR,attractionId,staffId,name,age,jobTitle");
        writeLine(writer, COMMENT + " " + QUEUE + ",attractionId,visitorId,name,age,ticketType");
        writeLine(writer, COMMENT + " " + HISTORY + ",attractionId,visitorId,name,age,ticketType");
        writeLine(writer, COMMENT + " Each attraction is written as a group: ATTRACTION, then its");
        writeLine(writer, COMMENT + " OPERATOR, then the waiting visitors, then the served visitors.");
    }

    /**
     * Writes one record followed by a line separator.
     *
     * @param writer writer to use
     * @param record record to write
     * @throws IOException if the line cannot be written
     */
    private static void writeLine(BufferedWriter writer, String record) throws IOException {
        writer.write(record);
        writer.newLine();
    }

    /**
     * Builds the record of one attraction.
     *
     * @param attraction attraction to describe
     * @return the ATTRACTION record
     */
    private static String attractionRecord(Attraction attraction) {
        return "ATTRACTION" + DELIMITER + clean(attraction.getKind())
                + DELIMITER + attraction.getId()
                + DELIMITER + clean(attraction.getName())
                + DELIMITER + attraction.getSeatsPerCycle()
                + DELIMITER + attraction.getCyclesRun();
    }

    /**
     * Builds the record of the member of staff who operates an attraction.
     *
     * @param attraction attraction whose operator is saved
     * @return the OPERATOR record
     */
    private static String operatorRecord(Attraction attraction) {
        Staff staff = attraction.getOperator();
        return "OPERATOR" + DELIMITER + attraction.getId()
                + DELIMITER + staff.getId()
                + DELIMITER + clean(staff.getName())
                + DELIMITER + staff.getAge()
                + DELIMITER + clean(staff.getJobTitle());
    }

    /**
     * Builds the record of one visitor of one attraction.
     *
     * @param type       QUEUE for a waiting visitor, HISTORY for a served one
     * @param attraction attraction the visitor belongs to
     * @param visitor    visitor to describe
     * @return the visitor record
     */
    private static String visitorRecord(String type, Attraction attraction, Visitor visitor) {
        return type + DELIMITER + attraction.getId()
                + DELIMITER + visitor.getId()
                + DELIMITER + clean(visitor.getName())
                + DELIMITER + visitor.getAge()
                + DELIMITER + clean(visitor.getTicketType());
    }

    /**
     * Makes a text value safe for a comma-separated line: the delimiter cannot
     * appear inside a value, so it is replaced if one ever does.
     *
     * @param value value to clean
     * @return the value without commas
     */
    private static String clean(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(',', ';').trim();
    }

    /**
     * Rebuilds one record of the file.
     *
     * <p>Every parser here throws {@link IllegalArgumentException} with a readable
     * message when a value is missing or wrong, so the reader can report the line and
     * carry on with the next one.</p>
     *
     * @param record record to rebuild
     * @param park   park the record belongs to
     * @param byId   attractions read so far, by identifier
     * @throws IllegalArgumentException if the record cannot be used
     */
    private static void restoreRecord(String record, Park park, Map<Integer, Attraction> byId) {
        String[] fields = record.split(DELIMITER, -1);
        String type = fields[0].trim().toUpperCase(Locale.ROOT);
        switch (type) {
            case "ATTRACTION":
                restoreAttraction(fields, park, byId);
                return;
            case "OPERATOR":
                restoreOperator(fields, byId);
                return;
            case QUEUE:
                restoreVisitor(fields, byId, true);
                return;
            case HISTORY:
                restoreVisitor(fields, byId, false);
                return;
            default:
                throw new IllegalArgumentException("unknown record type '" + fields[0].trim() + "'");
        }
    }

    /**
     * Rebuilds one attraction and registers it in the park.
     *
     * @param fields values of the record
     * @param park   park to register the attraction in
     * @param byId   attractions read so far, by identifier
     */
    private static void restoreAttraction(String[] fields, Park park, Map<Integer, Attraction> byId) {
        requireFieldCount(fields, ATTRACTION_FIELDS);
        String kind = requireText(fields[1], "attraction kind");
        int id = parseInt(fields[2], "attraction ID");
        String name = requireText(fields[3], "attraction name");
        int seats = parseInt(fields[4], "seats per cycle");
        int cycles = parseInt(fields[5], "cycles run");
        Attraction attraction;
        if ("Ride".equalsIgnoreCase(kind)) {
            attraction = new Ride(id, name, seats);
        } else if ("Show".equalsIgnoreCase(kind)) {
            attraction = new Show(id, name, seats);
        } else {
            throw new IllegalArgumentException("unknown attraction kind '" + kind + "'");
        }
        attraction.restoreCyclesRun(cycles);
        if (!park.register(attraction)) {
            throw new IllegalArgumentException("attraction ID " + id + " is already in the park");
        }
        byId.put(id, attraction);
    }

    /**
     * Rebuilds the operator of an attraction that was read before it.
     *
     * @param fields values of the record
     * @param byId   attractions read so far, by identifier
     */
    private static void restoreOperator(String[] fields, Map<Integer, Attraction> byId) {
        requireFieldCount(fields, OPERATOR_FIELDS);
        Attraction attraction = attractionById(byId, fields[1]);
        Staff staff = new Staff(parseInt(fields[2], "staff ID"),
                requireText(fields[3], "staff name"),
                parseInt(fields[4], "staff age"),
                requireText(fields[5], "job title"));
        attraction.restoreOperator(staff);
    }

    /**
     * Rebuilds one visitor of an attraction, either waiting or already served.
     *
     * @param fields  values of the record
     * @param byId    attractions read so far, by identifier
     * @param waiting true for a waiting visitor, false for a served one
     */
    private static void restoreVisitor(String[] fields, Map<Integer, Attraction> byId, boolean waiting) {
        requireFieldCount(fields, VISITOR_FIELDS);
        Attraction attraction = attractionById(byId, fields[1]);
        Visitor visitor = new Visitor(parseInt(fields[2], "visitor ID"),
                requireText(fields[3], "visitor name"),
                parseInt(fields[4], "visitor age"),
                requireText(fields[5], "ticket type"));
        if (waiting) {
            attraction.restoreWaitingVisitor(visitor);
        } else {
            attraction.restoreServedVisitor(visitor);
        }
    }

    /**
     * Checks that a record has the number of values its type requires.
     *
     * @param fields   values of the record
     * @param expected number of values the type requires
     * @throws IllegalArgumentException if the count is different
     */
    private static void requireFieldCount(String[] fields, int expected) {
        if (fields.length != expected) {
            throw new IllegalArgumentException("expected " + expected + " value(s) but found " + fields.length);
        }
    }

    /**
     * Reads a whole number out of one value.
     *
     * @param text value to read
     * @param what name of the value, used in the error message
     * @return the number
     * @throws IllegalArgumentException if the value is not a whole number
     */
    private static int parseInt(String text, String what) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("the " + what + " '" + text.trim() + "' is not a whole number");
        }
    }

    /**
     * Reads a value that must not be empty.
     *
     * @param text value to read
     * @param what name of the value, used in the error message
     * @return the trimmed value
     * @throws IllegalArgumentException if the value is empty
     */
    private static String requireText(String text, String what) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("the " + what + " is missing");
        }
        return trimmed;
    }

    /**
     * Looks up an attraction that was already read from the file.
     *
     * @param byId  attractions read so far, by identifier
     * @param text  value that holds the identifier
     * @return the attraction
     * @throws IllegalArgumentException if the identifier is not a number or no such
     *                                  attraction has been read yet
     */
    private static Attraction attractionById(Map<Integer, Attraction> byId, String text) {
        int id = parseInt(text, "attraction ID");
        Attraction attraction = byId.get(id);
        if (attraction == null) {
            throw new IllegalArgumentException("no attraction with ID " + id + " has been read yet");
        }
        return attraction;
    }
}
