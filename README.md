# 🩸 Blood Donor Finder System

> A console-based Java application connecting blood donors with patients in need.  
> Built with pure OOP principles, MySQL database, and JDBC connectivity.

---

## 👥 Group Members

| Full Name | CMS / Student ID | Section |
|-----------|-----------------|---------|
| Adil Ali  | 023-25-0200     | B       |
|           |                 |         |
|           |                 |         |
|           |                 |         |

> *(Add all group members above — names must match eLearning and video)*

---

## 🎥 Demo Video

**YouTube Link:** https://youtu.be/U_pMykWThsU?si=Xws6799SCUJjhAWp

---

## 📌 GitHub Repository

**GitHub URL:** https://github.com/adilrajper012-ui/BloodDonorFinder-OOP

---

## 💡 Project Purpose

Blood donation saves lives, but finding a compatible donor quickly is difficult in Pakistan. This system solves that by maintaining a searchable database of donors, tracking donation history, and managing blood requests — all through a console interface backed by MySQL.

**Users:** Blood-seeking patients, hospital staff, and system administrators.

---

## 🗂️ Project Structure

```
BloodDonorFinder/
├── database/
│   └── schema.sql              ← MySQL tables, sample data, stored procedure
├── src/
│   └── blooddonor/
│       ├── Main.java           ← Entry point
│       ├── db/
│       │   └── DBConnection.java       ← JDBC Singleton
│       ├── model/
│       │   ├── Displayable.java        ← Interface (OOP)
│       │   ├── Person.java             ← Abstract class (OOP)
│       │   ├── Donor.java              ← extends Person, implements Displayable
│       │   ├── Admin.java              ← extends Person, implements Displayable
│       │   ├── DonationHistory.java    ← implements Displayable
│       │   └── BloodRequest.java       ← implements Displayable
│       ├── service/
│       │   ├── DonorService.java       ← All donor SQL (JDBC)
│       │   ├── DonationService.java    ← Donation SQL (JDBC)
│       │   ├── BloodRequestService.java← Request SQL (JDBC)
│       │   └── AdminService.java       ← Auth + admin SQL (JDBC)
│       ├── ui/
│       │   ├── UserMenu.java           ← Public console menu
│       │   └── AdminMenu.java          ← Admin console menu
│       ├── exception
│       │   ├── InvalidDonorException.java  ← Validation errors
│       │   ├── AuthenticationException.java← Login failures
│       │   └── DatabaseException.java      ← JDBC errors
│       └── util/
│           ├── ConsoleUtil.java        ← I/O helpers
│           └── PasswordUtil.java       ← SHA-256 hashing
└── README.md
```

---

## 🏗️ OOP Concepts Applied

| Concept | Where |
|---------|-------|
| **Abstract Class** | `Person.java` — shared base for Donor and Admin |
| **Inheritance** | `Donor extends Person`, `Admin extends Person` |
| **Interface** | `Displayable` — implemented by all model classes |
| **Polymorphism** | `for (Displayable d : list) d.displayRow()` — works for Donor, BloodRequest, DonationHistory uniformly |
| **Encapsulation** | All model fields `private`; accessed via getters/setters only |
| **Custom Exceptions** | `BloodDonorException` hierarchy: `InvalidDonorException`, `AuthenticationException`, `DatabaseException` |
| **Singleton Pattern** | `DBConnection.getInstance()` — one shared DB connection |
| **Collections** | `List<Donor>`, `List<BloodRequest>`, `List<DonationHistory>` |
| **Exception Handling** | try-catch at every service and UI layer |

---

## 🗄️ Database Tables

| Table | Description |
|-------|-------------|
| `donors` | Registered blood donors |
| `donation_history` | Records of completed donations (FK → donors) |
| `blood_requests` | Blood requests from patients/hospitals |
| `admin` | Admin accounts with SHA-256 hashed passwords |

### Key SQL Queries Used

```sql
-- Search: JOIN + GROUP BY + HAVING + DATE_SUB (3-month cooldown)
SELECT d.* FROM donors d
LEFT JOIN donation_history dh ON d.donor_id = dh.donor_id
WHERE d.blood_group = ? AND LOWER(d.city) = LOWER(?)
  AND d.is_available = TRUE AND d.is_suspended = FALSE
GROUP BY d.donor_id
HAVING MAX(dh.donation_date) IS NULL
    OR MAX(dh.donation_date) < DATE_SUB(CURDATE(), INTERVAL 3 MONTH);

-- Statistics: COUNT + GROUP BY
SELECT blood_group, COUNT(*) AS cnt FROM donors
WHERE is_suspended = FALSE GROUP BY blood_group;

-- Pending requests sorted by urgency: FIELD() ordering
SELECT * FROM blood_requests WHERE is_fulfilled = FALSE
ORDER BY FIELD(urgency_level,'Critical','High','Medium','Low');
```

---

## ⚙️ How to Run

### Prerequisites
- **JDK 17** or higher
- **MySQL 8+** running locally
- **mysql-connector-j** JAR (download from [MySQL Downloads](https://dev.mysql.com/downloads/connector/j/))

### Step 1 — Set Up Database
Open MySQL Workbench or CLI and run:
```bash
mysql -u root -p < database/schema.sql
```
Or paste the contents of `database/schema.sql` into MySQL Workbench and execute.

### Step 2 — Configure DB Connection
Edit `src/blooddonor/db/DBConnection.java`:
```java
private static final String USER     = "root";
private static final String PASSWORD = "your_mysql_password";   // ← change this
```

### Step 3 — Compile
From the project root, with the connector JAR in the same folder:
```bash
# Windows
javac -cp ".;mysql-connector-j-8.x.x.jar" -d out -sourcepath src src/blooddonor/Main.java

# Mac / Linux
javac -cp ".:mysql-connector-j-8.x.x.jar" -d out -sourcepath src src/blooddonor/Main.java
```

### Step 4 — Run
```bash
# Windows
java -cp "out;mysql-connector-j-8.x.x.jar" blooddonor.Main

# Mac / Linux
java -cp "out:mysql-connector-j-8.x.x.jar" blooddonor.Main
```

---

## 🔐 Default Login Credentials

| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `admin123` |
| User / Guest | — | Select option 2 at main menu |

---

## 📋 Features

**User / Guest Access:**
- Search donors by blood group + city
- Register as a new donor
- Submit a blood request (with urgency level)
- View donation history for any donor ID
- View all pending blood requests

**Admin Access (all of the above plus):**
- View, update, suspend, unsuspend, delete donors
- Mark blood requests as fulfilled / delete them
- View all donation records
- Add donation records manually
- System statistics with blood-group bar chart
- Change admin password (SHA-256 hashed)

---

*Blood Donor Finder System — OOP Project, Spring 2026*
