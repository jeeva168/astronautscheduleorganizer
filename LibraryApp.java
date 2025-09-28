import java.util.*;

// -------------------- Model --------------------
class Book {
    private final String id;
    private String title;
    private String author;
    private boolean available = true;
    private String reservedBy = null;

    public Book(String id, String title, String author) {
        this.id = id;
        this.title = title;
        this.author = author;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public String getReservedBy() { return reservedBy; }
    public void setReservedBy(String reservedBy) { this.reservedBy = reservedBy; }

    @Override
    public String toString() {
        return String.format("[%s] %s by %s - %s",
                id, title, author, available ? "Available" : "Not Available");
    }
}

// -------------------- Factory --------------------
class BookFactory {
    public static Book createBook(String title, String author) {
        String id = UUID.randomUUID().toString().substring(0, 8);
        return new Book(id, title, author);
    }
}

// -------------------- Observer --------------------
interface Observer {
    void notify(String message);
}

class User implements Observer {
    private final String name;

    public User(String name) { this.name = name; }

    @Override
    public void notify(String message) {
        System.out.println("Notification for " + name + ": " + message);
    }

    public String getName() { return name; }
}

// -------------------- Singleton (Library Manager) --------------------
class LibraryManager {
    private static LibraryManager instance;
    private final Map<String, Book> books = new HashMap<>();
    private final Map<String, Observer> reservations = new HashMap<>();

    private LibraryManager() {}

    public static LibraryManager getInstance() {
        if (instance == null) {
            instance = new LibraryManager();
        }
        return instance;
    }

    public void addBook(Book book) {
        books.put(book.getId(), book);
        System.out.println("Book added: " + book);
    }

    public void removeBook(String bookId) {
        if (books.remove(bookId) != null) {
            System.out.println("Book removed successfully.");
        } else {
            System.out.println("Error: Book not found.");
        }
    }

    public void viewBooks() {
        if (books.isEmpty()) {
            System.out.println("No books in library.");
            return;
        }
        books.values().forEach(System.out::println);
    }

    public void borrowBook(String bookId, User user) {
        Book book = books.get(bookId);
        if (book == null) {
            System.out.println("Error: Book not found.");
        } else if (!book.isAvailable()) {
            System.out.println("Book already borrowed. Reserving for you...");
            reservations.put(bookId, user);
            book.setReservedBy(user.getName());
        } else {
            book.setAvailable(false);
            System.out.println(user.getName() + " borrowed " + book.getTitle());
        }
    }

    public void returnBook(String bookId) {
        Book book = books.get(bookId);
        if (book == null) {
            System.out.println("Error: Book not found.");
        } else {
            book.setAvailable(true);
            System.out.println(book.getTitle() + " returned.");
            if (reservations.containsKey(bookId)) {
                Observer user = reservations.remove(bookId);
                user.notify("Your reserved book '" + book.getTitle() + "' is now available!");
                book.setReservedBy(null);
            }
        }
    }
}

// -------------------- CLI (Main App) --------------------
public class LibraryApp {
    private static final Scanner scanner = new Scanner(System.in);
    private static final LibraryManager library = LibraryManager.getInstance();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n--- Library Management System ---");
            System.out.println("1. Add Book");
            System.out.println("2. Remove Book");
            System.out.println("3. View Books");
            System.out.println("4. Borrow Book");
            System.out.println("5. Return Book");
            System.out.println("6. Exit");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1": addBook(); break;
                case "2": removeBook(); break;
                case "3": library.viewBooks(); break;
                case "4": borrowBook(); break;
                case "5": returnBook(); break;
                case "6": System.out.println("Goodbye!"); return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void addBook() {
        System.out.print("Enter book title: ");
        String title = scanner.nextLine();
        System.out.print("Enter book author: ");
        String author = scanner.nextLine();
        Book book = BookFactory.createBook(title, author);
        library.addBook(book);
    }

    private static void removeBook() {
        System.out.print("Enter book ID: ");
        String id = scanner.nextLine();
        library.removeBook(id);
    }

    private static void borrowBook() {
        System.out.print("Enter your name: ");
        String name = scanner.nextLine();
        User user = new User(name);
        System.out.print("Enter book ID: ");
        String id = scanner.nextLine();
        library.borrowBook(id, user);
    }

    private static void returnBook() {
        System.out.print("Enter book ID: ");
        String id = scanner.nextLine();
        library.returnBook(id);
    }
}