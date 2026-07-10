package com.hitexa.library.model;

public class EBook extends LibraryItem {

    private String downloadLink;

    public EBook(int id, String title, String author, String category, String downloadLink) {
        super(id, title, author, category, 999, 999);
        this.downloadLink = downloadLink;
    }

    @Override
    public String getItemType() {
        return "EBook";
    }

    @Override
    public boolean isAvailable() {
        return true; // always available
    }

    public String getDownloadLink() {
        return downloadLink;
    }

    @Override
    public String toString() {
        return "[EBook] ID: " + id + "  Title: " + title +
                "  Author: " + author + "  Category: " + category +
                "  Link: " + downloadLink;
    }
}