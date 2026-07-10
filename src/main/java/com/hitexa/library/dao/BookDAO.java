package com.hitexa.library.dao;

import com.hitexa.library.model.Book;
import com.hitexa.library.model.EBook;
import com.hitexa.library.model.LibraryItem;
import com.hitexa.library.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    // ADD a physical book or ebook to database
    public boolean addBook(LibraryItem item) {
        String sql = "INSERT INTO books (id, title, author, category, total_copies, available_copies, is_ebook, download_link) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, item.getId());
            ps.setString(2, item.getTitle());
            ps.setString(3, item.getAuthor());
            ps.setString(4, item.getCategory());
            ps.setInt(5, item.getTotalCopies());
            ps.setInt(6, item.getAvailableCopies());

            if (item instanceof EBook) {
                ps.setBoolean(7, true);
                ps.setString(8, ((EBook) item).getDownloadLink());
            } else {
                ps.setBoolean(7, false);
                ps.setString(8, null);
            }

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Error: Book with ID " + item.getId() + " already exists.");
            return false;
        } catch (SQLException e) {
            System.out.println("Error adding book: " + e.getMessage());
            return false;
        }
    }

    // GET all books from database
    public List<LibraryItem> getAllBooks() {
        List<LibraryItem> list = new ArrayList<>();
        String sql = "SELECT * FROM books";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapResultSetToItem(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error fetching books: " + e.getMessage());
        }

        return list;
    }

    // GET one book by ID
    public LibraryItem getBookById(int id) {
        String sql = "SELECT * FROM books WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapResultSetToItem(rs);
            }

        } catch (SQLException e) {
            System.out.println("Error finding book: " + e.getMessage());
        }

        return null;
    }

    // REMOVE a book
    public boolean removeBook(int id) {
        String sql = "DELETE FROM books WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.out.println("Error removing book: " + e.getMessage());
            return false;
        }
    }

    // ISSUE a book — decrease available_copies by 1
    public boolean issueBook(int bookId, int memberId) {
        String updateBook = "UPDATE books SET available_copies = available_copies - 1 WHERE id = ? AND available_copies > 0";
        String updateMember = "UPDATE members SET borrowed_count = borrowed_count + 1 WHERE id = ?";
        String insertIssued = "INSERT INTO issued_books (book_id, member_id, issued_date) VALUES (?, ?, CURDATE())";

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false); // START TRANSACTION

            PreparedStatement ps1 = con.prepareStatement(updateBook);
            ps1.setInt(1, bookId);
            int rows = ps1.executeUpdate();

            if (rows == 0) {
                con.rollback();
                System.out.println("Error: No available copies.");
                return false;
            }

            PreparedStatement ps2 = con.prepareStatement(updateMember);
            ps2.setInt(1, memberId);
            ps2.executeUpdate();

            PreparedStatement ps3 = con.prepareStatement(insertIssued);
            ps3.setInt(1, bookId);
            ps3.setInt(2, memberId);
            ps3.executeUpdate();

            con.commit(); // COMMIT ALL 3 UPDATES TOGETHER
            return true;

        } catch (SQLException e) {
            try { if (con != null) con.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            System.out.println("Error issuing book: " + e.getMessage());
            return false;
        } finally {
            try { if (con != null) con.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    // RETURN a book — increase available_copies by 1
    public boolean returnBook(int bookId, int memberId) {
        String updateBook = "UPDATE books SET available_copies = available_copies + 1 WHERE id = ?";
        String updateMember = "UPDATE members SET borrowed_count = borrowed_count - 1 WHERE id = ? AND borrowed_count > 0";
        String deleteIssued = "DELETE FROM issued_books WHERE book_id = ? AND member_id = ? LIMIT 1";

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            PreparedStatement ps1 = con.prepareStatement(updateBook);
            ps1.setInt(1, bookId);
            ps1.executeUpdate();

            PreparedStatement ps2 = con.prepareStatement(updateMember);
            ps2.setInt(1, memberId);
            ps2.executeUpdate();

            PreparedStatement ps3 = con.prepareStatement(deleteIssued);
            ps3.setInt(1, bookId);
            ps3.setInt(2, memberId);
            ps3.executeUpdate();

            con.commit();
            return true;

        } catch (SQLException e) {
            try { if (con != null) con.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            System.out.println("Error returning book: " + e.getMessage());
            return false;
        } finally {
            try { if (con != null) con.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    // RESERVE a book
    public boolean reserveBook(int bookId, int memberId) {
        String sql = "INSERT INTO reservations (book_id, member_id) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookId);
            ps.setInt(2, memberId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error reserving book: " + e.getMessage());
            return false;
        }
    }

    // SHOW next reservation for a book
    public String getNextReservation(int bookId) {
        String sql = "SELECT m.name, m.id, r.reserved_at FROM reservations r " +
                "JOIN members m ON r.member_id = m.id " +
                "WHERE r.book_id = ? ORDER BY r.reserved_at ASC LIMIT 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("name") + " (ID: " + rs.getInt("id") +
                        ") reserved at " + rs.getTimestamp("reserved_at");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }

        return null;
    }

    // SORT books by title
    public List<LibraryItem> getAllBooksSortedByTitle() {
        List<LibraryItem> list = new ArrayList<>();
        String sql = "SELECT * FROM books ORDER BY title ASC";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapResultSetToItem(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }

        return list;
    }

    // SORT books by author
    public List<LibraryItem> getAllBooksSortedByAuthor() {
        List<LibraryItem> list = new ArrayList<>();
        String sql = "SELECT * FROM books ORDER BY author ASC";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapResultSetToItem(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }

        return list;
    }

    // Helper — convert one database row into a Book or EBook object
    private LibraryItem mapResultSetToItem(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String title = rs.getString("title");
        String author = rs.getString("author");
        String category = rs.getString("category");
        int totalCopies = rs.getInt("total_copies");
        int availableCopies = rs.getInt("available_copies");
        boolean isEbook = rs.getBoolean("is_ebook");
        String downloadLink = rs.getString("download_link");

        if (isEbook) {
            return new EBook(id, title, author, category, downloadLink);
        } else {
            return new Book(id, title, author, category, totalCopies, availableCopies);
        }
    }
}