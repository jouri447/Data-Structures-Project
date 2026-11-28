import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class RideSharingSystem implements IRideSharingSystem {
    // Rider indexes
   private IBST<Integer, IRider> ridersById;
   private IBST<String, IBST<Integer, IRider>> ridersByName;
   private IBST<String, IBST<Integer, IRider>> ridersByHomeCity;

    // Driver indexes
   private IBST<Integer, IDriver> driversById;
   private IBST<String, IDriver> driversByPlate;
   private IBST<VehicleType, IBST<Integer, IDriver>> driversByVehicleType;

    // Ride indexes
   private IBST<Integer, IRide> ridesById;
   private IBST<String, IBST<Integer, IRide>> ridesByPickupLocation;
   private IBST<IDateTime, IBST<Integer, IRide>> ridesByPickupTime;

   private int nextRideId; // ride IDs are 1, 2, 3, ... and never reused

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

    // ================================================================
    // Riders (Jouri)
    // ================================================================

    // Reads the riders file; skips bad lines. Returns the number added, or -1.
   public int loadRidersFromCSV(String ridersFilePath) {
      try {
         Scanner file = new Scanner(new File(ridersFilePath));
         int count = 0;
         while (file.hasNextLine()) {
            String line = file.nextLine().trim();
            if (line.length() == 0)
               continue;
            String[] f = line.split(",");
            try {
                    // id, name, email, phone, homeCity
               IRider rider = new Rider(Integer.parseInt(f[0].trim()), f[1].trim(),
                            f[2].trim(), f[3].trim(), f[4].trim());
               if (addRider(rider))
                  count++;
            } catch (Exception e) {
                    // Skip this line if its data is invalid.
            }
         }
         file.close();
         balanceRiders();
         return count;
      } catch (FileNotFoundException e) {
         return -1;
      }
   }

    // Adds the rider to the three rider indexes. False if the ID already exists.
   public boolean addRider(IRider rider) {
      if (rider == null)
         return false;
        // check uniqueness first, so a rejected rider is not left in any index
      if (ridersById.findKey(rider.getId()))
         return false;
   
      ridersById.insert(rider.getId(), rider);
   
        // name index: BST inside a BST
      if (ridersByName.findKey(rider.getName())) {
         ridersByName.retrieve().insert(rider.getId(), rider);
      } else {
         IBST<Integer, IRider> inner = new BST<Integer, IRider>();
         inner.insert(rider.getId(), rider);
         ridersByName.insert(rider.getName(), inner);
      }
   
        // home city index: BST inside a BST
      if (ridersByHomeCity.findKey(rider.getHomeCity())) {
         ridersByHomeCity.retrieve().insert(rider.getId(), rider);
      } else {
         IBST<Integer, IRider> inner = new BST<Integer, IRider>();
         inner.insert(rider.getId(), rider);
         ridersByHomeCity.insert(rider.getHomeCity(), inner);
      }
      return true;
   }

    // Returns null if not found.
   public IRider searchRiderById(int riderId) {
      if (ridersById.findKey(riderId))
         return ridersById.retrieve();
      return null;
   }

    // Riders with this exact name, sorted by ID.
   public LinkedList<IRider> searchRidersByName(String fullName) {
      if (ridersByName.findKey(fullName))
         return ridersByName.retrieve().inOrder();
      return new LinkedList<IRider>();
   }

    // Riders from this home city, sorted by ID.
   public LinkedList<IRider> searchRidersByHomeCity(String homeCity) {
      if (ridersByHomeCity.findKey(homeCity))
         return ridersByHomeCity.retrieve().inOrder();
      return new LinkedList<IRider>();
   }

    // All riders, sorted by ID.
   public LinkedList<IRider> getAllRiders() {
      return ridersById.inOrder();
   }

    // Drivers of the vehicle type whose schedule has no ride overlapping the slot, sorted by ID.
   public LinkedList<IDriver> findAvailableDrivers(ITimeSlot timeSlot, VehicleType vehicleType) {
      LinkedList<IDriver> result = new LinkedList<IDriver>();
      if (!driversByVehicleType.findKey(vehicleType))
         return result;
   
      LinkedList<IDriver> drivers = driversByVehicleType.retrieve().inOrder();
      if (drivers.empty() == false) {
         drivers.findFirst();
         while (drivers.last() == false) {
            IDriver driver = drivers.retrieve();
                // findKey is true only if some ride overlaps the slot
            if (driver.getSchedule().findKey(timeSlot) == false)
               result.insert(driver);
            drivers.findNext();
         }
         IDriver driver = drivers.retrieve();   // last driver
         if (driver.getSchedule().findKey(timeSlot) == false)
            result.insert(driver);
      }
      return result;
   }

    // ================================================================
    // Tree statistics (Jouri)
    // ================================================================

   public int nbKeyCompRiderById(int riderId) {
      return ridersById.nbKeyComp(riderId);
   }

    // size() of the index (outer BST for a BST inside a BST)
   public int indexSize(IndexName index) {
      switch (index) {
         case RIDERS_BY_ID:             
            return ridersById.size();
         case RIDERS_BY_NAME:           
            return ridersByName.size();
         case RIDERS_BY_HOME_CITY:      
            return ridersByHomeCity.size();
         case DRIVERS_BY_ID:            
            return driversById.size();
         case DRIVERS_BY_PLATE:         
            return driversByPlate.size();
         case DRIVERS_BY_VEHICLE_TYPE:  
            return driversByVehicleType.size();
         case RIDES_BY_ID:              
            return ridesById.size();
         case RIDES_BY_PICKUP_LOCATION: 
            return ridesByPickupLocation.size();
         case RIDES_BY_PICKUP_TIME:     
            return ridesByPickupTime.size();
         default:                       
            return 0;
      }
   }

    // height() of the index (outer BST for a BST inside a BST)
   public int indexHeight(IndexName index) {
      switch (index) {
         case RIDERS_BY_ID:             
            return ridersById.height();
         case RIDERS_BY_NAME:           
            return ridersByName.height();
         case RIDERS_BY_HOME_CITY:      
            return ridersByHomeCity.height();
         case DRIVERS_BY_ID:            
            return driversById.height();
         case DRIVERS_BY_PLATE:         
            return driversByPlate.height();
         case DRIVERS_BY_VEHICLE_TYPE:  
            return driversByVehicleType.height();
         case RIDES_BY_ID:              
            return ridesById.height();
         case RIDES_BY_PICKUP_LOCATION: 
            return ridesByPickupLocation.height();
         case RIDES_BY_PICKUP_TIME:     
            return ridesByPickupTime.height();
         default:                       
            return 0;
      }
   }


    // VehicleType.valueOf(type); count drivers added with addDriver; -1 if no file.
   public int loadDriversFromCSV(String driversFilePath) {
      try {
         Scanner file = new Scanner(new File(driversFilePath));
         int count = 0;
         while (file.hasNextLine()) {
            String line = file.nextLine().trim();
            if (line.length() == 0)
               continue;
            String[] f = line.split(",");
            try {
               IDriver driver = new Driver(Integer.parseInt(f[0].trim()), f[1].trim(),
                            f[2].trim(), f[3].trim(), VehicleType.valueOf(f[4].trim()));
               if (addDriver(driver))
                  count++;
            } catch (Exception e) {
                    // Skip this line if its data is invalid.
            }
         }
         file.close();
         balanceDrivers();
         return count;
      } catch (FileNotFoundException e) {
         return -1;
      }
   }

    // (BST inside a BST, same steps as ridersByHomeCity in addRider).
   public boolean addDriver(IDriver driver) {
      if (driver == null)
         return false;
        // check uniqueness first, so a rejected driver is not left in any index
      if (driversById.findKey(driver.getId()))
         return false;
      if (driversByPlate.findKey(driver.getVehiclePlate()))
         return false;
   
      driversById.insert(driver.getId(), driver);
      driversByPlate.insert(driver.getVehiclePlate(), driver);
   
        // vehicle type index: BST inside a BST
      if (driversByVehicleType.findKey(driver.getVehicleType())) {
         driversByVehicleType.retrieve().insert(driver.getId(), driver);
      } else {
         IBST<Integer, IDriver> inner = new BST<Integer, IDriver>();
         inner.insert(driver.getId(), driver);
         driversByVehicleType.insert(driver.getVehicleType(), inner);
      }
      return true;
   }

    //  findKey + retrieve on driversById, null if not found.
   public IDriver searchDriverById(int driverId) {
      if (driversById.findKey(driverId))
         return driversById.retrieve();
      return null;
   }

    //  inner BST of driversByVehicleType, inOrder().
   public LinkedList<IDriver> searchDriversByVehicleType(VehicleType vehicleType) {
      if (vehicleType != null && driversByVehicleType.findKey(vehicleType))
         return driversByVehicleType.retrieve().inOrder();
      return new LinkedList<IDriver>();
   }

   public LinkedList<IDriver> getAllDrivers() {
      return driversById.inOrder();
   }

    // Inserts a newly scheduled ride into the three ride indexes.
   private void addRideToIndexes(IRide ride) {
      int id = ride.getRideId();
      ridesById.insert(id, ride);
   
        // pickup location index: BST inside a BST
      String location = ride.getPickupLocation();
      if (ridesByPickupLocation.findKey(location)) {
         ridesByPickupLocation.retrieve().insert(id, ride);
      } else {
         IBST<Integer, IRide> inner = new BST<Integer, IRide>();
         inner.insert(id, ride);
         ridesByPickupLocation.insert(location, inner);
      }
   
        // pickup date/time index: BST inside a BST
      IDateTime pickupTime = ride.getTimeSlot().getStart();
      if (ridesByPickupTime.findKey(pickupTime)) {
         ridesByPickupTime.retrieve().insert(id, ride);
      } else {
         IBST<Integer, IRide> inner = new BST<Integer, IRide>();
         inner.insert(id, ride);
         ridesByPickupTime.insert(pickupTime, inner);
      }
   }

   public int schedulePrivateRide(String pickupLocation, String dropoffLocation,
                                   ITimeSlot timeSlot, int riderId, int driverId) {
      if (pickupLocation == null || dropoffLocation == null || timeSlot == null)
         return -1;
   
      IRider rider = searchRiderById(riderId);
      IDriver driver = searchDriverById(driverId);
      if (rider == null || driver == null)
         return -1;
   
        // findKey is true only if some ride overlaps the slot
      if (rider.getSchedule().findKey(timeSlot) || driver.getSchedule().findKey(timeSlot))
         return -1;
   
      IRide ride = new PrivateRide(nextRideId, pickupLocation, dropoffLocation,
                timeSlot, rider, driver);
      nextRideId++; // an ID is used only by a ride that was scheduled
   
      addRideToIndexes(ride);
      rider.getSchedule().insert(timeSlot, ride);
      driver.getSchedule().insert(timeSlot, ride);
      return ride.getRideId();
   }

    
   public int scheduleSharedRide(String pickupLocation, String dropoffLocation,
                                  ITimeSlot timeSlot, int[] riderIds, int driverId) {
      if (pickupLocation == null || dropoffLocation == null
                || timeSlot == null || riderIds == null || riderIds.length < 2)
         return -1;
   
      IDriver driver = searchDriverById(driverId);
      if (driver == null || driver.getSchedule().findKey(timeSlot))
         return -1;
   
        // First pass: check every rider. A temporary BST detects duplicate IDs.
      IRider[] riders = new IRider[riderIds.length];
      IBST<Integer, Integer> seen = new BST<Integer, Integer>();
      for (int i = 0; i < riderIds.length; i++) {
         if (!seen.insert(riderIds[i], riderIds[i]))
            return -1; // duplicate rider ID
         riders[i] = searchRiderById(riderIds[i]);
         if (riders[i] == null || riders[i].getSchedule().findKey(timeSlot))
            return -1; // unknown rider, or rider busy during the slot
      }
   
        // Second pass: everything is valid, so create and register the ride.
      ISharedRide ride = new SharedRide(nextRideId, pickupLocation, dropoffLocation,
                timeSlot, driver);
      nextRideId++;
   
      for (int i = 0; i < riders.length; i++) {
         ride.addParticipant(riders[i]);
         riders[i].getSchedule().insert(timeSlot, ride);
      }
      driver.getSchedule().insert(timeSlot, ride);
      addRideToIndexes(ride);
      return ride.getRideId();
   }
    // Find rides from one pickup location
   public LinkedList<IRide> searchRidesByPickupLocation(String pickupLocation) {
      LinkedList<IRide> result = new LinkedList<IRide>();
      if (ridesByPickupLocation.findKey(pickupLocation)) {
         IBST<Integer, IRide> innerTree = ridesByPickupLocation.retrieve();
         result = innerTree.inOrder();
      }
      return result;
   }

    // Find rides using the riders' schedules, without duplicate rides
   public LinkedList<IRide> searchRidesByRiderName(String riderName) {
      LinkedList<IRide> result = new LinkedList<IRide>();
      IBST<Integer, IRide> foundRides = new BST<Integer, IRide>();
      if (ridersByName.findKey(riderName)) {
         IBST<Integer, IRider> matchingRiders = ridersByName.retrieve();
         LinkedList<IRider> ridersList = matchingRiders.inOrder();
         if (!ridersList.empty()) {
            ridersList.findFirst();
            while (true) {
               IRider rider = ridersList.retrieve();
               LinkedList<IRide> riderRides = rider.getSchedule().inOrder();
               if (!riderRides.empty()) {
                  riderRides.findFirst();
                  while (true) {
                     IRide ride = riderRides.retrieve();
                     foundRides.insert(ride.getRideId(), ride);
                     if (riderRides.last()) 
                        break;
                     riderRides.findNext();
                  }
               }
               if (ridersList.last()) 
                  break;
               ridersList.findNext();
            }
         }
      }
      result = foundRides.inOrder();
      return result;
   }

    // Return participants only when this is a shared ride
   public LinkedList<IRider> getSharedRideParticipants(int rideId) {
      LinkedList<IRider> result = new LinkedList<IRider>();
      if (!ridesById.findKey(rideId)) 
         return result;
      IRide ride = ridesById.retrieve();
      if (ride instanceof ISharedRide) {
         ISharedRide sharedRide = (ISharedRide) ride;
         result = sharedRide.getParticipants();
      }
      return result;
   }

    // Return all rides sorted by pickup location
   public LinkedList<IRide> getAllRidesAlphabetically() {
      return collectRides(ridesByPickupLocation.inOrder());
   }

// Get rides between the two pickup times
   public LinkedList<IRide> searchRidesByPickupTimeRange(IDateTime from, IDateTime to) {
      return collectRides(ridesByPickupTime.rangeSearch(from, to));
   }

// Collect all rides from the inner trees
   private LinkedList<IRide> collectRides(LinkedList<IBST<Integer, IRide>> trees) {
      LinkedList<IRide> result = new LinkedList<IRide>();
   
    // Check if there are any trees
      if (trees.empty())
         return result;
   
      trees.findFirst();
   
      while (true) {
         IBST<Integer, IRide> innerTree = trees.retrieve();
         LinkedList<IRide> rides = innerTree.inOrder();
      
        // Add the rides if the inner tree is not empty
         if (!rides.empty()) {
            rides.findFirst();
         
            while (true) {
               result.insert(rides.retrieve());
            
               if (rides.last()) 
                  break;
               rides.findNext();
            }
         }
      
         if (trees.last()) 
            break;
         trees.findNext();
      }
   
      return result;
   }

    // Cancel a ride and remove it from schedules and indexes
   public boolean cancelRide(int rideId) {
   
    // Check if the ride exists
      if (!ridesById.findKey(rideId))
         return false;
   
      IRide ride = ridesById.retrieve();
   
      removeRideFromSchedules(ride);
      removeRideFromIndexes(ride);
   
      return true;
   }

// Remove the ride from the driver and riders schedules
   private void removeRideFromSchedules(IRide ride) {
      ITimeSlot slot = ride.getTimeSlot();
   
    // Remove the ride from the driver schedule
      ride.getDriver().getSchedule().removeKey(slot);
   
    // If it is a private ride, remove it from the rider schedule
      if (ride instanceof IPrivateRide) {
         IRider rider = ((IPrivateRide) ride).getRider();
         rider.getSchedule().removeKey(slot);
      
      // If it is a shared ride, remove it from all participants schedules
      } else if (ride instanceof ISharedRide) {
         LinkedList<IRider> participants =
                ((ISharedRide) ride).getParticipants();
      
         if (!participants.empty()) {
            participants.findFirst();
         
            while (true) {
               participants.retrieve().getSchedule().removeKey(slot);
            
               if (participants.last()) 
                  break;
               participants.findNext();
            }
         }
      }
   }

// Remove the ride from all three ride indexes
   private void removeRideFromIndexes(IRide ride) {
      int rideId = ride.getRideId();
      String location = ride.getPickupLocation();
      IDateTime pickupTime = ride.getTimeSlot().getStart();
   
    // Remove the ride from the pickup location index
      if (ridesByPickupLocation.findKey(location)) {
         IBST<Integer, IRide> innerTree =
                ridesByPickupLocation.retrieve();
      
         innerTree.removeKey(rideId);
      
        // Remove the location if its inner tree is empty
         if (innerTree.empty())
            ridesByPickupLocation.removeKey(location);
      }
   
    // Remove the ride from the pickup time index
      if (ridesByPickupTime.findKey(pickupTime)) {
         IBST<Integer, IRide> innerTree =
                ridesByPickupTime.retrieve();
      
         innerTree.removeKey(rideId);
      
        // Remove the pickup time if its inner tree is empty
         if (innerTree.empty())
            ridesByPickupTime.removeKey(pickupTime);
      }
   
    // Remove the ride from the ride ID index
      ridesById.removeKey(rideId);
   }

    // Remove a rider and update their rides
   public boolean removeRider(int riderId) {
   
    // Check if the rider exists
      if (!ridersById.findKey(riderId))
         return false;
   
      IRider rider = ridersById.retrieve();
   
      handleRiderRides(rider);
      removeRiderFromIndexes(rider);
   
      return true;
   }

// Handle all rides in the rider schedule
   private void handleRiderRides(IRider rider) {
      int riderId = rider.getId();
      LinkedList<IRide> riderRides = rider.getSchedule().inOrder();
   
    // Check if the rider has any rides
      if (!riderRides.empty()) {
         riderRides.findFirst();
      
         while (true) {
            IRide ride = riderRides.retrieve();
         
            // Cancel the ride if it is private
            if (ride instanceof IPrivateRide) {
               cancelRide(ride.getRideId());
            
            // Remove the rider if it is a shared ride
            } else if (ride instanceof ISharedRide) {
               ISharedRide sharedRide = (ISharedRide) ride;
            
               sharedRide.removeParticipantById(riderId);
               rider.getSchedule().removeKey(ride.getTimeSlot());
            
                // Cancel the shared ride if no riders are left
               if (sharedRide.isEmpty())
                  cancelRide(ride.getRideId());
            }
         
            if (riderRides.last()) 
               break;
            riderRides.findNext();
         }
      }
   }

// Remove the rider from all three rider indexes
   private void removeRiderFromIndexes(IRider rider) {
      int riderId = rider.getId();
      String name = rider.getName();
      String city = rider.getHomeCity();
   
    // Remove the rider from the name index
      if (ridersByName.findKey(name)) {
         IBST<Integer, IRider> nameTree = ridersByName.retrieve();
      
         nameTree.removeKey(riderId);
      
        // Remove the name if its inner tree is empty
         if (nameTree.empty())
            ridersByName.removeKey(name);
      }
   
    // Remove the rider from the home city index
      if (ridersByHomeCity.findKey(city)) {
         IBST<Integer, IRider> cityTree = ridersByHomeCity.retrieve();
      
         cityTree.removeKey(riderId);
      
        // Remove the city if its inner tree is empty
         if (cityTree.empty())
            ridersByHomeCity.removeKey(city);
      }
   
    // Remove the rider from the rider ID index
      ridersById.removeKey(riderId);
   }

    // Cancel the driver's rides, then remove the driver from indexes.
   public boolean removeDriver(int driverId) {
      if (!driversById.findKey(driverId)) 
         return false;
      IDriver driver = driversById.retrieve();
      LinkedList<IRide> driverRides = driver.getSchedule().inOrder();
      if (!driverRides.empty()) {
         driverRides.findFirst();
         while (true) {
            IRide ride = driverRides.retrieve();
            cancelRide(ride.getRideId());
            if (driverRides.last()) 
               break;
            driverRides.findNext();
         }
      }
      String plate = driver.getVehiclePlate();
      VehicleType type = driver.getVehicleType();
      if (driversByVehicleType.findKey(type)) {
         IBST<Integer, IDriver> innerTree = driversByVehicleType.retrieve();
         innerTree.removeKey(driverId);
         if (innerTree.empty()) driversByVehicleType.removeKey(type);
      }
      driversByPlate.removeKey(plate);
      driversById.removeKey(driverId);
      return true;
   }

    // Read the CSV in order and count successful rides
   public int loadRidesFromCSV(String ridesFilePath) {
      try {
         Scanner file = new Scanner(new File(ridesFilePath));
         int count = 0;
      
         while (file.hasNextLine()) {
            String[] f = file.nextLine().split(",");
         
            try {
                // Create the time slot
               IDateTime pickupTime = parseDateTime(f[2]);
               IDateTime dropoffTime = parseDateTime(f[3]);
               ITimeSlot timeSlot = new TimeSlot(pickupTime, dropoffTime);
            
               int driverId = Integer.parseInt(f[5].trim());
               String[] ids = f[6].split(";");
               int rideId = -1;
            
                // Schedule a private ride
               if (f[0].trim().equals("PRIVATE")) {
                  int riderId = Integer.parseInt(ids[0].trim());
               
                  rideId = schedulePrivateRide(f[1].trim(),
                            f[4].trim(), timeSlot, riderId, driverId);
               
                // Schedule a shared ride
               } else if (f[0].trim().equals("SHARED")) {
                  int[] riderIds = new int[ids.length];
               
                  for (int i = 0; i < ids.length; i++)
                     riderIds[i] = Integer.parseInt(ids[i].trim());
               
                  rideId = scheduleSharedRide(f[1].trim(),
                            f[4].trim(), timeSlot, riderIds, driverId);
               }
            
                // Count the ride if it was scheduled successfully
               if (rideId != -1)
                  count++;
            
            } catch (Exception e) {
            // Skip this line if its data is invalid.
            
            }
         }
      
         file.close();
         balanceRides();
         return count;
      
      } catch (FileNotFoundException e) {
        // Return -1 if the file is not found
         return -1;
      }
   }

// Convert the date and time from the CSV to a DateTime object
   private IDateTime parseDateTime(String text) {
      String[] date = text.trim().split("[/ :]");
   
      return new DateTime(
            Integer.parseInt(date[2]),
            Integer.parseInt(date[0]),
            Integer.parseInt(date[1]),
            Integer.parseInt(date[3]),
            Integer.parseInt(date[4]));
   }
   
   // Balance the riders ID tree
   private void balanceRiders() {
      LinkedList<IRider> sorted = ridersById.inOrder();
      IRider[] items = new IRider[ridersById.size()];
   
    // Copy the riders into the array
      if (!sorted.empty()) {
         sorted.findFirst();
      
         for (int i = 0; i < items.length; i++) {
            items[i] = sorted.retrieve();
         
            if (!sorted.last())
               sorted.findNext();
         }
      }
   
      ridersById = new BST<Integer, IRider>();
      insertBalancedRiders(items, 0, items.length - 1);
   }

// Insert riders starting from the middle
   private void insertBalancedRiders(IRider[] items, int low, int high) {
      if (low <= high) {
         int mid = (low + high) / 2;
      
         ridersById.insert(items[mid].getId(), items[mid]);
      
         insertBalancedRiders(items, low, mid - 1);
         insertBalancedRiders(items, mid + 1, high);
      }
   }

// Balance the drivers ID tree
   private void balanceDrivers() {
      LinkedList<IDriver> sorted = driversById.inOrder();
      IDriver[] items = new IDriver[driversById.size()];
   
    // Copy the drivers into the array
      if (!sorted.empty()) {
         sorted.findFirst();
      
         for (int i = 0; i < items.length; i++) {
            items[i] = sorted.retrieve();
         
            if (!sorted.last())
               sorted.findNext();
         }
      }
   
      driversById = new BST<Integer, IDriver>();
      insertBalancedDrivers(items, 0, items.length - 1);
   }

// Insert drivers starting from the middle
   private void insertBalancedDrivers(IDriver[] items, int low, int high) {
      if (low <= high) {
         int mid = (low + high) / 2;
      
         driversById.insert(items[mid].getId(), items[mid]);
      
         insertBalancedDrivers(items, low, mid - 1);
         insertBalancedDrivers(items, mid + 1, high);
      }
   }

// Balance the rides ID tree
   private void balanceRides() {
      LinkedList<IRide> sorted = ridesById.inOrder();
      IRide[] items = new IRide[ridesById.size()];
   
    // Copy the rides into the array
      if (!sorted.empty()) {
         sorted.findFirst();
      
         for (int i = 0; i < items.length; i++) {
            items[i] = sorted.retrieve();
         
            if (!sorted.last())
               sorted.findNext();
         }
      }
   
      ridesById = new BST<Integer, IRide>();
      insertBalancedRides(items, 0, items.length - 1);
   }

// Insert rides starting from the middle
   private void insertBalancedRides(IRide[] items, int low, int high) {
      if (low <= high) {
         int mid = (low + high) / 2;
      
         ridesById.insert(items[mid].getRideId(), items[mid]);
      
         insertBalancedRides(items, low, mid - 1);
         insertBalancedRides(items, mid + 1, high);
      }
   }

}
