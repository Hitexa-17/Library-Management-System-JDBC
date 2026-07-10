package com.hitexa.library.model;

public abstract class LibraryItem {

    protected int id;
    protected String title;
    protected String author;
    protected String category;
    protected int totalCopies;
    protected int availableCopies;

    public LibraryItem(int id, String title, String author, String category, int totalCopies, int availableCopies) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
    }

    public abstract String getItemType();

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    public int getId() {
        return id;
    }
    public String getTitle() {
        return title;
    }
    public String getAuthor() {
        return author;
    }
    public String getCategory() {
        return category;
    }
    public int getTotalCopies() {
        return totalCopies;
    }
    public int getAvailableCopies() {
        return availableCopies;
    }

    @Override
    public String toString() {
        return "" + getItemType() + " ID: " + id + "  Title: " + title +
                "  Author: " + author + "  Category: " + category +
                "  Available: " + availableCopies + "/" + totalCopies;
    }
}