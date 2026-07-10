# Library Management System

A Java console application that lets a librarian manage books, digital books (eBooks), library members, and borrowing activity — all from the keyboard.

---

## What This Program Does

Think of this as a digital register for a small library. Instead of maintaining paper records, the librarian runs this program and can:

- Add new books or eBooks to the library's collection
- Register students and faculty as library members
- Issue a book to a member (like stamping a library card)
- Return a book from a member
- Reserve a book so a member gets it next when it becomes free
- Search for any item by its ID number
- Sort all items alphabetically by title or author
- Save all data to a database (MySQL) so nothing is lost after closing

---

## Who Is This For?

This project was built as a learning exercise in Java. It is meant for:

- Students learning Java who want to see how a real-world problem is solved with code
- Anyone curious about how a basic library system works under the hood

---

## Features at a Glance

| Feature | What It Does |
|---|---|
| Add Book | Adds a physical book with a set number of copies |
| Add EBook | Adds a digital book with a download link (always available, unlimited copies) |
| Display All Items | Shows every book and eBook currently in the system |
| Search by ID | Finds a specific book or eBook using its unique ID number |
| Remove Item | Deletes an item from the library permanently |
| Register Member | Signs up a student or faculty member |
| Display Members | Lists all registered members and how many books they have borrowed |
| Issue Item | Gives a copy of a book to a member |
| Return Item | Marks a book as returned by a member |
| Reserve Item | Puts a member in a waiting queue for a book that is currently unavailable |
| Show Next Reservation | Displays who is next in line for a particular book |
| Issue Reserved Item | Issues the book to the first person in the reservation queue |
| Sort by Title | Displays all items sorted A–Z by title |
| Sort by Author | Displays all items sorted A–Z by author name |
| Save & Exit | Saves everything to the database and closes the program |

---

## Borrowing Rules

The system automatically enforces borrowing limits:

- **Students** can borrow up to **3 items** at a time
- **Faculty** can borrow up to **10 items** at a time
- **EBooks** have no copy limit — they are always available to any member
- If a physical book has no copies available, a member can be added to a **waiting queue**. When the book is returned, the person who has been waiting longest gets it first (this is called a queue — first in, first out)

---

## How to Run the Program

### What You Need Installed
- Java (JDK 8 or above)
- IntelliJ IDEA (or any Java IDE)
- MySQL (for saving data between sessions)
- MySQL Connector/J (the driver that lets Java talk to MySQL)

### Step 1 — Set Up the Database
1. Open MySQL Workbench (or the MySQL command line)
2. Run the file called `schema.sql` (provided separately)
3. This creates a database called `library_db` with all the required tables

### Step 2 — Add the MySQL Driver to the Project
1. Download **MySQL Connector/J** from the official MySQL website (it is a `.jar` file)
2. In IntelliJ: go to `File → Project Structure → Modules → Dependencies`
3. Click the `+` button → choose `JARs or Directories` → select the downloaded jar file
4. Click OK to save

### Step 3 — Update Your Database Password
Open the file `DBConnection.java` and change `"your_password_here"` to the actual password you set when installing MySQL.

### Step 4 — Run the Program
Open `Main.java` in IntelliJ and press the green Run button (or press `Shift + F10`). The program will start in the console at the bottom of the screen.

---

## How to Use the Program

When the program starts, you will see a numbered menu like this:

```
 LIBRARY MANAGEMENT SYSTEM
1.  Add Item (Book / EBook)
2.  Display All Items
3.  Search Item by ID
...
0.  Save & Exit
```

Type the number of the action you want and press Enter. The program will ask you for the details it needs (like the book title, author, number of copies, etc.) one question at a time.

**Example — Adding a book:**
1. Type `1` and press Enter
2. Type `1` for a physical book, press Enter
3. Enter an ID number (e.g. `101`), press Enter
4. Enter the title, author, category, and number of copies when asked
5. The book is now in the system

**Example — Issuing a book to a member:**
1. Type `7` and press Enter
2. Enter the book's ID, then the member's ID
3. The system checks automatically if the book is available and if the member has not hit their borrowing limit

---

## Project File Structure

```
LibraryManagement/
└── src/
    ├── Main.java           → Runs the program; shows the menu and handles user input
    ├── LibraryItem.java    → The base blueprint for all items (books and eBooks share this)
    ├── Book.java           → Represents a physical book with limited copies
    ├── EBook.java          → Represents a digital book with unlimited access
    ├── Member.java         → Represents a library member (student or faculty)
    ├── Reservation.java    → Stores a single reservation (member + book + timestamp)
    ├── LibraryData.java    → Holds all data in memory while the program is running
    ├── FileHelper.java     → Old file-based save system (being replaced by the database)
    ├── DBConnection.java   → Handles the connection to MySQL
    └── ItemDAO.java        → Saves and loads items (books/eBooks) from the database
```

---

## Data Storage — How Information Is Saved

### Current Version (In Progress)
The project is currently being upgraded from a basic text-file system to a full MySQL database. Here is where things stand:

| Data | Status |
|---|---|
| Physical books | Being migrated to MySQL |
| EBooks | Being migrated to MySQL |
| Members | Being migrated to MySQL |
| Reservations | Being migrated to MySQL |

Once the database integration is complete, all data will survive after the program is closed and reloaded next time from MySQL automatically.

### Old System (for reference)
Previously, only physical book titles were saved in a plain text file called `books.txt`. EBooks, members, and reservations were lost every time the program closed.

---

## Key Concepts Used in This Project

This project was built to practise core Java concepts. Here is a plain-English explanation of what each one means:

**Classes and Objects**
A class is like a template (e.g. a "Book" template). An object is one specific instance made from that template (e.g. the book "Harry Potter").

**Inheritance**
`Book` and `EBook` are both types of library items. Instead of writing the same fields (title, author, etc.) twice, both classes inherit them from a shared parent class called `LibraryItem`. This saves repetition.

**ArrayList**
A resizable list used to store all the books and members. Unlike a regular array, it grows automatically as you add more items.

**HashMap**
A structure that lets the program find a book or member instantly by their ID number, without having to search through the whole list one by one.

**Queue**
A line — just like people queuing at a counter. When a book is reserved by multiple people, they are placed in a queue. The person who reserved it first gets it first when it becomes available.

**JDBC (Java Database Connectivity)**
The built-in Java tool that allows the program to connect to a MySQL database, run queries (like "save this book" or "load all members"), and read back the results.

---

## What Could Be Added in the Future

- A due-date system with overdue fines
- A graphical interface (so you don't have to type numbers in a console)
- Login system for librarians and members
- Email notifications when a reserved book becomes available
- Reports showing most borrowed books or most active members

---

## Author

Built as a Java learning project covering Collections, OOP, File I/O, and JDBC.