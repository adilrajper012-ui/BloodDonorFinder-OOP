package blooddonor;

import blooddonor.db.DBConnection;
import blooddonor.exception.AuthenticationException;
import blooddonor.exception.BloodDonorException;
import blooddonor.model.Admin;
import blooddonor.service.AdminService;
import blooddonor.ui.AdminMenu;
import blooddonor.ui.UserMenu;
import blooddonor.util.ConsoleUtil;


/**
 * Main — Application entry point for Blood Donor Finder System.
 *
 * ─────────────────────────────────────────────────────────────────
 *  HOW TO RUN:
 *  1. Run database/schema.sql in MySQL Workbench.
 *  2. Set your MySQL password in DBConnection.java (PASSWORD field).
 *  3. Add mysql-connector-j-8.x.jar to your classpath.
 *  4. Compile: javac -cp ".;mysql-connector-j.jar" -d out
 *                    src/blooddonor/**‌/*.java
 *  5. Run:     java  -cp "out;mysql-connector-j.jar" blooddonor.Main
 *
 *  Default admin login: username=admin  password=admin123
 * ─────────────────────────────────────────────────────────────────
 *
 *  OOP Concepts Demonstrated (all in one project):
 *    ✔ Abstract class       — Person (model/Person.java)
 *    ✔ Inheritance          — Donor extends Person, Admin extends Person
 *    ✔ Interface            — Displayable (model/Displayable.java)
 *    ✔ Polymorphism         — Displayable used for Donor/Request/History
 *    ✔ Encapsulation        — Private fields + getters/setters in all models
 *    ✔ Exception Hierarchy  — BloodDonorException → Invalid/Auth/Database
 *    ✔ Singleton Pattern    — DBConnection
 *    ✔ Collections          — List<Donor>, List<BloodRequest>, etc.
 *    ✔ JDBC                 — PreparedStatement, ResultSet, JOIN, GROUP BY
 */
public class Main {

    private static final int MAX_ADMIN_ATTEMPTS = 5;

    public static void main(String[] args) {
        printBanner();

        // ── Establish DB connection ──────────────────────────────
        try {
            DBConnection.getInstance();   // throws DatabaseException if unreachable
        } catch (BloodDonorException e) {
            ConsoleUtil.error("Cannot connect to database.");
            ConsoleUtil.error(e.getMessage());
            ConsoleUtil.error("Check DBConnection.java: HOST, PORT, USER, PASSWORD.");
            System.exit(1);
        }

        // ── Main application loop ────────────────────────────────
        boolean running = true;
        while (running) {
            ConsoleUtil.header("Blood Donor Finder System");
            System.out.println("    1. Admin Login");
            System.out.println("    2. User / Donor Access");
            System.out.println("    0. Exit");
            ConsoleUtil.divider();

            int choice = ConsoleUtil.readIntRange("Select option", 0, 2);

            switch (choice) {
                case 1 -> adminLogin();
                case 2 -> new UserMenu().show();
                case 0 -> running = false;
            }
        }

        // ── Graceful shutdown ────────────────────────────────────
        DBConnection.close();
        ConsoleUtil.blank();
        System.out.println("  Thank you for using Blood Donor Finder System.");
        System.out.println("  🩸  Saving Lives Through Technology");
        ConsoleUtil.blank();
    }

    // ── Admin Login Flow ──────────────────────────────────────────

    private static void adminLogin() {
        ConsoleUtil.subHeader("Admin Login");
        AdminService adminService = new AdminService();
        int attempts = 0;

        while (attempts < MAX_ADMIN_ATTEMPTS) {
            String username = ConsoleUtil.readRequired("Username");
            System.out.print("  » Password: ");
            String password = ConsoleUtil.SCANNER.nextLine().trim();

            try {
                Admin admin = adminService.login(username, password);
                ConsoleUtil.success("Welcome, " + admin.getFullName() + "!");
                new AdminMenu(admin).show();
                return;   // exit login loop after successful session

            } catch (AuthenticationException e) {
                attempts++;
                int remaining = MAX_ADMIN_ATTEMPTS - attempts;
                ConsoleUtil.error(e.getMessage());
                if (remaining > 0) {
                    ConsoleUtil.warn("Attempts remaining: " + remaining);
                } else {
                    ConsoleUtil.error("Too many failed attempts. Returning to main menu.");
                }

            } catch (BloodDonorException e) {
                ConsoleUtil.error("Database error during login: " + e.getMessage());
                return;
            }
        }
    }

    // ── ASCII Banner ─────────────────────────────────────────────

    private static void printBanner() {
        System.out.println();
        System.out.println("  ╔═══════════════════════════════════════════════════════════╗");
        System.out.println("  ║         🩸  BLOOD DONOR FINDER SYSTEM  🩸                ║");
        System.out.println("  ║                                                           ║");
        System.out.println("  ║   OOP Course Project  |  Java + MySQL + JDBC             ║");
        System.out.println("  ║   2nd Semester  |  Spring 2026                           ║");
        System.out.println("  ╚═══════════════════════════════════════════════════════════╝");
        System.out.println();
    }
}
