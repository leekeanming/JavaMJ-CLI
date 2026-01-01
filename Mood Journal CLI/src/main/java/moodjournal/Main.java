package moodjournal;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        Journal journal = new Journal("data/journal.json");
        if (args.length == 0) {
            printUsage();
            return;
        }
        String command = args[0].toLowerCase();
        switch (command) {
            case "add":
                if (args.length < 3) {
                    System.out.println("Error: 'add' requires <date> and <mood>.");
                    System.out.println("Example: add 2025-10-28 happy #work Had a productive day.");
                    break;
                }
                // Attempt to add the new entry
                Entry newEntry = buildNewEntry(args);
                if (newEntry == null) break;
                boolean added = journal.addEntry(newEntry);
                if (!added) {
                    System.out.println("Entry for this date already exists. Duplicate entry not added.");
                } else {
                    System.out.println("Added entry for " + args[1]);
                }
                break;

            case "list":
                List<Entry> allEntries = journal.getEntries();
                if (allEntries.isEmpty()) {
                    System.out.println("No entries found.");
                } else {
                    System.out.println("All Journal Entries:");
                    for (Entry e : allEntries) {
                        System.out.println(e);
                    }
                }
                break;
            case "filter":
                if (args.length < 3) {
                    System.out.println("Usage: filter mood <mood> | filter tag <tag> | filter date <start> <end>");
                    break;
                }
                String filterType = args[1].toLowerCase();
                switch (filterType) {
                    case "mood":
                        String targetMood = args[2].toLowerCase();
                        List<Entry> moodResults = journal.filterByMood(targetMood);
                        if (moodResults.isEmpty()) {
                            System.out.println("No entries with mood '" + targetMood + "'.");
                        } else {
                            System.out.println("Entries with mood '" + targetMood + "':");
                            for (Entry e : moodResults) {
                                System.out.println(e);
                            }
                        }
                        break;
                    case "tag":
                        String targetTag = args[2];
                        if (targetTag.startsWith("#")) {
                            targetTag = targetTag.substring(1);
                        }
                        List<Entry> tagResults = journal.filterByTag(targetTag);
                        if (tagResults.isEmpty()) {
                            System.out.println("No entries with tag '" + targetTag + "'.");
                        } else {
                            System.out.println("Entries with tag '" + targetTag + "':");
                            for (Entry e : tagResults) {
                                System.out.println(e);
                            }
                        }
                        break;
                    case "date":
                        if (args.length < 4) {
                            System.out.println("Error: filter date requires <start> and <end> dates.");
                            break;
                        }
                        try {
                            LocalDate start = LocalDate.parse(args[2]);
                            LocalDate end = LocalDate.parse(args[3]);
                            if (start.isAfter(end)) {
                                System.out.println("Error: start date must not be after end date.");
                            } else {
                                List<Entry> dateResults = journal.filterByDateRange(start, end);
                                if (dateResults.isEmpty()) {
                                    System.out.println("No entries found from " + start + " to " + end + ".");
                                } else {
                                    System.out.println("Entries from " + start + " to " + end + ":");
                                    for (Entry e : dateResults) {
                                        System.out.println(e);
                                    }
                                }
                            }
                        } catch (DateTimeParseException e) {
                            System.out.println("Error: Date format should be YYYY-MM-DD");
                        }
                        break;
                    default:
                        System.out.println("Unknown filter type. Use 'mood', 'tag', or 'date'.");
                        break;
                }
            case "summary":
                if (journal.getEntries().isEmpty()) {
                    System.out.println("No entries to summarize.");
                } else {
                    String commonMood = journal.getMostCommonMood();
                    double avgScore = journal.getAverageMoodScore();
                    System.out.println("Most common mood: " + (commonMood != null ? commonMood : "N/A"));
                    if (avgScore < 0) {
                        System.out.println("Average mood score: N/A");
                    } else {
                        System.out.println("Average mood score: " + avgScore);
                    }
                }
                break;
            case "help":
                printUsage();
                break;
            default:
                System.out.println("Unknown command: " + args[0]);
                printUsage();
        }
    }

    private static Entry buildNewEntry(String[] args) {
        // Parse date argument
        LocalDate date;
        try {
            date = LocalDate.parse(args[1]);
        } catch (DateTimeParseException e) {
            System.out.println("Error: Date format should be YYYY-MM-DD");
            return null;
        }

        String mood = args[2].toLowerCase();
        List<String> tags = new ArrayList<>();
        StringBuilder notesBuilder = new StringBuilder();

        for (int i = 3; i < args.length; i++) {
            String token = args[i];
            if (token.startsWith("#")) {
                tags.add(token.substring(1));
            } else {
                notesBuilder.append(token).append(" ");
            }
        }

        String notes = notesBuilder.toString().trim();
        return new Entry(date, mood, tags, notes);
    }

    private static void printUsage() {
        System.out.println("Mood Journal CLI - Usage:");
        System.out.println("  add <date> <mood> [#tag...] [notes...]   - Add a new mood entry");
        System.out.println("  list                                    - List all entries");
        System.out.println("  filter mood <mood>                      - List entries matching a mood");
        System.out.println("  filter tag <tag>                        - List entries with a specific tag");
        System.out.println("  filter date <start> <end>               - List entries in a date range");
        System.out.println("  summary                                 - Show summary stats (common mood, avg score)");
        System.out.println("  help                                    - Show this help message");
    }
}
