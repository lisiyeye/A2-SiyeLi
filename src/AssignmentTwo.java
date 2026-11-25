import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * PROG2004 Assessment 2 - theme park attraction and visitor management system.
 *
 * <p>This class is the scripted demonstration the brief asks for: it creates the
 * objects, drives their behaviour and prints what happened, so the console output
 * stands in for the visitors and staff who would use a real system. The
 * {@code main} method is split into the eight parts of the brief, and each part is
 * demonstrated independently so that one part can be read (or recorded) on its
 * own.</p>
 *
 * <ul>
 *   <li>Part 1 - the park's people: {@link Staff} and {@link Visitor}.</li>
 *   <li>Part 2 - the attractions and their capabilities: {@link Attraction},
 *       {@link Ride}, {@link Show}, {@link Toilet} and the {@link Inspectable}
 *       contract.</li>
 *   <li>Part 3 - the waiting line.</li>
 *   <li>Part 4 - the visit history, in two different orders.</li>
 *   <li>Part 5 - operating an attraction, including every refusal.</li>
 *   <li>Part 6 - the whole park: lookup by ID, seats served, distinct visitors.</li>
 *   <li>Part 7 - saving the park to a file and reading it back, including a
 *       missing and a damaged file.</li>
 *   <li>Part 8 - several attractions running at the same time with one
 *       park-wide total.</li>
 * </ul>
 *
 * @author Siye Li (25258949)
 */
public class AssignmentTwo {

    /** Wide separator used around the eight parts of the demonstration. */
    private static final String RULE = "==============================================================================";

    /** Thin separator used around object details inside a part. */
    private static final String THIN = "------------------------------------------------------------------------------";

    /** Tag used for messages written by the demonstration itself. */
    private static final String DEMO = "Demo";

    /** Indent used for the plain lines the demonstration prints beneath a log line. */
    private static final String CONSOLE_NOTE = ConsoleLog.INDENT;

    /** Folder the demonstration writes its backup files to. */
    private static final String BACKUP_FOLDER = "backup";

    /**
     * Prevents instantiation: this class is only a script for the demonstration.
     */
    private AssignmentTwo() {
    }

    /**
     * Runs the whole demonstration, one part of the brief at a time.
     *
     * @param args ignored; the demonstration takes no command line arguments
     */
    public static void main(String[] args) {
        printTitle();

        // =====================================================================
        // PART 1 - MODELLING THE PARK'S PEOPLE
        // Staff and visitor objects are created and printed, two objects are
        // compared to show the identity rule, and visitors are ordered by age.
        // =====================================================================
        partOnePeople();

        // =====================================================================
        // PART 2 - MODELLING THE PARK'S ATTRACTIONS
        // A ride, a show and a toilet; an operator is assigned, removed and
        // assigned again; a ride and a toilet are inspected through the one
        // Inspectable contract, and both are closed while that happens.
        // =====================================================================
        partTwoAttractions();

        // =====================================================================
        // PART 3 - THE WAITING LINE
        // Visitors join in arrival order, the line is displayed, the visitor at
        // the front is served, and the line is displayed again.
        // =====================================================================
        partThreeWaitingLine();

        // =====================================================================
        // PART 4 - THE VISIT HISTORY
        // Visitors are recorded, the history is searched and counted, and it is
        // displayed in served order, by age and by name then ID.
        // =====================================================================
        partFourHistory();

        // =====================================================================
        // PART 5 - OPERATING AN ATTRACTION
        // A ride refuses to run without an operator, without a queue and while
        // it is closed for inspection; a show performs even to an empty house.
        // =====================================================================
        partFiveCycles();

        // =====================================================================
        // PART 6 - MANAGING THE PARK
        // Several attractions are registered, one is looked up by its ID, the
        // seats of each are reported and the distinct visitors are counted.
        // =====================================================================
        partSixPark();

        // =====================================================================
        // PART 7 - BACKING UP AND RESTORING THE PARK
        // The park is saved to one file, read back into a fresh park and
        // compared; a missing file and a damaged file are survived.
        // =====================================================================
        partSevenBackup();

        // =====================================================================
        // PART 8 - RUNNING THE PARK CONCURRENTLY
        // A ride and a show run their cycles at the same time on a thread pool
        // and report into one park-wide total, which is checked afterwards.
        // =====================================================================
        partEightConcurrency();

        printFooter();
    }

    /* ==================================================================== */
    /* Part 1 - modelling the park's people                                 */
    /* ==================================================================== */

    /**
     * Demonstrates part 1: two concrete kinds of {@link Person}, printing,
     * the default constructors, the identity rule and the age ordering.
     */
    private static void partOnePeople() {
        printPart("PART 1 - MODELLING THE PARK'S PEOPLE");

        // Person is abstract, so one list can hold staff and visitors together and
        // the loop below still prints each object in its own way (polymorphism).
        List<Person> people = new ArrayList<>();
        people.add(new Staff(101, "Dan", 29, "Ride Operator"));
        people.add(new Staff(102, "Ellie", 34, "Show Host"));
        people.add(new Visitor(2001, "Tom", 24, "Day Pass"));
        people.add(new Visitor(2002, "Lily", 31, "Annual Pass"));
        people.add(new Visitor(2003, "Jack", 19));
        people.add(new Visitor(2004, "Mia", 8, "Child Pass"));

        System.out.println("Every object is stored as Person, yet each one prints its own details:");
        for (Person person : people) {
            System.out.println(THIN);
            System.out.println(person);
        }
        System.out.println(THIN);

        System.out.println();
        System.out.println("A second constructor supplies a sensible default for the ticket type:");
        Visitor jack = new Visitor(2003, "Jack", 19);
        System.out.println(ConsoleLog.INDENT + "jack.getTicketType() -> \"" + jack.getTicketType() + "\"");
        Staff unnamedRole = new Staff(103, "Petra", 41);
        System.out.println(ConsoleLog.INDENT + "petra.getJobTitle() -> \"" + unnamedRole.getJobTitle() + "\"");

        System.out.println();
        System.out.println("IDENTITY - two objects with the same ID are the same person (equals/hashCode):");
        Visitor tom = new Visitor(2001, "Tom", 24, "Day Pass");
        Visitor secondTom = new Visitor(2001, "Tom", 24, "Annual Pass");
        Visitor lily = new Visitor(2002, "Lily", 31, "Annual Pass");
        System.out.println(labelled("secondTom.equals(tom)", secondTom.equals(tom)));
        System.out.println(labelled("secondTom.hashCode() == tom.hashCode()",
                secondTom.hashCode() == tom.hashCode()));
        System.out.println(labelled("tom.equals(lily)", tom.equals(lily)));
        System.out.println(labelled("staff #101 equals visitor #101",
                new Staff(101, "Dan", 29).equals(new Visitor(101, "Number Twin", 40))));

        System.out.println();
        System.out.println("ORDERING - Visitor implements Comparable, so visitors sort by age:");
        List<Visitor> visitors = new ArrayList<>();
        visitors.add(new Visitor(2002, "Lily", 31, "Annual Pass"));
        visitors.add(new Visitor(2004, "Mia", 8, "Child Pass"));
        visitors.add(new Visitor(2001, "Tom", 24, "Day Pass"));
        visitors.add(new Visitor(2003, "Jack", 19));
        System.out.println(ConsoleLog.INDENT + "before sorting: " + describeVisitors(visitors));
        Collections.sort(visitors);
        System.out.println(ConsoleLog.INDENT + "after sorting : " + describeVisitors(visitors));
        System.out.println(ConsoleLog.INDENT + "youngest first is " + visitors.get(0).summary()
                + " at age " + visitors.get(0).getAge() + ", oldest last is "
                + visitors.get(visitors.size() - 1).summary() + " at age "
                + visitors.get(visitors.size() - 1).getAge() + ".");

        System.out.println();
        System.out.println("INVALID OBJECTS ARE IMPOSSIBLE - every constructor argument is validated:");
        try {
            new Visitor(0, "Nobody", 20);
            System.out.println(ConsoleLog.INDENT + "PROBLEM: an ID of 0 was accepted.");
        } catch (IllegalArgumentException exception) {
            System.out.println(ConsoleLog.INDENT + "[rejected] " + exception.getMessage());
        }
        try {
            new Visitor(2009, "   ", 20);
            System.out.println(ConsoleLog.INDENT + "PROBLEM: a blank name was accepted.");
        } catch (IllegalArgumentException exception) {
            System.out.println(ConsoleLog.INDENT + "[rejected] " + exception.getMessage());
        }
        try {
            new Staff(104, "Methuselah", 130, "Park Attendant");
            System.out.println(ConsoleLog.INDENT + "PROBLEM: an age of 130 was accepted.");
        } catch (IllegalArgumentException exception) {
            System.out.println(ConsoleLog.INDENT + "[rejected] " + exception.getMessage());
        }
    }

    /* ==================================================================== */
    /* Part 2 - modelling the park's attractions                            */
    /* ==================================================================== */

    /**
     * Demonstrates part 2: the attraction hierarchy, the operator link and the
     * inspection contract on a ride and on a toilet.
     */
    private static void partTwoAttractions() {
        printPart("PART 2 - MODELLING THE PARK'S ATTRACTIONS");

        Staff dan = new Staff(101, "Dan", 29, "Ride Operator");
        Staff ellie = new Staff(102, "Ellie", 34, "Show Host");

        // Two kinds of attraction and one facility. Attraction is abstract, so
        // "new Attraction(...)" would not compile: there is no generic attraction.
        Ride coaster = new Ride(101, "Cyclone Coaster", 4);
        Show dolphinShow = new Show(201, "Dolphin Spectacular", 40);
        Toilet toilet = new Toilet(901, "Main entrance");

        System.out.println("One ride, one show and one toilet:");
        System.out.println(THIN);
        System.out.println(coaster);
        System.out.println(THIN);
        System.out.println(dolphinShow);
        System.out.println(THIN);
        System.out.println(toilet);
        System.out.println(THIN);

        System.out.println();
        System.out.println("OPERATORS - an attraction is run by a member of staff who can be assigned");
        System.out.println("and removed, and the attraction is what keeps the link:");
        dan.assignTo(coaster);
        ellie.assignTo(dolphinShow);
        dan.removeFrom(coaster);
        dan.assignTo(coaster);

        System.out.println();
        System.out.println("INSPECTION - the ride and the toilet are closed through the same contract:");
        coaster.joinLine(new Visitor(2001, "Tom", 24, "Day Pass"));
        coaster.joinLine(new Visitor(2002, "Lily", 31, "Annual Pass"));
        dan.startInspection(coaster);
        System.out.println(ConsoleLog.INDENT + "is the ride closed while the inspection is under way? "
                + coaster.isClosedForInspection());
        System.out.println(ConsoleLog.INDENT + "the ride refuses to run while it is closed:");
        coaster.runCycle();
        System.out.println(ConsoleLog.INDENT + "a visitor is turned away while the ride is closed:");
        coaster.joinLine(new Visitor(2003, "Jack", 19));
        dan.finishInspection(coaster, InspectionOutcome.PASSED);
        System.out.println(ConsoleLog.INDENT + "is the ride closed now? " + coaster.isClosedForInspection());
        System.out.println(ConsoleLog.INDENT + "the visitors who were already waiting are served:");
        coaster.runCycle();

        System.out.println();
        System.out.println("The same staff method inspects the toilet, one step close-record-open:");
        dan.performInspection(toilet, InspectionOutcome.PASSED);
        System.out.println(THIN);
        System.out.println(toilet);
        System.out.println(THIN);

        System.out.println();
        System.out.println("A second outcome exists, and it is recorded the same way. The contract");
        System.out.println("reopens the object once the outcome is stored, as the brief defines it;");
        System.out.println("a real park would keep a ride that failed its inspection closed:");
        dan.performInspection(toilet, InspectionOutcome.FAILED);
        System.out.println(ConsoleLog.INDENT + "toilet status -> " + toilet.getInspectionSummary());

        System.out.println();
        System.out.println("The show is deliberately not Inspectable: there is no machinery on the");
        System.out.println("stage to check, so a line such as the following would not compile:");
        System.out.println(ConsoleLog.INDENT + "dan.performInspection(dolphinShow, InspectionOutcome.PASSED);");
        System.out.println("The interface therefore adds the capability only where it is needed.");
    }

    /* ==================================================================== */
    /* Part 3 - the waiting line                                            */
    /* ==================================================================== */

    /**
     * Demonstrates part 3: joining the line, displaying it in arrival order,
     * serving the visitor at the front and trying to serve an empty line.
     */
    private static void partThreeWaitingLine() {
        printPart("PART 3 - THE WAITING LINE");

        Ride coaster = new Ride(101, "Cyclone Coaster", 4);

        System.out.println("Five visitors join the line, in the order they arrive:");
        coaster.joinLine(new Visitor(2001, "Tom", 24, "Day Pass"));
        coaster.joinLine(new Visitor(2002, "Lily", 31, "Annual Pass"));
        coaster.joinLine(new Visitor(2003, "Jack", 19));
        coaster.joinLine(new Visitor(2004, "Mia", 8, "Child Pass"));
        coaster.joinLine(new Visitor(2005, "Sam", 45, "Day Pass"));

        System.out.println();
        coaster.showWaitingLine();

        System.out.println();
        System.out.println("The visitor at the front is the next to be served:");
        Visitor served = coaster.serveNextVisitor();
        System.out.println(ConsoleLog.INDENT + "serveNextVisitor() returned " + served.summary()
                + ", and " + coaster.lineSize() + " visitor(s) are still waiting.");

        System.out.println();
        coaster.showWaitingLine();

        System.out.println();
        System.out.println("Serving the rest, one at a time, until the line is empty:");
        while (!coaster.isWaitingLineEmpty()) {
            coaster.serveNextVisitor();
        }
        coaster.showWaitingLine();
        System.out.println("Serving an empty line is refused instead of throwing:");
        coaster.serveNextVisitor();
    }

    /* ==================================================================== */
    /* Part 4 - the visit history                                           */
    /* ==================================================================== */

    /**
     * Demonstrates part 4: recording visitors, searching the history, counting it
     * and displaying it in three different orders.
     */
    private static void partFourHistory() {
        printPart("PART 4 - THE VISIT HISTORY");

        Ride coaster = new Ride(101, "Cyclone Coaster", 3);
        Visitor tom = new Visitor(2001, "Tom", 24, "Day Pass");
        Visitor lily = new Visitor(2002, "Lily", 31, "Annual Pass");
        Visitor jack = new Visitor(2003, "Jack", 19);
        Visitor mia = new Visitor(2004, "Mia", 8, "Child Pass");
        Visitor sam = new Visitor(2005, "Sam", 45, "Day Pass");

        System.out.println("Visitors are recorded as they are served (Tom rode twice, so he");
        System.out.println("appears twice: the history counts seats, not people):");
        coaster.recordInHistory(mia);
        coaster.recordInHistory(tom);
        coaster.recordInHistory(lily);
        coaster.recordInHistory(jack);
        coaster.recordInHistory(tom);

        System.out.println();
        System.out.println("Searching the history by visitor:");
        coaster.historyContains(tom);
        coaster.historyContains(sam);

        System.out.println();
        coaster.reportHistorySize();

        System.out.println();
        coaster.showHistory();

        System.out.println();
        coaster.showHistoryByAge();

        System.out.println();
        coaster.showHistoryByNameThenId();

        System.out.println();
        System.out.println("The stored history keeps the order visitors were served: only the");
        System.out.println("copies are sorted, one with Comparable and one with Comparator.");
    }

    /* ==================================================================== */
    /* Part 5 - operating an attraction                                     */
    /* ==================================================================== */

    /**
     * Demonstrates part 5: every refusal of a ride, the batches of a ride, and a
     * show that performs to an empty house.
     */
    private static void partFiveCycles() {
        printPart("PART 5 - OPERATING AN ATTRACTION");

        Staff dan = new Staff(101, "Dan", 29, "Ride Operator");
        Staff ellie = new Staff(102, "Ellie", 34, "Show Host");

        Ride coaster = new Ride(101, "Cyclone Coaster", 3);
        Show dolphinShow = new Show(201, "Dolphin Spectacular", 10);

        System.out.println("A ride with no operator refuses to run, even with visitors waiting:");
        coaster.joinLine(new Visitor(2001, "Tom", 24, "Day Pass"));
        coaster.joinLine(new Visitor(2002, "Lily", 31, "Annual Pass"));
        coaster.runCycle();

        System.out.println();
        dan.assignTo(coaster);
        System.out.println("More visitors join the line now that the ride can run:");
        coaster.joinLine(new Visitor(2003, "Jack", 19));
        coaster.joinLine(new Visitor(2004, "Mia", 8, "Child Pass"));
        coaster.joinLine(new Visitor(2005, "Sam", 45, "Day Pass"));
        coaster.joinLine(new Visitor(2006, "Zoe", 27, "Day Pass"));
        coaster.joinLine(new Visitor(2007, "Eli", 52, "Annual Pass"));

        System.out.println();
        System.out.println("The ride serves 3 visitors per cycle. Cycles before: " + coaster.getCyclesRun());
        coaster.runCycle();
        coaster.runCycle();
        coaster.runCycle();
        System.out.println("Cycles after: " + coaster.getCyclesRun());

        System.out.println();
        System.out.println("With the line empty the ride refuses to run again:");
        coaster.runCycle();

        System.out.println();
        System.out.println("A ride that is closed for inspection refuses to run as well:");
        coaster.joinLine(new Visitor(2008, "Nina", 22, "Day Pass"));
        dan.startInspection(coaster);
        coaster.runCycle();
        dan.finishInspection(coaster, InspectionOutcome.PASSED);
        System.out.println("Once the inspection is recorded the waiting visitor is served:");
        coaster.runCycle();

        System.out.println();
        coaster.showWaitingLine();
        coaster.showHistory();
        coaster.reportHistorySize();
        System.out.println(ConsoleLog.INDENT + coaster.tag() + " ran " + coaster.getCyclesRun()
                + " cycle(s) today.");

        System.out.println();
        System.out.println("A show runs whenever it has an operator - the queue is not part of its rule:");
        ellie.assignTo(dolphinShow);
        dolphinShow.joinLine(new Visitor(2001, "Tom", 24, "Day Pass"));
        dolphinShow.joinLine(new Visitor(2004, "Mia", 8, "Child Pass"));
        System.out.println(ConsoleLog.INDENT + "cycles before: " + dolphinShow.getCyclesRun());
        dolphinShow.runCycle();
        System.out.println(ConsoleLog.INDENT + "the house is empty now, but the show still performs:");
        dolphinShow.runCycle();
        System.out.println(ConsoleLog.INDENT + "cycles after: " + dolphinShow.getCyclesRun());
        dolphinShow.reportHistorySize();

        System.out.println();
        System.out.println("The same cycle method served both attractions, and each supplied only its");
        System.out.println("own rule: a ride needs somebody waiting, a show never does.");
    }

    /* ==================================================================== */
    /* Part 6 - managing the park                                           */
    /* ==================================================================== */

    /**
     * Demonstrates part 6: registering attractions, looking one up by its
     * identifier, the seats served by each and the distinct visitors of the park.
     */
    private static void partSixPark() {
        printPart("PART 6 - MANAGING THE PARK");

        Staff dan = new Staff(101, "Dan", 29, "Ride Operator");
        Staff ellie = new Staff(102, "Ellie", 34, "Show Host");
        Staff petra = new Staff(103, "Petra", 41, "Carousel Operator");

        Park park = new Park("Sunshine Theme Park");
        Ride coaster = new Ride(101, "Cyclone Coaster", 3);
        Show dolphinShow = new Show(201, "Dolphin Spectacular", 10);
        Ride carousel = new Ride(301, "Carousel", 4);

        System.out.println("Attractions are registered; the identifier is the key of the park:");
        park.register(coaster);
        park.register(dolphinShow);
        park.register(carousel);
        System.out.println("A second attraction with an identifier that is already used is rejected:");
        park.register(new Ride(101, "Second Coaster", 2));

        dan.assignTo(coaster);
        ellie.assignTo(dolphinShow);
        petra.assignTo(carousel);

        System.out.println();
        System.out.println("Some visitors are served, and Tom attends three attractions:");
        coaster.joinLine(new Visitor(2001, "Tom", 24, "Day Pass"));
        coaster.joinLine(new Visitor(2002, "Lily", 31, "Annual Pass"));
        coaster.joinLine(new Visitor(2003, "Jack", 19));
        coaster.joinLine(new Visitor(2004, "Mia", 8, "Child Pass"));
        coaster.runCycle();
        coaster.runCycle();

        dolphinShow.joinLine(new Visitor(2001, "Tom", 24, "Day Pass"));
        dolphinShow.joinLine(new Visitor(2005, "Sam", 45, "Day Pass"));
        dolphinShow.runCycle();

        carousel.joinLine(new Visitor(2001, "Tom", 24, "Day Pass"));
        carousel.joinLine(new Visitor(2004, "Mia", 8, "Child Pass"));
        carousel.runCycle();

        System.out.println();
        park.reportVisitorCounts();

        System.out.println();
        System.out.println("An attraction is looked up directly by its identifier, not by searching:");
        Attraction found = park.findById(201);
        if (found != null) {
            System.out.println(THIN);
            System.out.println(found);
            System.out.println(THIN);
        }
        park.findById(999);

        System.out.println();
        park.countDistinctVisitors();
        System.out.println(CONSOLE_NOTE + "five different people were served, but Tom was served three times,");
        System.out.println(CONSOLE_NOTE + "so the park reports 5 distinct visitors out of 8 seats.");
    }

    /* ==================================================================== */
    /* Part 7 - backing up and restoring the park                           */
    /* ==================================================================== */

    /**
     * Demonstrates part 7: saving the park, reading it back, comparing the two, and
     * surviving a missing and a damaged file.
     */
    private static void partSevenBackup() {
        printPart("PART 7 - BACKING UP AND RESTORING THE PARK");

        Park original = new Park("Backup Demo Park");
        Ride coaster = new Ride(101, "Cyclone Coaster", 3);
        Show dolphinShow = new Show(201, "Dolphin Spectacular", 5);
        Staff dan = new Staff(101, "Dan", 29, "Ride Operator");
        Staff ellie = new Staff(102, "Ellie", 34, "Show Host");

        System.out.println("A park is built with visitors waiting and visitors already served:");
        original.register(coaster);
        original.register(dolphinShow);
        dan.assignTo(coaster);
        ellie.assignTo(dolphinShow);

        // Build a park that has something worth saving: visitors waiting and
        // visitors already served in both attractions.
        coaster.joinLine(new Visitor(2001, "Tom", 24, "Day Pass"));
        coaster.joinLine(new Visitor(2002, "Lily", 31, "Annual Pass"));
        coaster.joinLine(new Visitor(2003, "Jack", 19));
        coaster.joinLine(new Visitor(2004, "Mia", 8, "Child Pass"));
        coaster.joinLine(new Visitor(2005, "Sam", 45, "Day Pass"));
        coaster.runCycle();
        coaster.runCycle();
        coaster.joinLine(new Visitor(2006, "Zoe", 27, "Day Pass"));
        coaster.joinLine(new Visitor(2007, "Eli", 52, "Annual Pass"));

        dolphinShow.joinLine(new Visitor(2001, "Tom", 24, "Day Pass"));
        dolphinShow.joinLine(new Visitor(2004, "Mia", 8, "Child Pass"));
        dolphinShow.joinLine(new Visitor(2003, "Jack", 19));
        dolphinShow.runCycle();
        dolphinShow.joinLine(new Visitor(2008, "Nina", 22, "Day Pass"));

        // One file holds the whole park: one open and one close, and a snapshot
        // that cannot be half written across several files.
        File backupFile = new File(BACKUP_FOLDER + File.separator + "a2-park-backup.txt");
        System.out.println("Saving the whole park to one text file:");
        boolean saved = original.saveToFile(backupFile);
        if (saved) {
            showFile(backupFile);
        }

        System.out.println();
        System.out.println("Reading the file back into a fresh park:");
        Park restored = Park.loadFromFile(backupFile);
        System.out.println();
        compareParks(original, restored);
        System.out.println();
        System.out.println("The counts of the two parks:");
        original.countDistinctVisitors();
        restored.countDistinctVisitors();

        System.out.println();
        System.out.println("The restored park is a working park, not just stored data: a restored ride");
        System.out.println("still has its operator, its line and its cycle counter, so it can run again:");
        Attraction restoredRide = attractionById(restored, 101);
        if (restoredRide != null) {
            restoredRide.runCycle();
            System.out.println(ConsoleLog.INDENT + "the restored ride has now run "
                    + restoredRide.getCyclesRun() + " cycle(s) and served "
                    + restoredRide.historySize() + " seat(s), and " + restoredRide.lineSize()
                    + " visitor(s) are still waiting.");
        }

        System.out.println();
        System.out.println("A missing file is reported and the program carries on with an empty park:");
        Park fromMissingFile = Park.loadFromFile(new File(BACKUP_FOLDER + File.separator
                + "a2-no-such-backup.txt"));
        System.out.println(ConsoleLog.INDENT + "the park from a missing file holds "
                + fromMissingFile.size() + " attraction(s).");

        System.out.println();
        System.out.println("A damaged file is reported line by line, and the good lines are still");
        System.out.println("restored, so one bad record does not cost the whole park:");
        File damagedFile = new File(BACKUP_FOLDER + File.separator + "a2-damaged-backup.txt");
        boolean written = writeTextFile(damagedFile,
                "# a deliberately damaged copy of a park backup",
                "ATTRACTION,Ride,301,Tea Cups,3,0",
                "OPERATOR,301,102,Ellie,34,Ride Operator",
                "QUEUE,301,3001,Zoe,27,Day Pass",
                "QUEUE,301,3002,Age-Is-Not-A-Number,abc,Day Pass",
                "ATTRACTION,Show,999,Broken Show,many,0",
                "QUEUE,3003,3003,Ghost,40,Day Pass",
                "VISITOR,301,3004,Unknown Record,30,Day Pass",
                "HISTORY,301,3005,Eli,33",
                "ATTRACTION,Show,401,Magic Show,10,1",
                "HISTORY,401,3006,Nina,22,Child Pass");
        if (written) {
            Park fromDamagedFile = Park.loadFromFile(damagedFile);
            System.out.println();
            System.out.println("What survived the damaged file:");
            fromDamagedFile.reportVisitorCounts();
            System.out.println();
            System.out.println("The Tea Cups kept their queue, but the one visitor whose age was");
            System.out.println("damaged was dropped; the Magic Show was restored completely; the five");
            System.out.println("lines that could not be read were skipped, each with its reason above.");
        }
    }

    /* ==================================================================== */
    /* Part 8 - running the park concurrently                               */
    /* ==================================================================== */

    /**
     * Demonstrates part 8: two attractions running their cycles at the same time on
     * a thread pool, reporting into one park-wide total.
     */
    private static void partEightConcurrency() {
        printPart("PART 8 - RUNNING THE PARK CONCURRENTLY");

        Staff dan = new Staff(101, "Dan", 29, "Ride Operator");
        Staff ellie = new Staff(102, "Ellie", 34, "Show Host");

        Park park = new Park("Concurrent Park");
        Ride coaster = new Ride(101, "Cyclone Coaster", 3);
        Show dolphinShow = new Show(201, "Dolphin Spectacular", 10);
        park.register(coaster);
        park.register(dolphinShow);
        dan.assignTo(coaster);
        ellie.assignTo(dolphinShow);

        // Twelve visitors wait for the ride and three for the show, so the two
        // attractions have different amounts of work to do.
        String[] rideQueue = {"Tom", "Lily", "Jack", "Mia", "Sam", "Zoe", "Eli", "Nina",
            "Omar", "Ruby", "Kai", "Ivy"};
        for (int index = 0; index < rideQueue.length; index++) {
            coaster.joinLine(new Visitor(3001 + index, rideQueue[index], 20 + index, "Day Pass"));
        }
        dolphinShow.joinLine(new Visitor(4001, "Ben", 33, "Day Pass"));
        dolphinShow.joinLine(new Visitor(4002, "Ada", 28, "Annual Pass"));
        dolphinShow.joinLine(new Visitor(4003, "Max", 12, "Child Pass"));

        ParkTally tally = park.getTally();
        System.out.println("Two attractions, " + coaster.lineSize() + " and " + dolphinShow.lineSize()
                + " visitors waiting, run 4 cycles each at the same time.");
        System.out.println("The park-wide total is shared, so it is guarded by a synchronized method.");

        // A ready-made pool of worker threads: no thread is created by hand, and the
        // main thread can wait for all of the work to finish in one call.
        ExecutorService workers = Executors.newFixedThreadPool(2);
        List<Attraction> running = new ArrayList<>();
        running.add(coaster);
        running.add(dolphinShow);
        try {
            for (Attraction attraction : running) {
                workers.submit(new AttractionRunner(attraction, 4, 60));
            }
            workers.shutdown();
            System.out.println();
            System.out.println("The main thread waits for the workers to finish ...");
            boolean finished = workers.awaitTermination(30, TimeUnit.SECONDS);
            if (!finished) {
                workers.shutdownNow();
                System.out.println(ConsoleLog.INDENT + "the workers did not finish in time and were stopped.");
            }
        } catch (InterruptedException exception) {
            workers.shutdownNow();
            Thread.currentThread().interrupt();
            System.out.println(ConsoleLog.INDENT + "the main thread was interrupted while waiting.");
        }

        System.out.println();
        park.reportVisitorCounts();
        int reported = tally.getTotalServed();
        int counted = countServedByAttraction(running);
        System.out.println();
        System.out.println("Final park-wide total: " + reported + " visitor(s) served.");
        System.out.println("Sum of the attractions' own histories: " + counted + " visitor(s).");
        if (reported == counted) {
            System.out.println("The two agree, so no seat was lost: the synchronized tally counted");
            System.out.println("every cycle of both threads exactly once.");
        } else {
            ConsoleLog.warning(DEMO, "the park-wide total and the histories disagree.");
        }
        System.out.println("Without synchronization, two threads reading the total at the same time");
        System.out.println("would overwrite each other's addition and the total would come out short.");
    }

    /* ==================================================================== */
    /* Helpers used by the demonstration                                    */
    /* ==================================================================== */

    /**
     * Prints the title of the demonstration.
     */
    private static void printTitle() {
        System.out.println(RULE);
        System.out.println("PROG2004 Object Oriented Programming - Assessment 2");
        System.out.println("Theme park attraction and visitor management system");
        System.out.println("Siye Li (25258949)");
        System.out.println(RULE);
        System.out.println();
    }

    /**
     * Prints the banner that starts one part of the brief.
     *
     * @param title title of the part
     */
    private static void printPart(String title) {
        System.out.println();
        System.out.println(RULE);
        System.out.println(title);
        System.out.println(RULE);
        System.out.println();
    }

    /**
     * Prints the closing banner of the demonstration.
     */
    private static void printFooter() {
        System.out.println();
        System.out.println(RULE);
        System.out.println("END OF DEMONSTRATION - all eight parts of the brief were exercised.");
        System.out.println(RULE);
    }

    /**
     * Describes a list of visitors in one line.
     *
     * @param visitors visitors to describe
     * @return for example "Tom [2001] (24), Lily [2002] (31)"
     */
    private static String describeVisitors(List<Visitor> visitors) {
        StringBuilder text = new StringBuilder();
        for (Visitor visitor : visitors) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append(visitor.summary()).append(" (").append(visitor.getAge()).append(')');
        }
        return text.toString();
    }

    /**
     * Prints one "label -> value" line, so a group of small checks lines up.
     *
     * @param label what was asked
     * @param value the answer
     * @return the formatted line
     */
    private static String labelled(String label, Object value) {
        return ConsoleLog.INDENT + String.format("%-42s -> %s", label, value);
    }

    /**
     * Prints the contents of a text file, so the format of the backup can be seen.
     *
     * @param file file to print
     */
    private static void showFile(File file) {
        System.out.println(ConsoleLog.INDENT + "the file " + file.getPath() + " holds:");
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(ConsoleLog.INDENT + ConsoleLog.INDENT + line);
            }
        } catch (IOException exception) {
            ConsoleLog.warning(DEMO, "the file could not be read back: " + exception.getMessage());
        }
    }

    /**
     * Writes a small text file, used to create the damaged backup of part 7.
     *
     * @param file  file to write
     * @param lines lines to write, one per line
     * @return true when the file was written
     */
    private static boolean writeTextFile(File file, String... lines) {
        File folder = file.getParentFile();
        if (folder != null && !folder.exists() && !folder.mkdirs()) {
            ConsoleLog.warning(DEMO, "the folder " + folder.getPath() + " could not be created.");
            return false;
        }
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
            return true;
        } catch (IOException exception) {
            ConsoleLog.warning(DEMO, "the damaged test file could not be written: "
                    + exception.getMessage());
            return false;
        }
    }

    /**
     * Compares a park with the park that was read back from the file, attraction by
     * attraction, and prints whether everything matches.
     *
     * @param original park that was saved
     * @param restored park that was read back
     */
    private static void compareParks(Park original, Park restored) {
        System.out.println("Comparing the saved park with the restored park:");
        for (Attraction before : original.getAttractions()) {
            Attraction after = attractionById(restored, before.getId());
            System.out.println(CONSOLE_NOTE + before.tag());
            if (after == null) {
                System.out.println(CONSOLE_NOTE + ConsoleLog.INDENT + "result           : MISSING after the restore");
                continue;
            }
            boolean same = before.getSeatsPerCycle() == after.getSeatsPerCycle()
                    && operatorText(before).equals(operatorText(after))
                    && idsOf(before.getWaitingVisitors()).equals(idsOf(after.getWaitingVisitors()))
                    && idsOf(before.getServedVisitors()).equals(idsOf(after.getServedVisitors()))
                    && before.getCyclesRun() == after.getCyclesRun();
            System.out.println(CONSOLE_NOTE + ConsoleLog.INDENT + "seats per cycle  : "
                    + before.getSeatsPerCycle() + " = " + after.getSeatsPerCycle());
            System.out.println(CONSOLE_NOTE + ConsoleLog.INDENT + "operator         : "
                    + operatorText(before) + " = " + operatorText(after));
            System.out.println(CONSOLE_NOTE + ConsoleLog.INDENT + "waiting line     : "
                    + before.lineSize() + " = " + after.lineSize() + "  (" + idsOf(before.getWaitingVisitors())
                    + ") = (" + idsOf(after.getWaitingVisitors()) + ")");
            System.out.println(CONSOLE_NOTE + ConsoleLog.INDENT + "visit history    : "
                    + before.historySize() + " = " + after.historySize() + "  ("
                    + idsOf(before.getServedVisitors()) + ") = (" + idsOf(after.getServedVisitors()) + ")");
            System.out.println(CONSOLE_NOTE + ConsoleLog.INDENT + "cycles run       : "
                    + before.getCyclesRun() + " = " + after.getCyclesRun());
            System.out.println(CONSOLE_NOTE + ConsoleLog.INDENT + "result           : "
                    + (same ? "MATCH" : "DIFFERENT"));
        }
    }

    /**
     * Finds an attraction of a park by its identifier without writing to the log,
     * which {@link Park#findById(int)} does.
     *
     * @param park park to search
     * @param id   identifier to look for
     * @return the attraction, or null when the park does not hold it
     */
    private static Attraction attractionById(Park park, int id) {
        for (Attraction attraction : park.getAttractions()) {
            if (attraction.getId() == id) {
                return attraction;
            }
        }
        return null;
    }

    /**
     * Describes the operator of an attraction in one short string.
     *
     * @param attraction attraction to describe
     * @return the operator summary, or "none" when nobody operates it
     */
    private static String operatorText(Attraction attraction) {
        return attraction.getOperator() == null ? "none" : attraction.getOperator().summary();
    }

    /**
     * Lists the identifiers of visitors in the order they appear in a collection.
     *
     * @param visitors visitors to list
     * @return for example "2001, 2002, 2003"
     */
    private static String idsOf(List<Visitor> visitors) {
        StringBuilder text = new StringBuilder();
        for (Visitor visitor : visitors) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append(visitor.getId());
        }
        return text.toString();
    }

    /**
     * Adds up the seats the given attractions have in their histories, so the
     * park-wide total can be checked against them.
     *
     * @param attractions attractions to add up
     * @return the total number of seats recorded in their histories
     */
    private static int countServedByAttraction(List<Attraction> attractions) {
        int total = 0;
        for (Attraction attraction : attractions) {
            total += attraction.historySize();
        }
        return total;
    }
}
