package com.umnify.model;

public class Event {

    private String eventName;
    private String category;
    private String description;
    private String date;
    private String startTime;
    private String endTime;
    private String venue;
    private String organiser;
    private String participantLink;
    private String committeeLink;
    private String status;
    private String organiserMatrixNumber;

    // New registration settings
    private String registrationOpenDate;
    private String registrationOpenTime;
    private String registrationCloseDate;
    private String registrationCloseTime;
    private int participantCapacity;
    private int committeeCapacity;

    // Original constructor - keeps old code compatible
    public Event(String eventName, String category,
            String description, String date,
            String startTime, String endTime,
            String venue, String organiser,
            String participantLink, String committeeLink,
            String status, String organiserMatrixNumber) {

        this(eventName, category, description, date,
                startTime, endTime, venue, organiser,
                participantLink, committeeLink, status,
                organiserMatrixNumber,
                "", "", "", "", 0, 0);
    }

    // New constructor with registration settings
    public Event(String eventName, String category,
            String description, String date,
            String startTime, String endTime,
            String venue, String organiser,
            String participantLink, String committeeLink,
            String status, String organiserMatrixNumber,
            String registrationOpenDate,
            String registrationOpenTime,
            String registrationCloseDate,
            String registrationCloseTime,
            int participantCapacity,
            int committeeCapacity) {

        this.eventName = eventName;
        this.category = category;
        this.description = description;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.venue = venue;
        this.organiser = organiser;
        this.participantLink = participantLink;
        this.committeeLink = committeeLink;
        this.status = status;
        this.organiserMatrixNumber = organiserMatrixNumber;

        this.registrationOpenDate = registrationOpenDate;
        this.registrationOpenTime = registrationOpenTime;
        this.registrationCloseDate = registrationCloseDate;
        this.registrationCloseTime = registrationCloseTime;
        this.participantCapacity = participantCapacity;
        this.committeeCapacity = committeeCapacity;
    }

    public String getEventName() {
        return eventName;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public String getDate() {
        return date;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public String getVenue() {
        return venue;
    }

    public String getOrganiser() {
        return organiser;
    }

    public String getParticipantLink() {
        return participantLink;
    }

    public String getCommitteeLink() {
        return committeeLink;
    }

    public String getStatus() {
        return status;
    }

    public String getOrganiserMatrixNumber() {
        return organiserMatrixNumber;
    }

    public String getRegistrationOpenDate() {
        return registrationOpenDate;
    }

    public String getRegistrationOpenTime() {
        return registrationOpenTime;
    }

    public String getRegistrationCloseDate() {
        return registrationCloseDate;
    }

    public String getRegistrationCloseTime() {
        return registrationCloseTime;
    }

    public int getParticipantCapacity() {
        return participantCapacity;
    }

    public int getCommitteeCapacity() {
        return committeeCapacity;
    }
}