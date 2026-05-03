package blooddonor.model;

import java.time.LocalDateTime;

/**
 * Admin — Represents a system administrator.
 *
 * OOP Concepts:
 *   - Inheritance: extends Person
 *   - Encapsulation: passwordHash kept private, never exposed
 *   - Polymorphism: overrides getRole(), displayRow(), displayFull()
 *
 * Maps to the `admin` MySQL table.
 */
public class Admin extends Person {

    private String        username;
    private String        passwordHash;   // SHA-256 hex — never exposed as plain text
    private LocalDateTime createdAt;

    // ── Constructors ──────────────────────────────────────────────
    public Admin() { super(); }

    public Admin(String username, String passwordHash, String fullName) {
        super(fullName, null, null);
        this.username     = username;
        this.passwordHash = passwordHash;
    }

    // ── Abstract method implementation ────────────────────────────
    @Override
    public String getRole() { return "ADMIN"; }

    // ── Displayable ───────────────────────────────────────────────
    @Override
    public void displayRow() {
        System.out.printf("  %-4d %-20s %-22s%n",
            getId(), username, getFullName());
    }

    @Override
    public void displayFull() {
        System.out.println("  ┌──────────────────────────────────────┐");
        System.out.printf ("  │  Admin ID : %-26d│%n", getId());
        System.out.printf ("  │  Username : %-26s│%n", username);
        System.out.printf ("  │  Name     : %-26s│%n", getFullName());
        System.out.printf ("  │  Created  : %-26s│%n",
            createdAt != null ? createdAt.toLocalDate() : "—");
        System.out.println("  └──────────────────────────────────────┘");
    }

    // ── Getters & Setters ─────────────────────────────────────────
    public String        getUsername()                 { return username; }
    public void          setUsername(String u)         { this.username = u; }

    public String        getPasswordHash()             { return passwordHash; }
    public void          setPasswordHash(String h)     { this.passwordHash = h; }

    public LocalDateTime getCreatedAt()                { return createdAt; }
    public void          setCreatedAt(LocalDateTime d) { this.createdAt = d; }
}
