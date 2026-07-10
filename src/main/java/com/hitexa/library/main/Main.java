package com.hitexa.library.main;

import com.hitexa.library.dao.BookDAO;
import com.hitexa.library.dao.MemberDAO;
import com.hitexa.library.model.*;

import java.util.List;
import java.util.Scanner;

public class Main {

    static Scanner sc = new Scanner(System.in);
    static BookDAO bookDAO = new BookDAO();
    static MemberDAO memberDAO = new MemberDAO();

    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readInt("Enter Choice: ");

            if      (choice == 1)  addItem();
            else if (choice == 2)  displayAllItems();
            else if (choice == 3)  searchItem();
            else if (choice == 4)  removeItem();
            else if (choice == 5)  registerMember();
            else if (choice == 6)  displayAllMembers();
            else if (choice == 7)  issueItem();
            else if (choice == 8)  returnItem();
            else if (choice == 9)  reserveItem();
            else if (choice == 10) showNextReservation();
            else if (choice == 11) issueReservedItem();
            else if (choice == 12) sortByTitle();
            else if (choice == 13) sortByAuthor();
            else if (choice == 0)  { System.out.println("Goodbye!"); running = false; }
            else System.out.println("Invalid choice.");
        }

        sc.close();
    }

    static void printMenu() {
        System.out.println("\n LIBRARY MANAGEMENT SYSTEM ");
        System.out.println("1.  Add Item (Book / EBook)");
        System.out.println("2.  Display All Items");
        System.out.println("3.  Search Item by ID");
        System.out.println("4.  Remove Item");
        System.out.println("5.  Register Member");
        System.out.println("6.  Display All Members");
        System.out.println("7.  Issue Item to Member");
        System.out.println("8.  Return Item");
        System.out.println("9.  Reserve Item");
        System.out.println("10. Show Next Reservation");
        System.out.println("11. Issue Reserved Item");
        System.out.println("12. Sort by Title");
        System.out.println("13. Sort by Author");
        System.out.println("0.  Exit");
    }

    static void addItem() {
        int type = readInt("1. Physical Book   2. EBook\nChoose: ");
        int id = readInt("Enter ID: ");
        String title = readString("Enter Title: ");
        String author = readString("Enter Author: ");
        String category = readCategory();

        LibraryItem item;
        if (type == 2) {
            String link = readString("Enter Download Link: ");
            item = new EBook(id, title, author, category, link);
        } else {
            int copies = readInt("Enter Total Copies: ");
            item = new Book(id, title, author, category, copies, copies);
        }

        if (bookDAO.addBook(item)) {
            System.out.println("Item added: " + item);
        }
    }

    static void displayAllItems() {
        List<LibraryItem> list = bookDAO.getAllBooks();
        if (list.isEmpty()) { System.out.println("No items found."); return; }
        list.forEach(System.out::println);
    }

    static void searchItem() {
        int id = readInt("Enter Item ID: ");
        LibraryItem item = bookDAO.getBookById(id);
        if (item == null) System.out.println("No item found with ID: " + id);
        else System.out.println("Found: " + item);
    }

    static void removeItem() {
        int id = readInt("Enter Item ID to remove: ");
        if (bookDAO.removeBook(id)) System.out.println("Removed successfully.");
        else System.out.println("No item found with ID: " + id);
    }

    static void registerMember() {
        int type = readInt("1. Student   2. Faculty\nChoose: ");
        int id = readInt("Enter Member ID: ");
        String name = readString("Enter Name: ");
        String memberType = (type == 2) ? "Faculty" : "Student";

        Member member = new Member(id, name, memberType, 0);
        if (memberDAO.addMember(member)) System.out.println("Registered: " + member);
    }

    static void displayAllMembers() {
        List<Member> list = memberDAO.getAllMembers();
        if (list.isEmpty()) { System.out.println("No members found."); return; }
        list.forEach(System.out::println);
    }

    static void issueItem() {
        int bookId = readInt("Enter Item ID: ");
        int memberId = readInt("Enter Member ID: ");

        LibraryItem item = bookDAO.getBookById(bookId);
        Member member = memberDAO.getMemberById(memberId);

        if (item == null) { System.out.println("Item not found."); return; }
        if (member == null) { System.out.println("Member not found."); return; }
        if (!item.isAvailable()) { System.out.println("No copies available."); return; }
        if (!member.canBorrow()) { System.out.println(member.getName() + " has reached borrow limit."); return; }

        if (bookDAO.issueBook(bookId, memberId)) {
            System.out.println("Item issued to " + member.getName() + " successfully.");
        }
    }

    static void returnItem() {
        int bookId = readInt("Enter Item ID: ");
        int memberId = readInt("Enter Member ID: ");

        if (bookDAO.returnBook(bookId, memberId)) {
            System.out.println("Item returned successfully.");
        }
    }

    static void reserveItem() {
        int bookId = readInt("Enter Item ID: ");
        int memberId = readInt("Enter Member ID: ");

        LibraryItem item = bookDAO.getBookById(bookId);
        Member member = memberDAO.getMemberById(memberId);

        if (item == null) { System.out.println("Item not found."); return; }
        if (member == null) { System.out.println("Member not found."); return; }

        if (bookDAO.reserveBook(bookId, memberId)) {
            System.out.println("Reservation added for " + member.getName() + ".");
        }
    }

    static void showNextReservation() {
        int bookId = readInt("Enter Item ID: ");
        String next = bookDAO.getNextReservation(bookId);
        if (next == null) System.out.println("No reservations for this item.");
        else System.out.println("Next in line: " + next);
    }

    static void issueReservedItem() {
        int bookId = readInt("Enter Item ID: ");
        String next = bookDAO.getNextReservation(bookId);

        if (next == null) { System.out.println("No reservations found."); return; }

        System.out.println("Next reservation: " + next);
        // For simplicity, ask librarian to confirm member ID
        int memberId = readInt("Enter Member ID to issue to: ");

        LibraryItem item = bookDAO.getBookById(bookId);
        Member member = memberDAO.getMemberById(memberId);

        if (item == null || member == null) { System.out.println("Invalid ID."); return; }
        if (!item.isAvailable()) { System.out.println("Still not available."); return; }

        if (bookDAO.issueBook(bookId, memberId)) {
            // Remove from reservations
            System.out.println("Reserved item issued to " + member.getName() + ".");
        }
    }

    static void sortByTitle() {
        List<LibraryItem> list = bookDAO.getAllBooksSortedByTitle();
        if (list.isEmpty()) { System.out.println("No items found."); return; }
        System.out.println("--- Sorted by Title ---");
        list.forEach(System.out::println);
    }

    static void sortByAuthor() {
        List<LibraryItem> list = bookDAO.getAllBooksSortedByAuthor();
        if (list.isEmpty()) { System.out.println("No items found."); return; }
        System.out.println("--- Sorted by Author ---");
        list.forEach(System.out::println);
    }

    // ---- HELPERS ----
    static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("Please enter a valid number."); }
        }
    }

    static String readString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            if (!line.isEmpty()) return line;
            System.out.println("Cannot be empty.");
        }
    }

    static String readCategory() {
        String[] cats = {"FICTION","NON_FICTION","SCIENCE","TECHNOLOGY","HISTORY","BIOGRAPHY","OTHER"};
        System.out.println("Categories: FICTION, NON_FICTION, SCIENCE, TECHNOLOGY, HISTORY, BIOGRAPHY, OTHER");
        while (true) {
            System.out.print("Enter Category: ");
            String input = sc.nextLine().trim().toUpperCase().replace(' ','_');
            for (String c : cats) if (c.equals(input)) return input;
            System.out.println("Invalid category.");
        }
    }
}