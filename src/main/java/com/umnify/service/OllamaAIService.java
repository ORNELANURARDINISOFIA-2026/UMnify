package com.umnify.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class OllamaAIService {

    private static final String API_URL =
            "http://localhost:11434/api/chat";

    private static final String MODEL = "qwen2.5:0.5b";

    private final HttpClient client;

    public OllamaAIService() {
        client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public String getAIResponse(String userMessage)
            throws IOException, InterruptedException {

        String systemPrompt =
                "You are UMnify AI, a friendly university event "
                + "assistant at University of Malaya. "
                + "Help students discover events, understand "
                + "event participation and organise campus activities. "
                + "Give clear, helpful and concise answers. "
                + "Do not invent event details.";

        String jsonBody = "{"
                + "\"model\":\"" + MODEL + "\","
                + "\"stream\":false,"
                + "\"messages\":["
                + "{"
                + "\"role\":\"system\","
                + "\"content\":\"" + escapeJson(systemPrompt) + "\""
                + "},"
                + "{"
                + "\"role\":\"user\","
                + "\"content\":\"" + escapeJson(userMessage) + "\""
                + "}"
                + "]"
                + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(120))
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException(
                    "Ollama error: " + response.body()
            );
        }

        return extractContent(response.body());
    }

    private String escapeJson(String text) {

        return text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private String extractContent(String json)
            throws IOException {

        String key = "\"content\":\"";
        int start = json.indexOf(key);

        if (start == -1) {
            throw new IOException(
                    "Could not find AI response in Ollama result."
            );
        }

        start += key.length();

        StringBuilder result = new StringBuilder();
        boolean escaped = false;

        for (int i = start; i < json.length(); i++) {

            char c = json.charAt(i);

            if (escaped) {

                switch (c) {
                    case 'n':
                        result.append('\n');
                        break;
                    case 'r':
                        result.append('\r');
                        break;
                    case 't':
                        result.append('\t');
                        break;
                    case '"':
                        result.append('"');
                        break;
                    case '\\':
                        result.append('\\');
                        break;
                    case '/':
                        result.append('/');
                        break;
                    case 'u':
                        if (i + 4 < json.length()) {
                            String hex = json.substring(i + 1, i + 5);
                            result.append((char) Integer.parseInt(hex, 16));
                            i += 4;
                        }
                        break;
                    default:
                        result.append(c);
                }

                escaped = false;

            } else if (c == '\\') {

                escaped = true;

            } else if (c == '"') {

                return result.toString();

            } else {

                result.append(c);
            }
        }

        throw new IOException("Invalid response from Ollama.");
    }
}