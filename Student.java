/**
 * Student.java
 * Represents a single student with their details.
 * This is our "model" class — it just holds data.
 */
public class Student {

    // ── Fields ────────────────────────────────────────────────────────────────
    private int    id;      // Unique student ID
    private String name;   // Full name
    private int    age;    // Age in years
    private String course; // Enrolled course / major
    private double gpa;    // Grade Point Average (0.0 – 4.0)

    // ── Constructor ───────────────────────────────────────────────────────────
    /**
     * Creates a new Student with all required details.
     *
     * @param id     Unique numeric ID
     * @param name   Student's full name
     * @param age    Student's age
     * @param course Course or major the student is enrolled in
     * @param gpa    Student's GPA (0.0 to 4.0)
     */
    public Student(int id, String name, int age, String course, double gpa) {
        this.id     = id;
        this.name   = name;
        this.age    = age;
        this.course = course;
        this.gpa    = gpa;
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public int    getId()     { return id;     }
    public String getName()   { return name;   }
    public int    getAge()    { return age;    }
    public String getCourse() { return course; }
    public double getGpa()    { return gpa;    }

    // ── Setters (used when updating a student) ────────────────────────────────
    public void setName(String name)     { this.name   = name;   }
    public void setAge(int age)          { this.age    = age;    }
    public void setCourse(String course) { this.course = course; }
    public void setGpa(double gpa)       { this.gpa    = gpa;    }

    /**
     * Converts this student to a single line of text for saving to a file.
     * Format:  id|name|age|course|gpa
     * Example: 1|Alice Smith|20|Computer Science|3.85
     *
     * The pipe character '|' is used as a separator because it rarely
     * appears in names or course titles.
     */
    public String toFileString() {
        return id + "|" + name + "|" + age + "|" + course + "|" + gpa;
    }

    /**
     * Re-creates a Student object from a saved file line.
     * This is the reverse of toFileString().
     *
     * @param line One line read from the data file
     * @return A Student object, or null if the line is malformed
     */
    public static Student fromFileString(String line) {
        try {
            // Split the line on the pipe separator
            String[] parts = line.split("\\|");

            // We expect exactly 5 parts: id, name, age, course, gpa
            if (parts.length != 5) return null;

            int    id     = Integer.parseInt(parts[0].trim());
            String name   = parts[1].trim();
            int    age    = Integer.parseInt(parts[2].trim());
            String course = parts[3].trim();
            double gpa    = Double.parseDouble(parts[4].trim());

            return new Student(id, name, age, course, gpa);
        } catch (NumberFormatException e) {
            // If parsing fails, skip this line
            return null;
        }
    }

    /**
     * Returns a nicely formatted string for displaying on the console.
     */
    @Override
    public String toString() {
        return String.format(
            "  ID     : %d%n" +
            "  Name   : %s%n" +
            "  Age    : %d%n" +
            "  Course : %s%n" +
            "  GPA    : %.2f",
            id, name, age, course, gpa
        );
    }
}
