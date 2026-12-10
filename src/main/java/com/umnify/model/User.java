package com.umnify.model;

public class User {

    // User information
    private String fullName;
    private String email;
    private String matrixNumber;
    private String faculty;
    private String course;
    private String accountType;
    private String password;
    private String securityQuestion;
    private String securityAnswer;

    // Constructor
    public User(String fullName, String email, String matrixNumber,
                String faculty, String course,
                String accountType, String password,
                String securityQuestion, String securityAnswer) {

        this.fullName = fullName;
        this.email = email;
        this.matrixNumber = matrixNumber;
        this.faculty = faculty;
        this.course = course;
        this.accountType = accountType;
        this.password = password;
        this.securityQuestion = securityQuestion;
        this.securityAnswer = securityAnswer;
    }

    // Getters
    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getMatrixNumber() {
        return matrixNumber;
    }

    public String getFaculty() {
        return faculty;
    }

    public String getCourse() {
        return course;
    }

    public String getAccountType() {
        return accountType;
    }

    public String getPassword() {
        return password;
    }

    public String getSecurityQuestion() {
        return securityQuestion;
    }

    public String getSecurityAnswer() {
        return securityAnswer;
    }

    // Setters
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setFaculty(String faculty) {
        this.faculty = faculty;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setSecurityQuestion(String securityQuestion) {
        this.securityQuestion = securityQuestion;
    }

    public void setSecurityAnswer(String securityAnswer) {
        this.securityAnswer = securityAnswer;
    }
    
    // Method for polymorphism
public String getDashboardWelcomeMessage() {
    return "Welcome to UMnify!";
}
}