/**
 * A rider. Adds the email and home city to the Person fields.
 * Riders are compared by ID.
 *
 * Phase 2: the email and home city have no setters, because the home city
 * is a BST key in the system's indexes and must not change.
 */
public class Rider extends Person implements IRider {

    private final String email;
    private final String homeCity;

    /**
     * Creates a rider.
     * @throws IllegalArgumentException if the phone number is not 10 digits,
     *         or the name, email or home city is empty
     */
    public Rider(int id, String name, String email, String phoneNumber, String homeCity) {
        super(id, name, phoneNumber);
        if (isBlank(email))
            throw new IllegalArgumentException("Email must not be empty");
        if (isBlank(homeCity))
            throw new IllegalArgumentException("Home city must not be empty");
        this.email = email;
        this.homeCity = homeCity;
    }

    public String getEmail() {
        return email;
    }

    public String getHomeCity() {
        return homeCity;
    }

    // Negative, zero or positive as this ID is smaller than, equal to or larger than the other's
    public int compareTo(IRider other) {
        return Integer.compare(getId(), other.getId());
    }

    public String toString() {
        return "Rider " + super.toString() + " | " + email + " | " + homeCity;
    }
}
