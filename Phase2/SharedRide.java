/**
 * A shared ride. Its participants are stored in a BST keyed by rider ID.
 * p = number of participants, h = height of the participant BST.
 */
public class SharedRide extends Ride implements ISharedRide {

    private final IBST<Integer, IRider> participants;

    /**
     * Creates a shared ride with no participants yet.
     * @throws IllegalArgumentException if a location, the time slot or the driver is null
     */
    public SharedRide(int rideId, String pickupLocation, String dropoffLocation,
                      ITimeSlot timeSlot, IDriver driver) {
        super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);
        participants = new BST<Integer, IRider>();
    }

    // Participants sorted by rider ID. O(p)
    public LinkedList<IRider> getParticipants() {
        return participants.inOrder();
    }

    // Adds a rider; false if the rider is null or already a participant. O(h)
    public boolean addParticipant(IRider rider) {
        if (rider == null)
            return false;
        return participants.insert(rider.getId(), rider);   // insert rejects duplicates
    }

    // Removes a rider by ID; false if not a participant. O(h)
    public boolean removeParticipantById(int riderId) {
        return participants.removeKey(riderId);
    }

    // True if no participants are left. O(1)
    public boolean isEmpty() {
        return participants.empty();
    }

    // True if the rider is a participant. O(h)
    public boolean hasRider(int riderId) {
        return participants.findKey(riderId);
    }

    public String toString() {
        String result = "Shared " + super.toString() + " | Riders: ";
        LinkedList<IRider> list = participants.inOrder();
        if (list.empty())
            return result + "none";

        list.findFirst();
        while (true) {
            IRider r = list.retrieve();
            result = result + r.getId() + " " + r.getName();
            if (list.last())
                break;
            result = result + ", ";
            list.findNext();
        }
        return result;
    }
}
