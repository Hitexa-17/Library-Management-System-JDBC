package com.hitexa.library.model;

public class Book extends LibraryItem {

    public Book(int id, String title, String author, String category, int totalCopies, int availableCopies) {
        super(id, title, author, category, totalCopies, availableCopies);
    }

    @Override
    public String getItemType() {
        return "Book";
    }
}