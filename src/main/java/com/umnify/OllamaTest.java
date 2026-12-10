package com.umnify;

import com.umnify.service.OllamaService;

public class OllamaTest {

    public static void main(String[] args) {

        try {
            String answer = OllamaService.ask(
                "Suggest 3 university events for first-year students."
            );

            System.out.println("UMNIFY AI RESPONSE:");
            System.out.println(answer);

        } catch (Exception e) {
            System.out.println("AI CONNECTION FAILED:");
            e.printStackTrace();
        }
    }
}