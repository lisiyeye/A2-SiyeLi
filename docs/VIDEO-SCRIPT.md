# Five-minute video — read-aloud script

Record this in one take. It comes to about 4 minutes 30 seconds at a normal pace, which leaves room for
switching screens and still finishes under five minutes. Bracketed lines are stage directions: do not read
them out.

Before you press record, read [`RECORDING-GUIDE.md`](RECORDING-GUIDE.md) — it lists what to open, which
recorder to use, and how to upload the result. Open these tabs in this order: `AssignmentTwo.java`,
`Person.java`, `Attraction.java`, `Ride.java`, `Inspectable.java`, `Park.java`, `ParkBackup.java`,
`ParkTally.java`, plus a terminal that has already run `run.bat`.

## 0:00 — Introduction

> Hi, I'm Siye Li. This is my Assessment 2 for PROG2004: a theme park attraction and visitor management
> system in Java. There is no user interface, so every method that changes something prints a log line,
> and that console output is how you see the system working. My main method has eight sections, one for
> each part of the brief.

*[Show the eight comment banners in `AssignmentTwo.main`.]*

## 0:24 — Part 1: abstraction and encapsulation

> Part 1 models the people. `Person` is abstract: the park has no generic person, only staff and
> visitors, so it cannot be instantiated, and every subclass must say what it is. That is abstraction.
>
> Every field is private and final, with getters but no setters, and constructors validate before storing,
> so an invalid person cannot exist. That is encapsulation — the log shows three rejected objects.
>
> `equals` and `hashCode` compare the ID and the class, so two objects for visitor 2001 are the same
> person; the history and the park rely on that later. And `Visitor` is `Comparable` by age, so visitors
> sort without extra code.

*[Point at `requirePositiveId`, then `equals`, then `Visitor.compareTo`.]*

## 1:06 — Part 2: inheritance and polymorphism

> Everything a ride and a show share is in the abstract `Attraction`: identifier, name, seats per cycle,
> line, history, operator and counter. That is inheritance — written once.
>
> The cycle is a template method: `runCycle` is final and asks whether it may run, takes a batch into the
> history, counts it and reports it. Subclasses supply only `reasonCycleMayNotRun`. A ride answers no
> operator, closed for inspection, or nobody waiting. A show answers only no operator, because a
> performance goes ahead to an empty house. One call, two behaviours: polymorphism.

*[Show `Attraction.runCycle`, then the rule in `Ride`, then the rule in `Show`.]*

## 1:42 — Part 2: the inspection contract

> A ride must be inspected, and so must a toilet — but a toilet is not an attraction, so they share no
> ancestor. Java's answer is an interface. `Inspectable` declares only what every inspectable thing can
> do: close while inspected, record the outcome and reopen, and report its status. Nothing about queues,
> because a toilet has none.
>
> `Staff.performInspection` takes an `Inspectable`, so one method inspects both. `Show` deliberately does
> not implement it, so that call would not compile. The closure machine is `InspectionRecord`, owned by
> both — composition where inheritance is impossible. In the log the ride closes, refuses to run, refuses
> a visitor, then reopens.

*[Show `Inspectable`, then `Toilet`, then the repair lines in the console.]*

## 2:24 — Parts 3 and 4: the collections

> The waiting line is a `Queue` on a `LinkedList`: first in, first served, constant time at both ends. A
> list would shift elements; a priority queue would reorder the line.
>
> The history is an `ArrayList`: the same visitor may appear again, because it counts seats, not people.
> A `Set` would destroy the seat count.
>
> The park holds its attractions in a `Map` keyed by ID, so a lookup is one step. Distinct visitors go
> into a `HashSet`, which uses `equals` and `hashCode`, so a visitor who attended three attractions counts
> once.
>
> The second history order is a `Comparator`, because a class has only one natural ordering and `Visitor`
> spends it on age.

*[Show the `Queue` and `List` fields, then `NAME_THEN_ID`, then the `Map` and `Set` in `Park.java`.]*

## 3:09 — Part 5: running a cycle

> A ride refuses with no operator, with an empty line, and while closed for inspection. A show admits two
> visitors, then performs to an empty house — and that empty performance still counts as a cycle.

*[Run Part 5; point at the three REFUSED lines and the "empty house" line.]*

## 3:23 — Part 7: saving and restoring

> The park is saved to one text file, one record per line, with try-with-resources, so the file closes on
> every path. A missing file gives a warning and an empty park; a malformed line is reported and skipped,
> so one bad record does not cost the rest. The comparison then shows MATCH for
> operator, queue, history and cycles.

*[Show the `catch` inside the read loop, then the MATCH report.]*

## 3:46 — Part 8: concurrency

> Finally, both attractions run at the same time. Each one's cycles are a `Runnable` handed to a fixed
> thread pool, and main waits with shutdown and await termination — you can see the two threads
> interleaving here.
>
> The park-wide total is the only shared mutable state. Adding to an `int` is read, add, write, so an
> update can be lost; `ParkTally` makes both the update and the read `synchronized`. The proof is at the
> end: the park-wide total and the sum of both histories both come out at fifteen.

*[Point at `ExecutorService`, then `recordServed`, then the final total.]*

## 4:22 — Close

> The design notes — why each collection, why the interface, why one file — are in the README and the
> Word document. Thank you.

## Word budget, so you know where the time goes

| Section | Words | Time at 150 wpm |
| --- | --- | --- |
| Introduction | 60 | 0:24 |
| Part 1: abstraction and encapsulation | 106 | 0:42 |
| Part 2: inheritance and polymorphism | 89 | 0:36 |
| Part 2: the inspection contract | 106 | 0:42 |
| Parts 3 and 4: the collections | 112 | 0:45 |
| Part 5: running a cycle | 36 | 0:14 |
| Part 7: saving and restoring | 58 | 0:23 |
| Part 8: concurrency | 89 | 0:36 |
| Close | 24 | 0:10 |
| **Total** | **680** | **4:32** |

If your recording reaches 4:50 and you are not finished, skip two clauses: in Part 7 the words "with
try-with-resources, so the file closes on every path", and in Parts 3 and 4 the sentence "A list would
shift elements; a priority queue would reorder the line." They are useful but not worth going over time.

## Checklist before you stop recording

- [ ] The four pillars were each pointed at in the code: abstraction, encapsulation, inheritance, polymorphism
- [ ] The five collections were each named with a reason: `Queue`, `ArrayList`, `Map`, `HashSet`, `Comparator`
- [ ] The code is readable on screen and the console output is visible
- [ ] The video is under five minutes
