import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * StudentManager.java
 *
 * This class is the "brain" of the application.
 * It manages an ArrayList of students and handles:
 *   - Adding / viewing / updating / deleting students (CRUD)
 *   - Reading student data from a text file on startup
 *   - Writing student data back to the text file after every change
 */
public class StudentManager {

    // ── Constants ─────────────────────────────────────────────────────────────
    // The file where all student records are stored between sessions
    private static final String DATA_FILE = "students.txt";

    // ── Fields ────────────────────────────────────────────────────────────────
    // In-memory list of all students — this is what we work with at runtime
    private ArrayList<Student> studentList;

    // ── Constructor ───────────────────────────────────────────────────────────
    /**
     * Creates the StudentManager and immediately loads any existing
     * records from the data file into the ArrayList.
     */
    public StudentManager() {
        studentList = new ArrayList<>();
        loadFromFile(); // Populate list from file on startup
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  CRUD OPERATIONS
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * ADD — Adds a brand-new student to the list and saves to file.
     *
     * @param id     Must be unique; we validate this here
     * @param name   Student's full name
     * @param age    Student's age
     * @param course Enrolled course / major
     * @param gpa    GPA between 0.0 and 4.0
     * @return true if added successfully, false if the ID already exists
     */
    public boolean addStudent(int id, String name, int age, String course, double gpa) {
        // Check for duplicate ID before adding
        if (findById(id) != null) {
            System.out.println("  [!] A student with ID " + id + " already exists.");
            return false;
        }

        // Create the Student object and add it to our list
        Student newStudent = new Student(id, name, age, course, gpa);
        studentList.add(newStudent);

        // Immediately persist the change to the file
        saveToFile();

        System.out.println("  [✓] Student added successfully!");
        return true;
    }

    /**
     * VIEW ALL — Prints every student in the list to the console.
     * If the list is empty, a friendly message is shown instead.
     */
    public void viewAllStudents() {
        if (studentList.isEmpty()) {
            System.out.println("  [!] No students found. Add some students first.");
            return;
        }

        System.out.println("\n  ┌─────────────────────────────────────────┐");
        System.out.println("  │         ALL STUDENT RECORDS              │");
        System.out.println("  └─────────────────────────────────────────┘");

        // Loop through the ArrayList and print each student
        for (int i = 0; i < studentList.size(); i++) {
            System.out.println("\n  ── Student " + (i + 1) + " ─────────────────────────");
            System.out.println(studentList.get(i)); // calls Student.toString()
        }
        System.out.println("\n  Total records: " + studentList.size());
    }

    /**
     * VIEW ONE — Finds and displays a single student by ID.
     *
     * @param id The ID to search for
     */
    public void viewStudent(int id) {
        Student student = findById(id);

        if (student == null) {
            System.out.println("  [!] No student found with ID: " + id);
        } else {
            System.out.println("\n  ── Student Details ───────────────────────");
            System.out.println(student);
        }
    }

    /**
     * UPDATE — Updates fields for the student with the given ID.
     *
     * Passing an empty string "" for name/course means "keep the old value".
     * Passing -1 for age or gpa means "keep the old value".
     *
     * @param id        ID of the student to update
     * @param newName   New name, or "" to keep existing
     * @param newAge    New age, or -1 to keep existing
     * @param newCourse New course, or "" to keep existing
     * @param newGpa    New GPA, or -1.0 to keep existing
     * @return true if the student was found and updated, false otherwise
     */
    public boolean updateStudent(int id, String newName, int newAge,
                                  String newCourse, double newGpa) {
        Student student = findById(id);

        if (student == null) {
            System.out.println("  [!] No student found with ID: " + id);
            return false;
        }

        // Only update a field if the caller provided a new value
        if (!newName.isEmpty())   student.setName(newName);
        if (newAge   != -1)       student.setAge(newAge);
        if (!newCourse.isEmpty()) student.setCourse(newCourse);
        if (newGpa   != -1.0)     student.setGpa(newGpa);

        // Save the updated list back to the file
        saveToFile();

        System.out.println("  [✓] Student ID " + id + " updated successfully!");
        return true;
    }

    /**
     * DELETE — Removes the student with the given ID from the list.
     *
     * @param id The ID of the student to remove
     * @return true if found and removed, false if not found
     */
    public boolean deleteStudent(int id) {
        Student student = findById(id);

        if (student == null) {
            System.out.println("  [!] No student found with ID: " + id);
            return false;
        }

        // Remove the student from the ArrayList
        studentList.remove(student);

        // Persist the change
        saveToFile();

        System.out.println("  [✓] Student ID " + id + " deleted successfully!");
        return true;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  HELPER: FIND BY ID
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Searches the ArrayList for a student with the given ID.
     *
     * @param id The ID to look for
     * @return The matching Student, or null if not found
     */
    public Student findById(int id) {
        for (Student s : studentList) {        // enhanced for-loop over ArrayList
            if (s.getId() == id) {
                return s;                      // found it — return immediately
            }
        }
        return null;                           // not found
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  FILE I/O
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * SAVE — Writes the entire ArrayList to the text file.
     *
     * The file is overwritten completely each time (simple & reliable).
     * Each student occupies exactly one line in the format:
     *   id|name|age|course|gpa
     */
    private void saveToFile() {
        // try-with-resources automatically closes the writer even if an error occurs
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DATA_FILE))) {

            for (Student s : studentList) {
                writer.write(s.toFileString()); // convert student → "1|Alice|20|CS|3.8"
                writer.newLine();               // write a newline after each record
            }

        } catch (IOException e) {
            System.out.println("  [ERROR] Could not save data to file: " + e.getMessage());
        }
    }

    /**
     * LOAD — Reads the text file and populates the ArrayList on startup.
     *
     * If the file doesn't exist yet (first run), we simply start with an
     * empty list — no error is shown.
     */
    private void loadFromFile() {
        File file = new File(DATA_FILE);

        // First run: file doesn't exist yet — that's perfectly fine
        if (!file.exists()) {
            return;
        }

        // try-with-resources to ensure the reader is closed after use
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {

            String line;
            // readLine() returns null at end-of-file
            while ((line = reader.readLine()) != null) {
                line = line.trim();

                // Skip blank lines
                if (line.isEmpty()) continue;

                // Parse the line back into a Student object
                Student s = Student.fromFileString(line);
                if (s != null) {
                    studentList.add(s);
                }
            }

        } catch (IOException e) {
            System.out.println("  [ERROR] Could not read data file: " + e.getMessage());
        }
    }

    /**
     * Returns the number of students currently in the system.
     * Used by Main to display a status line in the menu.
     */
    public int getCount() {
        return studentList.size();
    }
}
