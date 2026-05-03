package blooddonor.ui;

import blooddonor.exception.BloodDonorException;
import blooddonor.exception.InvalidDonorException;
import blooddonor.model.BloodRequest;
import blooddonor.model.Displayable;
import blooddonor.model.Donor;
import blooddonor.model.DonationHistory;
import blooddonor.service.BloodRequestService;
import blooddonor.service.DonationService;
import blooddonor.service.DonorService;
import blooddonor.util.ConsoleUtil;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * UserMenu — Console UI for public (non-admin) users.
 *
 * OOP Concepts:
 *   - Uses Displayable interface polymorphically to display
 *     Donor, BloodRequest, DonationHistory objects uniformly.
 *   - Service layer calls isolate DB logic from UI.
 *   - Exception handling with user-friendly messages.
 */
public class UserMenu {

    private final DonorService        donorService   = new DonorService();
    private final BloodRequestService  requestService = new BloodRequestService();
    private final DonationService     donationService = new DonationService();

    /** Starts the user menu loop. */
    public void show() {
        boolean running = true;
        while (running) {
            ConsoleUtil.header("Blood Donor Finder — User Menu");
            System.out.println("    1. Search for Blood Donors");
            System.out.println("    2. Register as a Donor");
            System.out.println("    3. Submit a Blood Request");
            System.out.println("    4. View My Donation History");
            System.out.println("    5. View All Pending Blood Requests");
            System.out.println("    0. Back to Main Menu");
            ConsoleUtil.divider();

            int choice = ConsoleUtil.readIntRange("Select option", 0, 5);
            switch (choice) {
                case 1 -> searchDonors();
                case 2 -> registerDonor();
                case 3 -> submitBloodRequest();
                case 4 -> viewDonationHistory();
                case 5 -> viewPendingRequests();
                case 0 -> running = false;
            }
        }
    }

    // ── 1. Search Donors ──────────────────────────────────────────

    private void searchDonors() {
        ConsoleUtil.subHeader("Search Blood Donors");
        ConsoleUtil.info("Blood groups: A+, A-, B+, B-, AB+, AB-, O+, O-");

        String bg   = ConsoleUtil.readRequired("Enter blood group needed");
        String city = ConsoleUtil.readRequired("Enter city");

        try {
            List<Donor> donors = donorService.searchDonors(bg.toUpperCase(), city);

            if (donors.isEmpty()) {
                ConsoleUtil.warn("No available donors found for " + bg + " in " + city + ".");
                ConsoleUtil.info("Try a nearby city or submit a Blood Request so admin can help.");
            } else {
                ConsoleUtil.blank();
                System.out.printf("  %-4s %-22s %-6s %-14s %-15s %-8s %s%n",
                    "ID", "Name", "Blood", "City", "Phone", "Gender", "Status");
                ConsoleUtil.divider();
                // Polymorphic display — each Donor implements Displayable.displayRow()
                for (Displayable d : donors) d.displayRow();
                ConsoleUtil.blank();
                ConsoleUtil.success(donors.size() + " donor(s) found. Contact them directly via phone.");
            }

        } catch (BloodDonorException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    // ── 2. Register Donor ─────────────────────────────────────────

    private void registerDonor() {
        ConsoleUtil.subHeader("Register as Blood Donor");

        try {
            String name   = ConsoleUtil.readRequired("Full name");
            String bgInfo = "Blood group (A+/A-/B+/B-/AB+/AB-/O+/O-)";
            String bg     = ConsoleUtil.readRequired(bgInfo).toUpperCase();
            String city   = ConsoleUtil.readRequired("City");
            String phone  = ConsoleUtil.readRequired("Phone number");
            String email  = ConsoleUtil.readOptional("Email");
            String gender = ConsoleUtil.readRequired("Gender (Male/Female/Other)");

            LocalDate dob;
            while (true) {
                String dobStr = ConsoleUtil.readRequired("Date of birth (YYYY-MM-DD)");
                try {
                    dob = LocalDate.parse(dobStr);
                    break;
                } catch (DateTimeParseException e) {
                    ConsoleUtil.warn("Invalid date format. Use YYYY-MM-DD (e.g. 1998-05-15).");
                }
            }

            Donor donor = new Donor(name, bg, city, phone,
                email.isEmpty() ? null : email, gender, dob);
            donor.setAvailable(true);

            int id = donorService.registerDonor(donor);
            if (id > 0) {
                ConsoleUtil.success("Registration successful! Your Donor ID: " + id);
                ConsoleUtil.info("You can now be found by patients searching for " + bg + " in " + city + ".");
            } else {
                ConsoleUtil.error("Registration failed. Please try again.");
            }

        } catch (InvalidDonorException e) {
            ConsoleUtil.error("Validation failed: " + e.getMessage());
        } catch (BloodDonorException e) {
            ConsoleUtil.error("Database error: " + e.getMessage());
        }
        ConsoleUtil.pause();
    }

    // ── 3. Submit Blood Request ───────────────────────────────────

    private void submitBloodRequest() {
        ConsoleUtil.subHeader("Submit Blood Request");

        String name    = ConsoleUtil.readRequired("Your name");
        String bg      = ConsoleUtil.readRequired("Blood group needed (A+/A-/B+/...)").toUpperCase();
        String city    = ConsoleUtil.readRequired("City");
        String contact = ConsoleUtil.readRequired("Contact number");

        System.out.println("  » Urgency level:");
        System.out.println("    1. Low  2. Medium  3. High  4. Critical");
        int urg = ConsoleUtil.readIntRange("Select urgency", 1, 4);
        String[] urgLevels = { "Low", "Medium", "High", "Critical" };
        String urgencyLevel = urgLevels[urg - 1];

        try {
            BloodRequest req = new BloodRequest(name, bg, city, contact, urgencyLevel);
            int id = requestService.submitRequest(req);
            if (id > 0) {
                ConsoleUtil.success("Blood request submitted! Request ID: " + id);
                ConsoleUtil.info("The admin will match you with a compatible donor. Stay reachable at: " + contact);
            } else {
                ConsoleUtil.error("Submission failed. Please try again.");
            }
        } catch (BloodDonorException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    // ── 4. View Donation History ──────────────────────────────────

    private void viewDonationHistory() {
        ConsoleUtil.subHeader("View Donation History by Donor ID");
        int donorId = ConsoleUtil.readInt("Enter Donor ID");

        try {
            // Verify donor exists
            Donor donor = donorService.getDonorById(donorId);
            if (donor == null) {
                ConsoleUtil.warn("No donor found with ID: " + donorId);
                ConsoleUtil.pause();
                return;
            }
            ConsoleUtil.blank();
            donor.displayFull();

            List<DonationHistory> history = donationService.getByDonorId(donorId);
            if (history.isEmpty()) {
                ConsoleUtil.info("No donation records found for this donor.");
            } else {
                ConsoleUtil.subHeader("Donation Records (" + history.size() + ")");
                System.out.printf("  %-4s %-6s %-22s %-12s %-20s %-14s %s%n",
                    "ID", "DonorID", "Donor Name", "Date", "Hospital", "City", "Units");
                ConsoleUtil.divider();
                for (Displayable d : history) d.displayRow();   // Polymorphism
            }
        } catch (BloodDonorException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    // ── 5. Pending Blood Requests ─────────────────────────────────

    private void viewPendingRequests() {
        ConsoleUtil.subHeader("Pending Blood Requests");
        try {
            List<BloodRequest> list = requestService.getPendingRequests();
            if (list.isEmpty()) {
                ConsoleUtil.info("No pending blood requests at the moment.");
            } else {
                System.out.printf("  %-4s %-20s %-6s %-14s %-15s %-10s %s%n",
                    "ID", "Requester", "Blood", "City", "Contact", "Urgency", "Status");
                ConsoleUtil.divider();
                for (Displayable r : list) r.displayRow();   // Polymorphism
                ConsoleUtil.blank();
                ConsoleUtil.info("If you can help, contact the requester directly.");
            }
        } catch (BloodDonorException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }
}
