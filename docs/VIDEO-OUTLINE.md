# Five-minute video — outline and script notes

The assessment gives 10% to explaining design and implementation decisions, and the brief asks for two
things in the video:

1. for each of the **four pillars** of object-oriented programming, point to a place in the code where it
   is used and explain why it was used there;
2. explain **which collections** were used and why, and point to them in the code.

Five minutes is short, so this outline is written to be spoken over the editor with the code open. Open
these files in tabs before recording: `Person.java`, `Attraction.java`, `Ride.java`, `Inspectable.java`,
`Park.java`, `ParkBackup.java`, `ParkTally.java`, `AssignmentTwo.java`.

## Before you record

* Run `run.bat` once and keep the console open — you will point at the output as well as the code.
* Have `docs/sample-output.txt` open if you want to scroll the output without waiting.
* Say what each class is *for* before saying how it works. The marker is listening for decisions, not for a
  read-through of the code.

## Timeline

### 0:00 – 0:25 · What the system is

> "This is a theme park backbone in Java: staff and visitors, rides and shows that serve visitors in
> cycles, a park that manages all the attractions, a backup file, and attractions running at the same
> time. There is no user interface — the console log is the only window into the system, so every method
> that changes something prints what it did."

Show `AssignmentTwo.main` and its eight comment banners: "the demonstration is split into the eight parts of
the brief, each one runnable on its own."

### 0:25 – 1:20 · Abstraction and encapsulation (`Person.java`, `Staff.java`)

* **Abstraction**: `Person` is abstract because the park has no "generic person", only staff and visitors.
  It declares `getRoleDescription()` and `describeAdditionalDetails()`, so every concrete type must say
  what it is. `Attraction` is abstract for the same reason — `new Attraction(...)` does not compile.
* **Encapsulation**: every field is `private final`; the constructor validates before it stores (ID must be
  positive, name not blank, age 0–120); there are getters but no setters. Point at `requirePositiveId`.
  The result: an invalid person cannot exist. The `INVALID OBJECTS ARE IMPOSSIBLE` block of the
  output shows the three rejections.
* Also here: overloaded constructors — `new Visitor(id, name, age)` uses the day-pass default.

### 1:20 – 2:00 · Inheritance and polymorphism (`Attraction.java`, `Ride.java`, `Show.java`)

* **Inheritance**: the identifier, the name, the seats per cycle, the waiting line, the history, the
  operator and the cycle counter are written once in `Attraction`; `Ride` and `Show` add only what differs.
* **Polymorphism**: `runCycle()` is `final` in `Attraction` and calls one abstract method,
  `reasonCycleMayNotRun()`. A ride answers "no operator, closed for inspection, nobody waiting"; a show
  answers "no operator" only, because a performance goes ahead to an empty house. One algorithm, two
  behaviours, chosen by the object. That is the template method pattern — point at the `runCycle` body.
* Point at the output: "cycle 3 not run - nobody is waiting" from the ride, then "cycle 2 completed - Show
  admitted 0 visitor(s): the house was empty and the cycle still counts."

### 2:00 – 2:40 · Interfaces: the inspection contract (`Inspectable.java`, `Toilet.java`)

* A ride and a toilet share no ancestor, so the shared idea cannot be inherited. `Inspectable` declares
  only what every inspectable thing can do: label, begin, complete, closed?, status. Nothing about waiting
  lines or cycles — a toilet has neither.
* `Staff.performInspection(Inspectable, InspectionOutcome)` therefore inspects a ride and a toilet with the
  same call. `Show` is deliberately *not* `Inspectable`, so calling it would not compile.
* `InspectionRecord` is the composition answer: the closure state machine cannot be inherited by two
  unrelated classes, so both own one and delegate to it.
* Point at the output: the ride is closed, refuses to run and refuses a visitor; after the outcome is
  recorded it reopens and serves the waiting visitors.

### 2:40 – 3:25 · Collections (`Attraction.java`, `Park.java`)

Say the reason, not just the name:

* **Queue** (`LinkedList`) for the waiting line — first in, first served, constant time at both ends; a
  `PriorityQueue` would reorder the line and a `List` would shift on every removal.
* **List** (`ArrayList`) for the history — grows, keeps order, and the same visitor may appear twice
  because the history counts seats, not people. A `Set` here would break the seat count.
* **Map** (`LinkedHashMap`) in `Park` — lookup by identifier in one step, iteration in registration order.
* **Set** (`HashSet`) for distinct visitors — uniqueness by `equals`/`hashCode`, so Tom attending three
  attractions is counted once. "That is why `equals` and `hashCode` on the ID live in `Person`: both the
  history search and the distinct count depend on the same rule."
* **Comparator** for the second history order — a class has only one `Comparable`, and `Visitor` spends it
  on age.
* Point at the output: 8 seats but 5 distinct visitors.

### 3:25 – 4:10 · File I/O (`ParkBackup.java`)

* One file for the whole park: one open, one close, a snapshot that cannot be half written.
* `try`-with-resources guarantees the reader and writer are closed on every path.
* Failures are handled, not thrown at the user: missing file → warned and an empty park; malformed line →
  the line number and the reason, then the next line. Point at the output: five skipped lines with five
  different reasons, and the rest of the park restored.
* `restore*` methods in `Attraction` put saved visitors back without logging joins that never happened.
* Show the comparison report: `MATCH` on operator, queue IDs, history IDs and cycle count.

### 4:10 – 4:50 · Concurrency (`ParkTally.java`, `AttractionRunner.java`)

* The cycles are handed to `Executors.newFixedThreadPool(2)`; the main thread waits with `shutdown()` and
  `awaitTermination(...)`. Point at the interleaved `pool-1-thread-1` / `pool-1-thread-2` lines.
* `total += seats` is read-modify-write, so two threads can lose an update; both methods of `ParkTally` are
  `synchronized`, so one worker at a time is inside the counter.
* The proof: the final total and the sum of both histories are compared and agree (15 = 15).

### 4:50 – 5:00 · Close

> "The design choices are written up in the README: why each collection, why the interface, why one file,
> and what happens when the data is damaged."

## Checklist of the brief's two video requirements

- [ ] Abstraction — `Person`, `Attraction` abstract; `Inspectable` interface
- [ ] Encapsulation — private final fields, constructor validation, no setters, read-only collections
- [ ] Inheritance — `Staff`/`Visitor` from `Person`; `Ride`/`Show` from `Attraction`
- [ ] Polymorphism — `runCycle()` per kind; `performInspection(Inspectable)`; the `Person` print loop
- [ ] `Queue` for the line, `List` for the history, `Map` for the park, `Set` for distinct visitors,
      `Comparator` for the second order — each with a reason
