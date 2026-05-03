package blooddonor.model;

import java.time.LocalDateTime;

public class BloodRequest implements Displayable {

    private int           requestId;
    private String        requesterName;
    private String        bloodGroupNeeded;
    private String        city;
    private String        contactNo;
    private String        urgencyLevel;
    private LocalDateTime requestDate;
    private boolean       isFulfilled;

    public BloodRequest() {}

    public BloodRequest(String requesterName, String bloodGroupNeeded,
      String city, String contactNo, String urgencyLevel) {
        this.requesterName    = requesterName;
        this.bloodGroupNeeded = bloodGroupNeeded;
        this.city             = city;
        this.contactNo        = contactNo;
        this.urgencyLevel     = urgencyLevel;
        this.isFulfilled      = false;
    }

    @Override
    public void displayRow() {
        System.out.printf("  %-4d %-20s %-6s %-14s %-15s %-10s %s%n",
            requestId, requesterName, bloodGroupNeeded, city,
            contactNo, urgencyLevel,
            isFulfilled ? "[FULFILLED]" : "[PENDING]");
    }

    @Override
    public void displayFull() {
        System.out.println("  ┌──────────────────────────────────────────┐");
        System.out.printf ("  │  Request ID   : %-26d│%n", requestId);
        System.out.printf ("  │  Requester    : %-26s│%n", requesterName);
        System.out.printf ("  │  Blood Group  : %-26s│%n", bloodGroupNeeded);
        System.out.printf ("  │  City         : %-26s│%n", city);
        System.out.printf ("  │  Contact      : %-26s│%n", contactNo);
        System.out.printf ("  │  Urgency      : %-26s│%n", urgencyLevel);
        System.out.printf ("  │  Date         : %-26s│%n",
            requestDate != null ? requestDate.toLocalDate() : "—");
        System.out.printf ("  │  Status       : %-26s│%n",
            isFulfilled ? "FULFILLED" : "PENDING");
        System.out.println("  └──────────────────────────────────────────┘");
    }

    public int           getRequestId()                    { return requestId; }
    public void          setRequestId(int id)              { this.requestId = id; }

    public String        getRequesterName()                { return requesterName; }
    public void          setRequesterName(String n)        { this.requesterName = n; }

    public String        getBloodGroupNeeded()             { return bloodGroupNeeded; }
    public void          setBloodGroupNeeded(String bg)    { this.bloodGroupNeeded = bg; }

    public String        getCity()                         { return city; }
    public void          setCity(String c)                 { this.city = c; }

    public String        getContactNo()                    { return contactNo; }
    public void          setContactNo(String c)            { this.contactNo = c; }

    public String        getUrgencyLevel()                 { return urgencyLevel; }
    public void          setUrgencyLevel(String u)         { this.urgencyLevel = u; }

    public LocalDateTime getRequestDate()                  { return requestDate; }
    public void          setRequestDate(LocalDateTime d)   { this.requestDate = d; }

    public boolean       isFulfilled()                     { return isFulfilled; }
    public void          setFulfilled(boolean f)           { this.isFulfilled = f; }
}
