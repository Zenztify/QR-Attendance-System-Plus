# QR Attendance System (SSW/SWE4201 — Group 1) | Sprint 2

Java Swing + MySQL desktop application with a built-in HTTP server (`QRWebServer`) enabling **real smartphone-camera QR attendance scanning**, developed using **Agile Scrum** (tracked on Taiga).

---

## Sprint 2 — Functions Developed & Tested (Missing SRS & Architecture Features)

Building on the verified **Sprint 1** desktop baseline (`US-S1-00`–`US-S1-05`), **Sprint 2** implements the missing SRS/SSW3302 requirements discovered during Sprint 1 QA:

| Story ID | Function / Module | Status | Key Capabilities Developed & Tested |
|---|---|---|---|
| `US-S2-01` | **Real Smartphone-Camera Scannable QR Check-In** (`QRWebServer`, `GenerateQRUI`, `MarkAttendanceUI`) | Developed & Tested | Built-in Java `HttpServer` (port `8080`) auto-detects laptop Wi-Fi/hotspot IP; QR encodes clickable `http://<IP>:8080/scan?session=...&qr=...`; scanning with a phone camera opens a mobile login & check-in page that validates active non-expired `qrID` and saves `Present` live to MySQL |
| `US-S2-02` | **Course Enrollment Verification & Empty-State Handling** (`MarkAttendanceController`, `ViewAttendanceRecordsUI`) | Developed & Tested | Verifies `(matricNo, courseCode)` in `CourseRegistration` before recording attendance (`REQ-4.1-4`); blocks unenrolled students with clear error; displays `"No attendance records available"` on empty filters (`REQ-4.3-5`) |

### Completed Baseline Carried from Sprint 1
- `US-S1-00`: Role-based MySQL Login & Maven/XAMPP setup
- `US-S1-01` & `US-S1-02`: Desktop Mark Attendance (fallback), QR expiry & duplicate prevention, Time-bound QR Generation
- `US-S1-03`, `US-S1-04`, `US-S1-04b`: Live Course/Session Record Filtering, Lecturer Course Report, Student Personal Report
- `US-S1-05`: 3-Tab Admin CRUD (Students, Lecturers, Attendance Records)

---

## Setup & Phone QR Scanning (Windows 11 + VS Code + XAMPP)

1. Start **Apache** and **MySQL** in XAMPP → open `http://localhost/phpmyadmin` → **Import** → select `src/Database/qr_attendance.sql` → **Import**.
2. Open `src/UI/LoginUI.java` in VS Code → click **`▷` (Run)**.
3. **Scan with a Real Smartphone Camera:**
   - Connect your **laptop and phone to the same Wi-Fi network or mobile hotspot**.
   - Log in as `lecturer` / `1234` → **Generate QR Code** → verify the Wi-Fi IP → click **Generate QR**.
   - If Windows Defender Firewall prompts on first run, click **Allow access (Private & Public networks)**.
   - Scan the QR on screen with your phone camera → log in (e.g., `ameer` / `1234`) → tap **Mark My Attendance**!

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