CREATE DATABASE IF NOT EXISTS qr_attendance;
USE qr_attendance;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS StudentQRscan;
DROP TABLE IF EXISTS AttendanceRecord;
DROP TABLE IF EXISTS QRCode;
DROP TABLE IF EXISTS ClassSession;
DROP TABLE IF EXISTS CourseRegistration;
DROP TABLE IF EXISTS Course;
DROP TABLE IF EXISTS Administrator;
DROP TABLE IF EXISTS Lecturer;
DROP TABLE IF EXISTS Student;
DROP TABLE IF EXISTS SystemUser;

CREATE TABLE SystemUser (
    userID INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(50) NOT NULL,
    password VARCHAR(60) NOT NULL,
    email VARCHAR(60) UNIQUE NOT NULL
);

CREATE TABLE Student (
    matricNo VARCHAR(20) PRIMARY KEY,
    userID INT,
    FOREIGN KEY (userID) REFERENCES SystemUser(userID) ON DELETE CASCADE
);

CREATE TABLE Lecturer (
    lecturerID VARCHAR(20) PRIMARY KEY,
    userID INT,
    FOREIGN KEY (userID) REFERENCES SystemUser(userID) ON DELETE CASCADE
);

CREATE TABLE Administrator (
    adminID VARCHAR(20) PRIMARY KEY,
    userID INT,
    FOREIGN KEY (userID) REFERENCES SystemUser(userID) ON DELETE CASCADE
);

CREATE TABLE Course (
    courseCode VARCHAR(20) PRIMARY KEY,
    courseName VARCHAR(60) NOT NULL,
    lecturerID VARCHAR(20),
    FOREIGN KEY (lecturerID) REFERENCES Lecturer(lecturerID) ON DELETE SET NULL
);

CREATE TABLE CourseRegistration (
    matricNo VARCHAR(20),
    courseCode VARCHAR(20),
    PRIMARY KEY (matricNo, courseCode),
    FOREIGN KEY (matricNo) REFERENCES Student(matricNo) ON DELETE CASCADE,
    FOREIGN KEY (courseCode) REFERENCES Course(courseCode) ON DELETE CASCADE
);

CREATE TABLE ClassSession (
    sessionID VARCHAR(20) PRIMARY KEY,
    courseCode VARCHAR(20),
    sessionDateTime DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    lecturerID VARCHAR(20),
    FOREIGN KEY (courseCode) REFERENCES Course(courseCode) ON DELETE CASCADE,
    FOREIGN KEY (lecturerID) REFERENCES Lecturer(lecturerID) ON DELETE SET NULL
);

CREATE TABLE QRCode (
    qrID VARCHAR(30) PRIMARY KEY,
    sessionID VARCHAR(20),
    createdDateTime DATETIME DEFAULT CURRENT_TIMESTAMP,
    expiryDateTime DATETIME,
    lecturerID VARCHAR(20),
    FOREIGN KEY (sessionID) REFERENCES ClassSession(sessionID) ON DELETE CASCADE,
    FOREIGN KEY (lecturerID) REFERENCES Lecturer(lecturerID) ON DELETE SET NULL
);

CREATE TABLE AttendanceRecord (
    attendanceID INT AUTO_INCREMENT PRIMARY KEY,
    matricNo VARCHAR(20),
    sessionID VARCHAR(20),
    courseCode VARCHAR(20),
    scanTime DATETIME,
    status VARCHAR(15),
    FOREIGN KEY (matricNo) REFERENCES Student(matricNo) ON DELETE CASCADE,
    FOREIGN KEY (sessionID) REFERENCES ClassSession(sessionID) ON DELETE CASCADE,
    FOREIGN KEY (courseCode) REFERENCES Course(courseCode) ON DELETE CASCADE
);

CREATE TABLE StudentQRscan (
    scanID VARCHAR(30) PRIMARY KEY,
    qrID VARCHAR(30),
    matricNo VARCHAR(20),
    scanTime DATETIME,
    FOREIGN KEY (qrID) REFERENCES QRCode(qrID) ON DELETE CASCADE,
    FOREIGN KEY (matricNo) REFERENCES Student(matricNo) ON DELETE CASCADE
);

-- Seed users: Group 1 members + Admin + Lecturer (default password: '1234')
INSERT INTO SystemUser (username, name, password, email)
VALUES
    ('admin', 'Administrator', '1234', 'admin@qr.com'),
    ('lecturer', 'Dr. Norhayati', '1234', 'norhayati@upm.edu.my'),
    ('zen', 'Zenitho Ramadhan', '1234', '218678@student.upm.edu.my'),
    ('hongpu', 'Li Hongpu', '1234', '218445@student.upm.edu.my'),
    ('aisha', 'Aisha Bah', '1234', '231811@student.upm.edu.my'),
    ('ameer', 'Ameer Ashraf', '1234', '231224@student.upm.edu.my'),
    ('fansen', 'Yue Fansen', '1234', '213843@student.upm.edu.my');

INSERT INTO Administrator (adminID, userID)
VALUES
    ('admin', 1);

INSERT INTO Lecturer (lecturerID, userID)
VALUES
    ('L001', 2);

INSERT INTO Student (matricNo, userID)
VALUES
    ('218678', 3),
    ('218445', 4),
    ('231811', 5),
    ('231224', 6),
    ('213843', 7);

INSERT INTO Course (courseCode, courseName, lecturerID)
VALUES
    ('SSW/SWE4201', 'Software Development Methodology', 'L001'),
    ('SSW3302', 'Software Architecture and Design', 'L001');

INSERT INTO CourseRegistration (matricNo, courseCode)
VALUES
    ('218678', 'SSW/SWE4201'),
    ('218445', 'SSW/SWE4201'),
    ('231811', 'SSW/SWE4201'),
    ('231224', 'SSW/SWE4201'),
    ('213843', 'SSW/SWE4201'),
    ('218678', 'SSW3302'),
    ('218445', 'SSW3302'),
    ('231811', 'SSW3302'),
    ('231224', 'SSW3302'),
    ('213843', 'SSW3302');

INSERT INTO ClassSession (sessionID, courseCode, sessionDateTime, lecturerID)
VALUES
    ('SESS001', 'SSW/SWE4201', '2026-12-07 10:00:00', 'L001'),
    ('SESS002', 'SSW/SWE4201', '2026-12-09 10:00:00', 'L001'),
    ('SESS003', 'SSW3302', '2026-12-11 14:00:00', 'L001');

INSERT INTO QRCode (qrID, sessionID, expiryDateTime, lecturerID)
VALUES
    ('QR001', 'SESS001', '2026-12-31 18:00:00', 'L001');

INSERT INTO AttendanceRecord (matricNo, sessionID, courseCode, scanTime, status)
VALUES
    ('218678', 'SESS001', 'SSW/SWE4201', '2026-12-07 10:30:00', 'Present'),
    ('218445', 'SESS001', 'SSW/SWE4201', '2026-12-07 10:35:00', 'Present'),
    ('231811', 'SESS001', 'SSW/SWE4201', '2026-12-07 10:00:00', 'Absent'),
    ('218678', 'SESS003', 'SSW3302', '2026-12-11 14:10:00', 'Present');

INSERT INTO StudentQRscan (scanID, qrID, matricNo, scanTime)
VALUES
    ('SC001', 'QR001', '218678', '2026-12-07 10:29:50');

SET FOREIGN_KEY_CHECKS = 1;