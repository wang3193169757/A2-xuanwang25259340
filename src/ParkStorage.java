import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Reads and writes the state of a whole park as a plain text file.
 *
 * <p>Design note: the file holds one record per line and the fields of a record
 * are separated by a vertical bar, which is far easier to read than binary and
 * lets a single bad line be identified by its line number. Four record types
 * are used: the park name, one line per attraction (including who operates it
 * and how many cycles it has run), and one line per visitor who is waiting or
 * has been served.</p>
 *
 * <p>No method here lets a failure escape as an unhandled crash. Writing throws
 * {@link IOException} so the caller can decide what to say, and the writer's
 * error flag is checked afterwards because {@link PrintWriter} otherwise
 * swallows write failures silently. Reading copes with a missing file, an
 * unreadable file and individual malformed lines: a bad line is reported and
 * skipped, and the rest of the park is still restored.</p>
 *
 * @author Xuan Wang
 */
public final class ParkStorage {

    private static final String DELIMITER = "\\|";
    private static final String SEPARATOR = "|";
    private static final String PARK = "PARK";
    private static final String ATTRACTION = "ATTRACTION";
    private static final String WAITING = "WAITING";
    private static final String HISTORY = "HISTORY";

    private ParkStorage() {
        // utility class: it is never instantiated
    }

    /**
     * Writes the park to a text file, creating the folder if needed.
     *
     * @param park the park to save
     * @param file where to save it
     * @throws IOException if the file cannot be written
     */
    public static void save(Park park, Path file) throws IOException {
        Path folder = file.toAbsolutePath().getParent();
        if (folder != null) {
            Files.createDirectories(folder);
        }
        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(file, StandardCharsets.UTF_8))) {
            writer.println(PARK + SEPARATOR + clean(park.getName()));
            for (Attraction attraction : park.getAttractions()) {
                Staff operator = attraction.getOperator();
                writer.println(String.join(SEPARATOR,
                        ATTRACTION,
                        clean(attraction.getId()),
                        attraction.getKind(),
                        clean(attraction.getName()),
                        Integer.toString(attraction.getVisitorsPerCycle()),
                        kindSpecificValue(attraction),
                        Integer.toString(attraction.getCyclesRun()),
                        operator == null ? "" : clean(operator.getId()),
                        operator == null ? "" : clean(operator.getName()),
                        operator == null ? "" : Integer.toString(operator.getAge()),
                        operator == null ? "" : clean(operator.getRole())));
                for (Visitor visitor : attraction.getWaitingSnapshot()) {
                    writer.println(visitorLine(WAITING, attraction.getId(), visitor));
                }
                for (Visitor visitor : attraction.getHistorySnapshot()) {
                    writer.println(visitorLine(HISTORY, attraction.getId(), visitor));
                }
            }
            if (writer.checkError()) {
                throw new IOException("the file could not be written completely");
            }
        }
    }

    /**
     * Reads a park back from a text file.
     *
     * @param file the file to read
     * @return the restored park; empty if the file is missing or unreadable
     */
    public static Park load(Path file) {
        Park park = new Park("Restored park");
        Map<String, Attraction> index = new HashMap<>();
        int skipped = 0;
        int waiting = 0;
        int history = 0;

        if (!Files.exists(file)) {
            System.out.println("  [load] No backup file at " + file + ", so an empty park is used instead.");
            return park;
        }

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                String[] fields = line.split(DELIMITER, -1);
                try {
                    String record = fields[0];
                    if (PARK.equals(record)) {
                        if (fields.length >= 2 && !fields[1].isBlank()) {
                            park.setName(fields[1]);
                        }
                    } else if (ATTRACTION.equals(record)) {
                        Attraction attraction = parseAttraction(fields);
                        if (attraction == null) {
                            skipped++;
                            System.out.println("  [load] Line " + lineNumber + " describes an unknown kind of "
                                    + "attraction and was skipped.");
                        } else if (park.registerAttraction(attraction)) {
                            index.put(attraction.getId(), attraction);
                        } else {
                            skipped++;
                        }
                    } else if (WAITING.equals(record) || HISTORY.equals(record)) {
                        Attraction attraction = index.get(fields[1]);
                        if (attraction == null) {
                            skipped++;
                            System.out.println("  [load] Line " + lineNumber + " refers to attraction '"
                                    + fields[1] + "', which is not in the file, and was skipped.");
                            continue;
                        }
                        Visitor visitor = parseVisitor(fields);
                        if (WAITING.equals(record)) {
                            attraction.restoreWaitingVisitor(visitor);
                            waiting++;
                        } else {
                            attraction.restoreHistoryVisitor(visitor);
                            history++;
                        }
                    } else {
                        skipped++;
                        System.out.println("  [load] Line " + lineNumber + " has an unknown record type '"
                                + record + "' and was skipped.");
                    }
                } catch (RuntimeException problem) {
                    skipped++;
                    System.out.println("  [load] Line " + lineNumber + " is not in the expected format ("
                            + problem.getMessage() + ") and was skipped: " + line);
                }
            }
        } catch (IOException problem) {
            System.out.println("  [load] The backup could not be read (" + problem.getMessage()
                    + "). Continuing with whatever had already been restored.");
        }

        System.out.println("  [load] Restored " + park.getAttractionCount() + " attraction(s), "
                + waiting + " waiting visitor(s) and " + history + " history record(s)"
                + (skipped == 0 ? " with no problems." : "; " + skipped + " line(s) were skipped."));
        return park;
    }

    /**
     * Turns one ATTRACTION line into an attraction object.
     *
     * @param fields the split line
     * @return the attraction, or null when the kind is not known
     */
    private static Attraction parseAttraction(String[] fields) {
        if (fields.length < 11) {
            throw new IllegalArgumentException("an attraction record needs 11 fields but had " + fields.length);
        }
        String id = fields[1];
        String kind = fields[2];
        String name = fields[3];
        int perCycle = Integer.parseInt(fields[4].trim());
        int extra = parseInt(fields[5], 0);
        int cycles = parseInt(fields[6], 0);

        Attraction attraction;
        switch (kind) {
            case "Ride":
                attraction = new Ride(id, name, perCycle, extra);
                break;
            case "Show":
                attraction = new Show(id, name, perCycle, extra);
                break;
            default:
                return null;
        }
        attraction.restoreCycleCount(cycles);

        if (fields[7] != null && !fields[7].isBlank()) {
            int age = parseInt(fields[9], -1);
            if (age < 0) {
                throw new IllegalArgumentException("the operator's age is missing");
            }
            Staff operator = new Staff(fields[7], fields[8], age, fields[10]);
            attraction.restoreOperator(operator);
        }
        return attraction;
    }

    /**
     * @param fields a WAITING or HISTORY line
     * @return the visitor described by that line
     */
    private static Visitor parseVisitor(String[] fields) {
        if (fields.length < 6) {
            throw new IllegalArgumentException("a visitor record needs 6 fields but had " + fields.length);
        }
        int age = Integer.parseInt(fields[4].trim());
        return new Visitor(fields[2], fields[3], age, fields[5]);
    }

    /**
     * @param fields visitor fields
     * @param id     the attraction the visitor belongs to
     * @param visitor the visitor to write
     * @return the line to write
     */
    private static String visitorLine(String record, String id, Visitor visitor) {
        return String.join(SEPARATOR,
                record,
                clean(id),
                clean(visitor.getId()),
                clean(visitor.getName()),
                Integer.toString(visitor.getAge()),
                clean(visitor.getTicketType()));
    }

    /**
     * The one kind-specific number each attraction kind needs when it is
     * recreated: a ride needs its minimum height, a show its cast size.
     *
     * @param attraction the attraction to describe
     * @return the number as text, or an empty string
     */
    private static String kindSpecificValue(Attraction attraction) {
        if (attraction instanceof Ride) {
            return Integer.toString(((Ride) attraction).getMinimumHeightCm());
        }
        if (attraction instanceof Show) {
            return Integer.toString(((Show) attraction).getCastSize());
        }
        return "";
    }

    /**
     * @param text the text to make safe for the file format
     * @return the same text with the separator replaced
     */
    private static String clean(String text) {
        return text == null ? "" : text.replace(SEPARATOR, "/").trim();
    }

    /**
     * @param text         the text to parse
     * @param defaultValue the value to use when the text is empty or unusable
     * @return the parsed number
     */
    private static int parseInt(String text, int defaultValue) {
        if (text == null || text.isBlank()) {
            return defaultValue;
        }
        return Integer.parseInt(text.trim());
    }
}
