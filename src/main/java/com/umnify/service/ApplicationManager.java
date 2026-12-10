package com.umnify.service;

import com.umnify.model.Application;
import com.umnify.exception.ApplicationRegistrationException;
import com.umnify.model.Event;


import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class ApplicationManager {

    private static final String FILE_PATH = "data/applications.txt";

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.ENGLISH);

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);

    private static void ensureFileExists() throws IOException {
        File file = new File(FILE_PATH);
        File parent = file.getParentFile();

        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        if (!file.exists()) {
            file.createNewFile();
        }
    }

    // =========================================
    // LOAD ALL APPLICATIONS USING PLAIN ARRAY
    // =========================================

    public static Application[] getAllApplicationsArray() {
        int totalLines = 0;

        try {
            ensureFileExists();

            try (BufferedReader reader =
                    new BufferedReader(new FileReader(FILE_PATH))) {

                while (reader.readLine() != null) {
                    totalLines++;
                }
            }

        } catch (IOException e) {
            System.out.println("Error counting applications: " + e.getMessage());
            return new Application[0];
        }

        Application[] applications = new Application[totalLines];
        int count = 0;

        try (BufferedReader reader =
                new BufferedReader(new FileReader(FILE_PATH))) {

            String line;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|", -1);

                if (data.length == 5) {
                    applications[count++] = new Application(
                            data[0], data[1], data[2],
                            data[3], data[4]
                    );

                } else if (data.length == 4) {
                    applications[count++] = new Application(
                            data[0], data[1], data[2],
                            "Participant", data[3]
                    );
                }
            }

        } catch (IOException e) {
            System.out.println("Error loading applications: " + e.getMessage());
        }

        Application[] result = new Application[count];

        for (int i = 0; i < count; i++) {
            result[i] = applications[i];
        }

        return result;
    }

    public static Application[] getApplicationsByStudentArray(
            String matrixNumber) {

        Application[] all = getAllApplicationsArray();
        Application[] temporary = new Application[all.length];
        int count = 0;

        for (Application application : all) {
            if (application.getMatrixNumber()
                    .equalsIgnoreCase(matrixNumber)) {
                temporary[count++] = application;
            }
        }

        Application[] result = new Application[count];

        for (int i = 0; i < count; i++) {
            result[i] = temporary[i];
        }

        return result;
    }

    // =========================================
    // CHECK DUPLICATE APPLICATION
    // =========================================

    public static boolean hasApplication(
            String matrixNumber,
            String eventName,
            String applicationType) {

        Application[] applications = getAllApplicationsArray();

        for (int i = 0; i < applications.length; i++) {
            Application application = applications[i];

            if (application.getMatrixNumber().equalsIgnoreCase(matrixNumber)
                    && application.getEventName().equalsIgnoreCase(eventName)
                    && application.getApplicationType()
                            .equalsIgnoreCase(applicationType)) {
                return true;
            }
        }

        return false;
    }

    // =========================================
    // REGISTRATION STATUS
    // =========================================

    public static synchronized String getRegistrationStatus(
            String matrixNumber,
            Event event,
            String applicationType) {

        if (event == null) {
            return "INVALID";
        }

        if (event.getStatus() != null
                && event.getStatus().equalsIgnoreCase("Cancelled")) {
            return "CANCELLED";
        }

        if (hasApplication(
                matrixNumber, event.getEventName(), applicationType)) {
            return "ALREADY_APPLIED";
        }

        String openingDate = event.getRegistrationOpenDate();
        String openingTime = event.getRegistrationOpenTime();
        String closingDate = event.getRegistrationCloseDate();
        String closingTime = event.getRegistrationCloseTime();

        boolean noRegistrationSettings =
                isBlank(openingDate)
                && isBlank(openingTime)
                && isBlank(closingDate)
                && isBlank(closingTime);

        if (!noRegistrationSettings) {
            try {
                LocalDateTime openingDateTime = LocalDateTime.of(
                        LocalDate.parse(openingDate, DATE_FORMAT),
                        LocalTime.parse(openingTime, TIME_FORMAT)
                );

                LocalDateTime closingDateTime = LocalDateTime.of(
                        LocalDate.parse(closingDate, DATE_FORMAT),
                        LocalTime.parse(closingTime, TIME_FORMAT)
                );

                LocalDateTime now = LocalDateTime.now();

                if (now.isBefore(openingDateTime)) {
                    return "NOT_OPEN";
                }

                if (now.isAfter(closingDateTime)) {
                    return "CLOSED";
                }

            } catch (Exception e) {
                return "INVALID";
            }
        }

        int capacity = getCapacity(event, applicationType);

        if (capacity < 0) {
            return "INVALID";
        }

        if (capacity > 0) {
            int currentCount = getActiveApplicationCount(
                    event.getEventName(),
                    event.getDate(),
                    applicationType
            );

            if (currentCount >= capacity) {
                return "FULL";
            }
        }

        return "OPEN";
    }

    private static int getCapacity(Event event, String applicationType) {
        if (applicationType.toLowerCase().contains("committee")) {
            return event.getCommitteeCapacity();
        }

        if (applicationType.equalsIgnoreCase("Participant")) {
            return event.getParticipantCapacity();
        }

        return -1;
    }

    // =========================================
    // COUNT ACTIVE APPLICATIONS
    // =========================================

    public static int getActiveApplicationCount(
            String eventName,
            String eventDate,
            String applicationType) {

        int count = 0;
        Application[] applications = getAllApplicationsArray();

        for (int i = 0; i < applications.length; i++) {
            Application application = applications[i];

            boolean sameEvent =
                    application.getEventName().equalsIgnoreCase(eventName)
                    && application.getEventDate().equalsIgnoreCase(eventDate);

            boolean sameType =
                    application.getApplicationType()
                            .equalsIgnoreCase(applicationType);

            boolean occupiesCapacity =
                    application.getStatus().equalsIgnoreCase("Pending")
                    || application.getStatus().equalsIgnoreCase("Selected");

            if (sameEvent && sameType && occupiesCapacity) {
                count++;
            }
        }

        return count;
    }

    // =========================================
    // REGISTER STUDENT
    // =========================================

    public static synchronized boolean registerStudent(
        String matrixNumber,
        Event event,
        String applicationType) {

    try {
        registerStudentWithException(
                matrixNumber, event, applicationType
        );

        return true;

    } catch (ApplicationRegistrationException e) {
        System.out.println("Registration failed: " + e.getMessage());
        return false;
    }
}

// Custom exception handling
public static synchronized void registerStudentWithException(
        String matrixNumber,
        Event event,
        String applicationType)
        throws ApplicationRegistrationException {

    if (event == null) {
        throw new ApplicationRegistrationException(
                "The selected event does not exist."
        );
    }

    String status = getRegistrationStatus(
            matrixNumber, event, applicationType
    );

    if (!status.equals("OPEN")) {
        String message;

        switch (status) {
            case "ALREADY_APPLIED":
                message = "You have already applied for this event.";
                break;

            case "FULL":
                message = "Registration is full.";
                break;

            case "NOT_OPEN":
                message = "Registration has not opened yet.";
                break;

            case "CLOSED":
                message = "Registration has closed.";
                break;

            case "CANCELLED":
                message = "This event has been cancelled.";
                break;

            default:
                message = "Registration is currently unavailable.";
                break;
        }

        throw new ApplicationRegistrationException(message);
    }

    Application application = new Application(
            matrixNumber,
            event.getEventName(),
            event.getDate(),
            applicationType,
            "Pending"
    );

    if (!addApplication(application)) {
        throw new ApplicationRegistrationException(
                "Unable to save your application."
        );
    }
}
    // Compatibility overload
    public static synchronized boolean registerStudent(
            String matrixNumber,
            String eventName,
            String eventDate,
            String applicationType) {

        Event[] events = EventManager.getAllEventsArray();

        for (int i = 0; i < events.length; i++) {
            Event event = events[i];

            if (event.getEventName().equalsIgnoreCase(eventName)
                    && event.getDate().equalsIgnoreCase(eventDate)) {

                return registerStudent(
                        matrixNumber, event, applicationType
                );
            }
        }

        return false;
    }

    // =========================================
    // SAVE APPLICATION
    // =========================================

    public static synchronized boolean addApplication(
            Application application) {

        try {
            ensureFileExists();

            try (BufferedWriter writer =
                    new BufferedWriter(new FileWriter(FILE_PATH, true))) {

                writer.write(
                        application.getMatrixNumber() + "|"
                        + application.getEventName() + "|"
                        + application.getEventDate() + "|"
                        + application.getApplicationType() + "|"
                        + application.getStatus()
                );

                writer.newLine();
            }

            return true;

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================================
    // SAVE ARRAY BACK TO FILE
    // =========================================

    private static boolean saveApplications(
            Application[] applications, int count) {

        try {
            ensureFileExists();

            try (BufferedWriter writer =
                    new BufferedWriter(new FileWriter(FILE_PATH))) {

                for (int i = 0; i < count; i++) {
                    Application application = applications[i];

                    writer.write(
                            application.getMatrixNumber() + "|"
                            + application.getEventName() + "|"
                            + application.getEventDate() + "|"
                            + application.getApplicationType() + "|"
                            + application.getStatus()
                    );

                    writer.newLine();
                }
            }

            return true;

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================================
    // UPDATE APPLICATION STATUS
    // =========================================

    public static synchronized boolean updateStatus(
            String matrixNumber,
            String eventName,
            String applicationType,
            String newStatus) {

        Application[] applications = getAllApplicationsArray();
        boolean found = false;

        for (int i = 0; i < applications.length; i++) {
            Application application = applications[i];

            if (application.getMatrixNumber().equalsIgnoreCase(matrixNumber)
                    && application.getEventName().equalsIgnoreCase(eventName)
                    && application.getApplicationType()
                            .equalsIgnoreCase(applicationType)) {

                application.setStatus(newStatus);
                found = true;
            }
        }

        if (!found) {
            return false;
        }

        return saveApplications(applications, applications.length);
    }

    // =========================================
    // COMPLETE SELECTED APPLICATIONS
    // =========================================

    public static synchronized boolean completeEventApplications(
            String eventName,
            String eventDate) {

        Application[] applications = getAllApplicationsArray();
        boolean updated = false;

        for (int i = 0; i < applications.length; i++) {
            Application application = applications[i];

            boolean sameEvent =
                    application.getEventName().equalsIgnoreCase(eventName)
                    && application.getEventDate().equalsIgnoreCase(eventDate);

            boolean selected =
                    application.getStatus().equalsIgnoreCase("Selected");

            if (sameEvent && selected) {
                application.setStatus("Completed");
                updated = true;
            }
        }

        if (!updated) {
            return true;
        }

        return saveApplications(applications, applications.length);
    }

    // =========================================
    // HELPER
    // =========================================

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}