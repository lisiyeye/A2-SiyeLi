/**
 * The job handed to one worker thread in part 8: run a number of cycles of one
 * attraction.
 *
 * <p>The park can hand one of these to a thread pool and forget about it. The
 * attraction itself is unchanged: it still decides whether a cycle may run, and it
 * still reports every seat it serves to the park-wide {@link ParkTally}, which is
 * the only state shared between the workers.</p>
 *
 * <p>Each attraction is handled by exactly one worker, so its own waiting line,
 * history and cycle counter are only touched by that one thread. The shared total
 * is the part that needs synchronising, and that is done inside
 * {@link ParkTally}.</p>
 */
public class AttractionRunner implements Runnable {

    /** Attraction whose cycles this job runs. */
    private final Attraction attraction;

    /** How many cycles to run. */
    private final int cycles;

    /** How long to wait between cycles, so the threads visibly overlap. */
    private final long pauseMillis;

    /**
     * Creates a job for one attraction.
     *
     * @param attraction  attraction to operate
     * @param cycles      cycles to run, must be greater than zero
     * @param pauseMillis pause between two cycles in milliseconds, zero for none
     * @throws IllegalArgumentException if the attraction is null or the counts are invalid
     */
    public AttractionRunner(Attraction attraction, int cycles, long pauseMillis) {
        if (attraction == null) {
            throw new IllegalArgumentException("A runner needs an attraction to operate.");
        }
        if (cycles <= 0) {
            throw new IllegalArgumentException("A runner must run at least one cycle but was asked for " + cycles + ".");
        }
        if (pauseMillis < 0) {
            throw new IllegalArgumentException("The pause between cycles cannot be negative.");
        }
        this.attraction = attraction;
        this.cycles = cycles;
        this.pauseMillis = pauseMillis;
    }

    /**
     * Runs the cycles of this attraction on whichever thread the pool chose.
     */
    @Override
    public void run() {
        String worker = Thread.currentThread().getName();
        ConsoleLog.info(worker, "started " + cycles + " cycle(s) for " + attraction.tag() + ".");
        for (int cycle = 1; cycle <= cycles; cycle++) {
            ConsoleLog.info(worker, attraction.tag() + ", cycle " + cycle + " of " + cycles + ":");
            attraction.runCycle();
            pause();
        }
        ConsoleLog.info(worker, "finished " + attraction.tag() + " after " + cycles + " cycle(s).");
    }

    /**
     * Waits between two cycles so that the other workers really do run at the same
     * time instead of finishing before the next thread starts.
     */
    private void pause() {
        if (pauseMillis == 0) {
            return;
        }
        try {
            Thread.sleep(pauseMillis);
        } catch (InterruptedException exception) {
            // Somebody asked this worker to stop: remember that and leave the loop
            // instead of swallowing the interruption.
            Thread.currentThread().interrupt();
            ConsoleLog.warning(Thread.currentThread().getName(), "was interrupted while waiting.");
        }
    }
}
