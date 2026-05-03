package blooddonor.ui;

import blooddonor.exception.BloodDonorException;
import blooddonor.exception.InvalidDonorException;
import blooddonor.model.*;
import blooddonor.service.*;
import blooddonor.util.ConsoleUtil;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * AdminMenu — Console UI for authenticated administrators.
 *
 * OOP Concepts:
 *   - Composition: holds service objects (not extends)
 *   - Polymorphism: iterates Displayable list for any model type
 *   - Exception handling: catches and reports all custom exceptions
 *   - Collections: List<Donor>, List<BloodRequest>, List<DonationHistory>
 */
public class AdminMenu {

    private final Admin            admin;
    private final DonorService     donorService    = new DonorService();
    private final BloodRequestService reqService   = new BloodRequestService();
    private final DonationService  donationService = new DonationService();
    private final AdminService     adminService    = new AdminService();

    public AdminMenu(Admin admin) {
        this.admin = admin;
    }

    /** Starts the admin menu loop. */
    public void show() {
        boolean running = true;
        while (running) {
            ConsoleUtil.header("Admin Panel — Welcome, " + admin.getFullName());
            System.out.println("    ── Donor Management ──");
            System.out.println("    1.  View All Donors");
            System.out.println("    2.  View Donor Details");
            System.out.println("    3.  Update Donor Availability");
            System.out.println("    4.  Suspend / Unsuspend Donor");
            System.out.println("    5.  Update Donor Profile");
            System.out.println("    6.  Delete Donor");
            System.out.println("    ── Blood Requests ──");
            System.out.println("    7.  View All Blood Requests");
            System.out.println("    8.  Mark Request as Fulfilled");
            System.out.println("    9.  Delete Blood Request");
            System.out.println("    ── Donation Records ──");
            System.out.println("    10. View All Donation Records");
            System.out.println("    11. Add Donation Record");
            System.out.println("    ── Statistics & Account ──");
            System.out.println("    12. System Statistics");
            System.out.println("    13. Change Admin Password");
            System.out.println("    0.  Logout");
            ConsoleUtil.divider();

            int choice = ConsoleUtil.readIntRange("Select option", 0, 13);
            switch (choice) {
                case 1  -> viewAllDonors();
                case 2  -> viewDonorDetails();
                case 3  -> updateAvailability();
                case 4  -> suspendDonor();
                case 5  -> updateDonorProfile();
                case 6  -> deleteDonor();
                case 7  -> viewAllRequests();
                case 8  -> markFulfilled();
                case 9  -> deleteRequest();
                case 10 -> viewAllDonations();
                case 11 -> addDonationRecord();
                case 12 -> showStatistics();
                case 13 -> changePassword();
                case 0  -> running = false;
            }
        }
        ConsoleUtil.info("Logged out. Goodbye, " + admin.getFullName() + "!");
    }

    // ══════════════════════════════════════════════════════════════
    //  DONOR MANAGEMENT
    // ══════════════════════════════════════════════════════════════

    private void viewAllDonors() {
        ConsoleUtil.subHeader("All Registered Donors");
        try {
            List<Donor> donors = donorService.getAllDonors();
            if (donors.isEmpty()) {
                ConsoleUtil.info("No donors registered yet.");
            } else {
                System.out.printf("  %-4s %-22s %-6s %-14s %-15s %-8s %s%n",
                    "ID", "Name", "Blood", "City", "Phone", "Gender", "Status");
                ConsoleUtil.divider();
                // Polymorphic display via Displayable interface
                for (Displayable d : donors) d.displayRow();
                ConsoleUtil.blank();
                ConsoleUtil.info("Total donors: " + donors.size());
            }
        } catch (BloodDonorException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    private void viewDonorDetails() {
        ConsoleUtil.subHeader("View Donor Details");
        int id = ConsoleUtil.readInt("Enter Donor ID");
        try {
            Donor d = donorService.getDonorById(id);
            if (d == null) { ConsoleUtil.warn("Donor #" + id + " not found."); }
            else            { d.displayFull(); }
        } catch (BloodDonorException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    private void updateAvailability() {
        ConsoleUtil.subHeader("Update Donor Availability");
        int id = ConsoleUtil.readInt("Enter Donor ID");
        try {
            Donor d = donorService.getDonorById(id);
            if (d == null) { ConsoleUtil.warn("Donor not found."); ConsoleUtil.pause(); return; }
            ConsoleUtil.info("Current status: " + (d.isAvailable() ? "Available" : "Unavailable"));
            boolean avail = ConsoleUtil.confirm("Mark as Available?");
            boolean ok    = donorService.updateAvailability(id, avail);
            if (ok) ConsoleUtil.success("Availability updated to: " + (avail ? "Available" : "Unavailable"));
            else    ConsoleUtil.error("Update failed.");
        } catch (BloodDonorException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    private void suspendDonor() {
        ConsoleUtil.subHeader("Suspend / Unsuspend Donor");
        int id = ConsoleUtil.readInt("Enter Donor ID");
        try {
            Donor d = donorService.getDonorById(id);
            if (d == null) { ConsoleUtil.warn("Donor not found."); ConsoleUtil.pause(); return; }
            ConsoleUtil.info("Donor: " + d.getFullName() + " | Suspended: " + d.isSuspended());
            boolean suspend = ConsoleUtil.confirm("Suspend this donor? (No = Unsuspend)");
            boolean ok      = donorService.updateSuspension(id, suspend);
            if (ok) ConsoleUtil.success("Donor " + (suspend ? "suspended." : "unsuspended."));
            else    ConsoleUtil.error("Operation failed.");
        } catch (BloodDonorException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    private void updateDonorProfile() {
        ConsoleUtil.subHeader("Update Donor Profile");
        int id = ConsoleUtil.readInt("Enter Donor ID to update");
        try {
            Donor existing = donorService.getDonorById(id);
            if (existing == null) {
                ConsoleUtil.warn("Donor #" + id + " not found.");
                ConsoleUtil.pause();
                return;
            }
            ConsoleUtil.info("Leave blank to keep existing value.");
            existing.displayFull();

            String name = ConsoleUtil.readOptional("Full name [" + existing.getFullName() + "]");
            if (!name.isBlank()) existing.setFullName(name);

            String bg = ConsoleUtil.readOptional("Blood group [" + existing.getBloodGroup() + "]");
            if (!bg.isBlank()) existing.setBloodGroup(bg.toUpperCase());

            String city = ConsoleUtil.readOptional("City [" + existing.getCity() + "]");
            if (!city.isBlank()) existing.setCity(city);

            String phone = ConsoleUtil.readOptional("Phone [" + existing.getPhone() + "]");
            if (!phone.isBlank()) existing.setPhone(phone);

            String email = ConsoleUtil.readOptional("Email [" + existing.getEmail() + "]");
            if (!email.isBlank()) existing.setEmail(email);

            boolean ok = donorService.updateDonor(existing);
            if (ok) ConsoleUtil.success("Donor profile updated.");
            else    ConsoleUtil.error("Update failed.");

        } catch (InvalidDonorException e) {
            ConsoleUtil.error("Validation: " + e.getMessage());
        } catch (BloodDonorException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    private void deleteDonor() {
        ConsoleUtil.subHeader("Delete Donor");
        int id = ConsoleUtil.readInt("Enter Donor ID to delete");
        try {
            Donor d = donorService.getDonorById(id);
            if (d == null) { ConsoleUtil.warn("Donor not found."); ConsoleUtil.pause(); return; }
            ConsoleUtil.warn("This will permanently delete donor: " + d.getFullName()
                + " AND all their donation records (CASCADE).");
            if (ConsoleUtil.confirm("Are you sure?")) {
                boolean ok = donorService.deleteDonor(id);
                if (ok) ConsoleUtil.success("Donor #" + id + " deleted.");
                else    ConsoleUtil.error("Deletion failed.");
            } else {
                ConsoleUtil.info("Deletion cancelled.");
            }
        } catch (BloodDonorException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    // ══════════════════════════════════════════════════════════════
    //  BLOOD REQUESTS
    // ══════════════════════════════════════════════════════════════

    private void viewAllRequests() {
        ConsoleUtil.subHeader("All Blood Requests");
        try {
            List<BloodRequest> list = reqService.getAllRequests();
            if (list.isEmpty()) {
                ConsoleUtil.info("No blood requests submitted yet.");
            } else {
                System.out.printf("  %-4s %-20s %-6s %-14s %-15s %-10s %s%n",
                    "ID", "Requester", "Blood", "City", "Contact", "Urgency", "Status");
                ConsoleUtil.divider();
                for (Displayable r : list) r.displayRow();
                ConsoleUtil.blank();
                ConsoleUtil.info("Total: " + list.size());
            }
        } catch (BloodDonorException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    private void markFulfilled() {
        ConsoleUtil.subHeader("Mark Blood Request as Fulfilled");
        int id = ConsoleUtil.readInt("Enter Request ID");
        try {
            boolean ok = reqService.markFulfilled(id);
            if (ok) ConsoleUtil.success("Request #" + id + " marked as FULFILLED.");
            else    ConsoleUtil.warn("Request #" + id + " not found or already fulfilled.");
        } catch (BloodDonorException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    private void deleteRequest() {
        ConsoleUtil.subHeader("Delete Blood Request");
        int id = ConsoleUtil.readInt("Enter Request ID to delete");
        try {
            if (ConsoleUtil.confirm("Permanently delete Request #" + id + "?")) {
                boolean ok = reqService.deleteRequest(id);
                if (ok) ConsoleUtil.success("Request #" + id + " deleted.");
                else    ConsoleUtil.warn("Request #" + id + " not found.");
            }
        } catch (BloodDonorException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    // ══════════════════════════════════════════════════════════════
    //  DONATION RECORDS
    // ══════════════════════════════════════════════════════════════

    private void viewAllDonations() {
        ConsoleUtil.subHeader("All Donation Records");
        try {
            List<DonationHistory> list = donationService.getAllDonations();
            if (list.isEmpty()) {
                ConsoleUtil.info("No donation records found.");
            } else {
                System.out.printf("  %-4s %-6s %-22s %-12s %-20s %-14s %s%n",
                    "ID", "DonorID", "Donor Name", "Date", "Hospital", "City", "Units");
                ConsoleUtil.divider();
                for (Displayable d : list) d.displayRow();
                ConsoleUtil.blank();
                ConsoleUtil.info("Total records: " + list.size());
            }
        } catch (BloodDonorException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    private void addDonationRecord() {
        ConsoleUtil.subHeader("Add Donation Record");
        try {
            int donorId = ConsoleUtil.readInt("Donor ID");
            Donor d = donorService.getDonorById(donorId);
            if (d == null) {
                ConsoleUtil.warn("Donor #" + donorId + " not found.");
                ConsoleUtil.pause();
                return;
            }
            ConsoleUtil.info("Donor: " + d.getFullName() + " | Blood: " + d.getBloodGroup());

            LocalDate date;
            while (true) {
                String dateStr = ConsoleUtil.readRequired("Donation date (YYYY-MM-DD)");
                try { date = LocalDate.parse(dateStr); break; }
                catch (DateTimeParseException e) {
                    ConsoleUtil.warn("Invalid format. Use YYYY-MM-DD.");
                }
            }

            String recipient = ConsoleUtil.readOptional("Recipient name");
            String hospital  = ConsoleUtil.readOptional("Hospital name");
            String city      = ConsoleUtil.readOptional("City");

            int units;
            while (true) {
                units = ConsoleUtil.readInt("Units donated");
                if (units >= 1 && units <= 5) break;
                ConsoleUtil.warn("Units must be between 1 and 5.");
            }

            DonationHistory dh = new DonationHistory(
                donorId, date,
                recipient.isBlank() ? null : recipient,
                hospital.isBlank()  ? null : hospital,
                city.isBlank()      ? null : city,
                units
            );

            int id = donationService.addDonation(dh);
            if (id > 0) {
                ConsoleUtil.success("Donation record added. ID: " + id);
                // Auto-update donor availability (cannot donate for 3 months)
                donorService.updateAvailability(donorId, false);
                ConsoleUtil.info("Donor availability set to Unavailable (3-month cooldown).");
            } else {
                ConsoleUtil.error("Failed to add donation record.");
            }

        } catch (BloodDonorException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    // ══════════════════════════════════════════════════════════════
    //  STATISTICS
    // ══════════════════════════════════════════════════════════════

    private void showStatistics() {
        ConsoleUtil.subHeader("System Statistics");
        try {
            int totalDonors    = donorService.getTotalCount();
            int pendingReqs    = reqService.countPending();
            int donationsMonth = donationService.countThisMonth();

            System.out.println();
            System.out.printf("  %-35s %d%n", "Total Active Donors:",     totalDonors);
            System.out.printf("  %-35s %d%n", "Pending Blood Requests:",  pendingReqs);
            System.out.printf("  %-35s %d%n", "Donations This Month:",    donationsMonth);

            ConsoleUtil.subHeader("Donors by Blood Group");
            System.out.printf("  %-10s %s%n", "Group", "Count  Bar");
            ConsoleUtil.divider();
            List<String[]> stats = donorService.getBloodGroupStats();
            for (String[] row : stats) {
                int cnt    = Integer.parseInt(row[1]);
                String bar = "█".repeat(Math.min(cnt, 40));
                System.out.printf("  %-10s %-6d %s%n", row[0], cnt, bar);
            }

        } catch (BloodDonorException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }

    // ══════════════════════════════════════════════════════════════
    //  ACCOUNT
    // ══════════════════════════════════════════════════════════════

    private void changePassword() {
        ConsoleUtil.subHeader("Change Admin Password");
        System.out.print("  » New password: ");
        String newPass = ConsoleUtil.SCANNER.nextLine().trim();
        if (newPass.length() < 6) {
            ConsoleUtil.warn("Password must be at least 6 characters.");
            ConsoleUtil.pause();
            return;
        }
        System.out.print("  » Confirm new password: ");
        String confirm = ConsoleUtil.SCANNER.nextLine().trim();
        if (!newPass.equals(confirm)) {
            ConsoleUtil.warn("Passwords do not match.");
            ConsoleUtil.pause();
            return;
        }
        try {
            boolean ok = adminService.changePassword(admin.getId(), newPass);
            if (ok) ConsoleUtil.success("Password changed successfully.");
            else    ConsoleUtil.error("Password change failed.");
        } catch (BloodDonorException e) {
            ConsoleUtil.error(e.getMessage());
        }
        ConsoleUtil.pause();
    }
}
