import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

/**
 * The Ride-Sharing System (Phase 2). All riders, drivers and rides are stored
 * only in the nine BST indexes below; every index refers to the same objects.
 *
 * Unique-key indexes map a key directly to one object. Non-unique-key indexes
 * are BSTs inside BSTs: each outer key maps to an inner BST holding all the
 * objects with that key, keyed by their IDs. When an inner BST becomes empty
 * its outer key is removed.
 *
 * This class does no console input or output; all of it is in Main.
 *
 * n = riders, m = drivers, r = rides, h = height of the tree in question,
 * k = number of results.
 */
public class RideSharingSystem implements IRideSharingSystem {

    // ------------------------------------------------------------ rider indexes
    private IBST<Integer, IRider> ridersById;
    private IBST<String, IBST<Integer, IRider>> ridersByName;
    private IBST<String, IBST<Integer, IRider>> ridersByHomeCity;

    // ----------------------------------------------------------- driver indexes
    private IBST<Integer, IDriver> driversById;
    private IBST<String, IDriver> driversByPlate;
    private IBST<VehicleType, IBST<Integer, IDriver>> driversByVehicleType;

    // ------------------------------------------------------------- ride indexes
    private IBST<Integer, IRide> ridesById;
    private IBST<String, IBST<Integer, IRide>> ridesByPickupLocation;
    private IBST<IDateTime, IBST<Integer, IRide>> ridesByPickupTime;

    private int nextRideId;     // ride IDs are 1, 2, 3, ... and are never reused

    // Creates a system with nine empty indexes
    public RideSharingSystem() {
        ridersById = new BST<Integer, IRider>();
        ridersByName = new BST<String, IBST<Integer, IRider>>();
        ridersByHomeCity = new BST<String, IBST<Integer, IRider>>();

        driversById = new BST<Integer, IDriver>();
        driversByPlate = new BST<String, IDriver>();
        driversByVehicleType = new BST<VehicleType, IBST<Integer, IDriver>>();

        ridesById = new BST<Integer, IRide>();
        ridesByPickupLocation = new BST<String, IBST<Integer, IRide>>();
        ridesByPickupTime = new BST<IDateTime, IBST<Integer, IRide>>();

        nextRideId = 1;
    }

    // =====================================================================
    // Helpers for the BST-inside-a-BST indexes
    // =====================================================================

    /**
     * Adds an item to a non-unique-key index: if the outer key exists the item
     * goes into its inner BST, otherwise a new inner BST holding the item is
     * inserted under that key. O(h_outer + h_inner)
     */
    private <K extends Comparable<K>, V> void addToNestedIndex(IBST<K, IBST<Integer, V>> index,
                                                               K key, int id, V item) {
        if (index.findKey(key)) {
            index.retrieve().insert(id, item);
        } else {
            IBST<Integer, V> inner = new BST<Integer, V>();
            inner.insert(id, item);
            index.insert(key, inner);
        }
    }

    /**
     * Removes the item with this ID from a non-unique-key index. If its inner
     * BST becomes empty, the outer key is removed too. O(h_outer + h_inner)
     */
    private <K extends Comparable<K>, V> void removeFromNestedIndex(IBST<K, IBST<Integer, V>> index,
                                                                    K key, int id) {
        if (index.findKey(key)) {
            IBST<Integer, V> inner = index.retrieve();
            inner.removeKey(id);
            if (inner.empty())
                index.removeKey(key);
        }
    }

    /**
     * Items stored under the key, sorted by ID (empty list if the key is absent).
     * O(h_outer + k)
     */
    private <K extends Comparable<K>, V> LinkedList<V> nestedLookup(IBST<K, IBST<Integer, V>> index, K key) {
        if (key != null && index.findKey(key))
            return index.retrieve().inOrder();
        return new LinkedList<V>();
    }

    /**
     * Concatenates the in-order contents of each inner BST in the list.
     * O(total number of items + number of inner BSTs)
     */
    private <V> LinkedList<V> flatten(LinkedList<IBST<Integer, V>> innerTrees) {
        LinkedList<V> result = new LinkedList<V>();
        if (innerTrees.empty())
            return result;
        innerTrees.findFirst();
        while (true) {
            appendAll(result, innerTrees.retrieve().inOrder());
            if (innerTrees.last())
                break;
            innerTrees.findNext();
        }
        return result;
    }

    // Appends every element of source to the end of target (target was built only by insert)
    private <V> void appendAll(LinkedList<V> target, LinkedList<V> source) {
        if (source.empty())
            return;
        source.findFirst();
        while (true) {
            target.insert(source.retrieve());
            if (source.last())
                break;
            source.findNext();
        }
    }

    // =====================================================================
    // CSV loading
    // =====================================================================

    /**
     * Reads riders (id,name,email,phoneNumber,homeCity), in file order.
     * Lines that cannot be parsed or added are skipped.
     * Returns the number of riders added, or -1 if the file cannot be opened.
     */
    public int loadRidersFromCSV(String ridersFilePath) {
        Scanner file;
        try {
            file = new Scanner(new File(ridersFilePath));
        } catch (FileNotFoundException e) {
            return -1;
        }
        int count = 0;
        while (file.hasNextLine()) {
            String line = file.nextLine().trim();
            if (line.isEmpty())
                continue;
            String[] f = line.split(",", -1);
            if (f.length != 5)
                continue;                       // wrong number of fields
            try {
                IRider rider = new Rider(Integer.parseInt(f[0].trim()), f[1].trim(),
                                         f[2].trim(), f[3].trim(), f[4].trim());
                if (addRider(rider))
                    count++;
            } catch (IllegalArgumentException e) {
                // bad number or invalid field: skip this line (NumberFormatException included)
            }
        }
        file.close();
        return count;
    }

    /**
     * Reads drivers (id,name,phoneNumber,vehiclePlate,vehicleType), in file order.
     * Lines that cannot be parsed or added are skipped.
     * Returns the number of drivers added, or -1 if the file cannot be opened.
     */
    public int loadDriversFromCSV(String driversFilePath) {
        Scanner file;
        try {
            file = new Scanner(new File(driversFilePath));
        } catch (FileNotFoundException e) {
            return -1;
        }
        int count = 0;
        while (file.hasNextLine()) {
            String line = file.nextLine().trim();
            if (line.isEmpty())
                continue;
            String[] f = line.split(",", -1);
            if (f.length != 5)
                continue;
            try {
                IDriver driver = new Driver(Integer.parseInt(f[0].trim()), f[1].trim(), f[2].trim(),
                                            f[3].trim(), VehicleType.valueOf(f[4].trim()));
                if (addDriver(driver))
                    count++;
            } catch (IllegalArgumentException e) {
                // bad number, plate, phone or vehicle type: skip this line
            }
        }
        file.close();
        return count;
    }

    /**
     * Reads rides (type,pickupLocation,pickupDateTime,dropoffDateTime,
     * dropoffLocation,driverId,riderId[;riderId...]) and schedules each line,
     * in file order, with schedulePrivateRide or scheduleSharedRide.
     * Note: the file lists the driver ID before the rider IDs.
     * Returns the number of rides scheduled, or -1 if the file cannot be opened.
     */
    public int loadRidesFromCSV(String ridesFilePath) {
        Scanner file;
        try {
            file = new Scanner(new File(ridesFilePath));
        } catch (FileNotFoundException e) {
            return -1;
        }
        int count = 0;
        while (file.hasNextLine()) {
            String line = file.nextLine().trim();
            if (line.isEmpty())
                continue;
            String[] f = line.split(",", -1);
            if (f.length != 7)
                continue;
            try {
                String type = f[0].trim();
                String pickup = f[1].trim();
                ITimeSlot slot = new TimeSlot(DateTime.parse(f[2]), DateTime.parse(f[3]));
                String dropoff = f[4].trim();
                int driverId = Integer.parseInt(f[5].trim());      // column 6: driver ID
                String[] ids = f[6].trim().split(";");             // column 7: rider ID(s)

                int rideId = -1;
                if (type.equals("PRIVATE") && ids.length == 1) {
                    int riderId = Integer.parseInt(ids[0].trim());
                    rideId = schedulePrivateRide(pickup, dropoff, slot, riderId, driverId);
                } else if (type.equals("SHARED")) {
                    int[] riderIds = new int[ids.length];
                    for (int i = 0; i < ids.length; i++)
                        riderIds[i] = Integer.parseInt(ids[i].trim());
                    rideId = scheduleSharedRide(pickup, dropoff, slot, riderIds, driverId);
                }
                if (rideId != -1)
                    count++;
            } catch (IllegalArgumentException e) {
                // bad number, date/time or time slot: skip this line
            }
        }
        file.close();
        return count;
    }

    // =====================================================================
    // Riders
    // =====================================================================

    /**
     * Adds the rider to its three indexes. Returns false (and changes nothing)
     * if the rider is null, has a missing field, or its ID already exists.
     * O(h_id + h_name + h_city + inner heights)
     */
    public boolean addRider(IRider rider) {
        if (rider == null || rider.getName() == null || rider.getHomeCity() == null)
            return false;
        if (ridersById.findKey(rider.getId()))     // uniqueness checked before any insert
            return false;

        ridersById.insert(rider.getId(), rider);
        addToNestedIndex(ridersByName, rider.getName(), rider.getId(), rider);
        addToNestedIndex(ridersByHomeCity, rider.getHomeCity(), rider.getId(), rider);
        return true;
    }

    // Returns the rider, or null if not found. O(h)
    public IRider searchRiderById(int riderId) {
        if (ridersById.findKey(riderId))
            return ridersById.retrieve();
        return null;
    }

    // Riders with exactly this full name, sorted by ID. O(h_name + k)
    public LinkedList<IRider> searchRidersByName(String fullName) {
        return nestedLookup(ridersByName, fullName);
    }

    // Riders from this home city, sorted by ID. O(h_city + k)
    public LinkedList<IRider> searchRidersByHomeCity(String homeCity) {
        return nestedLookup(ridersByHomeCity, homeCity);
    }

    // All riders, sorted by ID. O(n)
    public LinkedList<IRider> getAllRiders() {
        return ridersById.inOrder();
    }

    /**
     * Removes the rider. Their private rides are deleted; they are removed
     * from their shared rides, and a shared ride left with no riders is
     * deleted. Deleted rides are removed from every index and schedule.
     */
    public boolean removeRider(int riderId) {
        if (!ridersById.findKey(riderId))
            return false;
        IRider rider = ridersById.retrieve();

        // Work on a copy (LinkedList) of the schedule, because the schedule changes in the loop
        LinkedList<IRide> rides = rider.getSchedule().inOrder();
        if (!rides.empty()) {
            rides.findFirst();
            while (true) {
                IRide ride = rides.retrieve();
                if (ride instanceof ISharedRide) {
                    ISharedRide shared = (ISharedRide) ride;
                    shared.removeParticipantById(riderId);
                    rider.getSchedule().removeKey(ride.getTimeSlot());
                    if (shared.isEmpty())
                        deleteRide(ride);       // no riders left: delete the shared ride
                } else {
                    deleteRide(ride);           // private ride of this rider
                }
                if (rides.last())
                    break;
                rides.findNext();
            }
        }

        removeFromNestedIndex(ridersByName, rider.getName(), riderId);
        removeFromNestedIndex(ridersByHomeCity, rider.getHomeCity(), riderId);
        ridersById.removeKey(riderId);
        return true;
    }

    // =====================================================================
    // Drivers
    // =====================================================================

    /**
     * Adds the driver to its three indexes. Returns false (and changes
     * nothing) if the driver is null, or its ID or vehicle plate already exists.
     */
    public boolean addDriver(IDriver driver) {
        if (driver == null || driver.getVehiclePlate() == null || driver.getVehicleType() == null)
            return false;
        // Both uniqueness checks come before any insert
        if (driversById.findKey(driver.getId()))
            return false;
        if (driversByPlate.findKey(driver.getVehiclePlate()))
            return false;

        driversById.insert(driver.getId(), driver);
        driversByPlate.insert(driver.getVehiclePlate(), driver);
        addToNestedIndex(driversByVehicleType, driver.getVehicleType(), driver.getId(), driver);
        return true;
    }

    // Returns the driver, or null if not found. O(h)
    public IDriver searchDriverById(int driverId) {
        if (driversById.findKey(driverId))
            return driversById.retrieve();
        return null;
    }

    // Drivers of the vehicle type, sorted by ID. O(h_type + k)
    public LinkedList<IDriver> searchDriversByVehicleType(VehicleType vehicleType) {
        return nestedLookup(driversByVehicleType, vehicleType);
    }

    // All drivers, sorted by ID. O(m)
    public LinkedList<IDriver> getAllDrivers() {
        return driversById.inOrder();
    }

    // Removes the driver and deletes all their rides from every index and schedule
    public boolean removeDriver(int driverId) {
        if (!driversById.findKey(driverId))
            return false;
        IDriver driver = driversById.retrieve();

        LinkedList<IRide> rides = driver.getSchedule().inOrder();   // copy: deleteRide changes the schedule
        if (!rides.empty()) {
            rides.findFirst();
            while (true) {
                deleteRide(rides.retrieve());
                if (rides.last())
                    break;
                rides.findNext();
            }
        }

        removeFromNestedIndex(driversByVehicleType, driver.getVehicleType(), driverId);
        driversByPlate.removeKey(driver.getVehiclePlate());
        driversById.removeKey(driverId);
        return true;
    }

    // =====================================================================
    // Rides
    // =====================================================================

    /**
     * Schedules a private ride. The rider and driver must exist and the slot
     * must not overlap any ride in either schedule (one findKey per schedule).
     * Returns the new ride ID, or -1 (nothing changed).
     */
    public int schedulePrivateRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot,
                                   int riderId, int driverId) {
        if (pickupLocation == null || dropoffLocation == null || timeSlot == null)
            return -1;
        IRider rider = searchRiderById(riderId);
        IDriver driver = searchDriverById(driverId);
        if (rider == null || driver == null)
            return -1;
        if (rider.getSchedule().findKey(timeSlot) || driver.getSchedule().findKey(timeSlot))
            return -1;                                  // conflict

        // All checks passed: now (and only now) change the data
        IRide ride = new PrivateRide(nextRideId, pickupLocation, dropoffLocation, timeSlot, rider, driver);
        nextRideId++;
        rider.getSchedule().insert(timeSlot, ride);
        driver.getSchedule().insert(timeSlot, ride);
        addRideToIndexes(ride);
        return ride.getRideId();
    }

    /**
     * Schedules a shared ride. riderIds must hold at least two IDs with no
     * duplicates; every rider and the driver must exist and be free during the
     * slot. All checks are done before anything changes, so on failure
     * nothing changes. Returns the new ride ID, or -1.
     */
    public int scheduleSharedRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot,
                                  int[] riderIds, int driverId) {
        if (pickupLocation == null || dropoffLocation == null || timeSlot == null
                || riderIds == null || riderIds.length < 2)
            return -1;
        IDriver driver = searchDriverById(driverId);
        if (driver == null || driver.getSchedule().findKey(timeSlot))
            return -1;

        // Check pass: find every rider; a temporary BST detects duplicate IDs
        IRider[] riders = new IRider[riderIds.length];
        IBST<Integer, IRider> seen = new BST<Integer, IRider>();
        for (int i = 0; i < riderIds.length; i++) {
            riders[i] = searchRiderById(riderIds[i]);
            if (riders[i] == null)
                return -1;                                  // unknown rider
            if (!seen.insert(riderIds[i], riders[i]))
                return -1;                                  // duplicate rider ID
            if (riders[i].getSchedule().findKey(timeSlot))
                return -1;                                  // rider busy during the slot
        }

        // Update pass: everything is valid
        ISharedRide ride = new SharedRide(nextRideId, pickupLocation, dropoffLocation, timeSlot, driver);
        nextRideId++;
        for (int i = 0; i < riders.length; i++) {
            ride.addParticipant(riders[i]);
            riders[i].getSchedule().insert(timeSlot, ride);
        }
        driver.getSchedule().insert(timeSlot, ride);
        addRideToIndexes(ride);
        return ride.getRideId();
    }

    // Inserts a new ride into the three ride indexes
    private void addRideToIndexes(IRide ride) {
        ridesById.insert(ride.getRideId(), ride);
        addToNestedIndex(ridesByPickupLocation, ride.getPickupLocation(), ride.getRideId(), ride);
        addToNestedIndex(ridesByPickupTime, ride.getTimeSlot().getStart(), ride.getRideId(), ride);
    }

    /**
     * Deletes a ride everywhere: from the schedules of its driver and riders
     * and from the three ride indexes (removing outer keys left empty).
     */
    private void deleteRide(IRide ride) {
        ITimeSlot slot = ride.getTimeSlot();
        ride.getDriver().getSchedule().removeKey(slot);

        if (ride instanceof IPrivateRide) {
            ((IPrivateRide) ride).getRider().getSchedule().removeKey(slot);
        } else if (ride instanceof ISharedRide) {
            LinkedList<IRider> riders = ((ISharedRide) ride).getParticipants();
            if (!riders.empty()) {
                riders.findFirst();
                while (true) {
                    riders.retrieve().getSchedule().removeKey(slot);
                    if (riders.last())
                        break;
                    riders.findNext();
                }
            }
        }

        removeFromNestedIndex(ridesByPickupLocation, ride.getPickupLocation(), ride.getRideId());
        removeFromNestedIndex(ridesByPickupTime, slot.getStart(), ride.getRideId());
        ridesById.removeKey(ride.getRideId());
    }

    // Deletes the ride from every index and schedule; false if there is no such ride
    public boolean cancelRide(int rideId) {
        if (!ridesById.findKey(rideId))
            return false;
        deleteRide(ridesById.retrieve());
        return true;
    }

    // Rides from the pickup location, sorted by ride ID. O(h_loc + k)
    public LinkedList<IRide> searchRidesByPickupLocation(String pickupLocation) {
        return nestedLookup(ridesByPickupLocation, pickupLocation);
    }

    /**
     * Rides of every rider with this full name, found through the riders'
     * schedules, each ride once, sorted by ride ID. A temporary BST keyed by
     * ride ID removes duplicates (two riders with the same name in one shared
     * ride) and sorts the result.
     */
    public LinkedList<IRide> searchRidesByRiderName(String riderName) {
        IBST<Integer, IRide> found = new BST<Integer, IRide>();
        LinkedList<IRider> riders = searchRidersByName(riderName);
        if (!riders.empty()) {
            riders.findFirst();
            while (true) {
                LinkedList<IRide> rides = riders.retrieve().getSchedule().inOrder();
                if (!rides.empty()) {
                    rides.findFirst();
                    while (true) {
                        IRide ride = rides.retrieve();
                        found.insert(ride.getRideId(), ride);   // a duplicate is simply rejected
                        if (rides.last())
                            break;
                        rides.findNext();
                    }
                }
                if (riders.last())
                    break;
                riders.findNext();
            }
        }
        return found.inOrder();
    }

    // Participants of the shared ride with this ID, sorted by rider ID (empty if none)
    public LinkedList<IRider> getSharedRideParticipants(int rideId) {
        if (ridesById.findKey(rideId) && ridesById.retrieve() instanceof ISharedRide)
            return ((ISharedRide) ridesById.retrieve()).getParticipants();
        return new LinkedList<IRider>();
    }

    // All rides by pickup location, ties by ride ID (in-order traversal, no sorting). O(r)
    public LinkedList<IRide> getAllRidesAlphabetically() {
        return flatten(ridesByPickupLocation.inOrder());
    }

    // Rides with from <= pickup date/time <= to, by pickup date/time then ride ID
    public LinkedList<IRide> searchRidesByPickupTimeRange(IDateTime from, IDateTime to) {
        if (from == null || to == null)
            return new LinkedList<IRide>();
        return flatten(ridesByPickupTime.rangeSearch(from, to));
    }

    // Drivers of the vehicle type whose schedule has no ride overlapping the slot, sorted by ID
    public LinkedList<IDriver> findAvailableDrivers(ITimeSlot timeSlot, VehicleType vehicleType) {
        LinkedList<IDriver> result = new LinkedList<IDriver>();
        if (timeSlot == null)
            return result;
        LinkedList<IDriver> drivers = searchDriversByVehicleType(vehicleType);
        if (drivers.empty())
            return result;
        drivers.findFirst();
        while (true) {
            IDriver d = drivers.retrieve();
            if (!d.getSchedule().findKey(timeSlot))     // true only if some ride overlaps
                result.insert(d);
            if (drivers.last())
                break;
            drivers.findNext();
        }
        return result;
    }

    // =====================================================================
    // Tree statistics
    // =====================================================================

    // Nodes visited when the rider-ID index is searched for this ID. O(h)
    public int nbKeyCompRiderById(int riderId) {
        return ridersById.nbKeyComp(riderId);
    }

    // size() of the index (outer BST for a BST inside a BST). O(1)
    public int indexSize(IndexName index) {
        if (index == null)
            return 0;
        switch (index) {
            case RIDERS_BY_ID:             return ridersById.size();
            case RIDERS_BY_NAME:           return ridersByName.size();
            case RIDERS_BY_HOME_CITY:      return ridersByHomeCity.size();
            case DRIVERS_BY_ID:            return driversById.size();
            case DRIVERS_BY_PLATE:         return driversByPlate.size();
            case DRIVERS_BY_VEHICLE_TYPE:  return driversByVehicleType.size();
            case RIDES_BY_ID:              return ridesById.size();
            case RIDES_BY_PICKUP_LOCATION: return ridesByPickupLocation.size();
            case RIDES_BY_PICKUP_TIME:     return ridesByPickupTime.size();
            default:                       return 0;
        }
    }

    // height() of the index (outer BST for a BST inside a BST). O(size of that index)
    public int indexHeight(IndexName index) {
        if (index == null)
            return 0;
        switch (index) {
            case RIDERS_BY_ID:             return ridersById.height();
            case RIDERS_BY_NAME:           return ridersByName.height();
            case RIDERS_BY_HOME_CITY:      return ridersByHomeCity.height();
            case DRIVERS_BY_ID:            return driversById.height();
            case DRIVERS_BY_PLATE:         return driversByPlate.height();
            case DRIVERS_BY_VEHICLE_TYPE:  return driversByVehicleType.height();
            case RIDES_BY_ID:              return ridesById.height();
            case RIDES_BY_PICKUP_LOCATION: return ridesByPickupLocation.height();
            case RIDES_BY_PICKUP_TIME:     return ridesByPickupTime.height();
            default:                       return 0;
        }
    }

    // =====================================================================
    // Bonus (optional, report question 3): rebuild the rider-ID, driver-ID
    // and ride-ID indexes so they are balanced. The load methods do not call
    // it, so by default the trees keep the shape produced by file order;
    // Main calls it right after loading only when run as "java Main balanced".
    // =====================================================================

    /**
     * Rebuilds ridersById, driversById and ridesById by inserting the keys
     * "middle first" (the median, then recursively the median of each half),
     * which gives the minimum height ceil(log2(N + 1)). The same objects are
     * reinserted, so the other indexes stay consistent and no ride ID changes.
     * Rides cannot be loaded in another order (ride i is line i, and conflicts
     * depend on the order), so the ride-ID index is balanced after loading.
     * O(n log n + m log m + r log r) time; the arrays are temporary and local.
     */
    public void balanceIdIndexes() {
        // Riders: copy the in-order (sorted) list into an array, then reinsert
        IRider[] riders = new IRider[ridersById.size()];
        copyToArray(ridersById.inOrder(), riders);
        ridersById = new BST<Integer, IRider>();
        insertRidersMiddleFirst(riders, 0, riders.length - 1);

        // Drivers: same steps
        IDriver[] drivers = new IDriver[driversById.size()];
        copyToArray(driversById.inOrder(), drivers);
        driversById = new BST<Integer, IDriver>();
        insertDriversMiddleFirst(drivers, 0, drivers.length - 1);

        // Rides: same steps (rides added later still get larger IDs and go to the right)
        IRide[] rides = new IRide[ridesById.size()];
        copyToArray(ridesById.inOrder(), rides);
        ridesById = new BST<Integer, IRide>();
        insertRidesMiddleFirst(rides, 0, rides.length - 1);
    }

    private <V> void copyToArray(LinkedList<V> list, V[] array) {
        if (list.empty())
            return;
        list.findFirst();
        for (int i = 0; i < array.length; i++) {
            array[i] = list.retrieve();
            if (!list.last())
                list.findNext();
        }
    }

    private void insertRidersMiddleFirst(IRider[] a, int low, int high) {
        if (low > high)
            return;
        int mid = (low + high) / 2;
        ridersById.insert(a[mid].getId(), a[mid]);
        insertRidersMiddleFirst(a, low, mid - 1);
        insertRidersMiddleFirst(a, mid + 1, high);
    }

    private void insertRidesMiddleFirst(IRide[] a, int low, int high) {
        if (low > high)
            return;
        int mid = (low + high) / 2;
        ridesById.insert(a[mid].getRideId(), a[mid]);
        insertRidesMiddleFirst(a, low, mid - 1);
        insertRidesMiddleFirst(a, mid + 1, high);
    }

    private void insertDriversMiddleFirst(IDriver[] a, int low, int high) {
        if (low > high)
            return;
        int mid = (low + high) / 2;
        driversById.insert(a[mid].getId(), a[mid]);
        insertDriversMiddleFirst(a, low, mid - 1);
        insertDriversMiddleFirst(a, mid + 1, high);
    }
}
