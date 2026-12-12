# QR Attendance System (SSW/SWE4201 — Group 1) | Sprint 1

Java Swing + MySQL desktop application for managing class attendance via QR codes, developed using **Agile Scrum** (tracked on Taiga).

---

## Sprint 1 — Functions Developed, Fixed & Tested (Original Desktop Baseline)

In **Sprint 1**, Group 1 converted all 5 legacy SSW3302 Use Cases into User Stories, standardized the Maven + XAMPP environment, updated accounts to our 5 Group 1 members & Dr. Norhayati, and verified all baseline desktop functions until zero errors remained:

| Story ID | Function / Module | Status | Key Capabilities Tested (Positive & Negative) |
|---|---|---|---|
| `US-S1-00` | **Role-Based MySQL Login & Environment Setup** (`LoginController`, `LoginUI`, `pom.xml`, `qr_attendance.sql`) | Developed & Tested | Authenticates against MySQL `SystemUser` + role tables; routes Admin, Lecturer (`Dr. Norhayati`), and Students; rejects invalid credentials |
| `US-S1-01` | **Student Mark Attendance (Desktop Baseline)** (`MarkAttendanceController`, `MarkAttendanceUI`) | Fixed & Tested | Pre-fills logged-in student matric number; records `Present` in `AttendanceRecord` & `StudentQRscan`; validates active QR expiry; blocks duplicate check-ins & unknown matric numbers |
| `US-S1-02` | **Lecturer Generate Time-Bound QR Code** (`GenerateQRController`, `GenerateQRUI`) | Fixed & Tested | Loads `ClassSession` list from MySQL; rejects invalid expiry (`<= 0` min); generates unique ZXing QR image and persists `QRCode` with expiry timestamp |
| `US-S1-03` | **Lecturer View & Filter Attendance Records** (`ViewAttendanceRecordsController`, `ViewAttendanceRecordsUI`) | Fixed & Tested | Displays all attendance records and filters live by Course (`SSW/SWE4201`, `SSW3302`) and Session ID (`SESS001`–`SESS003`) |
| `US-S1-04` | **Lecturer Course Attendance Report** (`ViewAttendanceReportsController`, `ViewAttendanceReportsUI`) | Fixed & Tested | Computes live KPI cards (`Total`, `Present`, `Absent`, `Attendance Rate %`) and per-student absence breakdown sorted by absences |
| `US-S1-04b` | **Student Personal Attendance Report** (`MyAttendanceRecordsUI`, `ViewAttendanceReportsUI`) | Fixed & Tested | Restricts students to viewing only their own attendance records and per-course attendance rates (`REQ-4.4-8`) |
| `US-S1-05` | **Administrator Manage Users & Attendance Records** (`ManageAttendanceRecordsandUsersController`, `ManageAttendanceRecordsandUsersUI`) | Developed & Tested | Full 3-tab MySQL CRUD: add/delete Students & Lecturers (usable for login immediately), update attendance status (`Present`/`Absent`/`Late`), delete erroneous records |

> **Sprint 1 QA Finding Logged for Sprint 2:** Real smartphone-camera QR scanning was not yet implemented in the legacy SSW3302 prototype and is scheduled for **Sprint 2** (`US-S2-01`).

---

## Prerequisites & Setup (Windows 11 + VS Code + XAMPP)

1. Install **Java JDK 17 or 21**, **XAMPP**, and **VS Code** with Microsoft **Extension Pack for Java** (`vscjava.vscode-java-pack`).
2. Start **Apache** and **MySQL** in XAMPP → open `http://localhost/phpmyadmin` → **Import** → select `src/Database/qr_attendance.sql` → **Import**.
3. Open this folder in VS Code → open `src/Database/TestDB.java` → click **`▷` (Run)** to verify `CONNECTED`.
4. Open `src/UI/LoginUI.java` → click **`▷` (Run)** to launch the app.

---

## Test Login Accounts (All Passwords: `1234`)

| Role | Username | Password | Matric No / ID | Full Name |
|---|---|---|---|---|
| Administrator | `admin` | `1234` | `admin` | Administrator |
| Lecturer | `lecturer` | `1234` | `L001` | Dr. Norhayati |
| Student | `zen` | `1234` | `218678` | Zenitho Ramadhan |
| Student | `hongpu` | `1234` | `218445` | Li Hongpu |
| Student | `aisha` | `1234` | `231811` | Aisha Bah |
| Student | `ameer` | `1234` | `231224` | Ameer Ashraf |
| Student | `fansen` | `1234` | `213843` | Yue Fansen |