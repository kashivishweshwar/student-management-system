import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Main.java
 *
 * Entry point of the Student Management System.
 *
 * Responsibilities:
 *   - Show the console menu
 *   - Read user input safely
 *   - Call the right method on StudentManager
 *
 * Think of this as the "front desk" — it takes requests from the user
 * and delegates the real work to StudentManager.
 *
 * HOW TO RUN:
 *   javac Student.java StudentManager.java Main.java
 *   java Main
 */
public class Main {

    // Shared scanner — we create ONE scanner for the whole program's lifetime
    private static Scanner scanner = new Scanner(System.in);

    // The manager that handles all business logic + file I/O
    private static StudentManager manager = new StudentManager();

    // ── Entry Point ───────────────────────────────────────────────────────────
    public static void main(String[] args) {
        printWelcome();

        // Keep showing the menu until the user chooses to exit
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("  Enter your choice: ");

            switch (choice) {
                case 1  -> handleAdd();
                case 2  -> manager.viewAllStudents();
                case 3  -> handleViewOne();
                case 4  -> handleUpdate();
                case 5  -> handleDelete();
                case 6  -> { running = false; printGoodbye(); }
                default -> System.out.println("  [!] Invalid choice. Please enter 1–6.\n");
            }
        }

        scanner.close(); // Always close the scanner when done
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  MENU HANDLERS
    //  Each handler collects input, validates it, then calls StudentManager.
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Handles the ADD flow.
     * Collects all student fields from the user, validates them,
     * then calls manager.addStudent().
     */
    private static void handleAdd() {
        System.out.println("\n  ┌─────────────────────────────────────────┐");
        System.out.println("  │            ADD NEW STUDENT               │");
        System.out.println("  └─────────────────────────────────────────┘");

        int id = readInt("  Enter Student ID       : ");
        if (id <= 0) {
            System.out.println("  [!] ID must be a positive number.\n");
            return;
        }

        String name = readString("  Enter Name              : ");
        if (name.isEmpty()) {
            System.out.println("  [!] Name cannot be empty.\n");
            return;
        }

        int age = readInt("  Enter Age               : ");
        if (age <= 0 || age > 120) {
            System.out.println("  [!] Please enter a valid age (1–120).\n");
            return;
        }

        String course = readString("  Enter Course / Major    : ");
        if (course.isEmpty()) {
            System.out.println("  [!] Course cannot be empty.\n");
            return;
        }

        double gpa = readDouble("  Enter GPA (0.0 – 4.0)  : ");
        if (gpa < 0.0 || gpa > 4.0) {
            System.out.println("  [!] GPA must be between 0.0 and 4.0.\n");
            return;
        }

        manager.addStudent(id, name, age, course, gpa);
        System.out.println();
    }

    /**
     * Handles the VIEW ONE flow.
     * Asks for an ID and shows that student's details.
     */
    private static void handleViewOne() {
        System.out.println("\n  ┌─────────────────────────────────────────┐");
        System.out.println("  │           SEARCH STUDENT BY ID           │");
        System.out.println("  └─────────────────────────────────────────┘");

        int id = readInt("  Enter Student ID to search: ");
        manager.viewStudent(id);
        System.out.println();
    }

    /**
     * Handles the UPDATE flow.
     * Shows current values and lets the user overwrite only the fields
     * they want to change (pressing Enter skips a field).
     */
    private static void handleUpdate() {
        System.out.println("\n  ┌─────────────────────────────────────────┐");
        System.out.println("  │            UPDATE STUDENT                │");
        System.out.println("  └─────────────────────────────────────────┘");

        int id = readInt("  Enter Student ID to update: ");

        // Show current data so the user knows what they're changing
        manager.viewStudent(id);

        // Check the student actually exists before asking more questions
        if (manager.findById(id) == null) {
            System.out.println();
            return;
        }

        System.out.println("\n  (Press Enter to keep the current value)\n");

        // Collect new values — empty/invalid means "keep old value"
        String newName   = readString("  New Name              : ");
        int    newAge    = readOptionalInt("  New Age               : ");
        String newCourse = readString("  New Course / Major    : ");
        double newGpa    = readOptionalDouble("  New GPA (0.0 – 4.0)  : ");

        // Validate GPA only if the user actually entered one
        if (newGpa != -1.0 && (newGpa < 0.0 || newGpa > 4.0)) {
            System.out.println("  [!] GPA must be between 0.0 and 4.0. Update cancelled.\n");
            return;
        }

        manager.updateStudent(id, newName, newAge, newCourse, newGpa);
        System.out.println();
    }

    /**
     * Handles the DELETE flow.
     * Asks for confirmation before permanently removing a record.
     */
    private static void handleDelete() {
        System.out.println("\n  ┌─────────────────────────────────────────┐");
        System.out.println("  │            DELETE STUDENT                │");
        System.out.println("  └─────────────────────────────────────────┘");

        int id = readInt("  Enter Student ID to delete: ");

        // Show the student so the user can confirm they have the right one
        manager.viewStudent(id);

        if (manager.findById(id) == null) {
            System.out.println();
            return;
        }

        // Safety confirmation — avoids accidental deletions
        String confirm = readString("\n  Are you sure you want to delete this student? (yes/no): ");
        if (confirm.equalsIgnoreCase("yes") || confirm.equalsIgnoreCase("y")) {
            manager.deleteStudent(id);
        } else {
            System.out.println("  [✓] Delete cancelled.");
        }
        System.out.println();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  SAFE INPUT HELPERS
    //  These methods handle Scanner errors so the program never crashes
    //  from bad input like letters when a number is expected.
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Reads an integer from the user.
     * Keeps asking until a valid integer is entered.
     */
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = scanner.nextInt();
                scanner.nextLine(); // consume leftover newline
                return value;
            } catch (InputMismatchException e) {
                scanner.nextLine(); // discard the bad input
                System.out.println("  [!] Please enter a whole number.");
            }
        }
    }

    /**
     * Reads an optional integer.
     * If the user just presses Enter, returns -1 (meaning "no change").
     */
    private static int readOptionalInt(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) return -1; // sentinel: "keep old value"
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("  [!] Not a valid number. Keeping old value.");
            return -1;
        }
    }

    /**
     * Reads a double (decimal number) from the user.
     * Keeps asking until a valid double is entered.
     */
    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = scanner.nextDouble();
                scanner.nextLine();
                return value;
            } catch (InputMismatchException e) {
                scanner.nextLine();
                System.out.println("  [!] Please enter a decimal number (e.g. 3.75).");
            }
        }
    }

    /**
     * Reads an optional double.
     * If the user just presses Enter, returns -1.0 (meaning "no change").
     */
    private static double readOptionalDouble(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) return -1.0;
        try {
            return Double.parseDouble(input);
        } catch (NumberFormatException e) {
            System.out.println("  [!] Not a valid number. Keeping old value.");
            return -1.0;
        }
    }

    /**
     * Reads a trimmed line of text.
     * Returns "" (empty string) if the user presses Enter with nothing typed.
     */
    private static String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  UI HELPERS
    // ══════════════════════════════════════════════════════════════════════════

    /** Prints the main menu. */
    private static void printMenu() {
        System.out.println("\n  ╔═══════════════════════════════════════════╗");
        System.out.printf ("  ║   STUDENT MANAGEMENT SYSTEM  [%3d records]║%n",
                            manager.getCount());
        System.out.println("  ╠═══════════════════════════════════════════╣");
        System.out.println("  ║  1.  Add New Student                      ║");
        System.out.println("  ║  2.  View All Students                    ║");
        System.out.println("  ║  3.  Search Student by ID                 ║");
        System.out.println("  ║  4.  Update Student                       ║");
        System.out.println("  ║  5.  Delete Student                       ║");
        System.out.println("  ║  6.  Exit                                 ║");
        System.out.println("  ╚═══════════════════════════════════════════╝");
    }

    /** Printed once when the program starts. */
    private static void printWelcome() {
        System.out.println("\n  =============================================");
        System.out.println("    Welcome to Student Management System");
        System.out.println("    Data is saved automatically to students.txt");
        System.out.println("  =============================================");
    }

    /** Printed when the user chooses to exit. */
    private static void printGoodbye() {
        System.out.println("\n  =============================================");
        System.out.println("    All data saved. Goodbye!");
        System.out.println("  =============================================\n");
    }
}
