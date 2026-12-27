import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import java.util.Base64;

class Book {
    String isbn;
    String title;
    String author;
    boolean available;

    Book(String isbn, String title, String author) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.available = true;
    }
}

class Loan {
    String isbn;
    LocalDate issueDate;
    LocalDate dueDate;

    Loan(String isbn, LocalDate issueDate, LocalDate dueDate) {
        this.isbn = isbn;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
    }
}

class Member {
    String id;
    String name;
    Map<String, Loan> borrowedBooks = new HashMap<>();

    Member(String id, String name) {
        this.id = id;
        this.name = name;
    }
}

public class Main {

    private static final Scanner sc = new Scanner(System.in);

    private static final Map<String, Book> books = new HashMap<>();
    private static final List<Member> members = new ArrayList<>();

    private static final Path DATA_FILE =
            Paths.get("data", "library.txt");

    
    private static final Comparator<Book> BY_TITLE =
            Comparator.comparing(b -> b.title,
                    String.CASE_INSENSITIVE_ORDER);

    
    private static final Comparator<Loan> BY_DUE_DATE =
            Comparator.comparing(l -> l.dueDate);

    public static void main(String[] args) {

        loadData();

        while (true) {
            System.out.println("\n===== LIBRARY MANAGEMENT SYSTEM =====");
            System.out.println("1. Add Book");
            System.out.println("2. Add Member");
            System.out.println("3. Search Books");
            System.out.println("4. Issue Book");
            System.out.println("5. Return Book");
            System.out.println("6. List All Books");
            System.out.println("7. List Overdue Books");
            System.out.println("8. List Members");
            System.out.println("9. Exit");

            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1 -> addBook();
                case 2 -> addMember();
                case 3 -> searchBooks();
                case 4 -> issueBook();
                case 5 -> returnBook();
                case 6 -> listBooks();
                case 7 -> listOverdueBooks();
                case 8 -> listMembers();
                case 9 -> {
                    saveData();
                    System.out.println("Data saved. Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    
    private static void addBook() {

        System.out.print("Enter ISBN: ");
        String isbn = sc.nextLine().trim();

        if (isbn.isEmpty() || books.containsKey(isbn)) {
            System.out.println("Invalid or duplicate ISBN!");
            return;
        }

        System.out.print("Enter title: ");
        String title = sc.nextLine().trim();

        System.out.print("Enter author: ");
        String author = sc.nextLine().trim();

        if (title.isEmpty() || author.isEmpty()) {
            System.out.println("Title and author are required.");
            return;
        }

        books.put(isbn, new Book(isbn, title, author));
        saveData();

        System.out.println("Book added successfully!");
    }

    
    private static void addMember() {

        System.out.print("Enter member ID: ");
        String id = sc.nextLine().trim();

        if (id.isEmpty() || findMember(id) != null) {
            System.out.println("Invalid or duplicate member ID!");
            return;
        }

        System.out.print("Enter member name: ");
        String name = sc.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Name is required.");
            return;
        }

        members.add(new Member(id, name));
        saveData();

        System.out.println("Member added successfully!");
    }

   
    private static void searchBooks() {

        System.out.print("Enter title or author keyword: ");
        String keyword = sc.nextLine().trim().toLowerCase(Locale.ROOT);

        if (keyword.isEmpty()) {
            System.out.println("Please enter a search keyword.");
            return;
        }

        List<Book> results = books.values().stream()
                .filter(b ->
                        b.title.toLowerCase(Locale.ROOT).contains(keyword)
                        || b.author.toLowerCase(Locale.ROOT).contains(keyword))
                .sorted(BY_TITLE)
                .toList();

        if (results.isEmpty()) {
            System.out.println("No matching books found.");
            return;
        }

        results.forEach(Main::printBook);
    }

   
    private static void issueBook() {

        System.out.print("Enter ISBN: ");
        String isbn = sc.nextLine().trim();

        System.out.print("Enter member ID: ");
        String memberId = sc.nextLine().trim();

        Book book = books.get(isbn);
        Member member = findMember(memberId);

        if (book == null) {
            System.out.println("Book not found!");
            return;
        }

        if (member == null) {
            System.out.println("Member not found!");
            return;
        }

        
        if (!book.available) {
            System.out.println("Book is already issued!");
            return;
        }

        LocalDate issueDate = LocalDate.now();
        LocalDate dueDate = issueDate.plusDays(14);

        Loan loan = new Loan(isbn, issueDate, dueDate);

        member.borrowedBooks.put(isbn, loan);
        book.available = false;

        saveData();

        System.out.println("Book issued successfully!");
        System.out.println("Issue date: " + issueDate);
        System.out.println("Due date: " + dueDate);
    }

    
    private static void returnBook() {

        System.out.print("Enter ISBN: ");
        String isbn = sc.nextLine().trim();

        System.out.print("Enter member ID: ");
        String memberId = sc.nextLine().trim();

        Book book = books.get(isbn);
        Member member = findMember(memberId);

        if (book == null || member == null) {
            System.out.println("Book or member not found!");
            return;
        }

        Loan loan = member.borrowedBooks.remove(isbn);

        if (loan == null) {
            System.out.println("This member has not borrowed this book.");
            return;
        }

        book.available = true;
        saveData();

        System.out.println("Book returned successfully!");

        if (LocalDate.now().isAfter(loan.dueDate)) {
            System.out.println("Book was returned late.");
        }
    }

    
    private static void listBooks() {

        if (books.isEmpty()) {
            System.out.println("No books available.");
            return;
        }

        books.values().stream()
                .sorted(BY_TITLE)
                .forEach(Main::printBook);
    }

    
    private static void listOverdueBooks() {

        List<Loan> overdue = members.stream()
                .flatMap(m -> m.borrowedBooks.values().stream())
                .filter(l -> LocalDate.now().isAfter(l.dueDate))
                .sorted(BY_DUE_DATE)
                .toList();

        if (overdue.isEmpty()) {
            System.out.println("No overdue books!");
            return;
        }

        System.out.println("\n===== OVERDUE BOOKS =====");

        for (Loan loan : overdue) {
            Book book = books.get(loan.isbn);
            Member member = findBorrower(loan.isbn);

            if (book != null && member != null) {
                System.out.println("Title: " + book.title);
                System.out.println("ISBN: " + loan.isbn);
                System.out.println("Member: " + member.name);
                System.out.println("Due date: " + loan.dueDate);
                System.out.println("Days overdue: "
                        + (LocalDate.now().toEpochDay()
                        - loan.dueDate.toEpochDay()));
                System.out.println("-------------------------");
            }
        }
    }

    
    private static void listMembers() {

        if (members.isEmpty()) {
            System.out.println("No members registered.");
            return;
        }

        for (Member m : members) {
            System.out.println("\nID: " + m.id);
            System.out.println("Name: " + m.name);
            System.out.println("Borrowed books: "
                    + m.borrowedBooks.size());

            for (Loan loan : m.borrowedBooks.values()) {
                Book book = books.get(loan.isbn);
                System.out.println("  "
                        + (book == null ? loan.isbn : book.title)
                        + " | Due: " + loan.dueDate);
            }
        }
    }

    private static Member findMember(String id) {
        return members.stream()
                .filter(m -> m.id.equals(id))
                .findFirst()
                .orElse(null);
    }

    private static Member findBorrower(String isbn) {
        return members.stream()
                .filter(m -> m.borrowedBooks.containsKey(isbn))
                .findFirst()
                .orElse(null);
    }

    private static void printBook(Book b) {
        System.out.println("\nISBN: " + b.isbn);
        System.out.println("Title: " + b.title);
        System.out.println("Author: " + b.author);
        System.out.println("Status: "
                + (b.available ? "Available" : "Issued"));
        System.out.println("-------------------------");
    }

    private static int readInt(String message) {
        System.out.print(message);
        String value = sc.nextLine().trim();

        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    
    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(
                value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(
                Base64.getDecoder().decode(value),
                StandardCharsets.UTF_8);
    }


    private static void saveData() {

        try {
            Files.createDirectories(DATA_FILE.getParent());

            try (BufferedWriter writer =
                         Files.newBufferedWriter(DATA_FILE)) {

                for (Book b : books.values()) {
                    writer.write("B|" + encode(b.isbn) + "|"
                            + encode(b.title) + "|"
                            + encode(b.author) + "|"
                            + b.available);
                    writer.newLine();
                }

                for (Member m : members) {
                    writer.write("M|" + encode(m.id) + "|"
                            + encode(m.name));
                    writer.newLine();

                    for (Loan l : m.borrowedBooks.values()) {
                        writer.write("L|" + encode(m.id) + "|"
                                + encode(l.isbn) + "|"
                                + l.issueDate + "|"
                                + l.dueDate);
                        writer.newLine();
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

   
    private static void loadData() {

        if (!Files.exists(DATA_FILE)) {
            System.out.println("First run: No existing data found.");
            return;
        }

        try (BufferedReader reader =
                     Files.newBufferedReader(DATA_FILE)) {

            String line;

            while ((line = reader.readLine()) != null) {

                try {
                    String[] parts = line.split("\\|", -1);

                    switch (parts[0]) {

                        case "B" -> {
                            Book b = new Book(
                                    decode(parts[1]),
                                    decode(parts[2]),
                                    decode(parts[3]));

                            b.available = Boolean.parseBoolean(parts[4]);
                            books.put(b.isbn, b);
                        }

                        case "M" -> members.add(
                                new Member(
                                        decode(parts[1]),
                                        decode(parts[2])));

                        case "L" -> {
                            String memberId = decode(parts[1]);
                            String isbn = decode(parts[2]);

                            Member member = findMember(memberId);

                            if (member != null && books.containsKey(isbn)) {
                                Loan loan = new Loan(
                                        isbn,
                                        LocalDate.parse(parts[3]),
                                        LocalDate.parse(parts[4]));

                                member.borrowedBooks.put(isbn, loan);
                            }
                        }

                        default -> System.out.println(
                                "Skipping unknown data record.");
                    }

                } catch (RuntimeException e) {
                    System.out.println("Skipping invalid data record.");
                }
            }

            
            for (Book book : books.values()) {
                book.available = true;
            }

            for (Member member : members) {
                for (String isbn : member.borrowedBooks.keySet()) {
                    Book book = books.get(isbn);
                    if (book != null) {
                        book.available = false;
                    }
                }
            }

            System.out.println("Library data loaded successfully!");

        } catch (IOException e) {
            System.out.println("Could not load data: " + e.getMessage());
        }
    }
}
