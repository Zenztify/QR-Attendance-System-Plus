# QR Attendance System (SSW/SWE4201 — Group 1) | Sprint 3 (Latest / Main)

Java Swing + MySQL desktop application with built-in phone-scannable QR check-in (`QRWebServer`) and **Anti-Proxy Security Upgrades**, developed using **Agile Scrum** (tracked on Taiga).

---

## Functions Developed & Tested Across All 3 Sprints

### Sprint 3 — Anti-Proxy & Security Upgrades (Current Increment)
| Story ID | Function / Module | Status | Key Capabilities Developed & Tested |
|---|---|---|---|
| `US-S3-01` | **Dynamic Rotating QR Codes (10–15s Auto-Refresh)** (`GenerateQRController`, `GenerateQRUI`, `QRWebServer`, `QRCode`) | Developed & Tested | Automatically rotates session QR token (`TKN-XXXXXXXX`) every `10 / 12 / 15` seconds with live countdown & **Stop Session** button; immediately marks previous tokens `isActive = FALSE` in MySQL and blocks WhatsApp screenshot / stale tokens (`REJECTED_EXPIRED_TOKEN`) on both phone & desktop |
| `US-S3-02` | **Geolocation (Haversine GPS) & Campus IP Fencing** (`LocationValidator`, `MarkAttendanceController`, `MarkAttendanceUI`, `GenerateQRUI`, `QRWebServer`) | Developed & Tested | Configurable per-session lecture hall coordinates (`2.999900, 101.707700`, `150m` radius) & campus IP prefixes; validates real phone/device IP subnet and Haversine GPS distance; blocks off-campus attempts (`REJECTED_LOCATION`) and logs all accepted/rejected scans in `StudentQRscan` |

### Sprint 2 — Missing SRS & Architecture Features (Completed)
- `US-S2-01`: Real smartphone-camera scannable QR check-in via embedded Java `QRWebServer` (`HttpServer`, port `8080`)
- `US-S2-02`: Course enrollment verification against `CourseRegistration` (`REQ-4.1-4`) & `"No attendance records available"` empty-state handling (`REQ-4.3-5`)

### Sprint 1 — Original Desktop Baseline Verification & Fixes (Completed)
- `US-S1-00`: Role-based MySQL Login (`LoginController`) & Maven/XAMPP setup
- `US-S1-01` & `US-S1-02`: Time-bound QR Generation, Desktop Mark Attendance, Expiry & Duplicate Check-In Prevention
- `US-S1-03`, `US-S1-04`, `US-S1-04b`: Live Course/Session Record Filtering, Lecturer Course Report, Student Personal Report
- `US-S1-05`: 3-Tab Admin CRUD (Students, Lecturers, Attendance Records)

---

## Setup & Anti-Proxy Demo Guide (Windows 11 + VS Code + XAMPP)

1. Start **Apache** and **MySQL** in XAMPP → open `http://localhost/phpmyadmin` → **Import** → select `src/Database/qr_attendance.sql` → **Import**.
2. Open `src/UI/LoginUI.java` in VS Code → click **`▷` (Run)**.
3. **Test Sprint 3 Anti-Proxy Features:**
   - Log in as `lecturer` / `1234` → **Generate QR Code** → pick `SESS002` → click **Start Rotating QR** (`15s`).
   - Connect your phone to the same Wi-Fi/hotspot (allow Java in Windows Firewall) and scan the live QR code — or test directly in `MarkAttendanceUI`:
     - **Valid Check-In:** Active token + Inside FSKTM Lecture Hall + Campus IP → **Verified & Recorded**.
     - **Screenshot Proxy Block:** Wait 15s for rotation and submit the previous invalidated token → **Blocked (`REJECTED_EXPIRED_TOKEN`)**.
     - **Off-Campus GPS / IP Block:** Choose Off-Campus Hostel (`~2.7 km`) or External Public IP → **Blocked (`REJECTED_LOCATION`)**.
     - **Unenrolled Student Block:** Start QR on `SESS003` (`SSW3302`) and test `ameer` (`231224`) → **Blocked (`REJECTED_NOT_ENROLLED`)**.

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