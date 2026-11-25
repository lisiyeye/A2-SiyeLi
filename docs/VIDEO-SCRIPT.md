# Five-minute video — read-aloud script

Record this in one take. The words are written to be spoken at a normal pace and come to about five
minutes; the bracketed lines are stage directions, do not read them out.

Open these before you press record: `AssignmentTwo.java`, `Person.java`, `Attraction.java`, `Ride.java`,
`Inspectable.java`, `Toilet.java`, `Park.java`, `ParkBackup.java`, `ParkTally.java`, and a console window
that has already run `run.bat`. Keep `docs/sample-output.txt` open if scrolling the live console is
awkward.

## 0:00 — Introduction (20 seconds)

> Hi, my name is Siye Li. This is my Assessment 2 for PROG2004: a theme park attraction and visitor
> management system in Java. There is no user interface — the brief asks for the design — so every method
> that changes something prints a log line, and that console output is how you see the system working.
> My `main` method is split into the eight parts of the brief, and I'll go through them in order.

*[Show `AssignmentTwo.main` and point at the eight comment banners.]*

## 0:20 — Part 1: abstraction and encapsulation (40 seconds)

> Part 1 models the people. `Person` is abstract: the park has no generic person, only staff and visitors,
> so `new Person(...)` does not compile, and every subclass has to say what it is.
>
> All state is private and final, and every constructor validates before it stores anything: the ID must be
> positive, the name not blank, the age between 0 and 120. There are getters but no setters, so an invalid
> person cannot exist and one cannot be changed behind its back. That is encapsulation — you can see the
> three rejections in the first part of the log.
>
> Two more decisions live here. `equals` and `hashCode` compare the ID and the exact class, so two objects
> describing visitor 2001 are the same person, and that rule is what collections use in parts 4 and 6.
> And `Visitor` implements `Comparable`, ordering by age with the ID breaking a tie, so visitors sort
> without any extra code at the call site.

*[Point at `requirePositiveId`, then at `equals`, then run the Part 1 section and show the three
"[rejected]" lines.]*

## 1:00 — Part 2: inheritance and polymorphism (45 seconds)

> For the attractions I put everything a ride and a show share in the abstract class `Attraction`:
> the identifier, the name, the seats per cycle, the waiting line, the history, the operator and the
> cycle counter. Any new kind of attraction inherits all of it and writes only what differs.
>
> What differs is the rule for running a cycle. `runCycle` is final and fixed: ask whether a cycle may run,
> take the next batch out of the line, move it into the history, count the cycle and report it. The only
> abstract piece is `reasonCycleMayNotRun`. `Ride` answers no operator, closed for inspection, nobody
> waiting. `Show` answers only no operator, because a performance goes ahead in front of an empty house.
>
> That is the template method pattern, and it is polymorphism: one call, two behaviours, chosen by the
> object rather than by an if statement.

*[Show `Attraction.runCycle` and `Ride.reasonCycleMayNotRun`, then `Show.reasonCycleMayNotRun`.]*

## 1:45 — Part 2: the inspection contract (35 seconds)

> A ride must be inspected, and so must a toilet — but a toilet is not an attraction, so the two share no
> ancestor and inheritance cannot express the shared idea. Java's answer is an interface. `Inspectable`
> declares only what every inspectable thing must do: say what it is, be closed while an inspection is
> under way, record the outcome and reopen, and report its status. Nothing about queues or cycles, because
> a toilet has neither.
>
> `Staff.performInspection` takes an `Inspectable`, so one method inspects a ride and a toilet alike.
> `Show` deliberately does not implement it, so calling it on a show would not compile. The closure state
> machine lives in `InspectionRecord`, which both classes own: composition where inheritance is impossible.
>
> In the log you can see the ride close, refuse to run and refuse a visitor, then reopen when the outcome
> is recorded.

*[Run the Part 2 section; point at the "REFUSED" lines and the inspection status.]*

## 2:20 — Parts 3 and 4: queues, lists and two orderings (40 seconds)

> The waiting line is a `Queue`, implemented by `LinkedList`: first in, first served, constant time at
> both ends, and no limit. A list would shift every visitor on removal, and a priority queue would reorder
> the line, which the brief forbids.
>
> The history is an `ArrayList`, because it grows freely, keeps serving order, and the same visitor may
> appear several times: a history counts seats, not people. A set here would destroy the seat count.
>
> Searching it uses `contains`, which calls the `equals` I wrote in part 1. And the two orders: age uses
> the one natural ordering from `Comparable`, while name then ID cannot use `compareTo`, because a class
> has only one, so it is supplied as a separate `Comparator`.

*[Show `Queue<Visitor> waitingLine`, `List<Visitor> visitHistory`, then the `NAME_THEN_ID` comparator and
the three history listings in the console.]*

## 3:00 — Part 5: the refusals (25 seconds)

> Part 5 drives the cycle. Every refusal is exercised: a ride with no operator, a ride whose line is empty,
> and a ride closed for inspection. Then the show: it admits two visitors, then performs to an empty house
> — and that empty performance still counts as a cycle, because the rule only asks for an operator.

*[Run Part 5; point at the three REFUSED lines and the "empty house" line.]*

## 3:25 — Part 6: map and set (30 seconds)

> The park keeps its attractions in a map keyed by the identifier, so a lookup by ID is one step instead of
> a search. For the distinct visitor count I add every history to a `HashSet`: the set decides duplicates
> with `equals` and `hashCode`, so a visitor who attended three attractions is counted once.
>
> That is the same visitor rule doing a different job, and it is why eight seats come out as five distinct
> people. The two collections look similar and behave completely differently, which is exactly why the
> history cannot be a set.

*[Show `Map<Integer, Attraction>` and `Set<Visitor> distinct`, then the count in the console.]*

## 3:55 — Part 7: file input and output (30 seconds)

> The whole park is saved to one text file, one record per line, comma separated, with a comment header.
> Both the writer and the reader are opened in a try-with-resources statement, so the file is closed on
> every path, success or failure.
>
> Failures are handled rather than thrown at the user: a missing file gives a warning and an empty park,
> and a malformed line is reported with its line number and the reason, then skipped — one bad record does
> not cost the rest of the data. In the log five damaged lines are each rejected for a different reason,
> and everything else is restored, line by line, including the operators and both histories.

*[Run Part 7, show the MATCH comparison, then the five skipped lines.]*

## 4:25 — Part 8: concurrency (30 seconds)

> Finally, the two attractions run at the same time. Each one's cycles are a `Runnable` handed to a fixed
> thread pool, and the main thread waits with shutdown and await termination, so nothing is printed before
> the work is finished. You can see the two worker threads interleaving in the log.
>
> The park-wide total is the only shared mutable state. Adding to an int is read, add, write, so two
> threads can lose an update; `ParkTally` makes both the update and the read synchronized, so one worker at
> a time is inside the counter. The proof is in the output: the park-wide total and the sum of both
> histories both come out at fifteen.

*[Run Part 8; point at the interleaved thread names, then the final total and the check.]*

## 4:55 — Close (10 seconds)

> The written design notes — why each collection, why the interface, why one file — are in the README.
> Thank you for watching.

## Recording checklist

* [ ] 1920×1080, editor font size about 18 so the code is readable on a phone
* [ ] Notifications off, no personal windows on screen
* [ ] One take is enough: read the paragraphs, scroll to the file named in the bracket
* [ ] Check the stopwatch before recording; the script is about 4 minutes 55 seconds spoken
* [ ] Export as MP4, upload to your SCU OneDrive, share link "Anyone with the link can view", paste into
      the Blackboard submission comments

## If you are running short of time

Drop the Part 3/4 ordering detail and the Part 7 paragraph first — but keep the four pillars, the
`Inspectable` explanation and the `synchronized` explanation, because those carry the most marks.
