package com.hitexa.library.model;

public class Member {

    private int id;
    private String name;
    private String type;
    private int borrowedCount;

    static final int STUDENT_LIMIT = 3;
    static final int FACULTY_LIMIT = 10;

    public Member(int id, String name, String type, int borrowedCount) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.borrowedCount = borrowedCount;
    }

    public int getMaxAllowed() {
        return type.equals("Faculty") ? FACULTY_LIMIT : STUDENT_LIMIT;
    }

    public boolean canBorrow() {
        return borrowedCount < getMaxAllowed();
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getType() { return type; }
    public int getBorrowedCount() { return borrowedCount; }

    @Override
    public String toString() {
        return "[" + type + "] ID: " + id + " | Name: " + name +
                " | Borrowed: " + borrowedCount + "/" + getMaxAllowed();
    }
}