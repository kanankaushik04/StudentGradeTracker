

/**
 * Student.java
 * ---------------------------------------------------------
 * Represents a single student record in the Grade Tracker system.
 *
 * This class follows the principle of ENCAPSULATION:
 * all fields are private and can only be accessed / modified
 * through public getters and setters. This protects the internal
 * state of the object from being changed in an uncontrolled way.
 * ---------------------------------------------------------
 */
public class Student {

    // ---------- Fields (private -> encapsulated) ----------
    private int studentId;
    private String studentName;
    private double marks;

    // ---------- Constructors ----------

    /**
     * Default (no-argument) constructor.
     * Useful if we ever need to create an "empty" Student object
     * and populate its fields later using setters.
     */
    public Student() {
    }

    /**
     * Parameterized constructor - the one used most often in this project.
     * Creates a fully initialized Student object in a single step.
     *
     * @param studentId   unique identifier of the student
     * @param studentName full name of the student
     * @param marks       marks scored (0 - 100)
     */
    public Student(int studentId, String studentName, double marks) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.marks = marks;
    }

    // ---------- Getters and Setters ----------

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public double getMarks() {
        return marks;
    }

    public void setMarks(double marks) {
        this.marks = marks;
    }

    /**
     * Derives the letter grade from the current marks.
     * This keeps grade calculation logic close to the data it
     * operates on, instead of scattering "if marks >= 90" checks
     * all over the GradeTracker class.
     *
     * Grading scale:
     *   90 - 100 : A+
     *   80 - 89  : A
     *   70 - 79  : B
     *   60 - 69  : C
     *   40 - 59  : D
     *   Below 40 : F
     *
     * @return the letter grade as a String
     */
    public String getGrade() {
        if (marks >= 90) {
            return "A+";
        } else if (marks >= 80) {
            return "A";
        } else if (marks >= 70) {
            return "B";
        } else if (marks >= 60) {
            return "C";
        } else if (marks >= 40) {
            return "D";
        } else {
            return "F";
        }
    }

    /**
     * Convenience method used by the statistics feature to determine
     * whether this student has passed (marks >= 40).
     *
     * @return true if the student passed, false otherwise
     */
    public boolean isPassed() {
        return marks >= 40;
    }

    /**
     * Returns a neatly formatted, human-readable representation
     * of the student record. Overriding toString() means we can
     * simply do System.out.println(studentObject) anywhere in the
     * program and get a clean printout.
     */
    @Override
    public String toString() {
        return String.format(
                "ID: %-5d | Name: %-18s | Marks: %-6.2f | Grade: %-2s",
                studentId, studentName, marks, getGrade()
        );
    }
}
