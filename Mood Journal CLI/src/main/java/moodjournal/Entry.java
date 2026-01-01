package moodjournal;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Entry {
    private final LocalDate date;
    private final String mood;
    private final List<String> tags;
    private final String notes;

    public Entry(LocalDate date, String mood, List<String> tags, String notes) {
        this.date = date;
        this.mood = mood;
        // Store tags (ensure no null list)
        this.tags = (tags != null ? new ArrayList<>(tags) : new ArrayList<>());
        // Store notes (convert null to empty string)
        this.notes = (notes != null ? notes : "");
    }

    public LocalDate getDate() { return date; }
    public String getMood()   { return mood; }
    public List<String> getTags() { return tags; }
    public String getNotes()  { return notes; }

    @Override
    public String toString() {
        // Build a readable string for the entry
        StringBuilder tagStr = new StringBuilder();
        for (String t : tags) {
            tagStr.append("#").append(t).append(" ");
        }
        tagStr = new StringBuilder(tagStr.toString().trim());
        if (!tagStr.toString().isEmpty()) {
            tagStr.insert(0, " "); // prepend space if tags exist
        }

        String tagsFormatted = tagStr.toString();

        if (!notes.isEmpty()) {
            // Format: DATE - mood [#tag ...] - notes
            return date + " - " + mood + tagsFormatted + " - " + notes;
        } else {
            // Format without notes
            return date + " - " + mood + tagsFormatted;
        }
    }
}