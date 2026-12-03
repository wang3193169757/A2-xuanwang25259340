# PROG2004 Assessment 2 — Theme Park Attraction and Visitor Management System

| | |
|---|---|
| Unit | PROG2004 Object Oriented Programming |
| Assessment | 2 — Portfolio/programming (60%, individual) |
| Student | Xuan Wang, 25259340 |
| Language | Java (compiled and tested with JDK 21) |

The program is a headless simulation: there is no user interface, so `AssignmentTwo.main` creates the
objects on behalf of the park's staff and visitors and calls the methods whose behaviour has to be
shown. Every method that changes state prints a line describing what it changed, which makes the
console the only window into the running system.

## How to run

From the project folder:

```
javac -d out src/*.java
java -cp out AssignmentTwo
```

In VS Code, open the folder and press F5 (`Run AssignmentTwo` is already configured in
`.vscode/launch.json`), or run `AssignmentTwo` from the Java "Run" lens above `main`.

The program writes its backup to `data/park_data.txt` and creates the folder if it is missing.

## Classes

| Class | Responsibility |
|---|---|
| `Person` (abstract) | Shared identity: digits-only id, name, age; validates every field; `equals`/`hashCode` on identity. |
| `Visitor` | A person with a ticket; `Comparable` by age; a second order by name then ticket as a `Comparator`. |
| `Staff` | A person with a role, and the ability to inspect anything `Inspectable`. |
| `Inspectable` (interface) | The inspection contract shared by unrelated types, with default methods. |
| `InspectionRecord` | The inspection state (closed, last outcome, count), composed into rides and toilets. |
| `Attraction` (abstract) | Waiting line, visit history, operator, cycle machinery; subclasses only supply the "may I run?" rule. |
| `Ride` | An attraction that is also inspectable; needs an operator, an open status and a non-empty queue. |
| `Show` | An attraction that performs to an empty house and is never inspected. |
| `Toilet` | An inspectable facility that is not an attraction. |
| `Park` | Holds attractions by identifier, reports seats per attraction and distinct visitors across the park. |
| `ParkStatistics` | The park-wide seat total, updated atomically from several threads. |
| `ParkStorage` | Saves and restores the park as a delimited text file, coping with missing or damaged data. |
| `AssignmentTwo` | The scripted demonstration, divided into the eight parts of the brief. |

## Design decisions

### Part 1 — people

`Person` holds the identifier, name and age once, and is abstract because a "generic person" is never
a thing the park needs. All fields are private; the constructor and the setters run the same
validation, so an object cannot be built in an invalid state — an id containing letters or a negative
age raises `IllegalArgumentException` instead of being stored. Two people are the same person when
they are of the same kind and share an id, which is expressed once in `equals`/`hashCode` and is what
lets a `HashSet` recognise a repeat visitor in Part 6.

`Visitor` implements `Comparable<Visitor>` so ordering by age is part of what a visitor *is* — the
caller just calls `Collections.sort`. A class can only have one natural ordering, so the second order
required in Part 4 (name, then ticket type) is a `Comparator` constant instead. A second constructor
that defaults the ticket type is worth having: the caller often does not know the ticket when the
visitor is created, and the default keeps creation readable without weakening validation.

### Part 2 — attractions and inspections

The shared core (identifier, name, waiting line, history, operator, cycle machinery) lives once in
`Attraction`. It is abstract so nobody can create a "generic attraction", and it deliberately does
**not** implement `Inspectable`: a show is not inspected, a toilet is inspected but is not an
attraction, and a ride is both. Making the shared class inspectable would have forced an ability onto
shows that must not have it — modelling the two axes separately lets the compiler enforce the table in
the brief.

`Toilet` therefore shares nothing with `Attraction` except the `Inspectable` contract. The state
behind that contract (closed flag, last outcome, count) is one small `InspectionRecord` object that
both kinds own, so the logic exists once instead of being copied. `Staff.performInspection` accepts
the interface, so the same method inspects a ride today and a car park later without changing `Staff`.

### Part 3 — the waiting line

`LinkedList` used as a queue: `addLast` to join, `removeFirst` to be served. First in, first out is
exactly the required behaviour, no capacity limit is imposed, and insertion and removal at the ends
are constant time — an `ArrayList` would shift every element on each removal, and a `PriorityQueue`
would reorder visitors by priority instead of arrival. The line is private, so visitors can only join
and be served through methods that check the argument and log what happened.

### Part 4 — the visit history

`ArrayList`, because the history only grows, is read in order, and — unlike the park's visitor count —
must be allowed to hold the same visitor several times. It is searched with `contains`, which uses the
visitor's identity equality. The two required orders are produced from a copy: the natural
`Comparable` order for age, and the `BY_NAME_THEN_TICKET` comparator for the second. Traversal is the
idiomatic enhanced `for` loop, because the history is only being read, not modified.

### Part 5 — operating an attraction

`runCycle` is `final` in `Attraction` and does the same four things for every kind: ask whether it may
run, take the right number of visitors from the front of the line, record them, count the cycle. Only
the "may I run?" rule differs, and each subclass supplies it by overriding `availabilityProblem()` —
a template method. A ride adds two conditions to the inherited one (closed for inspection, empty
queue); a show adds none, which is precisely why it performs to an empty house. The number of visitors
per cycle belongs to the attraction, not to the cycle, because it is a property of the ride or the
theatre.

### Part 6 — managing the park

`HashMap<String, Attraction>`: management looks an attraction up by its identifier, and a hash map
answers that in one step rather than comparing every id in a list. The number of distinct visitors is
computed by collecting every history into a `HashSet` — a set refuses duplicates, and because
`Visitor.equals` is identity-based, a visitor who rode three times is still one person. Note the
contrast the brief asks for: the history is a `List` and may repeat a visitor, the park-wide count is a
`Set` and may not.

### Part 7 — backup and restore

One record per line, fields separated by `|` (a comma can appear in a name; a bar practically cannot,
and is replaced on write if it does). Four record types: the park name, one line per attraction with
its operator and cycle count, and one line per waiting or served visitor. All reading and writing uses
try-with-resources, so the file is closed on every path, including failure. `PrintWriter` hides
failures, so its error flag is checked after writing and an `IOException` is thrown deliberately.

Reading is defensive: a missing file reports and returns an empty park, an unreadable file reports and
keeps whatever was already restored, and a single malformed line is reported with its line number and
skipped, so one bad line does not cost the rest of the data. Restored visitors go in through quiet
internal methods, because the restore reports its own summary instead of printing a line per record.

### Part 8 — running the park concurrently

Attractions are submitted to a fixed pool of three threads and the main thread waits with
`awaitTermination`, rather than starting a thread by hand for each attraction (the pool bounds the
work and shuts down cleanly). Each attraction is touched by exactly one task, so the only shared
mutable state is the park-wide total, which is an `AtomicInteger`: `total = total + 1` from two threads
can lose an update, whereas `addAndGet` is one indivisible operation. The demonstration proves the
point by comparing the shared counter with the number of new history entries — they agree.

## Assumptions

* A visitor's id is unique across the park; staff ids are kept in a separate range.
* A visitor may ride the same attraction more than once per day, and each visit counts as one seat.
* Toilets are not part of the backup, because the brief asks for attractions, their operators, their
  lines and their histories; a toilet has none of those.
* Times of day are not modelled: the brief asks for a single day's operation, not a clock.
