# A2-s_li_81 — Theme Park Attraction and Visitor Management System

| | |
| --- | --- |
| Student | Siye Li (25258949) |
| Course work | PROG2004 Object Oriented Programming, Assessment 2 (60%) |
| Language | Java, standard library only, no third-party libraries |
| Entry point | `src/AssignmentTwo.java` (the scripted demonstration) |
| Built and run with | JDK 26; the code only needs Java 8 language features |

A class backbone for a theme park: staff who operate and inspect things, visitors who queue for and
take part in attractions, rides and shows that serve their visitors in cycles, a park that holds all
of the attractions, a backup file that survives a restart, and attractions that run at the same time
on a thread pool. There is no user interface and no menu — as the brief says, the design is the
deliverable, and `AssignmentTwo` proves that the design works by creating objects, driving their
behaviour and printing a clear log line for everything that happens.

## How to run

Windows, one click:

```bat
run.bat
```

or from any terminal with a JDK on `PATH`:

```bat
javac -encoding UTF-8 -Xlint:all -d bin src\*.java
java -cp bin AssignmentTwo
```

The program prints its log to the console and writes two files into `backup\`
(`a2-park-backup.txt` and `a2-damaged-backup.txt`), so run it from the project folder.
A full transcript of one run is in [`docs/sample-output.txt`](docs/sample-output.txt) and can be
opened next to the console while recording the video; the video itself is planned in
[`docs/VIDEO-OUTLINE.md`](docs/VIDEO-OUTLINE.md) and scripted word for word in
[`docs/VIDEO-SCRIPT.md`](docs/VIDEO-SCRIPT.md).

## The eight parts of the brief

| Part | What the brief asks for | Where it is implemented | Demonstrated in |
| --- | --- | --- | --- |
| 1 | A class for staff and a class for visitors | `Person` (abstract), `Staff`, `Visitor` | `partOnePeople()` |
| 2 | The attraction family, the toilet, the inspection contract | `Attraction`, `Ride`, `Show`, `Toilet`, `Inspectable`, `InspectionRecord` | `partTwoAttractions()` |
| 3 | The waiting line | `Attraction` (`Queue<Visitor>`) | `partThreeWaitingLine()` |
| 4 | The visit history, in two orders | `Attraction` (`List<Visitor>`, `Comparator`) | `partFourHistory()` |
| 5 | Running a cycle, each kind in its own way | `Attraction.runCycle()` + `Ride` / `Show` rules | `partFiveCycles()` |
| 6 | The park: lookup by ID, seats, distinct visitors | `Park` (`Map`, `Set`) | `partSixPark()` |
| 7 | Save and restore, surviving bad files | `ParkBackup` (`BufferedReader` / `BufferedWriter`) | `partSevenBackup()` |
| 8 | Several attractions at the same time | `ParkTally` (`synchronized`), `AttractionRunner`, `ExecutorService` | `partEightConcurrency()` |

`AssignmentTwo.main` is split into exactly these eight sections, each opened by a comment banner, so
the order of the console output follows the order of the brief.

## Class map

```text
Person (abstract)                          Inspectable (interface)
 |- Staff ....... performInspection(...)     |- Ride  (extends Attraction)
 '- Visitor .... Comparable, identity by ID  '- Toilet

Attraction (abstract)
 |- Ride  implements Inspectable, closed while inspected
 '- Show  not Inspectable, runs to an empty house

InspectionRecord (composition)  ....... owned by Ride and by Toilet
InspectionOutcome (enum)   ............. PASSED / FAILED

Park  -- Map<Integer, Attraction>, distinct visitors via HashSet
 |-- ParkTally  (synchronized park-wide total)
 '-- ParkBackup (one text file, save and load)

AttractionRunner (Runnable) --> Attraction     (one worker per attraction)
ConsoleLog ................. the only console writer
AssignmentTwo .............. the demonstration
```

## Files and their design point

| File | Kind | Responsibility and design point |
| --- | --- | --- |
| `Person.java` | abstract class | The three things every person has — ID, name, age — validated once, printed once, and the identity rule (`equals`/`hashCode` by ID **and** class). |
| `Staff.java` | concrete type | Job title, the operator link (`assignTo` / `removeFrom`) and the inspection methods; the one that accepts `Inspectable`. |
| `Visitor.java` | concrete type, `Comparable` | Ticket type, a default-ticket constructor, and the age ordering as its natural order. |
| `Attraction.java` | abstract class | Everything rides and shows share: ID, name, seats per cycle, the `Queue` line, the `List` history, the operator, the cycle counter — and the `final` cycle algorithm that calls the subclass rule. |
| `Ride.java` | subclass + `Inspectable` | Its own cycle rule (operator, not closed, somebody waiting) and the inspection contract, delegating state to an `InspectionRecord`. |
| `Show.java` | subclass | Its own cycle rule: an operator is the only condition, because a performance goes ahead to an empty house. |
| `Toilet.java` | `Inspectable`, not an attraction | The proof that the inspection contract is independent of the attraction hierarchy. |
| `Inspectable.java` | interface | The shared capability: label, begin, complete, closed?, status. Nothing about running an attraction. |
| `InspectionRecord.java` | helper owned by two unrelated classes | The closure/outcome state machine, written once and reused by composition instead of inheritance. |
| `InspectionOutcome.java` | enum | The two outcomes an inspection can have. |
| `Park.java` | collection manager | Register, look up by ID, seats per attraction, distinct visitors, and the park-wide tally. |
| `ParkBackup.java` | file I/O | One-file snapshot, line-by-line parsing, and graceful handling of a missing, unreadable or damaged file. |
| `ParkTally.java` | shared counter | The park-wide total, with `synchronized` methods so concurrent cycles cannot lose an update. |
| `AttractionRunner.java` | `Runnable` | The unit of work handed to the thread pool: run *n* cycles of one attraction. |
| `ConsoleLog.java` | static helper | One place for the log format (`[source] message`, `OK:`, `WARNING:`, `REFUSED:`). |
| `AssignmentTwo.java` | demo script | The eight parts, in order, with the objects and the narration. |

## Design decisions, part by part

These are the answers to the "Design considerations" the brief lists for each part.

### Part 1 — the park's people

**Why is there an abstract `Person` at all?** Because staff and visitors really do share three things — a
numeric ID, a name and an age — and share the rules that keep them valid, the way they print and the way
they are compared. Writing that once in `Person` means a new kind of person (a contractor, say) inherits
all of it. Making the class abstract is also honest: the park has no "generic person", only staff and
visitors.

**How is controlled access provided?** Every field is `private final`, and each constructor validates its
arguments before it stores them: an ID must be a positive whole number (which is what "digits only"
means as a Java type), a name must not be blank, an age must be between 0 and 120. There are read-only
getters and no setters, so external code can read a person but can never put one into an invalid state.

**How does printing show all the details?** `Person.toString()` is `final` and prints each stored value on
its own labelled line; it ends by appending what `describeAdditionalDetails()` returns, so `Staff` adds a
job title and `Visitor` adds a ticket type. `System.out.println(visitorA)` therefore shows everything,
and a subclass cannot break the layout.

**Are extra constructors worthwhile?** Yes, for both classes. `new Visitor(2003, "Jack", 19)` uses the
day-pass default and `new Staff(103, "Petra", 41)` uses the park-attendant default, so a caller that does
not care about the ticket or the title does not have to invent one.

**What makes two visitors the same person?** The ID. `Person.equals` compares the ID *and* the exact
class, so two objects describing visitor 2001 are the same person, while staff member 101 is never the
same person as visitor 101. `hashCode` uses the ID, so the rule is consistent and a `HashSet` can apply
it — which is exactly what part 6 needs.

**How is the age ordering implemented?** Directly in `Visitor`, which implements `Comparable<Visitor>`:
the age decides and the ID breaks a tie. The tie-break matters, because two visitors of the same age are
different people; without it a sorted collection would treat them as duplicates. A class has only one
natural ordering, which is why part 4 needs a second mechanism for its second order.

### Part 2 — the attractions and their capabilities

**Where does the shared state live, and how is a "generic attraction" prevented?** In the abstract
`Attraction`: identifier, name, seats per cycle, waiting line, visit history, operator, cycle counter and
the cycle algorithm. Because the class is abstract, `new Attraction(...)` does not compile, so the only
things that exist are the kinds the park actually has.

**What form does the identifier take, and where does it live?** An `int` in `Attraction`, so ride 101 and
show 101 cannot both exist. The park's identifier space is shared by every kind of attraction, which is
what makes `Map<Integer, Attraction>` in part 6 work: one key type answers for both kinds.

**How do the two kinds share the machinery but supply their own rule?** `Attraction.runCycle()` is
`final` and fixed: ask whether a cycle may run, take the next batch out of the line, put it into the
history, count the cycle, report it and add the seats to the park tally. Only
`reasonCycleMayNotRun()` is abstract. `Ride` answers "no operator / closed for inspection / nobody
waiting"; `Show` answers "no operator". That is the template method pattern, and it is why the rule can
change without the queue, the history or the counter being touched.

**How is the operator link modelled?** The attraction holds one `Staff` reference. `assignOperator`
replaces it (reporting a replacement), `removeOperator` clears it, and `Staff.assignTo` /
`Staff.removeFrom` are the convenient ways in. Only one operator can ever be linked, and `runCycle` asks
`hasOperator()` before it does anything.

**What does Java provide for a reusable contract between unrelated types?** An interface.
`Inspectable` asks only for what every inspectable thing can do — label itself, be closed, record an
outcome, report its status — and nothing about waiting lines or cycles, because a toilet has neither.
`Ride` implements it, `Toilet` implements it, `Show` does not, and `Staff.performInspection(Inspectable,
InspectionOutcome)` therefore works on both without knowing which it was given.

**Why does an `InspectionRecord` exist?** A ride and a toilet share no ancestor, so the "closed while
inspected, reopen with the outcome" state machine cannot be inherited. Rather than copy the fields and
the rules into both classes, both own one `InspectionRecord` and delegate to it: composition where
inheritance is impossible. That also means a ride can never be left closed by accident, because the
record is the single source of truth for "open".

### Part 3 — the waiting line

**Why a queue?** Visitors are served in arrival order with no cap on the length, which is precisely a
FIFO queue. `Queue<Visitor>` is implemented by `LinkedList`, where adding at the tail and removing at the
head are both constant time. An `ArrayList` would shift every remaining visitor on each removal, a
`PriorityQueue` would reorder the line by some priority instead of arrival, and a `Set` would silently
drop a visitor who is already waiting.

**How is the whole line displayed in order?** By iterating the queue — a `for`-each over a `Queue` walks it
from the head to the tail, which is the order the visitors will be served, and the display numbers them
so the front of the line is obvious.

**What feedback is given?** Joining prints the visitor and their position; serving prints who left and how
many remain; an empty line prints a warning rather than throwing; a ride that is closed for inspection
refuses the join with the reason.

### Part 4 — the visit history

**Which collection, and why that one?** An `ArrayList`. The history grows without a fixed size, it must
keep the order in which visitors were served, and — unlike a set — the same visitor may legitimately
appear several times, because the history records seats, not people. A `Set` would destroy part 6's seat
count, and an array would need resizing by hand.

**How is the history walked?** With a `for`-each over the list, which is the idiomatic traversal and works
the same way for the queue.

**How is "already appears in the history" decided?** With `List.contains`, which asks `Visitor.equals` —
and that compares the ID, so a different object for the same person is still found. This is the same rule
that makes part 6's distinct count work, which is why it lives in `Person` rather than in the history.

**Why two different orderings, and how?** The first is age, and its key ingredient was already built in
part 1: `Visitor` is `Comparable`, so `Collections.sort(copy)` is enough. The second must be independent
of age, and a class can only implement `Comparable` once, so it is supplied as a separate
`Comparator<Visitor>` that compares the name and uses the ID to decide between visitors who share a name.
Both sort a *copy* of the history, so the stored order stays the order visitors were actually served.

### Part 5 — operating an attraction

**How does "run a cycle" differ, and how is that structured?** Only in the condition. A ride needs an
operator, an open ride and somebody waiting; a show needs an operator. `runCycle()` stays `final` in
`Attraction` and each subclass overrides one small method, so the queue-to-history move, the cycle
counter and the log message are written once and cannot drift apart between the two kinds.

**Where does "visitors served per cycle" live?** In `Attraction`, as a validated `final` field that the
subclass passes up through `super(id, name, seatsPerCycle)`. It is data every attraction has, and the
batch-taking method that uses it lives in the same class, so the value and its use stay together. A ride
and a show still choose their own numbers (3 and 10 in the demonstrations).

**How do the line and the history work together?** In one step, inside `takeNextBatch()`: the visitor is
polled from the head of the queue and appended to the history, so a visitor is never in both places and
never in neither.

**Are the refusals exercised?** Yes, all three of a ride's: no operator, an empty line and a closed ride;
plus the show running to an empty house and an empty line being asked to serve.

### Part 6 — managing the park

**Which structure gives one-step lookup by identifier?** A `Map` keyed by the attraction ID:
`Map<Integer, Attraction>`. `LinkedHashMap` is used rather than `HashMap` so reports read in the order
the attractions were registered while the lookup stays constant time. A `List` would have to be searched
each time, which is the thing the brief asks to avoid.

**Which built-in collection unites all visitors without duplicates?** A `HashSet`. Adding every history to
one set drops the visitors who were served several times, because the set uses `equals`/`hashCode` — the
ID rule from part 1. This is deliberately *not* the collection used for a history, where duplicates are
meaningful.

**What must be true of `Visitor` for the park to recognise the same person?** `equals` and `hashCode` must
be consistent and based on the ID, and they must be the ones the collection calls — which is why they are
implemented in `Person`, inherited by `Visitor`, and never overridden.

**Which collection does what?** See the table below.

### Part 7 — backing up and restoring the park

**One file or one per attraction?** One file. It is a single snapshot, so it needs one open and one close,
and it cannot end up half written across several files. Each attraction is written as a group — its own
record, its operator, the waiting visitors, then the served visitors — which keeps the file readable and
lets the reader rebuild one attraction at a time. One file per attraction would scale better to thousands
of attractions, but for one day's park it costs a directory and a much more complicated restore.

**How are the checked exceptions handled?** With `try`-with-resources around every stream, so the file is
closed whether the operation succeeds, fails or throws in between, and with `catch` blocks that report the
event instead of letting it reach the user:

| Situation | What the program does |
| --- | --- |
| The file does not exist | Warns, returns an empty park, the program keeps running |
| The file is a directory or cannot be read | Warns in the same way |
| One line is malformed (missing field, wrong number, unknown type) | Warns with the line number and the reason, skips that record, restores the rest |
| An I/O error happens half way | Keeps what was read, reports the error |
| A number cannot be parsed | The parser reports which value was wrong, so the message says "the visitor age 'abc' is not a whole number" |

**Why does a bad line not stop the restore?** Because the brief's point is that one bad line must not cost
the whole park's data. Every record is parsed on its own; the only thing that can stop the read is an I/O
failure.

**How is the restored park checked?** `partSevenBackup()` compares the saved park with the restored one,
attraction by attraction: seats per cycle, operator, the IDs in the waiting line, the IDs in the history
and the cycle counter, printing `MATCH` or `DIFFERENT` for each. It then checks that both parks count the
same distinct visitors, and finally runs a cycle on a restored ride to show that the loaded park is a
working park — operator, line and counter all came back — rather than a read-only dump.

**Does restoring print join messages?** No. `Attraction` has package-private `restore*` methods that put
saved visitors back without logging a join or a visit that did not happen today; the loader logs what it
restored at the level of the whole file.

### Part 8 — running the park concurrently

**How do several attractions work at the same time?** Each one's cycles are wrapped in an
`AttractionRunner` (a `Runnable`) and submitted to an `ExecutorService` created with
`Executors.newFixedThreadPool(2)`. The pool runs them on its own worker threads, so the two attractions
actually overlap — the log lines from `pool-1-thread-1` and `pool-1-thread-2` are interleaved.

**How does the main thread wait for all of them?** `shutdown()` stops the pool accepting new work and
`awaitTermination(30, TimeUnit.SECONDS)` blocks until every task has finished, returning `false` if the
timeout expires (in which case the pool is stopped with `shutdownNow()` and the interruption is handled).
Only then is the total reported.

**What can go wrong with the shared total, and how is that prevented?** `total += seats` is not one step:
it reads the field, adds and writes it back, so two threads can read the same value and one addition is
lost. `ParkTally` makes both the update and the read `synchronized`, so only one worker at a time can be
inside the counter and every seat is counted exactly once. The demonstration proves it rather than
claiming it: the final total is compared with the sum of the two attractions' histories and the two agree.

**Is a thread created by hand?** No — that is what the thread pool is for. Each attraction still runs on
exactly one worker, so its queue, history and cycle counter are never shared; the only shared state is
the tally, and that is the part that is synchronised.

## Collections used, and why

| Collection | Where | Why this one |
| --- | --- | --- |
| `Queue<Visitor>` (`LinkedList`) | waiting line | First in, first served; constant-time add at the tail and remove at the head; no fixed size. |
| `List<Visitor>` (`ArrayList`) | visit history | Grows freely, keeps serving order, and may hold the same visitor more than once. |
| `Map<Integer, Attraction>` (`LinkedHashMap`) | the park | One-step lookup by identifier, iteration in registration order for the reports. |
| `Set<Visitor>` (`HashSet`) | distinct visitors | Uniqueness by `equals`/`hashCode`, so a visitor who came three times is counted once. |
| `List<Person>` (`ArrayList`) | the part 1 demo | One type, many behaviours: a staff member and a visitor in the same loop. |
| `Comparator<Visitor>` | history by name then ID | A second order for a class that already uses its one `Comparable` for age. |
| `List<Attraction>` (`ArrayList`) | part 8 | The tasks to hand to the pool. |

## The backup file

`backup/a2-park-backup.txt`, one record per line, comma separated, `#` for comments:

```text
# ATTRACTION,kind,id,name,seatsPerCycle,cyclesRun
# OPERATOR,attractionId,staffId,name,age,jobTitle
# QUEUE,attractionId,visitorId,name,age,ticketType
# HISTORY,attractionId,visitorId,name,age,ticketType
ATTRACTION,Ride,101,Cyclone Coaster,3,2
OPERATOR,101,101,Dan,29,Ride Operator
QUEUE,101,2006,Zoe,27,Day Pass
QUEUE,101,2007,Eli,52,Annual Pass
HISTORY,101,2001,Tom,24,Day Pass
ATTRACTION,Show,201,Dolphin Spectacular,5,1
OPERATOR,201,102,Ellie,34,Show Host
QUEUE,201,2008,Nina,22,Day Pass
HISTORY,201,2001,Tom,24,Day Pass
```

Each line repeats the details of the person it names, so the file is self-describing and a damaged line
costs one record rather than a whole visitor. The delimiter cannot appear inside a value: a comma in a
name would be written as a semicolon (`ParkBackup.clean`).

## The four pillars — where to look

| Pillar | Where it is used | Why there |
| --- | --- | --- |
| **Abstraction** | `Person` and `Attraction` are abstract; `Inspectable` is an interface | The park never has a "generic person" or a "generic attraction", and an inspection is a promise rather than a class. |
| **Encapsulation** | Every field `private final`; validation in the constructors; unmodifiable copies from `getWaitingVisitors()` / `getServedVisitors()`; `Park` hides its map | External code can read the state but cannot make it invalid or change it behind the object's back. |
| **Inheritance** | `Staff`/`Visitor` extend `Person`; `Ride`/`Show` extend `Attraction` | The shared code — validation, printing, the queue, the history, the cycle algorithm — is written once. |
| **Polymorphism** | The `Person` loop in part 1, `runCycle()` calling each kind's rule, `Staff.performInspection(Inspectable)` on a ride and a toilet | One call, different behaviour, chosen by the object rather than by a chain of `if`s. |

## How to extend the design

* **A new kind of attraction** (a carousel with a height limit, say): extend `Attraction`, implement
  `getKind()`, `getCycleAction()` and `reasonCycleMayNotRun()`, then register it — the queue, history,
  cycle counter, backup format (add the kind to `ParkBackup`) and park all keep working.
* **A new inspectable thing** (a first-aid station): implement `Inspectable` and own an
  `InspectionRecord`; no change to `Staff` is needed, because it inspects the interface.
* **A new kind of person**: extend `Person` and supply the role and its detail lines.

## Limits, and decisions made on purpose

* The system models a single day: cycle counters, histories and the park tally are today's numbers.
* A failed inspection reopens the object, because the brief defines the contract as "closed while the
  inspection is underway and reopened afterwards"; a real park would keep a failed ride closed.
* The backup holds the attractions, their operators, their waiting lines and their histories. The
  transient inspection state and the non-attraction facilities (toilets) are not saved, because the brief
  scopes the backup to the park's attractions; a ride that was closed for inspection when the park was
  saved therefore comes back open.
* Seat limits are per cycle, as the brief describes; there is no queue-length cap, because visitors decide
  for themselves whether to join.
* `Person` refuses an age outside 0–120 and an ID that is not positive; those ranges are the only
  arbitrary limits in the model.

## Submission checklist

* [x] Source code, `README.md`, `run.bat`, `.gitignore`, sample output in `docs/`
* [x] Chinese code-design notes (Word): `代码设计说明.docx` — the same file is submitted as
      `A2-s_li_81-代码设计说明.docx`
* [ ] Push the project to GitHub with regular, descriptive commits and invite the tutor and unit assessor
      (private repository recommended)
* [ ] Zip the project as `A2-s_li_81.zip`
* [ ] WakaTime report as `A2-s_li_81-WakaTime.png` (or `.jpg` / `.pdf`)
* [ ] Five-minute video of the code explanation, shareable link in the submission comments
* [ ] GenAI declaration in the submission comments
