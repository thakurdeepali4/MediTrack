<div align="center">

<!-- Header Banner -->
<img src="https://capsule-render.vercel.app/api?type=waving&color=0:0f766e,50:0d9488,100:14b8a6&height=200&section=header&text=MediTrack&fontSize=64&fontColor=ffffff&fontAlignY=38&desc=Medicine%20%26%20Health%20Reminder%20Desktop%20System&descSize=20&descAlignY=62&animation=fadeIn" alt="MediTrack Banner" width="100%" />

<!-- Badges -->
<p>
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21" />
  <img src="https://img.shields.io/badge/GUI-Java%20Swing-007396?style=for-the-badge&logo=java&logoColor=white" alt="Java Swing" />
  <img src="https://img.shields.io/badge/Database-MySQL%20%2F%20MariaDB-4479A1?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL / MariaDB" />
  <img src="https://img.shields.io/badge/Connectivity-JDBC%208.0.32-0f766e?style=for-the-badge" alt="JDBC" />
  <img src="https://img.shields.io/badge/Security-PBKDF2--SHA256-16a34a?style=for-the-badge&logo=shield&logoColor=white" alt="PBKDF2-SHA256" />
  <img src="https://img.shields.io/badge/IDE-VS%20Code-007ACC?style=for-the-badge&logo=visualstudiocode&logoColor=white" alt="VS Code" />
</p>

<p>
  <img src="https://img.shields.io/badge/Java%20Files-10-0ea5e9?style=flat-square" alt="10 Java Files" />
  <img src="https://img.shields.io/badge/Total%20LOC-1%2C920-6366f1?style=flat-square" alt="1,920 Lines of Code" />
  <img src="https://img.shields.io/badge/DB%20Tables-5-14b8a6?style=flat-square" alt="5 Tables" />
  <img src="https://img.shields.io/badge/Foreign%20Keys-6%20CASCADE-f59e0b?style=flat-square" alt="6 Cascade FKs" />
  <img src="https://img.shields.io/badge/Repo%20Trimmed-90.5%25-22c55e?style=flat-square" alt="90.5% Repo Size Saved" />
</p>

<!-- Quick Links -->
<p>
  <a href="#-overview">Overview</a> •
  <a href="#-features">Features</a> •
  <a href="#-architecture--diagrams">Diagrams</a> •
  <a href="#-codebase-analytics--charts">Charts &amp; Graphs</a> •
  <a href="#-database-schema">Database</a> •
  <a href="#-security-design">Security</a> •
  <a href="#-getting-started">Setup</a> •
  <a href="#-troubleshooting">Troubleshooting</a>
</p>

</div>

---

## 📌 Overview

**MediTrack** is a desktop **Medicine & Health Reminder System** built with **Core Java (Swing)**, **JDBC**, and **MySQL / MariaDB**. It empowers patients/users to track prescriptions, schedule automated in-app medication reminders, record personal health vitals (weight, blood pressure, temperature, clinical notes), log dose adherence, and export clean **UTF-8 CSV reports** — while offering administrators a dedicated system-wide oversight console.

### At a Glance

| Metric | Value | Details |
| :--- | :---: | :--- |
| **Java Source Files** | `10` | `9` GUI/utility classes in `src/` + `1` diagnostic CLI in `src/database/` |
| **Total Java Lines** | `1,920` | `1,459` non-empty lines (`60.6 KB` total source) |
| **Database Engine** | `MySQL / MariaDB` | InnoDB engine, `utf8mb4_general_ci` collation |
| **Database Objects** | `5 Tables` | `32` columns, `6` foreign keys (`ON DELETE CASCADE`), `2` unique keys |
| **Password Hashing** | `PBKDF2WithHmacSHA256` | `120,000` iterations, `128-bit` random salt, `256-bit` derived key |
| **Reminder Polling** | `Every 30s` | `ScheduledExecutorService` (`5s` initial delay, atomic deactivation) |
| **Report Export** | `CSV (UTF-8)` | RFC-style quoted escaping via `JFileChooser` |
| **Clean Repo Size** | `2.43 MB` | Down from `25.52 MB` (**90.5%** bloat removed via `.gitignore`) |

---

## ✨ Features

### User vs. Admin Capability Matrix

| Capability | Regular User | Administrator | Source Class |
| :--- | :---: | :---: | :--- |
| Register new account (8+ char password, PBKDF2 hash) | ✅ | — | `MediTrackAuth.java` |
| Login with username or email (legacy hash upgrade) | ✅ | — | `MediTrackAuth.java` |
| Dedicated Admin Login tab | — | ✅ | `MediTrackAuth.java` |
| Full CRUD for personal medicines | ✅ | Read-Only (All) | `MedicineFrame.java` / `AdminDataFrame.java` |
| Create & delete scheduled reminders | ✅ | Read-Only (All) | `ReminderFrame.java` / `AdminDataFrame.java` |
| Automated 30s background reminder popups | ✅ | — | `ReminderFrame.java` |
| Auto-create `Pending` dose log when reminder fires | ✅ | — | `ReminderFrame.java` |
| Full CRUD for vitals (weight, BP, temp, notes) | ✅ | Read-Only (All) | `HealthRecordFrame.java` / `AdminDataFrame.java` |
| Mark doses **Taken** (timestamped) or **Missed** | ✅ | Read-Only (All) | `ReportFrame.java` / `AdminDataFrame.java` |
| Export dose adherence report to UTF-8 CSV | ✅ | — | `ReportFrame.java` |
| Live KPI summary cards (Users, Meds, Reminders, Records) | — | ✅ | `AdminDashboard.java` |
| Delete users (cascades all related records) | — | ✅ | `AdminDataFrame.java` |

---

## 🛠 Technology Stack

| Layer | Technology | Version / Specification | Role |
| :--- | :--- | :--- | :--- |
| **Language** | Java (OpenJDK) | Java 21 compatible | Core application logic, multithreading, cryptography |
| **Desktop GUI** | Java Swing (`javax.swing`, `java.awt`) | JDK Standard Library | Forms, `JTabbedPane`, `JTable`, dialogs, `JFileChooser` |
| **Concurrency** | `java.util.concurrent` | `ScheduledExecutorService` | Background 30-second reminder polling thread |
| **Security** | JCA (`javax.crypto`, `java.security`) | `PBKDF2WithHmacSHA256` | Salted key derivation, `SecureRandom`, constant-time equality |
| **Database** | MySQL / MariaDB | MariaDB 10.4+ (via XAMPP) | Relational persistence with InnoDB FK cascades |
| **JDBC Driver** | MySQL Connector/J | `mysql-connector-j-8.0.32.jar` | Type-4 pure Java MySQL driver |
| **Tooling** | Visual Studio Code + phpMyAdmin | VS Code Java Extension Pack | Development, debugging, SQL import & inspection |

---

## 🏗 Architecture & Diagrams

### 1. Layered System Architecture

```mermaid
flowchart TB
    subgraph UI["Presentation Layer (Java Swing Frames)"]
        AUTH["MediTrackAuth (Login / Register / Admin)"]
        UDASH["MediTrackDashboard (User Hub)"]
        ADASH["AdminDashboard (KPI Overview)"]
        MED["MedicineFrame (CRUD)"]
        REM["ReminderFrame (Schedule + Alerts)"]
        HR["HealthRecordFrame (Vitals CRUD)"]
        REP["ReportFrame (Dose Logs + CSV)"]
        ADATA["AdminDataFrame (5 Table Views)"]
    end

    subgraph SVC["Application Services"]
        CRYPTO["PBKDF2WithHmacSHA256 Hasher"]
        SCHED["ScheduledExecutorService (30s Poll)"]
        CSV["UTF-8 CSV Exporter"]
    end

    subgraph DAL["Data Access Layer"]
        DBC["DBConnection Factory"]
        TEST["MediTrackConnectionTest (CLI)"]
        DRV["mysql-connector-j-8.0.32.jar"]
    end

    subgraph DB["Persistence Layer (MySQL / MariaDB - meditrack_db)"]
        T1[("users")]
        T2[("medicines")]
        T3[("reminders")]
        T4[("health_records")]
        T5[("dose_logs")]
    end

    AUTH --> CRYPTO
    AUTH --> UDASH
    AUTH --> ADASH
    UDASH --> MED
    UDASH --> REM
    UDASH --> HR
    UDASH --> REP
    ADASH --> ADATA
    REM --> SCHED
    REP --> CSV

    AUTH --> DRV
    MED --> DBC
    REM --> DBC
    HR --> DBC
    REP --> DBC
    ADASH --> DBC
    ADATA --> DBC
    TEST --> DRV
    DBC --> DRV

    DRV --> T1
    DRV --> T2
    DRV --> T3
    DRV --> T4
    DRV --> T5
```

---

### 2. Application Navigation & Window Flow

```mermaid
flowchart LR
    START(["Launch MediTrackAuth"]) --> TABS{"Select Tab"}

    TABS -->|"User Login"| ULOGIN["Verify Credentials"]
    TABS -->|"Register"| UREG["Validate & Hash Password"]
    TABS -->|"Admin Login"| ALOGIN["Check Admin Constants"]

    UREG -->|"Success"| START
    ULOGIN -->|"Valid User"| UDASH["MediTrackDashboard (750x500)"]
    ALOGIN -->|"Valid Admin"| ADASH["AdminDashboard (850x560)"]

    UDASH --> MED["MedicineFrame (950x600)"]
    UDASH --> REM["ReminderFrame (800x500)"]
    UDASH --> HR["HealthRecordFrame (950x550)"]
    UDASH --> REP["ReportFrame (900x550)"]
    UDASH -->|"Logout"| START

    ADASH --> AU["Manage Users + Delete"]
    ADASH --> AM["View All Medicines"]
    ADASH --> AR["View All Reminders"]
    ADASH --> AH["View Health Records"]
    ADASH --> AD["View Dose History"]
    ADASH -->|"Logout"| START
```

---

### 3. Entity-Relationship Diagram (ERD)

All child tables enforce referential integrity with `ON DELETE CASCADE` foreign keys.

```mermaid
erDiagram
    users {
        int user_id PK "AUTO_INCREMENT"
        varchar_100 name "NOT NULL"
        varchar_50 username UK "NOT NULL"
        varchar_255 password "Legacy nullable"
        varchar_255 password_hash "PBKDF2 nullable"
        varchar_100 email UK "NOT NULL"
    }

    medicines {
        int medicine_id PK "AUTO_INCREMENT"
        int user_id FK "NOT NULL"
        varchar_100 medicine_name "NOT NULL"
        varchar_50 dosage "Nullable"
        varchar_50 frequency "Nullable"
        date start_date "Nullable"
        date end_date "Nullable"
        varchar_255 instructions "Nullable"
    }

    reminders {
        int reminder_id PK "AUTO_INCREMENT"
        int medicine_id FK "NOT NULL"
        int user_id FK "NOT NULL"
        date reminder_date "NOT NULL"
        time reminder_time "NOT NULL"
        tinyint_1 active "DEFAULT 1"
    }

    health_records {
        int record_id PK "AUTO_INCREMENT"
        int user_id FK "NOT NULL"
        decimal_5_2 weight "Nullable"
        varchar_20 blood_pressure "Nullable"
        decimal_4_1 temperature "Nullable"
        date record_date "NOT NULL"
        varchar_255 notes "Nullable"
    }

    dose_logs {
        int log_id PK "AUTO_INCREMENT"
        int reminder_id FK "NOT NULL"
        int user_id FK "NOT NULL"
        varchar_20 status "DEFAULT Pending"
        datetime taken_at "Nullable"
    }

    users ||--o{ medicines : "owns (CASCADE)"
    users ||--o{ reminders : "schedules (CASCADE)"
    users ||--o{ health_records : "logs (CASCADE)"
    users ||--o{ dose_logs : "records (CASCADE)"
    medicines ||--o{ reminders : "triggers (CASCADE)"
    reminders ||--o{ dose_logs : "generates (CASCADE)"
```

---

### 4. Authentication & Transparent Legacy Password Upgrade Flow

```mermaid
sequenceDiagram
    actor User
    participant Auth as MediTrackAuth
    participant Crypto as PBKDF2-SHA256
    participant DB as MySQL users table
    participant Dash as MediTrackDashboard

    User->>Auth: Enter username/email + password
    Auth->>DB: SELECT user_id, name, password, password_hash
    DB-->>Auth: User record

    alt password_hash is present
        Auth->>Crypto: verifyPassword(input, storedHash)
        Crypto-->>Auth: MessageDigest.isEqual result
    else legacy plaintext password exists
        Auth->>Auth: Compare oldPassword with input
        opt Match succeeded
            Auth->>Crypto: hashPassword(input, 120000 rounds)
            Crypto-->>Auth: iterations$salt$hash
            Auth->>DB: UPDATE users SET password_hash=?, password=NULL
        end
    end

    alt Valid credentials
        Auth->>Auth: Wipe char[] password buffer
        Auth->>Dash: Open MediTrackDashboard(userId, fullName)
        Auth-->>User: Dispose login window
    else Invalid credentials
        Auth-->>User: Show error JOptionPane
    end
```

---

### 5. Automated Reminder & Dose Adherence Lifecycle

```mermaid
stateDiagram-v2
    [*] --> Active : User adds reminder (active = 1)
    Active --> Active : Polled every 30s (not yet due)
    Active --> Triggered : CURDATE() match AND time <= CURTIME()
    Triggered --> Pending : Atomic UPDATE active = 0 + INSERT dose_logs ('Pending')
    Pending --> Taken : User clicks Mark Taken (sets taken_at = NOW)
    Pending --> Missed : User clicks Mark Missed (sets taken_at = NULL)
    Missed --> Taken : User updates status later
    Taken --> Missed : User corrects status later
    Pending --> Exported : Export CSV via ReportFrame
    Taken --> Exported : Export CSV via ReportFrame
    Missed --> Exported : Export CSV via ReportFrame
    Exported --> [*]
    Active --> [*] : User deletes reminder
```

---

## 📊 Codebase Analytics & Charts

All figures below are computed directly from the actual project files in this repository.

### Lines of Code by Java Source File

```mermaid
xychart-beta
    title "Total Lines of Code per Java Source File"
    x-axis ["Reminder", "Medicine", "HealthRec", "Auth", "Report", "AdminData", "AdminDash", "ConnTest", "UserDash", "DBConn"]
    y-axis "Total Lines" 0 --> 420
    bar [388, 310, 303, 303, 238, 117, 83, 81, 76, 21]
```

### Codebase Distribution by Functional Module

```mermaid
pie showData
    title "Java LOC Breakdown by Module (Total: 1,920 lines)"
    "User Feature Frames (1,239 LOC)" : 1239
    "Auth & Navigation (379 LOC)" : 379
    "Admin Console (200 LOC)" : 200
    "Database & Diagnostics (102 LOC)" : 102
```

### Database Table Width Comparison

```mermaid
xychart-beta
    title "Columns per Database Table (Total: 32 Columns)"
    x-axis ["medicines", "health_records", "users", "reminders", "dose_logs"]
    y-axis "Number of Columns" 0 --> 10
    bar [8, 7, 6, 6, 5]
```

### Repository Weight Optimization (`.gitignore` Impact)

```mermaid
xychart-beta
    title "Repository Footprint Before vs After .gitignore (MB)"
    x-axis ["Raw Local Folder", "Excluded by .gitignore", "Clean Git Repo"]
    y-axis "Size (MB)" 0 --> 28
    bar [25.52, 23.09, 2.43]
```

> **90.5% smaller repository!** Excluding the unused `lib/JDBC/` Oracle driver bundle and Javadocs (`20` files, `23.09 MB`) keeps the GitHub repository fast, clean, and focused solely on MySQL (`lib/mysql-connector-j-8.0.32.jar`, `2.37 MB`).

---

## 📁 Source Code Inventory

| File | Module | Total Lines | Non-Empty | Size | Window Size | Key Responsibilities |
| :--- | :--- | :---: | :---: | :---: | :---: | :--- |
| [`ReminderFrame.java`](src/ReminderFrame.java) | User Features | `388` | `286` | `11.5 KB` | `800×500` | Medicine dropdown, reminder CRUD, 30s `ScheduledExecutorService`, auto-log `Pending` doses, popup alerts |
| [`MedicineFrame.java`](src/MedicineFrame.java) | User Features | `310` | `231` | `9.4 KB` | `950×600` | Full CRUD for prescriptions, row-to-form sync, nullable SQL dates |
| [`HealthRecordFrame.java`](src/HealthRecordFrame.java) | User Features | `303` | `229` | `9.2 KB` | `950×550` | Full CRUD for weight, BP, temperature, date & notes using `BigDecimal` |
| [`MediTrackAuth.java`](src/MediTrackAuth.java) | Auth & Nav | `303` | `235` | `10.4 KB` | `450×400` | 3-tab auth UI, PBKDF2 hashing, legacy plaintext migration, admin login |
| [`ReportFrame.java`](src/ReportFrame.java) | User Features | `238` | `176` | `7.1 KB` | `900×550` | Joined dose history, live KPI summary bar, Mark Taken/Missed, UTF-8 CSV export |
| [`AdminDataFrame.java`](src/AdminDataFrame.java) | Admin Console | `117` | `104` | `4.7 KB` | `950×500` | Dynamic `ResultSetMetaData` viewer for 5 tables, user deletion with cascade confirm |
| [`AdminDashboard.java`](src/AdminDashboard.java) | Admin Console | `83` | `72` | `3.3 KB` | `850×560` | 4 live `COUNT(*)` KPI cards + 5 table navigation actions (table whitelist) |
| [`MediTrackConnectionTest.java`](src/database/MediTrackConnectionTest.java) | Diagnostics | `81` | `58` | `2.2 KB` | Console | Verifies MySQL driver load, server login, database creation & active DB query |
| [`MediTrackDashboard.java`](src/MediTrackDashboard.java) | Auth & Nav | `76` | `54` | `2.2 KB` | `750×500` | Personalized greeting header, 2×2 navigation grid, logout handler |
| [`DBConnection.java`](src/DBConnection.java) | Data Access | `21` | `14` | `0.5 KB` | Utility | Centralized JDBC `getConnection()` factory for MySQL 8 |
| **Total** | **4 Modules** | **`1,920`** | **`1,459`** | **`60.6 KB`** | — | **Complete end-to-end desktop application** |

---

## 🗄 Database Schema

Defined in [`meditrack_db.sql`](meditrack_db.sql) (MariaDB `10.4.32` / InnoDB / `utf8mb4_general_ci`).

### Table Definitions

| Table | Primary Key | Columns | Foreign Keys | Description |
| :--- | :--- | :---: | :---: | :--- |
| `users` | `user_id` | `6` | — | Registered accounts, unique `username` & `email`, legacy `password` + `password_hash` |
| `medicines` | `medicine_id` | `8` | `user_id → users` | Medication name, dosage, frequency, start/end dates, instructions |
| `reminders` | `reminder_id` | `6` | `medicine_id → medicines`, `user_id → users` | Scheduled date, time, and active flag (`1` active / `0` triggered) |
| `health_records` | `record_id` | `7` | `user_id → users` | Weight (`DECIMAL(5,2)`), BP (`VARCHAR(20)`), temperature (`DECIMAL(4,1)`), date, notes |
| `dose_logs` | `log_id` | `5` | `reminder_id → reminders`, `user_id → users` | Dose status (`Pending` / `Taken` / `Missed`) and `taken_at` timestamp |

### Foreign Key Cascade Map

| Child Column | References | On Delete Rule | Effect |
| :--- | :--- | :---: | :--- |
| `medicines.user_id` | `users.user_id` | `CASCADE` | Deleting a user removes their medicines |
| `reminders.user_id` | `users.user_id` | `CASCADE` | Deleting a user removes their reminders |
| `reminders.medicine_id` | `medicines.medicine_id` | `CASCADE` | Deleting a medicine removes its reminders |
| `health_records.user_id` | `users.user_id` | `CASCADE` | Deleting a user removes their health records |
| `dose_logs.user_id` | `users.user_id` | `CASCADE` | Deleting a user removes their dose logs |
| `dose_logs.reminder_id` | `reminders.reminder_id` | `CASCADE` | Deleting a reminder removes its dose logs |

<details>
<summary><b>Click to inspect complete SQL DDL summary</b></summary>

```sql
CREATE TABLE `users` (
  `user_id` int(11) NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `name` varchar(100) NOT NULL,
  `username` varchar(50) NOT NULL UNIQUE,
  `password` varchar(255) DEFAULT NULL,
  `password_hash` varchar(255) DEFAULT NULL,
  `email` varchar(100) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `medicines` (
  `medicine_id` int(11) NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `user_id` int(11) NOT NULL,
  `medicine_name` varchar(100) NOT NULL,
  `dosage` varchar(50) DEFAULT NULL,
  `frequency` varchar(50) DEFAULT NULL,
  `start_date` date DEFAULT NULL,
  `end_date` date DEFAULT NULL,
  `instructions` varchar(255) DEFAULT NULL,
  FOREIGN KEY (`user_id`) REFERENCES `users`(`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `reminders` (
  `reminder_id` int(11) NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `medicine_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `reminder_date` date NOT NULL,
  `reminder_time` time NOT NULL,
  `active` tinyint(1) DEFAULT 1,
  FOREIGN KEY (`medicine_id`) REFERENCES `medicines`(`medicine_id`) ON DELETE CASCADE,
  FOREIGN KEY (`user_id`) REFERENCES `users`(`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `health_records` (
  `record_id` int(11) NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `user_id` int(11) NOT NULL,
  `weight` decimal(5,2) DEFAULT NULL,
  `blood_pressure` varchar(20) DEFAULT NULL,
  `temperature` decimal(4,1) DEFAULT NULL,
  `record_date` date NOT NULL,
  `notes` varchar(255) DEFAULT NULL,
  FOREIGN KEY (`user_id`) REFERENCES `users`(`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `dose_logs` (
  `log_id` int(11) NOT NULL AUTO_INCREMENT PRIMARY KEY,
  `reminder_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `status` varchar(20) DEFAULT 'Pending',
  `taken_at` datetime DEFAULT NULL,
  FOREIGN KEY (`reminder_id`) REFERENCES `reminders`(`reminder_id`) ON DELETE CASCADE,
  FOREIGN KEY (`user_id`) REFERENCES `users`(`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
```

</details>

---

## 🔒 Security Design

| Control | Implementation | Status |
| :--- | :--- | :---: |
| **Password Hashing** | `PBKDF2WithHmacSHA256`, `120,000` iterations, `16-byte` `SecureRandom` salt, `256-bit` key | ✅ Strong |
| **Storage Format** | `iterations$base64(salt)$base64(hash)` | ✅ Strong |
| **Timing-Attack Resistance** | `MessageDigest.isEqual(expectedHash, actualHash)` | ✅ Strong |
| **Memory Hygiene** | `Arrays.fill(pass, '\0')` & `PBEKeySpec.clearPassword()` in `finally` / after derivation | ✅ Good |
| **Legacy Account Migration** | Plaintext `password` upgraded to `password_hash` and nulled on first login | ✅ Implemented |
| **SQL Injection Defense** | Parameterized `PreparedStatement` for all user inputs; table whitelist in Admin views | ✅ Strong |
| **User Data Isolation** | Every query in user frames scopes rows with `WHERE ... user_id = ?` | ✅ Implemented |
| **CSV Formula / Quote Safety** | All fields wrapped in double quotes with `"` escaped to `""` (UTF-8) | ✅ Implemented |
| **Admin Credentials** | Hardcoded constants (`ADMIN_USERNAME` / `ADMIN_PASSWORD`) in `MediTrackAuth.java` | ⚠️ Demo Only |
| **DB Credentials & TLS** | Default XAMPP `root` / empty password, `useSSL=false` | ⚠️ Local Dev Only |

> **Academic Project Disclaimer:** Hardcoded admin credentials and default local XAMPP MySQL settings (`root` with empty password, `useSSL=false`) are intentional simplifications for educational demonstration and **must not** be used in production deployments. Similarly, MediTrack is a learning project and not a certified medical device.

---

## 🔑 Default Demo Credentials

### Administrator Login (`Admin Login` Tab)

| Field | Value | Defined In |
| :--- | :--- | :--- |
| **Username** | `admin` | `src/MediTrackAuth.java` (`ADMIN_USERNAME`) |
| **Password** | `admin123` | `src/MediTrackAuth.java` (`ADMIN_PASSWORD`) |

### Sample User Accounts (Seeded by `meditrack_db.sql`)

| ID | Full Name | Username | Password (Upgrades on Login) | Email |
| :---: | :--- | :--- | :--- | :--- |
| `1` | Rahul Sharma | `rahul` | `demo123` | `rahul@gmail.com` |
| `2` | Priya Patil | `priya` | `demo123` | `priya@gmail.com` |

> New accounts created via the **Register** tab require a password of **at least 8 characters** and are stored directly as PBKDF2 hashes.

---

## ⏱ Background Reminder Engine

Inside [`ReminderFrame.java`](src/ReminderFrame.java), a single-thread scheduler checks for due reminders automatically while the window is open:

| Parameter | Value | Purpose |
| :--- | :--- | :--- |
| Executor | `Executors.newSingleThreadScheduledExecutor()` | Dedicated background polling thread |
| Initial Delay | `5 seconds` | Lets UI render before the first DB poll |
| Poll Interval | `30 seconds` | Balances responsiveness with minimal DB load |
| Match Condition | `active=1 AND reminder_date=CURDATE() AND reminder_time<=CURTIME()` | Triggers due/overdue reminders for today |
| Duplicate Guard | `UPDATE reminders SET active=0 WHERE ... AND active=1` | Ensures each reminder fires exactly once |
| Dose Log Side-Effect | `INSERT INTO dose_logs (reminder_id, user_id, status) VALUES (?, ?, 'Pending')` | Creates actionable record for `ReportFrame` |
| UI Thread Safety | `SwingUtilities.invokeLater(...)` | Displays `JOptionPane` safely on the EDT |
| Shutdown Hook | `scheduler.shutdownNow()` on `windowClosed` | Prevents lingering background threads |

---

## 📂 Project Structure

```text
MediTrack/
├── .gitignore                          # Blocks bytecode, unused Oracle JARs, IDE & OS junk
├── README.md                           # Visual project documentation
├── meditrack_db.sql                    # MySQL/MariaDB schema + 2 sample users
├── lib/
│   └── mysql-connector-j-8.0.32.jar    # ✅ Tracked: required MySQL JDBC driver (2.37 MB)
│   # ├── JDBC/                         # 🚫 Ignored: unused Oracle JDBC & Javadocs (23.09 MB)
│   # └── .vscode/                      # 🚫 Ignored: local editor settings
└── src/
    ├── MediTrackAuth.java              # Entry point (Login / Register / Admin tabs)
    ├── MediTrackDashboard.java         # User home dashboard
    ├── MedicineFrame.java              # Medicine CRUD module
    ├── ReminderFrame.java              # Reminder CRUD + 30s background scheduler
    ├── HealthRecordFrame.java          # Personal health vitals CRUD module
    ├── ReportFrame.java                # Dose history, status updates & CSV export
    ├── AdminDashboard.java             # System KPI counts & admin navigation
    ├── AdminDataFrame.java             # Dynamic table viewer & user deletion
    ├── DBConnection.java               # Centralized JDBC connection helper
    └── database/
        └── MediTrackConnectionTest.java # Standalone MySQL connectivity diagnostic CLI
```

### What `.gitignore` Blocks

| Category | Patterns Ignored | Why |
| :--- | :--- | :--- |
| **Unused Oracle JDBC** | `lib/JDBC/` | Saves `23.09 MB` (`20` Oracle driver/Javadoc files never used by MySQL app) |
| **Stray JARs** | `*.jar` (with `!lib/mysql-connector-j-8.0.32.jar`) | Keeps only the exact required MySQL driver |
| **Compiled Bytecode & Builds** | `*.class`, `bin/`, `out/`, `build/`, `target/`, `dist/` | Prevents committing build artifacts |
| **IDE & Editor Files** | `.vscode/`, `lib/.vscode/`, `.idea/`, `*.iml`, `.classpath`, `.project`, `.settings/` | Keeps personal editor setups out of Git |
| **OS Metadata** | `Thumbs.db`, `Desktop.ini`, `.DS_Store`, `._*`, `$RECYCLE.BIN/` | Removes Windows/macOS clutter |
| **Archives, Logs & Temp** | `*.zip`, `*.tar.gz`, `*.rar`, `*.log`, `*.tmp`, `*.bak`, `hs_err_pid*` | Prevents bloated or crash-dump commits |
| **Secrets & Reports** | `.env`, `.env.*`, `*.local`, `*.csv`, `MediTrack_Dose_Report*.csv` | Avoids leaking credentials or exported personal health logs |

---

## 🚀 Getting Started

### Prerequisites

- **JDK 21** (or compatible JDK 11+)
- **MySQL / MariaDB** (e.g., [XAMPP](https://www.apachefriends.org/))
- **VS Code** with *Extension Pack for Java* (optional — CLI commands below work anywhere)

### 1. Clone the Repository

```bash
git clone https://github.com/thakurdeepali4/MediTrack.git
cd MediTrack
```

### 2. Start MySQL & Import the Schema

**Option A — phpMyAdmin (XAMPP):**
1. Start **MySQL** (and **Apache** for phpMyAdmin) in the XAMPP Control Panel.
2. Open `http://localhost/phpmyadmin`.
3. Create a database named `meditrack_db`.
4. Open the **Import** tab, select `meditrack_db.sql`, and click **Go**.

**Option B — MySQL CLI:**
```bash
mysql -u root -e "CREATE DATABASE IF NOT EXISTS meditrack_db;"
mysql -u root meditrack_db < meditrack_db.sql
```

### 3. Verify Database Connectivity (Optional)

Before launching the GUI, test the MySQL connection with `MediTrackConnectionTest`:

**Windows (PowerShell):**
```powershell
javac -cp "lib/mysql-connector-j-8.0.32.jar" -d bin src\database\MediTrackConnectionTest.java
java -cp "bin;lib/mysql-connector-j-8.0.32.jar" MediTrackConnectionTest
```

**macOS / Linux (Bash):**
```bash
javac -cp "lib/mysql-connector-j-8.0.32.jar" -d bin src/database/MediTrackConnectionTest.java
java -cp "bin:lib/mysql-connector-j-8.0.32.jar" MediTrackConnectionTest
```

Expected output includes: `MySQL Driver Loaded!`, `XAMPP MySQL Connected!`, and `MEDTRACK IS READY!`.

### 4. Compile & Run MediTrack

**Windows (PowerShell):**
```powershell
javac -cp "lib/mysql-connector-j-8.0.32.jar" -d bin src\*.java
java -cp "bin;lib/mysql-connector-j-8.0.32.jar" MediTrackAuth
```

**macOS / Linux (Bash):**
```bash
javac -cp "lib/mysql-connector-j-8.0.32.jar" -d bin src/*.java
java -cp "bin:lib/mysql-connector-j-8.0.32.jar" MediTrackAuth
```

> **Using VS Code:** Open the `MediTrack` folder, ensure `lib/mysql-connector-j-8.0.32.jar` appears under *Referenced Libraries*, open `src/MediTrackAuth.java`, and click **Run**.

### 5. Customizing Database Settings

The default connection settings target a stock XAMPP MySQL server:

```java
URL      = "jdbc:mysql://localhost:3306/meditrack_db?useSSL=false&serverTimezone=UTC";
USER     = "root";
PASSWORD = "";
```

Update these constants in **both** [`src/DBConnection.java`](src/DBConnection.java) and [`src/MediTrackAuth.java`](src/MediTrackAuth.java) (and optionally [`src/database/MediTrackConnectionTest.java`](src/database/MediTrackConnectionTest.java)) if your MySQL host, port, username, or password differs.

---

## 🔧 Troubleshooting

<details>
<summary><b>ClassNotFoundException: com.mysql.cj.jdbc.Driver</b></summary>

Ensure `lib/mysql-connector-j-8.0.32.jar` is included on the runtime classpath (`;` separator on Windows, `:` on macOS/Linux) or added under VS Code's *Referenced Libraries*.
</details>

<details>
<summary><b>Communications link failure / Connection refused</b></summary>

Confirm MySQL is running in XAMPP on port `3306`, firewall rules aren't blocking localhost, and your username/password match `DBConnection.java` and `MediTrackAuth.java`.
</details>

<details>
<summary><b>Unknown column 'password_hash' in 'field list'</b></summary>

If you imported an older `users` table without overwriting it, run once:
```sql
ALTER TABLE users ADD COLUMN password_hash VARCHAR(255) DEFAULT NULL;
ALTER TABLE users MODIFY password VARCHAR(255) DEFAULT NULL;
```
</details>

<details>
<summary><b>Reminders don't trigger at my local time</b></summary>

`ReminderFrame` compares scheduled reminders against MySQL's `CURDATE()` and `CURTIME()`. Check that your MySQL server clock matches your local timezone (or adjust `serverTimezone` in the JDBC URL). Also remember that the reminder polling thread runs **only while the Reminders window is open**.
</details>

---

## 🗺 Roadmap & Known Trade-Offs

| Area | Planned Improvement | Priority |
| :--- | :--- | :---: |
| **Configuration** | Unify `MediTrackAuth` to reuse `DBConnection.getConnection()` and load DB credentials from environment/properties file | High |
| **Admin Auth** | Move admin accounts into the database with role-based access control (`RBAC`) and PBKDF2 hashing | High |
| **Notifications** | Move background reminder polling to `MediTrackDashboard` / system tray so alerts fire without keeping `ReminderFrame` open | Medium |
| **Recurring Schedules** | Add daily/weekly recurring reminder generation instead of single-date triggers | Medium |
| **Analytics & Charts** | Embed JFreeChart adherence percentage graphs & vitals trend lines inside `ReportFrame` | Medium |
| **UX & Validation** | Add date/time pickers, search/filter bars, pagination, and input validation tooltips | Low |
| **Security & Export** | Add CSV formula-injection prefixing (`=`, `+`, `-`, `@`) and PDF export option | Low |

---

## 👤 Author

Developed by **[thakurdeepali4](https://github.com/thakurdeepali4)** as a **Core Java (CJ) Mini-Project**.

<div align="center">
  <sub>If you find MediTrack helpful, consider giving the repository a ⭐ on GitHub!</sub>
</div>
