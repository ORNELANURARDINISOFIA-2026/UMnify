package com.umnify.service;

import com.umnify.model.User;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import com.umnify.model.Student;
import com.umnify.model.Organiser;

public class UserManager {

private static final String FILE_PATH = "data/users.txt";
private static final int ITERATIONS = 120000;
private static final int KEY_LENGTH = 256;

// Register a new user
public boolean registerUser(User user) throws IOException {

    if (isMatrixNumberTaken(user.getMatrixNumber())) {
        return false;
    }

    String salt = generateSalt();
    String hashedPassword = hashPassword(user.getPassword(), salt);

    try (BufferedWriter writer = Files.newBufferedWriter(
            Paths.get(FILE_PATH),
            StandardCharsets.UTF_8,
            StandardOpenOption.CREATE,
            StandardOpenOption.APPEND)) {

        String hashedSecurityAnswer =
        hashPassword(user.getSecurityAnswer(), salt);

    writer.write(String.join("|",
            user.getFullName(),
            user.getMatrixNumber(),
            user.getFaculty(),
            user.getCourse(),
            user.getAccountType(),
            salt,
            hashedPassword,
            user.getSecurityQuestion(),
            hashedSecurityAnswer
    ));
        writer.newLine();
    }

    return true;
}

public User authenticateUser(String matrixNumber, String password)
throws IOException {

if (!Files.exists(Paths.get(FILE_PATH))) {
    return null;
}

try (BufferedReader reader = Files.newBufferedReader(
        Paths.get(FILE_PATH), StandardCharsets.UTF_8)) {

    String line;

    while ((line = reader.readLine()) != null) {

        String[] data = line.split("\\|", -1);

        if (data.length != 9) {
            continue;
        }

        String savedMatrixNumber = data[1];

        if (savedMatrixNumber.equalsIgnoreCase(matrixNumber.trim())) {

            String salt = data[5];
            String savedHash = data[6];

            String enteredHash = hashPassword(password, salt);

            if (enteredHash.equals(savedHash)) {

                return createUser(
                        data[0],
                        "",
                        data[1],
                        data[2],
                        data[3],
                        data[4],
                        data[6],
                        data[7],
                        data[8]
                );
            }

            return null;
        }
    }
}

return null;
}

// Check duplicate Matrix Number
public boolean isMatrixNumberTaken(String matrixNumber)
        throws IOException {

    if (!Files.exists(Paths.get(FILE_PATH))) {
        return false;
    }

    try (BufferedReader reader = Files.newBufferedReader(
            Paths.get(FILE_PATH), StandardCharsets.UTF_8)) {

        String line;

        while ((line = reader.readLine()) != null) {
            String[] data = line.split("\\|", -1);

            if (data.length == 9
                    && (data[1].equalsIgnoreCase(matrixNumber.trim()))) {
                return true;
            }
        }
    }

    return false;
}

// Load all registered users
public User[] loadUsers() throws IOException {

    if (!Files.exists(Paths.get(FILE_PATH))) {
        return new User[0];
    }

    User[] users = new User[1000];
    int count = 0;

    try (BufferedReader reader = Files.newBufferedReader(
            Paths.get(FILE_PATH), StandardCharsets.UTF_8)) {

        String line;

        while ((line = reader.readLine()) != null && count < users.length) {
            String[] data = line.split("\\|", -1);

            if (data.length != 9) {
                continue;
            }

            users[count] = createUser(
                    data[0],
                    "",
                    data[1],
                    data[2],
                    data[3],
                    data[4],
                    data[6],
                    data[7],
                    data[8]
            );

            count++;
        }
    }

    User[] result = new User[count];

    for (int i = 0; i < count; i++) {
        result[i] = users[i];
    }

    return result;
}

// Authenticate login
public User authenticate(String matrixNumber, String password)
        throws IOException {

    if (!Files.exists(Paths.get(FILE_PATH))) {
        return null;
    }

    try (BufferedReader reader = Files.newBufferedReader(
            Paths.get(FILE_PATH), StandardCharsets.UTF_8)) {

        String line;

        while ((line = reader.readLine()) != null) {
            String[] data = line.split("\\|", -1);

            if (data.length != 9) {
                continue;
            }

            if (decode(data[1]).equalsIgnoreCase(matrixNumber)) {

                String enteredHash = hashPassword(password, data[5]);

                if (enteredHash.equals(data[6])) {
                    return new User(
                            decode(data[0]),
                            "",
                            decode(data[1]),
                            decode(data[2]),
                            decode(data[3]),
                            decode(data[4]),
                            data[6],
                            decode(data[7]),
                            decode(data[8])
                    );
                }

                return null;
            }
        }
    }

    return null;
}

// Generate random salt
private String generateSalt() {
    byte[] salt = new byte[16];
    new SecureRandom().nextBytes(salt);
    return Base64.getEncoder().encodeToString(salt);
}

// Hash password using PBKDF2
private String hashPassword(String password, String salt) {

    PBEKeySpec spec = new PBEKeySpec(
            password.toCharArray(),
            Base64.getDecoder().decode(salt),
            ITERATIONS,
            KEY_LENGTH
    );

    try {
        SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] hash = factory.generateSecret(spec).getEncoded();

        return Base64.getEncoder().encodeToString(hash);

    } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
        throw new IllegalStateException("Password hashing failed.", e);

    } finally {
        spec.clearPassword();
    }
}

// Encode text to safely store it in a pipe-separated file
private String encode(String value) {
    return Base64.getEncoder().encodeToString(
            value.getBytes(StandardCharsets.UTF_8)
    );
}

// Decode stored text
private String decode(String value) {
    return new String(
            Base64.getDecoder().decode(value),
            StandardCharsets.UTF_8
    );
}

public String getSecurityQuestion(String matrixNumber) throws IOException {

if (!Files.exists(Paths.get(FILE_PATH))) {
    return null;
}

try (BufferedReader reader = Files.newBufferedReader(
        Paths.get(FILE_PATH), StandardCharsets.UTF_8)) {

    String line;

    while ((line = reader.readLine()) != null) {
        String[] data = line.split("\\|", -1);

        if (data.length == 9
                && data[1].equalsIgnoreCase(matrixNumber.trim())) {
            return data[7];
        }
    }
}

return null;
}

public boolean resetPassword(
String matrixNumber,
String securityAnswer,
String newPassword) throws IOException {

if (!Files.exists(Paths.get(FILE_PATH))) {
    return false;
}

String[] lines = new String[10000];
int count = 0;
boolean updated = false;

try (BufferedReader reader = Files.newBufferedReader(
        Paths.get(FILE_PATH), StandardCharsets.UTF_8)) {

    String line;

    while ((line = reader.readLine()) != null && count < lines.length) {

        String[] data = line.split("\\|", -1);

        if (data.length == 9
                && data[1].equalsIgnoreCase(matrixNumber.trim())) {

            String enteredAnswerHash =
                    hashPassword(securityAnswer.trim(), data[5]);

            if (!enteredAnswerHash.equals(data[8])) {
                return false;
            }

            String newPasswordHash =
                    hashPassword(newPassword, data[5]);

            data[6] = newPasswordHash;

            lines[count] = String.join("|",
                    data[0], data[1], data[2], data[3],
                    data[4], data[5], data[6], data[7], data[8]);

            updated = true;

        } else {
            lines[count] = line;
        }

        count++;
    }
}

if (!updated) {
    return false;
}

try (BufferedWriter writer = Files.newBufferedWriter(
        Paths.get(FILE_PATH), StandardCharsets.UTF_8)) {

    for (int i = 0; i < count; i++) {
        writer.write(lines[i]);
        writer.newLine();
    }
}

return true;
}

private User createUser(String fullName, String email,
                         String matrixNumber, String faculty,
                         String course, String accountType,
                         String password, String securityQuestion,
                         String securityAnswer) {

    if ("Student".equalsIgnoreCase(accountType)) {
        return new Student(
            fullName, email, matrixNumber, faculty, course,
            accountType, password, securityQuestion, securityAnswer
        );
    }

    if ("Organiser".equalsIgnoreCase(accountType)) {
        return new Organiser(
            fullName, email, matrixNumber, faculty, course,
            accountType, password, securityQuestion, securityAnswer
        );
    }

    return new User(
        fullName, email, matrixNumber, faculty, course,
        accountType, password, securityQuestion, securityAnswer
    );
}

}