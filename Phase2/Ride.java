/**
 * Abstract ride: pickup and drop-off locations, a time slot and the driver.
 * Rides are immutable and compared by ride ID. The ride ID is assigned by
 * RideSharingSystem and passed to the constructor.
 */
public abstract class Ride implements IRide {

    private final int rideId;
    private final String pickupLocation;
    private final String dropoffLocation;
    private final ITimeSlot timeSlot;       // [pickup date/time, drop-off date/time)
    private final IDriver driver;

    /**
     * Creates a ride.
     * @throws IllegalArgumentException if a location, the time slot or the driver is null
     */
    public Ride(int rideId, String pickupLocation, String dropoffLocation,
                ITimeSlot timeSlot, IDriver driver) {
        if (pickupLocation == null || dropoffLocation == null || timeSlot == null || driver == null)
            throw new IllegalArgumentException("Ride fields must not be null");
        this.rideId = rideId;
        this.pickupLocation = pickupLocation;
        this.dropoffLocation = dropoffLocation;
        this.timeSlot = timeSlot;
        this.driver = driver;
    }

    public int getRideId() {
        return rideId;
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public String getDropoffLocation() {
        return dropoffLocation;
    }

    public ITimeSlot getTimeSlot() {
        return timeSlot;
    }

    public IDriver getDriver() {
        return driver;
    }

    // Each kind of ride checks its own rider(s)
    public abstract boolean hasRider(int riderId);

    // Negative, zero or positive as this ride ID is smaller than, equal to or larger than the other's
    public int compareTo(IRide other) {
        return Integer.compare(rideId, other.getRideId());
    }

    public String toString() {
        return "Ride " + rideId
                + " | " + pickupLocation + " " + timeSlot.getStart().format()
                + " -> " + dropoffLocation + " " + timeSlot.getEnd().format()
                + " | Driver " + driver.getId() + " " + driver.getName();
    }
}
