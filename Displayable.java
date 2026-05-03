package blooddonor.model;

/**
 * Displayable — Interface for any entity that can print itself
 * to the console in a formatted way.
 *
 * OOP Concept: Interface / Abstraction / Polymorphism
 * All model classes implement this so they can be displayed
 * uniformly through a Displayable reference.
 */
public interface Displayable {
    /** Print a single-line summary row (for lists/tables). */
    void displayRow();

    /** Print full details (for profile/detail view). */
    void displayFull();
}
