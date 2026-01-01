package moodjournal;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Comparator;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;

public class Journal {
    private final List<Entry> entries = new ArrayList<>();
    private final String dataFilePath;

    public Journal(String dataFilePath) {
        this.dataFilePath = dataFilePath;
        // Ensure data directory exists
        File file = new File(dataFilePath);
        File dir = file.getParentFile();
        if (!dir.exists() && !dir.mkdirs()) {
            System.err.println("Failed to create directories: " + dir.getAbsolutePath());
        }
        // Load existing entries from JSON file, if present
        if (file.exists()) {
            try {
                byte[] bytes = Files.readAllBytes(Paths.get(dataFilePath));
                String content = new String(bytes, StandardCharsets.UTF_8);
                if (!content.trim().isEmpty()) {
                    JSONArray arr = new JSONArray(content);
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = arr.getJSONObject(i);
                        LocalDate date = LocalDate.parse(obj.getString("date"));
                        String mood = obj.getString("mood");
                        // Extract tags array if present
                        List<String> tags = new ArrayList<>();
                        JSONArray tagsArr = obj.optJSONArray("tags");
                        if (tagsArr != null) {
                            for (int j = 0; j < tagsArr.length(); j++) {
                                tags.add(tagsArr.getString(j));
                            }
                        }
                        String notes = obj.optString("notes", "");
                        entries.add(new Entry(date, mood, tags, notes));
                    }
                }
            } catch (IOException | JSONException e) {
                System.out.println("Error loading data file: " + e.getMessage());
            }
            // Sort entries by date after loading
            entries.sort(Comparator.comparing(Entry::getDate));

        }
    }

    public boolean addEntry(Entry entry) {
        // Prevent duplicate entry for the same date
        for (Entry e : entries) {
            if (e.getDate().equals(entry.getDate())) {
                return false;  // duplicate date found
            }
        }
        entries.add(entry);
        entries.sort(Comparator.comparing(Entry::getDate));
        save();  // persist the new entry to file
        return true;
    }

    public List<Entry> getEntries() {
        return new ArrayList<>(entries);
    }

    public List<Entry> filterByMood(String mood) {
        List<Entry> result = new ArrayList<>();
        for (Entry e : entries) {
            if (e.getMood().equalsIgnoreCase(mood)) {
                result.add(e);
            }
        }
        return result;
    }

    public List<Entry> filterByTag(String tag) {
        List<Entry> result = new ArrayList<>();
        for (Entry e : entries) {
            for (String t : e.getTags()) {
                if (t.equalsIgnoreCase(tag)) {
                    result.add(e);
                    break;
                }
            }
        }
        return result;
    }

    public List<Entry> filterByDateRange(LocalDate start, LocalDate end) {
        List<Entry> result = new ArrayList<>();
        for (Entry e : entries) {
            LocalDate d = e.getDate();
            if ((d.isEqual(start) || d.isAfter(start)) &&
                    (d.isEqual(end)   || d.isBefore(end))) {
                result.add(e);
            }
        }
        return result;
    }

    public String getMostCommonMood() {
        if (entries.isEmpty()) {
            return null;
        }
        // Count freq of each mood
        Map<String, Integer> freq = new HashMap<>();
        for (Entry e : entries) {
            String mood = e.getMood().toLowerCase();
            freq.put(mood, freq.getOrDefault(mood, 0) + 1);
        }
        // Find mood with max count
        String mostCommon = null;
        int maxCount = 0;
        for (Map.Entry<String,Integer> entry : freq.entrySet()) {
            if (entry.getValue() > maxCount) {
                mostCommon = entry.getKey();
                maxCount = entry.getValue();
            }
        }
        return mostCommon;
    }

    public double getAverageMoodScore() {
        double total = 0;
        int count = 0;
        for (Entry e : entries) {
            // Treat moods that are numeric (e.g., "5") as scores
            try {
                double val = Double.parseDouble(e.getMood());
                total += val;
                count++;
            } catch (NumberFormatException ignore) {
                // skip non-numeric moods
            }
        }
        return (count > 0 ? total / count : -1);
    }

    public void save() {
        try {
            // Ensure data directory exists
            File file = new File(dataFilePath);
            File dir = file.getParentFile();
            if (!dir.exists() && !dir.mkdirs()) {
                System.err.println("Failed to create directories: " + dir.getAbsolutePath());
            }
            // Build JSON array of entries
            JSONArray arr = new JSONArray();
            for (Entry e : entries) {
                JSONObject obj = new JSONObject();
                obj.put("date", e.getDate().toString());
                obj.put("mood", e.getMood());
                obj.put("tags", new JSONArray(e.getTags()));
                obj.put("notes", e.getNotes());
                arr.put(obj);
            }
            // Write JSON to the file (pretty-print with indent = 4)
            try (FileWriter writer = new FileWriter(dataFilePath)) {
                writer.write(arr.toString(4));
            }
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }
}
