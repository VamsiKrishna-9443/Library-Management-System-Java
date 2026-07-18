package com.library;

import com.library.exception.BookNotFoundException;
import com.library.exception.InvalidInputException;
import com.library.exception.MemberNotFoundException;
import com.library.model.Book;
import com.library.model.Member;
import com.library.service.LibraryService;

import java.sql.SQLException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

/**
 * Console entry point for the Library Management System.
 *
 * This class handles menu display and user input only.
 * Business logic is delegated to LibraryService.
 */
public class Main {

    private static final Scanner SCANNER = new Scanner(System.in);
    private static final LibraryService LIBRARY_SERVICE = new LibraryService();

    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            printMenu();

            try {
                int choice = readInt("Enter your choice: ");

                switch (choice) {
                    case 1 -> addBook();
                    case 2 -> updateBook();
                    case 3 -> deleteBook();
                    case 4 -> viewBooks();
                    case 5 -> searchBook();
                    case 6 -> registerMember();
                    case 7 -> viewMembers();
                    case 8 -> issueBook();
                    case 9 -> returnBook();
                    case 10 -> {
                        running = false;
                        System.out.println("Thank you for using Library Management System.");
                    }
                    default -> System.out.println("Invalid choice. Please choose between 1 and 10.");
                }
            } catch (BookNotFoundException | MemberNotFoundException | InvalidInputException exception) {
                System.out.println("Error: " + exception.getMessage());
            } catch (SQLException exception) {
                System.out.println("Database error: " + exception.getMessage());
            } catch (NumberFormatException exception) {
                System.out.println("Invalid number format. Please enter digits only.");
            } catch (InputMismatchException exception) {
                System.out.println("Invalid input type. Please enter correct values.");
                SCANNER.nextLine();
            } catch (IllegalArgumentException | IllegalStateException exception) {
                System.out.println("Error: " + exception.getMessage());
            }

            if (running) {
                waitForEnter();
            }
        }

        SCANNER.close();
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("====================================");
        System.out.println("      LIBRARY MANAGEMENT SYSTEM");
        System.out.println("====================================");
        System.out.println("1 Add Book");
        System.out.println("2 Update Book");
        System.out.println("3 Delete Book");
        System.out.println("4 View Books");
        System.out.println("5 Search Book");
        System.out.println("6 Register Member");
        System.out.println("7 View Members");
        System.out.println("8 Issue Book");
        System.out.println("9 Return Book");
        System.out.println("10 Exit");
        System.out.println("====================================");
    }

    private static void addBook() throws SQLException, InvalidInputException {
        System.out.println();
        System.out.println("Add Book");

        String title = readRequiredText("Enter title: ");
        String author = readRequiredText("Enter author: ");
        String category = readRequiredText("Enter category: ");
        String isbn = readRequiredText("Enter ISBN: ");
        int quantity = readInt("Enter quantity: ");

        Book book = new Book(title, author, category, isbn, quantity);
        boolean added = LIBRARY_SERVICE.addBook(book);

        System.out.println(added ? "Book added successfully." : "Book was not added.");
    }

    private static void updateBook() throws SQLException, InvalidInputException, BookNotFoundException {
        System.out.println();
        System.out.println("Update Book");

        int bookId = readInt("Enter book ID to update: ");
        Book existingBook = LIBRARY_SERVICE.searchBookById(bookId);

        if (existingBook == null) {
            System.out.println("Book not found.");
            return;
        }

        System.out.println("Current Book Details:");
        System.out.println(existingBook);

        String title = readRequiredText("Enter new title: ");
        String author = readRequiredText("Enter new author: ");
        String category = readRequiredText("Enter new category: ");
        String isbn = readRequiredText("Enter new ISBN: ");
        int quantity = readInt("Enter new total quantity: ");
        int availableQuantity = readInt("Enter new available quantity: ");

        Book updatedBook = new Book(bookId, title, author, category, isbn, quantity, availableQuantity);
        boolean updated = LIBRARY_SERVICE.updateBook(updatedBook);

        System.out.println(updated ? "Book updated successfully." : "Book was not updated.");
    }

    private static void deleteBook() throws SQLException, InvalidInputException, BookNotFoundException {
        System.out.println();
        System.out.println("Delete Book");

        int bookId = readInt("Enter book ID to delete: ");
        boolean deleted = LIBRARY_SERVICE.deleteBook(bookId);

        System.out.println(deleted ? "Book deleted successfully." : "Book not found.");
    }

    private static void viewBooks() throws SQLException {
        System.out.println();
        System.out.println("All Books");

        List<Book> books = LIBRARY_SERVICE.viewBooks();

        if (books.isEmpty()) {
            System.out.println("No books found.");
            return;
        }

        for (Book book : books) {
            System.out.println(book);
        }
    }

    private static void searchBook() throws SQLException, InvalidInputException, BookNotFoundException {
        System.out.println();
        System.out.println("Search Book");
        System.out.println("1 Search by Book ID");
        System.out.println("2 Search by Title");

        int searchChoice = readInt("Enter search choice: ");

        switch (searchChoice) {
            case 1 -> searchBookById();
            case 2 -> searchBookByTitle();
            default -> System.out.println("Invalid search choice.");
        }
    }

    private static void searchBookById() throws SQLException, InvalidInputException, BookNotFoundException {
        int bookId = readInt("Enter book ID: ");
        Book book = LIBRARY_SERVICE.searchBookById(bookId);

        if (book == null) {
            System.out.println("Book not found.");
            return;
        }

        System.out.println(book);
        System.out.println(book.isAvailable() ? "Availability: Available" : "Availability: Not available");
    }

    private static void searchBookByTitle() throws SQLException, InvalidInputException {
        String title = readRequiredText("Enter title: ");
        List<Book> books = LIBRARY_SERVICE.searchBookByTitle(title);

        if (books.isEmpty()) {
            System.out.println("No matching books found.");
            return;
        }

        for (Book book : books) {
            System.out.println(book);
        }
    }

    private static void registerMember() throws SQLException, InvalidInputException {
        System.out.println();
        System.out.println("Register Member");

        String name = readRequiredText("Enter name: ");
        String email = readRequiredText("Enter email: ");
        String phone = readRequiredText("Enter phone: ");
        String address = readRequiredText("Enter address: ");

        Member member = new Member(name, email, phone, address);
        boolean registered = LIBRARY_SERVICE.registerMember(member);

        System.out.println(registered ? "Member registered successfully." : "Member was not registered.");
    }

    private static void viewMembers() throws SQLException {
        System.out.println();
        System.out.println("All Members");

        List<Member> members = LIBRARY_SERVICE.viewMembers();

        if (members.isEmpty()) {
            System.out.println("No members found.");
            return;
        }

        for (Member member : members) {
            System.out.println(member);
        }
    }

    private static void issueBook()
            throws SQLException, InvalidInputException, BookNotFoundException, MemberNotFoundException {
        System.out.println();
        System.out.println("Issue Book");

        int bookId = readInt("Enter book ID: ");
        int memberId = readInt("Enter member ID: ");

        boolean issued = LIBRARY_SERVICE.issueBook(bookId, memberId);

        if (issued) {
            System.out.println("Book issued successfully.");
            System.out.println("Due date is 7 days from today.");
        } else {
            System.out.println("Book was not issued.");
        }
    }

    private static void returnBook() throws SQLException, InvalidInputException {
        System.out.println();
        System.out.println("Return Book");

        int issueId = readInt("Enter issue ID: ");
        String receipt = LIBRARY_SERVICE.returnBook(issueId);

        System.out.println("Book returned successfully.");
        System.out.println(receipt);
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(SCANNER.nextLine().trim());
            } catch (NumberFormatException exception) {
                System.out.println("Invalid number. Please enter digits only.");
            }
        }
    }

    private static String readRequiredText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = SCANNER.nextLine().trim();

            if (!value.isEmpty()) {
                return value;
            }

            System.out.println("This field cannot be empty.");
        }
    }

    private static void waitForEnter() {
        System.out.println();
        System.out.print("Press Enter to continue...");
        SCANNER.nextLine();
    }
}
