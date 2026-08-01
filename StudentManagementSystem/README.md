# Student Management System

A web-based Student Management System built with **Java, JDBC, MySQL, HTML, CSS, and JavaScript**.

It lets you Create, Read, Update, and Delete (CRUD) student records through a browser UI, backed by a Java REST API that talks to a MySQL database via JDBC.

---

## Tech Stack

| Layer      | Technology |
|------------|------------|
| Backend    | Java (uses the built-in `com.sun.net.httpserver.HttpServer` — no external framework needed) |
| Database   | MySQL |
| DB Access  | JDBC (via MySQL Connector/J) |
| Frontend   | HTML, CSS, JavaScript (vanilla, calls the backend via `fetch`) |

## Project Structure

```
StudentManagementSystem/
├── src/
│   ├── Student.java        # Model (POJO) - represents a student
│   ├── DBConnection.java   # JDBC connection setup
│   ├── StudentDAO.java     # DAO - all CRUD SQL logic
│   └── ApiServer.java      # HTTP server: REST API + serves the frontend
├── webapp/
│   ├── index.html          # UI
│   ├── style.css           # Styling
│   └── script.js           # Frontend logic (fetch calls to the API)
├── database/
│   └── schema.sql          # Creates the database + students table + sample data
├── lib/                    # Put mysql-connector-j-x.x.x.jar here (see setup below)
└── README.md
```

---

## Prerequisites

1. **Java JDK 11+** installed (`java -version` and `javac -version` should both work)
2. **MySQL Server** installed and running
3. **MySQL Connector/J** (the JDBC driver jar)

---

## Setup Instructions

### 1. Clone / download this project
```bash
git clone https://github.com/YOUR_USERNAME/student-management-system.git
cd student-management-system
```

### 2. Create the database
Open MySQL and run the schema file:
```bash
mysql -u root -p < database/schema.sql
```
This creates the `student_management` database, the `students` table, and inserts 3 sample rows.

### 3. Download the MySQL JDBC driver
Download **mysql-connector-j** (a `.jar` file) from:
https://dev.mysql.com/downloads/connector/j/

Place the downloaded jar into the `lib/` folder, e.g.:
```
lib/mysql-connector-j-9.1.0.jar
```

### 4. Configure your database credentials
Open `src/DBConnection.java` and update these lines with your own MySQL username/password:
```java
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "your_mysql_password";
```

### 5. Compile the Java code
From the project root:
```bash
javac -cp "lib/*" -d out src/*.java
```

### 6. Run the server
```bash
java -cp "out:lib/*:webapp" ApiServer
```
> **Windows users:** use a semicolon instead of a colon in the classpath:
> `java -cp "out;lib/*;webapp" ApiServer`

Note: the server serves static files from a folder named `webapp` relative to
wherever you launch `java` from, so run the command from the project root
(where the `webapp/` folder lives).

### 7. Open the app
Go to: **http://localhost:8080**

You should see the Student Management System UI. Try adding, editing, and deleting a student — the changes are read from/written to your MySQL database.

---

## REST API Reference

| Method | Endpoint              | Description          |
|--------|------------------------|-----------------------|
| GET    | `/api/students`        | List all students    |
| GET    | `/api/students/{id}`   | Get one student       |
| POST   | `/api/students`        | Create a new student (JSON body) |
| PUT    | `/api/students/{id}`   | Update a student (JSON body)     |
| DELETE | `/api/students/{id}`   | Delete a student      |

Example POST body:
```json
{
  "name": "Ananya Iyer",
  "email": "ananya.iyer@example.com",
  "phone": "9876543299",
  "course": "Mechanical Engineering"
}
```

---

## Features / What This Project Demonstrates

- Developed a web-based student management application (HTML/CSS/JS frontend + Java backend)
- Designed a normalized database schema and implemented full CRUD operations using SQL
- Integrated Java with MySQL using JDBC (`PreparedStatement`, connection management, generated keys)
- Applied OOP principles: encapsulation (`Student` model), separation of concerns (DAO pattern), single-responsibility classes
- Built a REST-style API from scratch using Java's built-in HTTP server (no framework dependency)

## Possible Future Enhancements
- Add search/filter by course
- Add pagination for large student lists
- Add authentication (login for admin)
- Switch to a connection pool (e.g., HikariCP) instead of one connection per request
