package com.umnify.model;

public class Application {

    private String matrixNumber;
    private String eventName;
    private String eventDate;
    private String applicationType;
    private String status;

    public Application(String matrixNumber, String eventName,
                       String eventDate, String applicationType,
                       String status) {

        this.matrixNumber = matrixNumber;
        this.eventName = eventName;
        this.eventDate = eventDate;
        this.applicationType = applicationType;
        this.status = status;
    }

    public String getMatrixNumber() {
        return matrixNumber;
    }

    public String getEventName() {
        return eventName;
    }

    public String getEventDate() {
        return eventDate;
    }

    public String getApplicationType() {
        return applicationType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}