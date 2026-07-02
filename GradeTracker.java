

import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * GradeTracker.java
 * ---------------------------------------------------------
 * Entry point of the Student Grade Tracker application.
 *
 * This class is responsible for:
 *   - Displaying a menu-driven console interface
 *   - Reading and validating user input
 *   - Delegating each menu option to its own dedicated method
 *   - Managing the in-memory list of Student objects (ArrayList)
 *
 * Design notes:
 *   - Every menu option lives in its own private method instead of
 *     being written inline inside main(). This keeps main() short,
 *     readable, and easy to extend.
 *   - Input validation and error handling use try-catch blocks so
 *     that a bad input (e.g. typing text instead of a number) never
 *     crashes the program.
 * ---------------------------------------------------------
 */
public class GradeTracker {

    // Central in-memory data store for all student records.
    private final ArrayList<Student> studentList = new ArrayList<>();

    // Single shared Scanner instance for reading console input.
    private final Scanner scanner = new Scanner(System.in);

    /**
     * Application entry point.
     */
    public static void main(String[] args) {
        GradeTracker tracker = new GradeTracker();
        tracker.run();
    }

    /**
     * Runs the main menu loop until the user chooses to exit.
     */
    public void run() {
        printBanner();
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readMenuChoice();

            switch (choice) {
                case 1:
                    addStudent();
                    break;
                case 2:
                    viewAllStudents();
                    break;
                case 3:
                    searchStudentById();
                    break;
                case 4:
                    updateStudentMarks();
                    break;
                case 5:
                    deleteStudent();
                    break;
                case 6:
                    displayStatistics();
                    break;
                case 7:
                    sortStudentsByMarks();
                    break;
                case 8:
                    running = false;
                    System.out.println("\nThank you for using Student Grade Tracker. Goodbye!\n");
                    break;
                default:
                    System.out.println("\n[!] Invalid choice. Please select an option between 1 and 8.\n");
            }
        }
        scanner.close();
    }

    // ============================================================
    //  UI HELPERS
    // ============================================================

    private void printBanner() {
        System.out.println("===================================================");
        System.out.println("           STUDENT GRADE TRACKER SYSTEM           ");
        System.out.println("===================================================");
    }

    private void printMenu() {
        System.out.println("\n--------------------- MENU -----------------------");
        System.out.println("1. Add Student");
        System.out.println("2. View All Students");
        System.out.println("3. Search Student by ID");
        System.out.println("4. Update Student Marks");
        System.out.println("5. Delete Student");
        System.out.println("6. Display Statistics");
        System.out.println("7. Sort Students by Marks");
        System.out.println("8. Exit");
        System.out.println("----------------------------------------------------");
        System.out.print("Enter your choice (1-8): ");
    }

    /**
     * Reads the menu choice safely. If the user types something that
     * is not a valid integer, InputMismatchException is caught and
     * -1 is returned so the main loop can show the "invalid choice"
     * message instead of crashing.
     */
    private int readMenuChoice() {
        try {
            int choice = Integer.parseInt(scanner.nextLine().trim());
            return choice;
        } catch (NumberFormatException e) {
            return -1; // Will fall into the "default" case of the switch
        }
    }

    // ============================================================
    //  1. ADD STUDENT
    // ============================================================

    private void addStudent() {
        System.out.println("\n--- Add New Student ---");
        try {
            int id = readIntInput("Enter Student ID: ");

            if (isIdAlreadyUsed(id)) {
                throw new DuplicateStudentIdException(
                        "A student with ID " + id + " already exists. ID must be unique.");
            }

            String name = readNonEmptyName("Enter Student Name: ");

            double marks = readDoubleInput("Enter Marks (0-100): ");
            validateMarks(marks);

            Student student = new Student(id, name, marks);
            studentList.add(student);

            System.out.println("[OK] Student added successfully -> " + student);

        } catch (DuplicateStudentIdException | InvalidMarksException e) {
            // Handles our custom, business-rule-specific exceptions
            System.out.println("[ERROR] " + e.getMessage());
        } catch (Exception e) {
            // Safety net for any other unexpected input issue
            System.out.println("[ERROR] Something went wrong while adding the student: " + e.getMessage());
        }
    }

    // ============================================================
    //  2. VIEW ALL STUDENTS
    // ============================================================

    private void viewAllStudents() {
        System.out.println("\n--- All Students ---");
        if (studentList.isEmpty()) {
            System.out.println("No student records found. Add a student first (Option 1).");
            return;
        }

        for (Student s : studentList) {
            System.out.println(s);
        }
        System.out.println("Total Students: " + studentList.size());
    }

    // ============================================================
    //  3. SEARCH STUDENT BY ID
    // ============================================================

    private void searchStudentById() {
        System.out.println("\n--- Search Student ---");
        if (studentList.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }

        int id = readIntInput("Enter Student ID to search: ");
        Student found = findStudentById(id);

        if (found != null) {
            System.out.println("[FOUND] " + found);
        } else {
            System.out.println("[!] No student found with ID " + id);
        }
    }

    // ============================================================
    //  4. UPDATE STUDENT MARKS
    // ============================================================

    private void updateStudentMarks() {
        System.out.println("\n--- Update Student Marks ---");
        if (studentList.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }

        int id = readIntInput("Enter Student ID to update: ");
        Student student = findStudentById(id);

        if (student == null) {
            System.out.println("[!] No student found with ID " + id);
            return;
        }

        try {
            double newMarks = readDoubleInput("Enter new marks for " + student.getStudentName() + " (0-100): ");
            validateMarks(newMarks);
            student.setMarks(newMarks);
            System.out.println("[OK] Marks updated successfully -> " + student);
        } catch (InvalidMarksException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    // ============================================================
    //  5. DELETE STUDENT
    // ============================================================

    private void deleteStudent() {
        System.out.println("\n--- Delete Student ---");
        if (studentList.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }

        int id = readIntInput("Enter Student ID to delete: ");
        Student student = findStudentById(id);

        if (student == null) {
            System.out.println("[!] No student found with ID " + id);
            return;
        }

        studentList.remove(student);
        System.out.println("[OK] Student with ID " + id + " has been deleted.");
    }

    // ============================================================
    //  6. DISPLAY STATISTICS
    // ============================================================

    private void displayStatistics() {
        System.out.println("\n--- Class Statistics ---");
        if (studentList.isEmpty()) {
            System.out.println("No student records found. Nothing to calculate.");
            return;
        }

        double total = 0;
        double highest = studentList.get(0).getMarks();
        double lowest = studentList.get(0).getMarks();
        int passCount = 0;
        int failCount = 0;

        for (Student s : studentList) {
            double marks = s.getMarks();
            total += marks;

            if (marks > highest) {
                highest = marks;
            }
            if (marks < lowest) {
                lowest = marks;
            }
            if (s.isPassed()) {
                passCount++;
            } else {
                failCount++;
            }
        }

        double average = total / studentList.size();

        System.out.printf("Total Students     : %d%n", studentList.size());
        System.out.printf("Average Marks       : %.2f%n", average);
        System.out.printf("Highest Marks       : %.2f%n", highest);
        System.out.printf("Lowest Marks        : %.2f%n", lowest);
        System.out.printf("Passed Students (>=40): %d%n", passCount);
        System.out.printf("Failed Students (<40) : %d%n", failCount);
    }

    // ============================================================
    //  7. SORT STUDENTS BY MARKS
    // ============================================================

    private void sortStudentsByMarks() {
        System.out.println("\n--- Sort Students by Marks ---");
        if (studentList.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }

        System.out.println("1. Ascending (lowest to highest)");
        System.out.println("2. Descending (highest to lowest)");
        int order = readIntInput("Choose sort order (1-2): ");

        // Simple, beginner-friendly bubble sort so the logic is easy to follow.
        // For larger datasets, Collections.sort() with a Comparator would be
        // preferable (see "Future Enhancements" in the README).
        int n = studentList.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - 1 - i; j++) {
                Student a = studentList.get(j);
                Student b = studentList.get(j + 1);

                boolean shouldSwap = (order == 2)
                        ? a.getMarks() < b.getMarks()   // descending
                        : a.getMarks() > b.getMarks();  // ascending (default)

                if (shouldSwap) {
                    studentList.set(j, b);
                    studentList.set(j + 1, a);
                }
            }
        }

        System.out.println("[OK] Students sorted successfully.\n");
        viewAllStudents();
    }

    // ============================================================
    //  VALIDATION HELPERS
    // ============================================================

    /**
     * Ensures marks fall within the valid 0-100 range.
     *
     * @throws InvalidMarksException if marks are out of range
     */
    private void validateMarks(double marks) throws InvalidMarksException {
        if (marks < 0 || marks > 100) {
            throw new InvalidMarksException("Marks must be between 0 and 100. You entered: " + marks);
        }
    }

    /**
     * Checks whether a given student ID is already present in the list.
     */
    private boolean isIdAlreadyUsed(int id) {
        return findStudentById(id) != null;
    }

    /**
     * Searches the ArrayList for a student with the given ID.
     * Runs in O(n) time since it's a linear scan.
     *
     * @return the matching Student, or null if not found
     */
    private Student findStudentById(int id) {
        for (Student s : studentList) {
            if (s.getStudentId() == id) {
                return s;
            }
        }
        return null;
    }

    // ============================================================
    //  SAFE INPUT READING HELPERS (with try-catch validation)
    // ============================================================

    /**
     * Repeatedly prompts the user until a valid integer is entered.
     */
    private int readIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("[!] Invalid input. Please enter a whole number.");
            }
        }
    }

    /**
     * Repeatedly prompts the user until a valid decimal number is entered.
     */
    private double readDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("[!] Invalid input. Please enter a numeric value (e.g. 75 or 75.5).");
            }
        }
    }

    /**
     * Repeatedly prompts the user until a non-empty student name is entered.
     */
    private String readNonEmptyName(String prompt) {
        while (true) {
            System.out.print(prompt);
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) {
                System.out.println("[!] Student name cannot be empty. Please try again.");
            } else {
                return name;
            }
        }
    }
}
