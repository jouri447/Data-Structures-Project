/**
 * Abstract base class of Rider and Driver: the fields and behavior shared by
 * every person. Each person owns a schedule, a BST of their rides (as a rider
 * or as the driver) keyed by time slot; no two rides in it overlap.
 *
 * Phase 2: the name is a BST key in the system's indexes, so it has no setter.
 */
public abstract class Person implements IPerson {

    private final int id;                           // unique ID, never changes
    private final String name;                      // full name, never changes
    private String phoneNumber;                     // exactly 10 digits
    private final IBST<ITimeSlot, IRide> schedule;  // this person's rides by time slot

    /**
     * Creates a person with an empty schedule.
     * @throws IllegalArgumentException if the name is empty or the phone
     *         number is not exactly 10 digits
     */
    public Person(int id, String name, String phoneNumber) {
        if (isBlank(name))
            throw new IllegalArgumentException("Name must not be empty");
        if (!isValidPhoneNumber(phoneNumber))
            throw new IllegalArgumentException("Phone number must be exactly 10 digits: " + phoneNumber);
        this.id = id;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.schedule = new BST<ITimeSlot, IRide>();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    /**
     * Sets the phone number.
     * @throws IllegalArgumentException unless it is exactly 10 digits
     */
    public void setPhoneNumber(String phoneNumber) {
        if (!isValidPhoneNumber(phoneNumber))
            throw new IllegalArgumentException("Phone number must be exactly 10 digits: " + phoneNumber);
        this.phoneNumber = phoneNumber;
    }

    public IBST<ITimeSlot, IRide> getSchedule() {
        return schedule;
    }

    // True if the text is null or only spaces (used by subclasses too)
    protected static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    // True if the text is exactly 10 characters, all digits
    private static boolean isValidPhoneNumber(String phone) {
        if (phone == null || phone.length() != 10)
            return false;
        for (int i = 0; i < phone.length(); i++) {
            char c = phone.charAt(i);
            if (c < '0' || c > '9')
                return false;
        }
        return true;
    }

    public String toString() {
        return id + " | " + name + " | " + phoneNumber;
    }
}
