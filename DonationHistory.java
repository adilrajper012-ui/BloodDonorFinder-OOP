package blooddonor.model;

import java.time.LocalDate;

/**
 * DonationHistory — Records a single blood donation event.
 *
 * OOP Concepts:
 *   - Encapsulation: all fields private
 *   - Implements Displayable (Interface / Polymorphism)
 *
 * Maps to the `donation_history` MySQL table.
 */
public class DonationHistory implements Displayable {

    private int       donationId;
    private int       donorId;
    private String    donorName;     // joined from donors table for display
    private LocalDate donationDate;
    private String    recipientName;
    private String    hospitalName;
    private String    city;
    private int       unitsDonated;

    // ── Constructors ──────────────────────────────────────────────
    public DonationHistory() {}

    public DonationHistory(int donorId, LocalDate donationDate,
                           String recipientName, String hospitalName,
                           String city, int unitsDonated) {
        this.donorId       = donorId;
        this.donationDate  = donationDate;
        this.recipientName = recipientName;
        this.hospitalName  = hospitalName;
        this.city          = city;
        this.unitsDonated  = unitsDonated;
    }

    // ── Displayable ───────────────────────────────────────────────
    @Override
    public void displayRow() {
        System.out.printf("  %-4d %-6d %-22s %-12s %-20s %-14s %d unit(s)%n",
            donationId, donorId,
            donorName != null ? donorName : "—",
            donationDate, hospitalName, city, unitsDonated);
    }

    @Override
    public void displayFull() {
        System.out.println("  ┌──────────────────────────────────────────┐");
        System.out.printf ("  │  Donation ID  : %-26d│%n", donationId);
        System.out.printf ("  │  Donor ID     : %-26d│%n", donorId);
        System.out.printf ("  │  Donor Name   : %-26s│%n", donorName != null ? donorName : "—");
        System.out.printf ("  │  Date         : %-26s│%n", donationDate);
        System.out.printf ("  │  Recipient    : %-26s│%n", recipientName != null ? recipientName : "—");
        System.out.printf ("  │  Hospital     : %-26s│%n", hospitalName != null ? hospitalName : "—");
        System.out.printf ("  │  City         : %-26s│%n", city != null ? city : "—");
        System.out.printf ("  │  Units        : %-26d│%n", unitsDonated);
        System.out.println("  └──────────────────────────────────────────┘");
    }

    // ── Getters & Setters ─────────────────────────────────────────
    public int       getDonationId()                   { return donationId; }
    public void      setDonationId(int id)             { this.donationId = id; }

    public int       getDonorId()                      { return donorId; }
    public void      setDonorId(int id)                { this.donorId = id; }

    public String    getDonorName()                    { return donorName; }
    public void      setDonorName(String n)            { this.donorName = n; }

    public LocalDate getDonationDate()                 { return donationDate; }
    public void      setDonationDate(LocalDate d)      { this.donationDate = d; }

    public String    getRecipientName()                { return recipientName; }
    public void      setRecipientName(String n)        { this.recipientName = n; }

    public String    getHospitalName()                 { return hospitalName; }
    public void      setHospitalName(String h)         { this.hospitalName = h; }

    public String    getCity()                         { return city; }
    public void      setCity(String c)                 { this.city = c; }

    public int       getUnitsDonated()                 { return unitsDonated; }
    public void      setUnitsDonated(int u)            { this.unitsDonated = u; }
}
