# MediTrack – Medicine & Health Reminder System

MediTrack is a Java desktop application designed to help users manage their medicines, schedule reminders, maintain personal health records, and track their medicine doses. It is built using **Java Swing** for the graphical user interface and **MySQL** for data storage, with **JDBC** connecting the application to the database.

The project supports two types of access:
- **User:** registers or logs in to manage their own medicine information, reminders, health records, and dose history.
- **Admin:** logs in using a hardcoded administrator account to view system-wide information and manage registered users.

## Features

### User features
- Register a new account and log in using a username or email.
- Add, view, update, and delete personal medicine records.
- Create and delete medicine reminders.
- Receive an in-application notification when a scheduled reminder is due while the reminder window is running.
- Add, view, update, and delete personal health records, including weight, blood pressure, temperature, date, and notes.
- View dose history and mark doses as **Taken** or **Missed**.
- Export dose history to a CSV file.

### Admin features
- Log in through the separate Admin Login tab.
- View dashboard counts for registered users, medicines, reminders, and health records.
- View all registered users and delete a selected user.
- View all users' medicine records, reminders, health records, and dose history.
- Refresh the displayed records and log out to return to the login screen.

> Admin access is intentionally implemented with fixed credentials in the Java source code for this academic project. This is a simple demonstration approach, not a recommended authentication method for a production application.

## Technology stack

- **Language:** Java (developed for a Java 21 environment)
- **GUI:** Java Swing
- **Database:** MySQL / MariaDB (XAMPP can be used to run the database locally)
- **Database connectivity:** JDBC
- **JDBC driver:** MySQL Connector/J (`mysql-connector-j-8.0.32.jar`)
- **IDE:** Visual Studio Code

## Project structure

```text
MediTrack/
├── src/
│   ├── database/
│   │   └── MediTrackConnectionTest.java
│   ├── AdminDashboard.java
│   ├── AdminDataFrame.java
│   ├── DBConnection.java
│   ├── HealthRecordFrame.java
│   ├── MediTrackAuth.java
│   ├── MediTrackDashboard.java
│   ├── MedicineFrame.java
│   ├── ReminderFrame.java
│   └── ReportFrame.java
├── lib/
│   └── mysql-connector-j-8.0.32.jar
└── meditrack_db.sql
```

## Setup and installation

### 1. Install the requirements

Make sure the following are installed:
- JDK 21 (or a compatible JDK)
- Visual Studio Code with the Java extensions
- XAMPP or another local MySQL/MariaDB server

### 2. Start MySQL

1. Open the XAMPP Control Panel.
2. Start **MySQL**. Apache is only needed if you want to use phpMyAdmin through the XAMPP interface.
3. Open phpMyAdmin, usually at `http://localhost/phpmyadmin`.

### 3. Create the database

1. In phpMyAdmin, open the **Import** tab.
2. Select the `meditrack_db.sql` file from this project.
3. Import the file. It creates the `meditrack_db` database tables and includes two sample user accounts.

If you already have a `meditrack_db` database and do not want to replace it with the supplied database dump, check that the `users` table contains the `password_hash` column. If it does not, run the following SQL once:

```sql
ALTER TABLE users ADD COLUMN password_hash VARCHAR(255) DEFAULT NULL;
ALTER TABLE users MODIFY password VARCHAR(255) DEFAULT NULL;
```

Do not import the supplied SQL dump over an existing database containing data you need to keep without first making a backup.

### 4. Check the database connection settings

The connection settings are currently configured for a default local XAMPP MySQL installation:

```java
URL = "jdbc:mysql://localhost:3306/meditrack_db?useSSL=false&serverTimezone=UTC";
USER = "root";
PASSWORD = "";
```

These settings appear in `DBConnection.java` and the authentication connection code in `MediTrackAuth.java`. If your MySQL username, password, port, or database name is different, update the settings in the relevant files so they match your local database configuration.

### 5. Add the JDBC driver in VS Code

1. Open the extracted `MediTrack` folder in VS Code.
2. Make sure `lib/mysql-connector-j-8.0.32.jar` is present.
3. If VS Code does not detect it automatically, add this JAR to the project's Java referenced libraries / classpath.
4. Confirm that the project can resolve `com.mysql.cj.jdbc.Driver`.

### 6. Run the application

1. Make sure MySQL is running and the database has been imported.
2. Open `src/MediTrackAuth.java`.
3. Run its `main` method using VS Code's **Run Java** option.
4. The MediTrack window opens with **User Login**, **Register**, and **Admin Login** tabs.

## Login details

### Admin account

| Field | Value |
|---|---|
| Username | `admin` |
| Password | `admin123` |

The admin credentials are hardcoded in `src/MediTrackAuth.java` in the `ADMIN_USERNAME` and `ADMIN_PASSWORD` constants. Change them in that file if required.

### Sample user accounts

The supplied SQL file inserts these sample accounts:

| Username | Password | Email |
|---|---|---|
| `rahul` | `demo123` | `rahul@gmail.com` |
| `priya` | `demo123` | `priya@gmail.com` |

You can also create a new account using the **Register** tab. New registrations require a password of at least 8 characters.

## Database tables

| Table | Purpose |
|---|---|
| `users` | Stores registered user details and password information. |
| `medicines` | Stores each user's medicine details. |
| `reminders` | Stores medicine reminder dates, times, and active status. |
| `health_records` | Stores personal health measurements and notes. |
| `dose_logs` | Stores dose status and the time a dose was marked as taken. |

The database uses foreign keys to connect records to users, medicines, and reminders. The supplied schema uses `ON DELETE CASCADE` for related records. Therefore, deleting a user from the Admin screen also deletes that user's associated medicines, reminders, health records, and dose logs. Review the confirmation message carefully before deleting a user.

## Important notes

- Each normal user can access their own records; the Admin screens display records across the system.
- The Admin account is not stored in the `users` database table. Its credentials are checked directly in Java code.
- User registration stores a password hash. The login code also supports older sample accounts in the supplied SQL file and upgrades their password storage after a successful login.
- The reminder notification check runs while the reminder window is open. Keep the application running for in-app reminder notifications.
- This project is intended for learning and academic demonstration. It is not a substitute for professional medical advice or a production-grade health-record system.

## Future improvements

Possible future enhancements include role-based admin accounts stored securely in the database, stronger access controls, password reset, search and filtering, improved reminder notifications, and additional reports.

## Author

Developed as a Core Java mini-project.
