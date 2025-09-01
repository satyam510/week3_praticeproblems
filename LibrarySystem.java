import java.util.*;

class Book {
    String bookId, title, author, isbn, category;
    boolean isIssued;
    String issueDate, dueDate;

    static int totalBooks = 0;
    static String libraryName = "Smart Library";
    static double finePerDay = 5.0;
    static int maxBooksAllowed = 3;

    Book(String bookId, String title, String author, String isbn, String category) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.category = category;
        this.isIssued = false;
        totalBooks++;
    }
}

class Member {
    String memberId, memberName, memberType, membershipDate;
    Book[] booksIssued;
    double totalFines;
    int issuedCount;

    static int totalMembers = 0;

    Member(String memberId, String memberName, String memberType, String membershipDate) {
        this.memberId = memberId;
        this.memberName = memberName;
        this.memberType = memberType;
        this.membershipDate = membershipDate;
        this.booksIssued = new Book[Book.maxBooksAllowed];
        this.totalFines = 0.0;
        this.issuedCount = 0;
        totalMembers++;
    }

    void issueBook(Book book, String issueDate, String dueDate) {
        if (issuedCount < Book.maxBooksAllowed && !book.isIssued) {
            booksIssued[issuedCount++] = book;
            book.isIssued = true;
            book.issueDate = issueDate;
            book.dueDate = dueDate;
            System.out.println(memberName + " issued book: " + book.title);
        } else {
            System.out.println("Cannot issue book. Limit reached or book already issued.");
        }
    }

    void returnBook(Book book, String returnDate) {
        for (int i = 0; i < issuedCount; i++) {
            if (booksIssued[i] != null && booksIssued[i].bookId.equals(book.bookId)) {
                double fine = calculateFine(book.dueDate, returnDate);
                totalFines += fine;
                book.isIssued = false;
                booksIssued[i] = null;
                System.out.println(memberName + " returned book: " + book.title + " | Fine: " + fine);
                return;
            }
        }
        System.out.println("Book not found in issued list.");
    }

    void renewBook(Book book, String newDueDate) {
        if (book.isIssued) {
            book.dueDate = newDueDate;
            System.out.println("Book " + book.title + " renewed till " + newDueDate);
        }
    }

    double calculateFine(String dueDate, String returnDate) {
        try {
            String[] d1 = dueDate.split("-");
            String[] d2 = returnDate.split("-");
            int dueDay = Integer.parseInt(d1[2]);
            int returnDay = Integer.parseInt(d2[2]);
            int overdueDays = returnDay - dueDay;
            if (overdueDays > 0) {
                return overdueDays * Book.finePerDay;
            }
        } catch (Exception e) {
            System.out.println("Date parsing error.");
        }
        return 0.0;
    }

    void searchBooks(Book[] books, String title) {
        for (Book book : books) {
            if (book.title.toLowerCase().contains(title.toLowerCase())) {
                System.out.println("Found: " + book.title + " | " + book.author);
            }
        }
    }

    void reserveBook(Book book) {
        if (book.isIssued) {
            System.out.println("Book " + book.title + " reserved by " + memberName);
        } else {
            System.out.println("Book is available, no need to reserve.");
        }
    }
}

public class LibrarySystem {
    public static void main(String[] args) {
        Book b1 = new Book("B101", "Java Basics", "James Gosling", "ISBN001", "Programming");
        Book b2 = new Book("B102", "Python Guide", "Guido van Rossum", "ISBN002", "Programming");
        Book b3 = new Book("B103", "Data Structures", "Mark Allen", "ISBN003", "Education");

        Member m1 = new Member("M001", "Alice", "Student", "2025-01-01");
        Member m2 = new Member("M002", "Bob", "Faculty", "2025-02-01");

        m1.issueBook(b1, "2025-09-01", "2025-09-07");
        m1.issueBook(b2, "2025-09-01", "2025-09-07");
        m2.issueBook(b3, "2025-09-01", "2025-09-05");

        m1.returnBook(b1, "2025-09-10");
        m2.returnBook(b3, "2025-09-06");

        m1.searchBooks(new Book[]{b1, b2, b3}, "Python");
        m1.reserveBook(b2);

        System.out.println("\n--- Library Report ---");
        System.out.println("Total Books: " + Book.totalBooks);
        System.out.println("Total Members: " + Member.totalMembers);
        System.out.println("Library Name: " + Book.libraryName);
        System.out.println("Alice's Total Fines: " + m1.totalFines);
    }
}
