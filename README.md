# Student Management System

## Overview

A Java-based application developed to manage student records, courses, and course enrollments. The system follows a layered architecture to ensure clean code, maintainability, and separation of concerns.

## Key Features

- Student Management (CRUD Operations)
- Course Management (CRUD Operations)
- View the courses of a student and the students of a course
- Database Integration using JDBC
- Backup file for new students when the database is not available
- Data Validation and Exception Handling
- Application Logging using Log4j

## Technologies

Java | JDBC | Microsoft SQL Server | SQL | Log4j | Git

## Architecture

The application is organized into the following layers:

- **Model** — Represents the system entities
- **DAO** — Reads and writes the data (database, file or memory)
- **Service** — Manages business logic and validation, and creates the DAOs it uses
- **Controller** — Handles user interaction and application flow, and creates the service it uses

Each layer calls only the layer below it: `Main → Controller → Service → DAO`.

### DAO Implementations

| Interface | Database | File | Memory |
|-----------|----------|------|--------|
| `StudentDAO` | `StudentDBDAOImpl` (used) | `FileStudentDAOImpl` (backup) | `StudentMemoryDAOImpl` |
| `CourseDAO` | `CourseDBDAOImpl` (used) | — | `CourseMemoryDAOImpl` |

The file and memory implementations do not keep course registrations.
To use another implementation, change the `new` line in the service.

## Project Structure

```
src/
└── com/studentmanagementsystem/
    ├── Main.java      Entry point: shows the main menu
    ├── config/        ConfigLoader and DBConnection
    ├── constants/     Messages, config keys, validation limits and table names
    ├── controller/    StudentController and CourseController
    ├── dao/           DAO interfaces and their JDBC, file and in-memory implementations (impl)
    ├── exception/     ValidationException and DataAccessException
    ├── model/         Student and Course
    ├── service/       Business logic
    ├── util/          ConsoleInput: reads user input from the console
    └── validation/    Input validation rules
resources/             config.properties and log4j2.xml
lib/                   Log4j2 and SQL Server JDBC jars (auth/ has the Windows login DLL)
sqlqueries/            Database schema script
```

## Menus

- **Student Management** — add, view all, search, update, delete, and view the courses of a student
- **Course Management** — add, view all, search, update, delete, and view the students of a course

## Error Handling

- **ValidationException** — invalid input or a broken business rule; the message is shown to the user.
- **DataAccessException** — a database or file failure; it is logged once in the DAO and a general message is shown to the user.
- **Backup file** — if the database fails while adding a student, the student is saved in `data/students.txt` (path in `config.properties`). Course registrations are saved in the database only.

## Database

Microsoft SQL Server is used to store and manage student, course, and enrollment records.
Enrollments are saved in the `Enrollments` table. The courses of a student and the students of a course are read using INNER JOIN.

## Configuration and Logs

- `resources/config.properties`
  - `database.url` — SQL Server connection URL
  - `student.file.path` — path of the students backup file
- `resources/log4j2.xml` — all logs (debug and above) are written to `logs/student-management.log`; only errors are shown on the console

## Requirements

- Java 8 or later
- Microsoft SQL Server
- Eclipse IDE

## Setup

1. Run `sqlqueries/createdbschema.sql` on SQL Server.
2. Update `database.url` in `resources/config.properties` if needed.
3. Import the project into Eclipse. The jars in `lib/` are already on the build path with relative paths.
4. Run `com.studentmanagementsystem.Main`.

## Not Implemented Yet (TODO)

- Register a student in a course and remove a registration from the application (now done with SQL scripts only).
- Move the students saved in the backup file to the database when it works again.
