package com.umnify.model;

public class Organiser extends User {

    public Organiser(String fullName, String email, String matrixNumber,
                     String faculty, String course, String accountType,
                     String password, String securityQuestion,
                     String securityAnswer) {

        super(fullName, email, matrixNumber, faculty, course,
              accountType, password, securityQuestion, securityAnswer);
    }

    @Override
    public String getDashboardWelcomeMessage() {
        return "Welcome back, "+getFullName()+ "!";
    }
}