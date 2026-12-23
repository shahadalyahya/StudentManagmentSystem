# Student Management System

## Overview

A Java web application developed to manage student records, courses, and course enrollments. It runs on Apache Tomcat and exposes a JSON API built with Java Servlets. The system follows a layered architecture to ensure clean code, maintainability, and separation of concerns.

## Key Features

- JSON API using Java Servlets
- Web pages that call the API with AJAX (adding only, for now)
- Student Management (CRUD Operations)
- Course Management (CRUD Operations)
- View the courses of a student and the students of a course
- Database Integration using JDBC
- Backup file for new students when the database is not available
- Data Validation and Exception Handling
- Application Logging using Log4j

## Technologies

Java | Servlets | HTML | CSS | JavaScript | jQuery | Apache Tomcat | Gson | JDBC | Microsoft SQL Server | SQL | Log4j | Git

## Architecture

The application is organized into the following layers:

- **Model** — Represents the system entities
- **DAO** — Reads and writes the data (database, file or memory)
- **Service** — Manages business logic and validation, and creates the DAOs it uses
- **Controller** — Servlets that read the HTTP request, call the service and write the JSON response; each servlet creates the service it uses

Each layer calls only the layer below it: `Servlet → Service → DAO`.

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
    ├── config/        ConfigLoader and DBConnection
    ├── constants/     Messages, config keys, validation limits and table names
    ├── controller/    StudentServlet and CourseServlet
    ├── dao/           DAO interfaces and their JDBC, file and in-memory implementations (impl)
    ├── exception/     ValidationException and DataAccessException
    ├── model/         Student and Course
    ├── service/       Business logic
    ├── util/          WebUtil: reads the request path and body, and writes JSON
    └── validation/    Input validation rules
resources/             config.properties and log4j2.xml
WebContent/
├── welcome.html       Start page, links to the students and courses pages
├── pages/             students.html and courses.html
├── index.html         Links to the JSON API
├── css/style.css      The style of all pages
├── js/                students.js and courses.js, one file for each page, and jQuery (lib)
└── WEB-INF/           web.xml and lib (Log4j2, SQL Server JDBC and Gson jars)
conf/eclipse/          server_tomcat.xml, used by SM-Tomcat.launch
postman/               Postman collection of the API
lib/auth/              SQL Server Windows login DLL
sqlqueries/            Database schema script
```

## Web Pages

| Page | URL | Connected to the API |
|------|-----|----------------------|
| Welcome | `/` or `/welcome.html` | — |
| Students | `/pages/students.html` | Add only (`POST /students`) |
| Courses | `/pages/courses.html` | Add only (`POST /courses`) |

The list, search, edit and delete are UI only, and the table shows sample rows.

## API

The base URL is `http://localhost:8080/SM`. Request and response bodies are JSON.

| Method | URL | Description |
|--------|-----|-------------|
| GET | `/students` | All students |
| GET | `/students/{nationalId}` | One student |
| GET | `/students/{nationalId}/courses` | The courses of a student |
| POST | `/students` | Add a student: `{"nationalId": "1234567890", "name": "Ali", "age": 20, "grade": 90}` |
| PUT | `/students/{nationalId}` | Update a student: `{"name": "Ali", "age": 21, "grade": 95}` |
| DELETE | `/students/{nationalId}` | Delete a student and their registrations |
| GET | `/courses` | All courses |
| GET | `/courses/{courseCode}` | One course |
| GET | `/courses/{courseCode}/students` | The students of a course |
| POST | `/courses` | Add a course: `{"courseCode": "CS101", "courseName": "Java"}` |
| PUT | `/courses/{courseCode}` | Update a course name: `{"courseName": "Java Basics"}` |
| DELETE | `/courses/{courseCode}` | Delete a course and its registrations |

A Postman collection with all requests and some error cases is in `postman/StudentManagementSystem.postman_collection.json` (File > Import in Postman).

Success responses return the data, or `{"message": "..."}`. Errors return `{"error": "..."}` with the status code:

- **400** — invalid input, invalid JSON or an existing ID
- **404** — the student, the course or the path is not found
- **500** — a database or file failure

## Error Handling

- **ValidationException** — invalid input or a broken business rule; returned as 400 with its message.
- **DataAccessException** — a database or file failure; it is logged once in the DAO and returned as 500 with a general message.
- Each servlet handles all errors in one place (its `service` method).
- **Backup file** — if the database fails while adding a student, the student is saved in `data/students.txt` (path in `config.properties`). Course registrations are saved in the database only.

## Database

Microsoft SQL Server is used to store and manage student, course, and enrollment records.
Enrollments are saved in the `Enrollments` table. The courses of a student and the students of a course are read using INNER JOIN.

## Configuration and Logs

- `resources/config.properties`
  - `database.url` — SQL Server connection URL
  - `student.file.path` — path of the students backup file
- `resources/log4j2.xml` — all logs (debug and above) are written to `logs/student-management.log`; only errors are shown on the Tomcat console
- The `logs/` and `data/` folders are created inside the Tomcat folder (`catalina.base`). With `SM-Tomcat.launch` this is the Tomcat install folder; with an Eclipse server it is `<workspace>/.metadata/.plugins/org.eclipse.wst.server.core/tmpN`

## Requirements

- Java 8 or later
- Apache Tomcat 9
- Microsoft SQL Server
- Eclipse IDE for Enterprise Java and Web Developers

## Setup

1. Run `sqlqueries/createdbschema.sql` on SQL Server.
2. Update `database.url` in `resources/config.properties` if needed.
3. Import the project into Eclipse.
4. Run the project on Tomcat in one of these two ways, then open `http://localhost:8080/SM/`.

### Option 1: Java Application (no Eclipse server)

Like the CTS project, Tomcat is started as a Java Application, so it can be run and debugged directly.

- `conf/eclipse/server_tomcat.xml` — the Tomcat settings: ports `8080` (HTTP) and `8005` (shutdown), and the `/SM` application that points to `WebContent`.
- `SM-Tomcat.launch` — the launch configuration: main class `org.apache.catalina.startup.Bootstrap`, the Tomcat jars, and the VM arguments.

Steps:

1. Make sure the Tomcat folder in `SM-Tomcat.launch` (`catalina.home`, `catalina.base` and the classpath jars) is the same as your Tomcat 9 folder. Change it in Run > Debug Configurations > SM-Tomcat if needed.
2. Build the project (Project > Build Project). The classes are compiled to `WebContent/WEB-INF/classes`.
3. Run > Debug Configurations > Java Application > SM-Tomcat > Debug.
4. Stop it from the red Terminate button in the Console view.

Notes:

- Stop any Eclipse Tomcat server first, because it uses the same ports.
- `reloadable` is false, so restart the launch after changing a class (small changes inside a method are applied while debugging).

### Option 2: Eclipse Server

1. Add an Apache Tomcat 9 server in the Servers view, and add the project to it.
2. For Windows login (`integratedSecurity=true`), add this to the server VM arguments (Server > Open launch configuration > Arguments):
   `-Djava.library.path="<project folder>\lib\auth"`
3. Run the project on the server (Run As > Run on Server).

## Not Implemented Yet (TODO)

- Connect the list, search, edit and delete in the web pages to the API.
- Register a student in a course and remove a registration from the application (now done with SQL scripts only).
- Move the students saved in the backup file to the database when it works again.
