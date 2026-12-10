package com.umnify.service;

import com.umnify.model.Event;
import java.io.*;        

public class EventManager {

    private static final String FILE_PATH = "data/events.txt";

    public static void ensureFileExists() {
        try {
            File file = new File(FILE_PATH);
            File parent = file.getParentFile();

            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }

            if (!file.exists()) {
                file.createNewFile();
            }

        } catch (IOException e) {
            System.out.println("Error creating events file: " + e.getMessage());
        }
    }

    public static boolean addEvent(Event event) {
        ensureFileExists();

        try (BufferedWriter writer =
                new BufferedWriter(new FileWriter(FILE_PATH, true))) {

            writer.write(
                    event.getEventName() + "|" +
                    event.getCategory() + "|" +
                    event.getDescription() + "|" +
                    event.getDate() + "|" +
                    event.getStartTime() + "|" +
                    event.getEndTime() + "|" +
                    event.getVenue() + "|" +
                    event.getOrganiser() + "|" +
                    event.getParticipantLink() + "|" +
                    event.getCommitteeLink() + "|" +
                    event.getStatus() + "|" +
                    event.getOrganiserMatrixNumber() + "|" +
                    event.getRegistrationOpenDate() + "|" +
                    event.getRegistrationOpenTime() + "|" +
                    event.getRegistrationCloseDate() + "|" +
                    event.getRegistrationCloseTime() + "|" +
                    event.getParticipantCapacity() + "|" +
                    event.getCommitteeCapacity()
            );

            writer.newLine();
            return true;

        } catch (IOException e) {
            System.out.println("Error saving event: " + e.getMessage());
            return false;
        }
    }

    // NEW: Array-based event loading
    public static Event[] getAllEventsArray() {
        ensureFileExists();

        int totalLines = 0;

        // First pass: count records
        try (BufferedReader reader =
                new BufferedReader(new FileReader(FILE_PATH))) {

            while (reader.readLine() != null) {
                totalLines++;
            }

        } catch (IOException e) {
            System.out.println("Error counting events: " + e.getMessage());
            return new Event[0];
        }

        // Allocate a plain array
        Event[] events = new Event[totalLines];
        int eventCount = 0;

        // Second pass: load records
        try (BufferedReader reader =
                new BufferedReader(new FileReader(FILE_PATH))) {

            String line;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|", -1);

                if (data.length == 12) {
                    events[eventCount++] = new Event(
                            data[0], data[1], data[2],
                            data[3], data[4], data[5],
                            data[6], data[7], data[8],
                            data[9], data[10], data[11]
                    );

                } else if (data.length == 18) {
                    try {
                        events[eventCount++] = new Event(
                                data[0], data[1], data[2],
                                data[3], data[4], data[5],
                                data[6], data[7], data[8],
                                data[9], data[10], data[11],
                                data[12], data[13],
                                data[14], data[15],
                                Integer.parseInt(data[16]),
                                Integer.parseInt(data[17])
                        );

                    } catch (NumberFormatException e) {
                        System.out.println("Invalid event capacity: " + line);
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("Error loading events: " + e.getMessage());
        }

        // Return an array containing only valid events
        Event[] result = new Event[eventCount];

        for (int i = 0; i < eventCount; i++) {
            result[i] = events[i];
        }

        return result;
    }

    public static boolean updateEventStatus(
            String eventName,
            String eventDate,
            String organiserMatrixNumber,
            String newStatus) {

        ensureFileExists();

        int totalLines = 0;

        // Count file lines
        try (BufferedReader reader =
                new BufferedReader(new FileReader(FILE_PATH))) {

            while (reader.readLine() != null) {
                totalLines++;
            }

        } catch (IOException e) {
            System.out.println("Error reading events: " + e.getMessage());
            return false;
        }

        String[] updatedLines = new String[totalLines];
        int lineCount = 0;
        boolean found = false;

        // Read and update records
        try (BufferedReader reader =
                new BufferedReader(new FileReader(FILE_PATH))) {

            String line;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|", -1);

                if ((data.length == 12 || data.length == 18)
                        && data[0].equalsIgnoreCase(eventName)
                        && data[3].equalsIgnoreCase(eventDate)
                        && data[11].equalsIgnoreCase(organiserMatrixNumber)) {

                    data[10] = newStatus;
                    found = true;

                    StringBuilder rebuiltLine = new StringBuilder();

                    for (int i = 0; i < data.length; i++) {
                        if (i > 0) {
                            rebuiltLine.append("|");
                        }
                        rebuiltLine.append(data[i]);
                    }

                    line = rebuiltLine.toString();
                }

                updatedLines[lineCount++] = line;
            }

        } catch (IOException e) {
            System.out.println("Error reading events: " + e.getMessage());
            return false;
        }

        if (!found) {
            return false;
        }

        // Rewrite the file
        try (BufferedWriter writer =
                new BufferedWriter(new FileWriter(FILE_PATH))) {

            for (int i = 0; i < lineCount; i++) {
                writer.write(updatedLines[i]);
                writer.newLine();
            }

            return true;

        } catch (IOException e) {
            System.out.println("Error updating event: " + e.getMessage());
            return false;
        }
    }
}