# library-management
Library Management System

A console-based Library Management System developed using Java. This project uses the Java Collections Framework to manage books and members and file handling to store data permanently.

 Features
Add Books: Add books with ISBN, title, and author.
Add Members: Register library members with unique IDs.
Search Books: Search books by title or author (case-insensitive).
Issue Books: Issue available books to registered members.
Return Books: Return previously borrowed books.
Overdue Books: Identify books that have exceeded the 14-day loan period.
List Books: Display all books sorted alphabetically by title.
List Members: Display registered members and their borrowed books.
Data Persistence: Save and load library data using text files.
Date Management: Use Java LocalDate to calculate issue and due dates.
🛠️ Technologies Used
Java 17+
Java Collections Framework
HashMap
ArrayList
Comparator
LocalDate
File Handling
Java Streams
📂 Project Structure
text
LibraryManagement/
│
├── src/
│   └── Main.java
│
├── data/
│   └── library.txt
│
├── README.md
│
└── .gitignore

💻 How to Run the Project

Step 1: Clone the repository

bash
git clone https://github.com/YOUR_USERNAME/LibraryManagement.git


Step 2: Navigate to the project folder

bash
cd LibraryManagement


Step 3: Compile the Java program

bash
javac -d out src/Main.java


Step 4: Run the application

bash
java -cp out Main

📋 Sample Session
text
===== LIBRARY MANAGEMENT SYSTEM =====

1. Add Book
2. Add Member
3. Search Books
4. Issue Book
5. Return Book
6. List All Books
7. List Overdue Books
8. List Members
9. Exit

Enter choice: 1

Enter ISBN: 101
Enter title: Harry Potter
Enter author: J.K. Rowling

Book added successfully!

Enter choice: 2

Enter member ID: M01
Enter member name: Rahul

Member added successfully!

Enter choice: 3

Enter title or author keyword: harry

ISBN: 101
Title: Harry Potter
Author: J.K. Rowling
Status: Available

Enter choice: 4

Enter ISBN: 101
Enter member ID: M01

Book issued successfully!
Issue date: 2026-12-27
Due date: 2027-01-10

Enter choice: 9

Data saved. Goodbye!

🗂️ Data Storage

The application stores library information in:

data/library.txt

The file maintains:

Book details
Member details
Borrowed book information
Issue dates
Due dates

When the application starts, it automatically loads previously saved data.

If the data file does not exist during the first run, the application starts normally with an empty library.

🧠 Java Collections Used
Collection / Class	Purpose
HashMap	Stores books using ISBN as the key
ArrayList	Stores registered members
HashMap	Tracks borrowed books and their loan details
Comparator	Sorts books by title and loans by due date
LocalDate	Manages issue dates and due dates
✅ Validation and Testing

The following conditions are handled:

A book cannot be issued to two members at the same time.
Searching for harry successfully finds Harry Potter.
Books are issued for a period of 14 days.
Overdue books are identified automatically.
Books and overdue loans are sorted using Comparators.
Data is saved and restored after restarting the application.
A missing data file on the first run does not crash the application.
🎯 Learning Outcomes

Through this project, I learned how to:

Implement the Java Collections Framework.
Work with HashMap and ArrayList.
Use Comparator for sorting.
Handle dates using LocalDate.
Perform file reading and writing.
Implement object-oriented programming concepts.
Build a menu-driven Java application.
👨‍💻 Author

K.N.Chandrika

GitHub: https://github.com/YOUR_USERNAME

⭐ If you find this project useful, feel free to star the repository!
