package com.example.studentmanagement;

import com.example.studentmanagement.dao.DuplicateEmailException;
import com.example.studentmanagement.dao.StudentDAO;
import com.example.studentmanagement.model.Student;
import com.example.studentmanagement.util.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.regex.Pattern;

public class Main {
    private static final int MAX_NAME_LENGTH = 150;
    private static final int MAX_GENDER_LENGTH = 30;
    private static final int MAX_EMAIL_LENGTH = 254;
    private static final int MAX_PHONE_LENGTH = 30;
    private static final int MAX_COURSE_LENGTH = 100;
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final Scanner scanner = new Scanner(System.in);
    private final StudentDAO studentDAO = new StudentDAO();

    public static void main(String[] args) {
        try (Connection ignored = DBConnection.getConnection()) {
            System.out.println("Connected to the student_management database.");
            new Main().run();
        } catch (IllegalStateException exception) {
            System.err.println("Configuration error: " + exception.getMessage());
        } catch (SQLException exception) {
            System.err.println("Could not connect to MySQL: " + exception.getMessage());
            System.err.println("Check that MySQL is running, the database exists, and DB_URL, "
                    + "DB_USERNAME, and DB_PASSWORD are correct.");
        }
    }

    private void run() {
        boolean running = true;
        while (running) {
            showMenu();
            switch (readMenuChoice()) {
                case 1 -> addStudent();
                case 2 -> viewAllStudents();
                case 3 -> searchStudent();
                case 4 -> updateStudent();
                case 5 -> deleteStudent();
                case 6 -> {
                    System.out.println("Goodbye!");
                    running = false;
                }
                default -> System.out.println("Please enter a menu option from 1 to 6.");
            }
        }
    }

    private void showMenu() {
        System.out.println();
        System.out.println("=== Student Management System ===");
        System.out.println("1. Add Student");
        System.out.println("2. View All Students");
        System.out.println("3. Search Student by ID");
        System.out.println("4. Update Student Details");
        System.out.println("5. Delete Student");
        System.out.println("6. Exit");
    }

    private int readMenuChoice() {
        String input = readLine("Choose an option: ");
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException exception) {
            return -1;
        }
    }

    private void addStudent() {
        System.out.println("\n--- Add Student ---");
        Student student = readStudentDetails();
        try {
            int studentId = studentDAO.addStudent(student);
            System.out.println("Student added successfully. Student ID: " + studentId);
        } catch (SQLException exception) {
            showDatabaseError(exception);
        }
    }

    private void viewAllStudents() {
        System.out.println("\n--- All Students ---");
        try {
            List<Student> students = studentDAO.findAllStudents();
            if (students.isEmpty()) {
                System.out.println("No students found.");
                return;
            }
            printStudents(students);
        } catch (SQLException exception) {
            showDatabaseError(exception);
        }
    }

    private void searchStudent() {
        System.out.println("\n--- Search Student ---");
        int studentId = readStudentId();
        try {
            Optional<Student> student = studentDAO.findStudentById(studentId);
            if (student.isPresent()) {
                printStudents(List.of(student.get()));
            } else {
                System.out.println("No student found with ID " + studentId + ".");
            }
        } catch (SQLException exception) {
            showDatabaseError(exception);
        }
    }

    private void updateStudent() {
        System.out.println("\n--- Update Student ---");
        int studentId = readStudentId();
        try {
            Optional<Student> result = studentDAO.findStudentById(studentId);
            if (result.isEmpty()) {
                System.out.println("No student found with ID " + studentId + ".");
                return;
            }

            Student student = result.get();
            System.out.println("Press Enter to keep the current value shown in brackets.");
            student.setFullName(readUpdatedText("Full name", student.getFullName(), MAX_NAME_LENGTH));
            student.setAge(readUpdatedNumber("Age", student.getAge(), 1, 120));
            student.setGender(readUpdatedText("Gender", student.getGender(), MAX_GENDER_LENGTH));
            student.setEmail(readUpdatedEmail(student.getEmail()));
            student.setPhoneNumber(
                    readUpdatedText("Phone number", student.getPhoneNumber(), MAX_PHONE_LENGTH));
            student.setCourse(readUpdatedText("Course", student.getCourse(), MAX_COURSE_LENGTH));
            student.setMarks(readUpdatedDecimal("Marks", student.getMarks(), 0, 100));

            if (studentDAO.updateStudent(student)) {
                System.out.println("Student details updated successfully.");
            } else {
                System.out.println("The student was not found. No details were updated.");
            }
        } catch (DuplicateEmailException exception) {
            System.out.println(exception.getMessage());
        } catch (SQLException exception) {
            showDatabaseError(exception);
        }
    }

    private void deleteStudent() {
        System.out.println("\n--- Delete Student ---");
        int studentId = readStudentId();
        try {
            if (studentDAO.deleteStudent(studentId)) {
                System.out.println("Student deleted successfully.");
            } else {
                System.out.println("No student found with ID " + studentId + ".");
            }
        } catch (SQLException exception) {
            showDatabaseError(exception);
        }
    }

    private Student readStudentDetails() {
        String fullName = readRequiredText("Full name: ", MAX_NAME_LENGTH);
        int age = readIntegerInRange("Age (1-120): ", 1, 120);
        String gender = readRequiredText("Gender: ", MAX_GENDER_LENGTH);
        String email = readEmail("Email: ");
        String phoneNumber = readRequiredText("Phone number: ", MAX_PHONE_LENGTH);
        String course = readRequiredText("Course: ", MAX_COURSE_LENGTH);
        double marks = readDecimalInRange("Marks (0-100): ", 0, 100);
        return new Student(fullName, age, gender, email, phoneNumber, course, marks);
    }

    private int readStudentId() {
        return readIntegerInRange("Student ID: ", 1, Integer.MAX_VALUE);
    }

    private String readRequiredText(String prompt, int maxLength) {
        while (true) {
            String value = readLine(prompt).trim();
            if (value.isEmpty()) {
                System.out.println("This value cannot be empty.");
            } else if (value.length() > maxLength) {
                System.out.println("Please enter no more than " + maxLength + " characters.");
            } else {
                return value;
            }
        }
    }

    private String readEmail(String prompt) {
        while (true) {
            String email = readRequiredText(prompt, MAX_EMAIL_LENGTH);
            if (EMAIL_PATTERN.matcher(email).matches()) {
                return email;
            }
            System.out.println("Please enter a valid email address, for example name@example.com.");
        }
    }

    private int readIntegerInRange(String prompt, int minimum, int maximum) {
        while (true) {
            String input = readLine(prompt);
            try {
                int value = Integer.parseInt(input);
                if (value >= minimum && value <= maximum) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // The prompt below explains the accepted value.
            }
            System.out.println("Please enter a whole number from " + minimum + " to " + maximum + ".");
        }
    }

    private double readDecimalInRange(String prompt, double minimum, double maximum) {
        while (true) {
            String input = readLine(prompt);
            try {
                double value = Double.parseDouble(input);
                if (Double.isFinite(value) && value >= minimum && value <= maximum) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // The prompt below explains the accepted value.
            }
            System.out.println("Please enter a number from " + minimum + " to " + maximum + ".");
        }
    }

    private String readUpdatedText(String label, String currentValue, int maxLength) {
        while (true) {
            String value = readLine(label + " [" + currentValue + "]: ").trim();
            if (value.isEmpty()) {
                return currentValue;
            }
            if (value.length() <= maxLength) {
                return value;
            }
            System.out.println("Please enter no more than " + maxLength + " characters.");
        }
    }

    private String readUpdatedEmail(String currentEmail) {
        while (true) {
            String email = readLine("Email [" + currentEmail + "]: ").trim();
            if (email.isEmpty()) {
                return currentEmail;
            }
            if (email.length() <= MAX_EMAIL_LENGTH && EMAIL_PATTERN.matcher(email).matches()) {
                return email;
            }
            System.out.println("Please enter a valid email address, for example name@example.com.");
        }
    }

    private int readUpdatedNumber(String label, int currentValue, int minimum, int maximum) {
        while (true) {
            String input = readLine(label + " [" + currentValue + "]: ").trim();
            if (input.isEmpty()) {
                return currentValue;
            }
            try {
                int value = Integer.parseInt(input);
                if (value >= minimum && value <= maximum) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // The prompt below explains the accepted value.
            }
            System.out.println("Please enter a whole number from " + minimum + " to " + maximum
                    + ", or press Enter to keep the current value.");
        }
    }

    private double readUpdatedDecimal(String label, double currentValue, double minimum, double maximum) {
        while (true) {
            String input = readLine(label + " [" + currentValue + "]: ").trim();
            if (input.isEmpty()) {
                return currentValue;
            }
            try {
                double value = Double.parseDouble(input);
                if (Double.isFinite(value) && value >= minimum && value <= maximum) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // The prompt below explains the accepted value.
            }
            System.out.println("Please enter a number from " + minimum + " to " + maximum
                    + ", or press Enter to keep the current value.");
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private void printStudents(List<Student> students) {
        System.out.printf("%-5s | %-25s | %-3s | %-20s | %-30s | %-15s | %-20s | %s%n",
                "ID", "Name", "Age", "Gender", "Email", "Phone", "Course", "Marks");
        System.out.println("-".repeat(145));
        for (Student student : students) {
            System.out.printf("%-5d | %-25s | %-3d | %-20s | %-30s | %-15s | %-20s | %.2f%n",
                    student.getStudentId(),
                    student.getFullName(),
                    student.getAge(),
                    student.getGender(),
                    student.getEmail(),
                    student.getPhoneNumber(),
                    student.getCourse(),
                    student.getMarks());
        }
    }

    private void showDatabaseError(SQLException exception) {
        System.err.println("Database operation failed: " + exception.getMessage());
    }
}
