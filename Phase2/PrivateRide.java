/**
 * A private ride with exactly one rider.
 */
public class PrivateRide extends Ride implements IPrivateRide {

    private final IRider rider;

    /**
     * Creates a private ride.
     * @throws IllegalArgumentException if any argument is null
     */
    public PrivateRide(int rideId, String pickupLocation, String dropoffLocation,
                       ITimeSlot timeSlot, IRider rider, IDriver driver) {
        super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);
        if (rider == null)
            throw new IllegalArgumentException("Rider must not be null");
        this.rider = rider;
    }

    public IRider getRider() {
        return rider;
    }

    // True if the rider of this ride has this ID. O(1)
    public boolean hasRider(int riderId) {
        return rider.getId() == riderId;
    }

    public String toString() {
        return "Private " + super.toString()
                + " | Rider " + rider.getId() + " " + rider.getName();
    }
}
