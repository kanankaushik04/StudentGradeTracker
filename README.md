# Student Grade Tracker

A console-based Java application that lets you manage student records —
add, search, update, delete, sort, and analyze marks — through a clean,
menu-driven interface. Built as a demonstration of core Object-Oriented
Programming and Java fundamentals for an internship-level project.

---

## 1. Project Folder Structure

```
StudentGradeTracker/
│
├── src/
│   └── com/
│       └── tracker/
│           ├── Student.java                  # Model class (data + behavior)
│           ├── GradeTracker.java              # Main class (menu + logic)
│           ├── InvalidMarksException.java     # Custom checked exception
│           └── DuplicateStudentIdException.java # Custom checked exception
│
└── README.md                                  # Project documentation (this file)
```

This uses a standard Maven/Gradle-style `src` layout with a package
(`com.tracker`) so it drops straight into IntelliJ IDEA, Eclipse, or VS Code
as a normal Java project.

---

## 2. How to Run

### IntelliJ IDEA / Eclipse
1. Open the `StudentGradeTracker` folder as a new project.
2. Mark `src` as the **Sources Root** (IntelliJ usually does this automatically).
3. Run `GradeTracker.java` (it contains `public static void main`).

### VS Code
1. Open the folder, make sure the **Java Extension Pack** is installed.
2. Click **Run** above the `main` method in `GradeTracker.java`.

### Command line
```bash
cd StudentGradeTracker
javac -d out src/com/tracker/*.java
java -cp out com.tracker.GradeTracker
```

---

## 3. Explanation of Each Class

### `Student.java` (Model)
Represents one student record. All fields (`studentId`, `studentName`,
`marks`) are `private` — this is **encapsulation** — and are only reachable
through public getters/setters. It also owns two pieces of logic that
naturally belong to a student:
- `getGrade()` — converts marks into a letter grade (A+ to F).
- `isPassed()` — returns whether the student cleared the 40-mark pass bar.
- `toString()` — overridden so any `Student` object prints as a clean,
  aligned row instead of a memory address.

Keeping grade logic *inside* `Student` (rather than in the menu class)
means the data and the rules about that data travel together — a core OOP
idea.

### `GradeTracker.java` (Controller / Main)
The application's entry point and controller. It owns:
- The `ArrayList<Student> studentList` — the single in-memory data store.
- The main menu loop (`run()`), which reads a choice and dispatches to a
  dedicated private method per option (`addStudent()`, `viewAllStudents()`,
  etc.) instead of cramming logic into `main()`.
- Input-reading helpers (`readIntInput`, `readDoubleInput`,
  `readNonEmptyName`) that loop until they get valid input, using
  `try-catch` around `Integer.parseInt` / `Double.parseDouble` so a typo
  never crashes the program.
- Validation helpers (`validateMarks`, `isIdAlreadyUsed`) that enforce the
  business rules and throw the custom exceptions below when broken.

### `InvalidMarksException.java`
A custom **checked exception** thrown when marks fall outside `0–100`.
Using a purpose-built exception class (instead of a generic
`RuntimeException`) makes the `catch` blocks in `GradeTracker` explicit
about *what* went wrong, which is a pattern you'll see in real production
codebases.

### `DuplicateStudentIdException.java`
A custom checked exception thrown when `addStudent()` is called with an ID
that already exists in `studentList`, enforcing the "ID must be unique"
rule at the point of insertion.

---

## 4. Sample Output

```
===================================================
           STUDENT GRADE TRACKER SYSTEM
===================================================

--------------------- MENU -----------------------
1. Add Student
2. View All Students
3. Search Student by ID
4. Update Student Marks
5. Delete Student
6. Display Statistics
7. Sort Students by Marks
8. Exit
----------------------------------------------------
Enter your choice (1-8): 1

--- Add New Student ---
Enter Student ID: 101
Enter Student Name: Riya Sharma
Enter Marks (0-100): 88
[OK] Student added successfully -> ID: 101   | Name: Riya Sharma        | Marks: 88.00  | Grade: A

Enter your choice (1-8): 1
--- Add New Student ---
Enter Student ID: 102
Enter Student Name: Aman Verma
Enter Marks (0-100): 35
[OK] Student added successfully -> ID: 102   | Name: Aman Verma         | Marks: 35.00  | Grade: F

Enter your choice (1-8): 1
--- Add New Student ---
Enter Student ID: 101
[ERROR] A student with ID 101 already exists. ID must be unique.

Enter your choice (1-8): 2
--- All Students ---
ID: 101   | Name: Riya Sharma        | Marks: 88.00  | Grade: A
ID: 102   | Name: Aman Verma         | Marks: 35.00  | Grade: F
Total Students: 2

Enter your choice (1-8): 6
--- Class Statistics ---
Total Students        : 2
Average Marks          : 61.50
Highest Marks          : 88.00
Lowest Marks           : 35.00
Passed Students (>=40) : 1
Failed Students (<40)  : 1

Enter your choice (1-8): 8

Thank you for using Student Grade Tracker. Goodbye!
```

> This transcript was generated by actually compiling and running the
> program end-to-end (including the duplicate-ID rejection), not written
> by hand.

---

## 5. Time Complexity of Key Operations

| Operation                     | Complexity | Why |
|--------------------------------|:----------:|-----|
| Add Student                    | O(n)       | `isIdAlreadyUsed` scans the list once to guarantee uniqueness |
| View All Students               | O(n)       | Prints every element once |
| Search Student by ID            | O(n)       | Linear scan (`ArrayList` has no index by ID) |
| Update Marks                    | O(n)       | Locate via linear search, then O(1) update |
| Delete Student                  | O(n)       | Locate via linear search; `ArrayList.remove(Object)` is O(n) (shifts elements) |
| Display Statistics              | O(n)       | Single pass to compute sum, min, max, pass/fail counts |
| Sort by Marks                   | O(n²)      | Deliberately implemented as bubble sort for readability; see enhancements below |

`n` = number of students currently stored. Space complexity for all
operations is O(1) additional space (O(n) for the list itself), except
sorting, which is in-place.

---

## 6. Validation & Error Handling Summary

| Rule | Enforced by | Failure behavior |
|---|---|---|
| Marks must be 0–100 | `validateMarks()` → `InvalidMarksException` | Rejected with a clear message; record not saved |
| Student ID must be unique | `isIdAlreadyUsed()` → `DuplicateStudentIdException` | Add operation aborted |
| Name cannot be empty | `readNonEmptyName()` | Re-prompts until non-empty text is entered |
| Non-numeric input for ID/marks/menu choice | `try-catch` around `Integer.parseInt` / `Double.parseDouble` | Re-prompts instead of crashing (`NumberFormatException` caught) |

---

## 7. Future Enhancements

- **Persistent storage** — save/load records to a CSV file or an embedded
  database (SQLite via JDBC) so data survives across program runs.
- **Use `HashMap<Integer, Student>`** for O(1) ID lookups instead of the
  current O(n) linear search, once the dataset grows large.
- **`Collections.sort()` with a `Comparator`** instead of manual bubble
  sort, for O(n log n) sorting and less custom code to maintain.
- **Multi-subject support** — extend `Student` to hold marks per subject
  and compute an overall percentage.
- **Unit tests** (JUnit) for `Student` grade logic and `GradeTracker`
  validation rules.
- **Export reports** — generate a PDF/CSV class report from Option 6.
- **Simple GUI** (JavaFX or Swing) as a follow-up version once the console
  logic is solid, keeping the same underlying `Student`/`GradeTracker`
  classes.

---

## 8. Concepts Demonstrated

- Classes & Objects (`Student`, `GradeTracker`)
- Encapsulation (private fields + public getters/setters)
- ArrayList for dynamic record storage
- Loops (`while` menu loop, `for` in statistics/sorting)
- Conditional statements (grade calculation, validation)
- Method decomposition (one responsibility per method)
- Custom checked exceptions + `try-catch` exception handling
- `String.format` / `printf` for clean console output formatting
