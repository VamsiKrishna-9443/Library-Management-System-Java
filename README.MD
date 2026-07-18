# 📚 Library Management System

A **console-based Library Management System** developed using **Java**, **JDBC**, and **MySQL** following Object-Oriented Programming (OOP) principles. The application provides an efficient way to manage books, members, and library transactions through a menu-driven interface.

---

## 🚀 Features

### 📖 Book Management
- Add New Book
- Update Book Details
- Delete Book
- Search Book
- View All Books

### 👤 Member Management
- Register New Member
- View All Members

### 📕 Book Issue & Return
- Issue Book to Member
- Return Issued Book
- Track Book Availability
- Fine Calculation for Late Returns

### ✅ Validations
- Prevent Duplicate ISBN Entries
- Check Book Availability Before Issue
- Verify Member Exists
- Input Validation
- Exception Handling

### 🗄 Database Operations
- JDBC Connectivity
- CRUD Operations
- Secure SQL Queries using PreparedStatement
- MySQL Database Integration

---

## 🛠 Technologies Used

- Java
- JDBC
- MySQL
- Object-Oriented Programming (OOP)
- IntelliJ IDEA
- Git
- GitHub

---

## 📂 Project Structure

```
LibraryManagementSystem
│
├── src
│   └── com.library
│       ├── dao
│       ├── db
│       ├── exception
│       ├── model
│       ├── service
│       ├── util
│       └── Main.java
│
├── database
│   ├── create_database.sql
│   └── create_tables.sql
│
├── README.md
└── .gitignore
```

---

## 🗃 Database Schema

### Books
- Book ID
- Title
- Author
- ISBN
- Category
- Total Quantity
- Available Quantity

### Members
- Member ID
- Name
- Phone Number
- Email

### Issued Books
- Issue ID
- Book ID
- Member ID
- Issue Date
- Return Date
- Fine Amount

---

## ▶️ Getting Started

### Prerequisites

- Java JDK 17 or above
- MySQL Server
- IntelliJ IDEA (or any Java IDE)
- MySQL Connector/J

### Installation

1. Clone the repository

```bash
git clone https://github.com/VamsiKrishna-9443/Library-Management-System-Java.git
```

2. Open the project in IntelliJ IDEA.

3. Execute the SQL scripts:

```
database/create_database.sql
database/create_tables.sql
```

4. Update your database credentials in:

```
DBConnection.java
```

5. Run:

```
Main.java
```

---

## 💡 Concepts Implemented

- Object-Oriented Programming
- Classes and Objects
- Encapsulation
- Abstraction
- Interfaces
- JDBC
- DAO Design Pattern
- PreparedStatement
- Exception Handling
- MySQL CRUD Operations
- Menu-Driven Programming

---

## 🎯 Future Enhancements

- Login Authentication
- Admin Role Management
- Search by Author or Category
- Book Reservation System
- Email Notifications
- JavaFX Desktop Interface
- Spring Boot REST API
- React Frontend

---

## 👨‍💻 Developed By

**Vamsi Krishna**

- GitHub: https://github.com/VamsiKrishna-9443

---

## 🤝 Contributing

Contributions, suggestions, and improvements are welcome. Feel free to fork the repository and submit a pull request.

---

## ⭐ Show Your Support

If you found this project useful, please consider giving it a ⭐ on GitHub.

---

## 📄 License

This project is developed for educational and learning purposes.
