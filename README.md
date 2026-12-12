# QR Attendance System (SSE/SWE4201 — Group 1)

Java Swing + MySQL desktop application for managing class attendance via QR codes, developed using **Agile Scrum** (tracked on Taiga).

---

## Prerequisites (Windows 11 + VS Code + XAMPP)

1. **Java JDK 17 or 21** (e.g., [Eclipse Temurin](https://adoptium.net/))
   - Verify in PowerShell / Terminal: `java -version`
2. **XAMPP** (for local MySQL / MariaDB + phpMyAdmin)
3. **Visual Studio Code** with the **Extension Pack for Java** (`vscjava.vscode-java-pack`)
   - When you open this folder in VS Code, click **Install** when prompted for recommended extensions (this automatically handles Maven and downloads all required JARs).
   - *(Teammates using **IntelliJ IDEA** can simply open the folder and load `pom.xml` as a Maven project — no manual JAR setup needed.)*

---

## Step-by-Step Setup & Run

### 1. Start MySQL and import the database (XAMPP)
1. Open **XAMPP Control Panel** and click **Start** next to **Apache** and **MySQL**.
2. Open your browser and go to `http://localhost/phpmyadmin`.
3. Click the **Import** tab at the top.
4. Click **Choose File** and select:
   ```
   src/Database/qr_attendance.sql
   ```
5. Scroll down and click **Import** (or **Go**).
   - This automatically creates the `qr_attendance` database, all 10 tables, and sample seed data.

> **Database Credentials:** By default, [DatabaseConnection.java](src/Database/DatabaseConnection.java) connects to `jdbc:mysql://127.0.0.1:3306/qr_attendance` with user `root` and an empty password `""` (XAMPP's default). If your MySQL has a password, set environment variables `DB_URL`, `DB_USER`, and `DB_PASSWORD`, or update the defaults in `DatabaseConnection.java`.

### 2. Open and run in VS Code
1. Open the `QR-Attendance-System-SDM` folder in **VS Code**.
2. Wait ~15–30 seconds for the Java extension to import `pom.xml` and download dependencies (`mysql-connector-j`, `zxing core`, `zxing javase`).
3. **Test the database connection:**
   - Open `src/Database/TestDB.java` and click **Run** above `public static void main`.
   - You should see `CONNECTED` in the terminal.
4. **Launch the application:**
   - Open `src/UI/LoginUI.java` and click **Run** above `public static void main` (or the top-right `▷` button).
   - *(Alternatively, if you have Maven installed on PATH, run `mvn compile exec:java` in the terminal.)*
5. **Scanning QR Codes with Your Smartphone Camera:**
   - Connect your **laptop and smartphone to the same Wi-Fi network or mobile hotspot**.
   - Log in as `lecturer` (`1234`) → open **Generate QR Code** → confirm the detected Wi-Fi/Hotspot IP → click **Start Rotating QR** (Sprint 2) or **Generate QR** (Sprint 1).
   - If Windows Defender Firewall prompts on first run, check **Private & Public networks → Allow access** for Java (`port 8080`).
   - Point your phone camera at the QR code on screen → open the link → log in with a student account (e.g., `ameer` / `1234`) → tap **Mark Attendance**!

---

## Test Login Accounts

| Role | Username | Password | Matric No / ID |
|---|---|---|---|
| Administrator | `admin` | `1234` | `admin` |
| Lecturer | `lecturer` | `1234` | `L001` (Dr. Norhayati) |
| Student | `zen` | `1234` | `218678` (Zenitho Ramadhan) |
| Student | `hongpu` | `1234` | `218445` (Li Hongpu) |
| Student | `aisha` | `1234` | `231811` (Aisha Bah) |
| Student | `ameer` | `1234` | `231224` (Ameer Ashraf) |
| Student | `fansen` | `1234` | `213843` (Yue Fansen) |

---

## Project Structure

- `pom.xml` — Maven project & dependency configuration
- `src/Database/` — Database connection, test utilities, and `qr_attendance.sql` schema/seed script
- `src/Model/` — Domain models (`SystemUser`, `Student`, `Lecturer`, `Administrator`, `Course`, `ClassSession`, `QRCode`, `AttendanceRecord`, `Session`)
- `src/Controller/` — Application controllers (`LoginController`, `GenerateQRController`, `MarkAttendanceController`, `ViewAttendanceRecordsController`, `ViewAttendanceReportsController`, `ManageAttendanceRecordsandUsersController`)
- `src/UI/` — Swing desktop screens (`LoginUI`, dashboards, QR generation, attendance marking, records, reports, admin management)
