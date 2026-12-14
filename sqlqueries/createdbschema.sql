create database StudentManagementDB;
Go

use StudentManagementDB;
Go

CREATE TABLE Students (    
    nationalId VARCHAR(10) PRIMARY KEY,    
    studentName VARCHAR(100) NOT NULL,    
    age INT NOT NULL,    
    grade DECIMAL(5,2) NOT NULL,
    CONSTRAINT CK_Student_Age
    CHECK (age > 0),CONSTRAINT CK_Student_Grade
    CHECK (grade BETWEEN 0 AND 100)
);
GO

CREATE TABLE Courses (    
    courseCode VARCHAR(20) PRIMARY KEY,    
    courseName VARCHAR(100) NOT NULL
);
GO

CREATE TABLE Enrollments (
    nationalId VARCHAR(10) NOT NULL,
    courseCode VARCHAR(20) NOT NULL,

    CONSTRAINT PK_Enrollment
        PRIMARY KEY (nationalId, courseCode),

    CONSTRAINT FK_Enrollment_Student
        FOREIGN KEY (nationalId)
        REFERENCES Students(nationalId),

    CONSTRAINT FK_Enrollment_Course
        FOREIGN KEY (courseCode)
        REFERENCES Courses(courseCode)
);
GO


