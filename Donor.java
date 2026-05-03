package blooddonor.model;

import blooddonor.exception.InvalidDonorException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

/**
 * Donor — Represents a registered blood donor.
 *
 * OOP Concepts:
 *   - Inheritance: extends Person
 *   - Encapsulation: all fields private with accessors
 *   - Polymorphism: overrides getRole(), displayRow(), displayFull()
 *   - Validation via custom exception
 *
 * Maps to the `donors` MySQL table.
 */
public class Donor extends Person {

    // ── Donor-specific encapsulated fields ───────────────────────
    private String        bloodGroup;
    private String        city;
    private String        gender;
    private LocalDate     dateOfBirth;
    private boolean       isAvailable;
    private boolean       isSuspended;
    private LocalDateTime registeredDate;

    private static final String[] VALID_BLOOD_GROUPS =
        { "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-" };

    // ── Constructors ──────────────────────────────────────────────
    public Donor() { super(); }

    public Donor(String fullName, String bloodGroup, String city,
                 String phone, String email, String gender, LocalDate dateOfBirth) {
        super(fullName, phone, email);
        this.bloodGroup  = bloodGroup;
        this.city        = city;
        this.gender      = gender;
        this.dateOfBirth = dateOfBirth;
        this.isAvailable = true;
        this.isSuspended = false;
    }

    // ── Abstract method implementation (Polymorphism) ─────────────
    @Override
    public String getRole() { return "DONOR"; }

    // ── Validation (Exception Handling) ───────────────────────────
    public void validate() throws InvalidDonorException {
        if (getFullName() == null || getFullName().isBlank())
            throw new InvalidDonorException("Full name is required.");
        if (getPhone() == null || getPhone().isBlank())
            throw new InvalidDonorException("Phone number is required.");
        if (city == null || city.isBlank())
            throw new InvalidDonorException("City is required.");
        if (dateOfBirth == null)
            throw new InvalidDonorException("Date of birth is required.");
        if (!isValidBloodGroup(bloodGroup))
            throw new InvalidDonorException("Invalid blood group: " + bloodGroup
                + ". Valid: A+, A-, B+, B-, AB+, AB-, O+, O-");
        int age = Period.between(dateOfBirth, LocalDate.now()).getYears();
        if (age < 18)
            throw new InvalidDonorException("Donor must be at least 18 years old. Age: " + age);
        if (age > 65)
            throw new InvalidDonorException("Donor must be 65 or younger. Age: " + age);
    }

    private boolean isValidBloodGroup(String bg) {
        if (bg == null) return false;
        for (String valid : VALID_BLOOD_GROUPS)
            if (valid.equalsIgnoreCase(bg)) return true;
        return false;
    }

    // ── Displayable implementation ────────────────────────────────
    @Override
    public void displayRow() {
        System.out.printf("  %-4d %-22s %-6s %-14s %-15s %-8s %s%n",
            getId(), getFullName(), bloodGroup, city,
            getPhone(), gender,
            isSuspended ? "[SUSPENDED]" : isAvailable ? "Available" : "Unavailable");
    }

    @Override
    public void displayFull() {
        System.out.println("  ┌─────────────────────────────────────────┐");
        System.out.printf ("  │  Donor ID    : %-26d│%n", getId());
        System.out.printf ("  │  Name        : %-26s│%n", getFullName());
        System.out.printf ("  │  Blood Group : %-26s│%n", bloodGroup);
        System.out.printf ("  │  City        : %-26s│%n", city);
        System.out.printf ("  │  Phone       : %-26s│%n", getPhone());
        System.out.printf ("  │  Email       : %-26s│%n", getEmail() != null ? getEmail() : "—");
        System.out.printf ("  │  Gender      : %-26s│%n", gender);
        System.out.printf ("  │  DOB         : %-26s│%n", dateOfBirth);
        System.out.printf ("  │  Status      : %-26s│%n",
            isSuspended ? "SUSPENDED" : isAvailable ? "Available" : "Unavailable");
        System.out.printf ("  │  Registered  : %-26s│%n",
            registeredDate != null ? registeredDate.toLocalDate() : "—");
        System.out.println("  └─────────────────────────────────────────┘");
    }

    // ── Getters & Setters ─────────────────────────────────────────
    public String        getBloodGroup()                  { return bloodGroup; }
    public void          setBloodGroup(String bg)         { this.bloodGroup = bg; }

    public String        getCity()                        { return city; }
    public void          setCity(String c)                { this.city = c; }

    public String        getGender()                      { return gender; }
    public void          setGender(String g)              { this.gender = g; }

    public LocalDate     getDateOfBirth()                 { return dateOfBirth; }
    public void          setDateOfBirth(LocalDate d)      { this.dateOfBirth = d; }

    public boolean       isAvailable()                    { return isAvailable; }
    public void          setAvailable(boolean a)          { this.isAvailable = a; }

    public boolean       isSuspended()                    { return isSuspended; }
    public void          setSuspended(boolean s)          { this.isSuspended = s; }

    public LocalDateTime getRegisteredDate()              { return registeredDate; }
    public void          setRegisteredDate(LocalDateTime d){ this.registeredDate = d; }
}
