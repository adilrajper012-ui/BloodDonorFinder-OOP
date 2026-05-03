package blooddonor.model;

/**
 * Person — Abstract base class shared by Donor and Admin.
 *
 * OOP Concepts Demonstrated:
 *   - Abstract class (cannot be instantiated directly)
 *   - Encapsulation (private fields, public getters/setters)
 *   - Inheritance (Donor and Admin extend this)
 *   - Abstract method (getRole) overridden by subclasses
 */
public abstract class Person implements Displayable {

    // ── Encapsulated fields ───────────────────────────────────────
    private int    id;
    private String fullName;
    private String phone;
    private String email;

    // ── Constructor ───────────────────────────────────────────────
    public Person(String fullName, String phone, String email) {
        this.fullName = fullName;
        this.phone    = phone;
        this.email    = email;
    }

    public Person() {}

    // ── Abstract method — subclasses must define their role ───────
    public abstract String getRole();

    // ── Getters & Setters (Encapsulation) ─────────────────────────
    public int    getId()              { return id; }
    public void   setId(int id)        { this.id = id; }

    public String getFullName()              { return fullName; }
    public void   setFullName(String name)   { this.fullName = name; }

    public String getPhone()                 { return phone; }
    public void   setPhone(String phone)     { this.phone = phone; }

    public String getEmail()                 { return email; }
    public void   setEmail(String email)     { this.email = email; }

    // ── toString ──────────────────────────────────────────────────
    @Override
    public String toString() {
        return String.format("[%s] ID=%d | %s | Phone: %s",
                getRole(), id, fullName, phone);
    }
}
