import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/*
 * LIBRARY MANAGEMENT SYSTEM
 * ----------------------------------------------------
 * Requirements covered:
 * - Max 3 books per student
 * - Fine of ₹2/day after due date
 * - Displays due date and return date
 * - Shows total fine
 * - Prevents issuing duplicate books (same book to same student)
 */

// Represents a single book-issue transaction
class IssueRecord {
    String bookName;
    LocalDate issueDate;
    LocalDate dueDate;
    LocalDate returnDate; // null until the book is returned
    double fine;

    IssueRecord(String bookName, LocalDate issueDate, LocalDate dueDate) {
        this.bookName = bookName;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = null;
        this.fine = 0.0;
    }

    boolean isReturned() {
        return returnDate != null;
    }
}

// Represents a student and the books they currently/previously hold
class Student {
    String studentId;
    String name;
    List<IssueRecord> records;

    static final int MAX_BOOKS = 3;
    static final double FINE_PER_DAY = 2.0;

    Student(String studentId, String name) {
        this.studentId = studentId;
        this.name = name;
        this.records = new ArrayList<>();
    }

    long currentlyIssuedCount() {
        return records.stream().filter(r -> !r.isReturned()).count();
    }

    boolean hasBookIssued(String bookName) {
        for (IssueRecord r : records) {
            if (!r.isReturned() && r.bookName.equalsIgnoreCase(bookName)) {
                return true;
            }
        }
        return false;
    }

    String issueBook(String bookName, int loanDays) {
        if (currentlyIssuedCount() >= MAX_BOOKS) {
            return "❌ Cannot issue \"" + bookName + "\" — " + name + " already has the maximum of "
                    + MAX_BOOKS + " books issued.";
        }
        if (hasBookIssued(bookName)) {
            return "❌ Duplicate not allowed — \"" + bookName + "\" is already issued to " + name + ".";
        }

        LocalDate issueDate = LocalDate.now();
        LocalDate dueDate = issueDate.plusDays(loanDays);
        records.add(new IssueRecord(bookName, issueDate, dueDate));

        return "✅ \"" + bookName + "\" issued to " + name + ". Issue Date: " + issueDate
                + " | Due Date: " + dueDate;
    }

    String returnBook(String bookName) {
        for (IssueRecord r : records) {
            if (!r.isReturned() && r.bookName.equalsIgnoreCase(bookName)) {
                r.returnDate = LocalDate.now();
                long daysLate = ChronoUnit.DAYS.between(r.dueDate, r.returnDate);
                r.fine = daysLate > 0 ? daysLate * FINE_PER_DAY : 0.0;

                String result = "📕 \"" + bookName + "\" returned by " + name
                        + " | Due Date: " + r.dueDate
                        + " | Return Date: " + r.returnDate;

                if (r.fine > 0) {
                    result += "\n   ⚠ Overdue by " + daysLate + " day(s). Fine: ₹" + r.fine;
                } else {
                    result += "\n   👍 Returned on time. No fine.";
                }
                return result;
            }
        }
        return "❌ \"" + bookName + "\" is not currently issued to " + name + ".";
    }

    double totalFine() {
        double total = 0;
        for (IssueRecord r : records) {
            total += r.fine;
        }
        return total;
    }

    void printDetails() {
        System.out.println("\n--- Student: " + name + " (ID: " + studentId + ") ---");
        if (records.isEmpty()) {
            System.out.println("No books issued yet.");
            return;
        }
        for (IssueRecord r : records) {
            System.out.println("Book: " + r.bookName
                    + " | Issue: " + r.issueDate
                    + " | Due: " + r.dueDate
                    + " | Return: " + (r.isReturned() ? r.returnDate : "Not returned yet")
                    + " | Fine: ₹" + r.fine);
        }
        System.out.println("Total Fine: ₹" + totalFine());
    }
}

// Manages the collection of students
class LibraryManager {
    List<Student> students = new ArrayList<>();
    static final int DEFAULT_LOAN_DAYS = 14; // 2-week loan period

    Student findStudent(String studentId) {
        for (Student s : students) {
            if (s.studentId.equalsIgnoreCase(studentId)) {
                return s;
            }
        }
        return null;
    }

    Student findOrCreateStudent(String studentId, String name) {
        Student s = findStudent(studentId);
        if (s == null) {
            s = new Student(studentId, name);
            students.add(s);
        }
        return s;
    }
}

public class Library {
    public static void main(String[] args) {
        LibraryManager library = new LibraryManager();
        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n===== LIBRARY MENU =====");
            System.out.println("1. Issue Book");
            System.out.println("2. Return Book");
            System.out.println("3. View Student Details");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");
            choice = Integer.parseInt(sc.nextLine().trim());

            switch (choice) {
                case 1: {
                    System.out.print("Enter Student ID: ");
                    String id = sc.nextLine().trim();
                    System.out.print("Enter Student Name: ");
                    String name = sc.nextLine().trim();
                    System.out.print("Enter Book Name: ");
                    String book = sc.nextLine().trim();

                    Student student = library.findOrCreateStudent(id, name);
                    System.out.println(student.issueBook(book, LibraryManager.DEFAULT_LOAN_DAYS));
                    break;
                }
                case 2: {
                    System.out.print("Enter Student ID: ");
                    String id = sc.nextLine().trim();
                    Student student = library.findStudent(id);
                    if (student == null) {
                        System.out.println("❌ No such student found.");
                        break;
                    }
                    System.out.print("Enter Book Name to Return: ");
                    String book = sc.nextLine().trim();
                    System.out.println(student.returnBook(book));
                    break;
                }
                case 3: {
                    System.out.print("Enter Student ID: ");
                    String id = sc.nextLine().trim();
                    Student student = library.findStudent(id);
                    if (student == null) {
                        System.out.println("❌ No such student found.");
                    } else {
                        student.printDetails();
                    }
                    break;
                }
                case 4:
                    System.out.println("Exiting....");
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        } while (choice != 4);

        sc.close();
    }
}