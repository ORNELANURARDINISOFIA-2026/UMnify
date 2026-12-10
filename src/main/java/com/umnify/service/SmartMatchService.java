package com.umnify.service;

import com.umnify.model.Event;
import java.io.*;

public class SmartMatchService {

    private static final String FILE_PATH = "data/preferences.txt";

    public static class Recommendation {

        private String name;
        private String category;
        private String date;
        private String venue;
        private String description;
        private int matchPercentage;
        private String reason;

        public Recommendation(
                String name, String category, String date,
                String venue, String description,
                int matchPercentage, String reason) {

            this.name = name;
            this.category = category;
            this.date = date;
            this.venue = venue;
            this.description = description;
            this.matchPercentage = matchPercentage;
            this.reason = reason;
        }

        public String getName() { return name; }
        public String getCategory() { return category; }
        public String getDate() { return date; }
        public String getVenue() { return venue; }
        public String getDescription() { return description; }
        public int getMatchPercentage() { return matchPercentage; }
        public String getReason() { return reason; }
    }

    // CHECK PREVIOUS SUBMISSION

    public static boolean hasAnswered(String matrixNumber) {

        File file = new File(FILE_PATH);

        if (!file.exists()) {
            return false;
        }

        try (BufferedReader reader =
                new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|", -1);

                if (data.length == 6
                        && data[0].equalsIgnoreCase(matrixNumber)) {
                    return true;
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return false;
    }

    // SAVE PREFERENCES

    public static boolean savePreferences(
            String matrixNumber,
            String interest,
            String activity,
            String participation,
            String frequency,
            String goal) {

        File file = new File(FILE_PATH);

        try {
            File parent = file.getParentFile();

            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }

            if (hasAnswered(matrixNumber)) {
                return false;
            }

            try (BufferedWriter writer =
                    new BufferedWriter(new FileWriter(file, true))) {

                writer.write(
                        matrixNumber + "|"
                        + interest + "|"
                        + activity + "|"
                        + participation + "|"
                        + frequency + "|"
                        + goal
                );

                writer.newLine();
            }

            return true;

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    // LOAD SAVED PREFERENCES

    public static String[] loadPreferences(String matrixNumber) {

        File file = new File(FILE_PATH);

        if (!file.exists()) {
            return null;
        }

        try (BufferedReader reader =
                new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|", -1);

                if (data.length == 6
                        && data[0].equalsIgnoreCase(matrixNumber)) {
                    return data;
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return null;
    }

    // GET ACTIVITY TYPE

    private static String getActivityType(Event event) {

        String category = event.getCategory();

        if (category == null) {
            return "";
        }

        switch (category) {
            case "Technology & Coding":
            case "Academic & Career":
                return "Workshops & Learning";

            case "Volunteering & Community":
                return "Community Service";

            case "Arts & Culture":
                return "Creative Activities";

            case "Sports & Fitness":
                return "Social & Networking";

            default:
                return "";
        }
    }

    // GET PARTICIPATION STYLE

    private static String getParticipationStyle(Event event) {

        String details = (
                event.getEventName() + " "
                + event.getDescription()
        ).toLowerCase();

        if (details.contains("small group")) {
            return "Small groups";
        }

        if (details.contains("large group")
                || details.contains("team")) {
            return "Large groups";
        }

        if (details.contains("committee")
                || details.contains("ajk")) {
            return "As a committee / AJK";
        }

        if (details.contains("individual")) {
            return "Individually";
        }

        return "";
    }

    // ADD REASON TO PLAIN ARRAY

    private static String combineReasons(
            String[] reasons, int count) {

        String result = "";

        for (int i = 0; i < count; i++) {
            if (i > 0) {
                result += ", ";
            }

            result += reasons[i];
        }

        return result;
    }

    // GET PERSONALIZED RECOMMENDATIONS USING ARRAYS

    public static Recommendation[] getRecommendations(
            String interest,
            String activity,
            String participation,
            String frequency,
            String goal) {

        Event[] events = EventManager.getAllEventsArray();

        Recommendation[] temporary =
                new Recommendation[events.length];

        int resultCount = 0;

        for (int i = 0; i < events.length; i++) {

            Event event = events[i];

            if (event == null) {
                continue;
            }

            if (event.getStatus() != null
                    && event.getStatus().equalsIgnoreCase("Cancelled")) {
                continue;
            }

            int score = 0;

            String[] reasons = new String[5];
            int reasonCount = 0;

            // 1. MAIN INTEREST: 30%

            if (interest.equals(event.getCategory())) {
                score += 30;
                reasons[reasonCount++] = "matches your main interest";
            }

            // 2. PREFERRED ACTIVITY: 25%

            if (activity.equals(getActivityType(event))) {
                score += 25;
                reasons[reasonCount++] = "matches your preferred activity";
            }

            // 3. PARTICIPATION STYLE: 15%

            String eventStyle = getParticipationStyle(event);

            if (participation.equals("No preference")) {
                score += 15;
                reasons[reasonCount++] =
                        "offers flexibility in participation";

            } else if (!eventStyle.isEmpty()
                    && participation.equals(eventStyle)) {

                score += 15;
                reasons[reasonCount++] =
                        "matches your participation style";
            }

            // 4. FREQUENCY: 10%

            if (frequency.equals("Whenever I'm available")) {
                score += 10;
                reasons[reasonCount++] =
                        "fits your flexible schedule";
            }

            // 5. PERSONAL GOAL: 20%

            String details = (
                    event.getEventName() + " "
                    + event.getDescription() + " "
                    + event.getCategory()
            ).toLowerCase();

            boolean goalMatch = false;

            if (goal.equals("New Skills")
                    && (details.contains("learn")
                    || details.contains("workshop")
                    || details.contains("skill")
                    || details.contains("training"))) {

                goalMatch = true;
            }

            if (goal.equals("New Friends & Connections")
                    && (details.contains("community")
                    || details.contains("network")
                    || details.contains("social")
                    || details.contains("team"))) {

                goalMatch = true;
            }

            if (goal.equals("Career Opportunities")
                    && (details.contains("career")
                    || details.contains("industry")
                    || details.contains("professional"))) {

                goalMatch = true;
            }

            if (goal.equals("Personal Development")
                    && (details.contains("development")
                    || details.contains("personal")
                    || details.contains("creative")
                    || details.contains("leadership"))) {

                goalMatch = true;
            }

            if (goal.equals("Fun & Experiences")
                    && (details.contains("fun")
                    || details.contains("experience")
                    || details.contains("sports")
                    || details.contains("festival"))) {

                goalMatch = true;
            }

            if (goalMatch) {
                score += 20;
                reasons[reasonCount++] =
                        "supports your personal goal";
            }

            // EXCLUDE ZERO-PERCENT MATCHES

            if (score == 0) {
                continue;
            }

            String reason = "Recommended because it "
                    + combineReasons(reasons, reasonCount) + ".";

            temporary[resultCount++] = new Recommendation(
                    event.getEventName(),
                    event.getCategory(),
                    event.getDate(),
                    event.getVenue(),
                    event.getDescription(),
                    score,
                    reason
            );
        }

        // SORT USING BUBBLE SORT

        for (int i = 0; i < resultCount - 1; i++) {
            for (int j = 0; j < resultCount - i - 1; j++) {

                if (temporary[j].getMatchPercentage()
                        < temporary[j + 1].getMatchPercentage()) {

                    Recommendation temp = temporary[j];
                    temporary[j] = temporary[j + 1];
                    temporary[j + 1] = temp;
                }
            }
        }

        // RETURN TOP 3

        int finalCount = Math.min(3, resultCount);

        Recommendation[] results =
                new Recommendation[finalCount];

        for (int i = 0; i < finalCount; i++) {
            results[i] = temporary[i];
        }

        return results;
    }
}