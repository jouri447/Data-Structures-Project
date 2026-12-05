import java.util.Scanner;

/**
 * Command-line menu of the Ride-Sharing System (Phase 2).
 * All console input and output is in this class; every option is carried
 * out by calling RideSharingSystem methods.
 * Date/times are entered as MM/DD/YYYY HH:MM.
 *
 * Usage:  java Main             (indexes keep the shape produced by file order)
 *         java Main balanced    (bonus: the ID indexes are rebuilt balanced
 *                                right after loading; see option 6)
 */
public class Main {

    private static Scanner input = new Scanner(System.in);

    // Concrete type so that the bonus method balanceIdIndexes() can be called
    private static RideSharingSystem system = new RideSharingSystem();

    public static void main(String[] args) {
        // Load the three files, in this order, and report how many records were added
        printLoad("Riders", system.loadRidersFromCSV("riders_100.csv"), "riders_100.csv");
        printLoad("Drivers", system.loadDriversFromCSV("drivers_30.csv"), "drivers_30.csv");
        printLoad("Rides", system.loadRidesFromCSV("rides_40.csv"), "rides_40.csv");

        // Bonus (report question 3): balance the rider-ID, driver-ID and ride-ID indexes
        if (args.length > 0 && args[0].equalsIgnoreCase("balanced")) {
            system.balanceIdIndexes();
            System.out.println("Bonus: rider-ID, driver-ID and ride-ID indexes rebuilt balanced "
                    + "(heights " + system.indexHeight(IndexName.RIDERS_BY_ID) + ", "
                    + system.indexHeight(IndexName.DRIVERS_BY_ID) + ", "
                    + system.indexHeight(IndexName.RIDES_BY_ID) + ").");
        }

        int choice;
        do {
            printMenu();
            choice = readInt("Enter your choice: ");
            System.out.println();
            switch (choice) {
                case 1:  listAllRiders();              break;
                case 2:  searchRiderById();            break;
                case 3:  searchRidersByHomeCity();     break;
                case 4:  listAllRidesAlphabetically(); break;
                case 5:  showSchedule();               break;
                case 6:  showIndexStatistics();        break;
                case 7:  addRider();                   break;
                case 8:  searchRidesByPickupTimeRange(); break;
                case 9:  findAvailableDrivers();       break;
                case 10: addRide();                    break;
                case 11: cancelRide();                 break;
                case 12: removeRider();                break;
                case 0:  System.out.println("Goodbye!"); break;
                default: System.out.println("Invalid choice, please enter a number from 0 to 12.");
            }
        } while (choice != 0);
    }

    private static void printLoad(String what, int count, String file) {
        if (count == -1)
            System.out.println(what + ": could not open " + file);
        else
            System.out.println(what + " loaded: " + count);
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("========== Ride-Sharing System ==========");
        System.out.println(" 1. List all riders");
        System.out.println(" 2. Search for a rider by ID (with key comparisons)");
        System.out.println(" 3. Search for riders by home city");
        System.out.println(" 4. List all rides alphabetically by pickup location");
        System.out.println(" 5. Show the schedule of a rider or a driver");
        System.out.println(" 6. Show size, height and smallest possible height of each index");
        System.out.println(" 7. Add a rider");
        System.out.println(" 8. List the rides whose pickup time falls in a range");
        System.out.println(" 9. Find available drivers of a vehicle type for a time slot");
        System.out.println("10. Add a ride (private or shared)");
        System.out.println("11. Cancel a ride");
        System.out.println("12. Remove a rider (and cascade to their rides)");
        System.out.println(" 0. Exit");
    }

    // ------------------------------------------------------------------ options

    // Option 1: all riders sorted by ID
    private static void listAllRiders() {
        printList(system.getAllRiders());
    }

    // Option 2: one rider by ID, and the number of key comparisons the search made
    private static void searchRiderById() {
        int id = readInt("Enter rider ID: ");
        IRider rider = system.searchRiderById(id);
        if (rider == null)
            System.out.println("No rider found with ID " + id + ".");
        else
            System.out.println(rider);
        System.out.println("Key comparisons: " + system.nbKeyCompRiderById(id));
    }

    // Option 3: riders from a home city (BST inside a BST)
    private static void searchRidersByHomeCity() {
        String city = readLine("Enter home city: ");
        printList(system.searchRidersByHomeCity(city));
    }

    // Option 4: all rides by pickup location, ties by ride ID
    private static void listAllRidesAlphabetically() {
        printList(system.getAllRidesAlphabetically());
    }

    // Option 5: the rides of a person's schedule BST, in time order
    private static void showSchedule() {
        String kind = readLine("Rider or driver? (R/D): ").toUpperCase();
        if (!kind.equals("R") && !kind.equals("D")) {
            System.out.println("Please enter R for rider or D for driver.");
            return;
        }
        int id = readInt("Enter ID: ");
        IPerson person;
        if (kind.equals("R"))
            person = system.searchRiderById(id);
        else
            person = system.searchDriverById(id);

        if (person == null) {
            System.out.println("No " + (kind.equals("R") ? "rider" : "driver") + " found with ID " + id + ".");
            return;
        }
        System.out.println("Schedule of " + person.getName() + ":");
        printList(person.getSchedule().inOrder());
    }

    // Option 6: size, height and smallest possible height of the nine indexes
    private static void showIndexStatistics() {
        IndexName[] indexes = IndexName.values();
        System.out.printf("%-26s %6s %8s %12s%n", "Index", "Size", "Height", "Min height");
        for (int i = 0; i < indexes.length; i++) {
            int size = system.indexSize(indexes[i]);
            int height = system.indexHeight(indexes[i]);
            System.out.printf("%-26s %6d %8d %12d%n", indexes[i], size, height, minHeight(size));
        }
    }

    // Smallest possible height ceil(log2(n + 1)): the smallest h with 2^h - 1 >= n
    private static int minHeight(int n) {
        int h = 0;
        long maxNodes = 0;          // a tree of height h holds at most 2^h - 1 nodes
        while (maxNodes < n) {
            h++;
            maxNodes = maxNodes * 2 + 1;
        }
        return h;
    }

    // Option 7: add a rider
    private static void addRider() {
        int id = readInt("Enter rider ID: ");
        String name = readLine("Enter full name: ");
        String email = readLine("Enter email: ");
        String phone = readLine("Enter phone number (10 digits): ");
        String city = readLine("Enter home city: ");
        try {
            IRider rider = new Rider(id, name, email, phone, city);
            if (system.addRider(rider))
                System.out.println("Rider added successfully.");
            else
                System.out.println("Failed: a rider with ID " + id + " already exists.");
        } catch (IllegalArgumentException e) {
            System.out.println("Failed: " + e.getMessage());
        }
    }

    // Option 8: rides whose pickup date/time is in [from, to]
    private static void searchRidesByPickupTimeRange() {
        IDateTime from = readDateTime("Enter start date/time (MM/DD/YYYY HH:MM): ");
        IDateTime to = readDateTime("Enter end date/time (MM/DD/YYYY HH:MM): ");
        printList(system.searchRidesByPickupTimeRange(from, to));
    }

    // Option 9: drivers of a vehicle type with no ride overlapping a slot
    private static void findAvailableDrivers() {
        VehicleType type = readVehicleType();
        ITimeSlot slot = readTimeSlot();
        if (slot != null)
            printList(system.findAvailableDrivers(slot, type));
    }

    // Option 10: add a private or a shared ride
    private static void addRide() {
        String kind = readLine("Private or shared ride? (P/S): ").toUpperCase();
        if (!kind.equals("P") && !kind.equals("S")) {
            System.out.println("Please enter P for private or S for shared.");
            return;
        }
        String pickup = readLine("Enter pickup location: ");
        String dropoff = readLine("Enter drop-off location: ");
        if (pickup.isEmpty() || dropoff.isEmpty()) {
            System.out.println("Failed: locations must not be empty.");
            return;
        }
        ITimeSlot slot = readTimeSlot();
        if (slot == null)
            return;

        int rideId;
        if (kind.equals("P")) {
            int riderId = readInt("Enter rider ID: ");
            int driverId = readInt("Enter driver ID: ");
            rideId = system.schedulePrivateRide(pickup, dropoff, slot, riderId, driverId);
        } else {
            String text = readLine("Enter rider IDs separated by spaces (at least two): ");
            String[] parts = text.trim().split("[ ,;]+");
            int[] riderIds = new int[parts.length];
            try {
                for (int i = 0; i < parts.length; i++)
                    riderIds[i] = Integer.parseInt(parts[i]);
            } catch (NumberFormatException e) {
                System.out.println("Failed: invalid rider IDs.");
                return;
            }
            int driverId = readInt("Enter driver ID: ");
            rideId = system.scheduleSharedRide(pickup, dropoff, slot, riderIds, driverId);
        }

        if (rideId == -1)
            System.out.println("Failed: unknown rider or driver, fewer than two or duplicate riders, "
                    + "or a schedule conflict.");
        else
            System.out.println("Ride added successfully. New ride ID: " + rideId);
    }

    // Option 11: cancel a ride by ID
    private static void cancelRide() {
        int rideId = readInt("Enter ride ID: ");
        if (system.cancelRide(rideId))
            System.out.println("Ride " + rideId + " cancelled successfully.");
        else
            System.out.println("Failed: no ride with ID " + rideId + ".");
    }

    // Option 12: remove a rider and cascade to their rides
    private static void removeRider() {
        int riderId = readInt("Enter rider ID: ");
        if (system.removeRider(riderId))
            System.out.println("Rider " + riderId + " removed successfully.");
        else
            System.out.println("Failed: no rider with ID " + riderId + ".");
    }

    // ------------------------------------------------------------ input/output helpers

    // Prints each element on its own line, or a "no results" message
    private static <T> void printList(LinkedList<T> list) {
        if (list.empty()) {
            System.out.println("No results.");
            return;
        }
        list.findFirst();
        while (true) {
            System.out.println(list.retrieve());
            if (list.last())
                break;
            list.findNext();
        }
    }

    // Reads one line; ends the program cleanly if the input is closed
    private static String readLine(String prompt) {
        System.out.print(prompt);
        if (!input.hasNextLine()) {
            System.out.println();
            System.out.println("Input closed. Goodbye!");
            System.exit(0);
        }
        return input.nextLine().trim();
    }

    // Asks again until a whole number is entered
    private static int readInt(String prompt) {
        while (true) {
            String text = readLine(prompt);
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    // Asks again until a valid date/time in the format MM/DD/YYYY HH:MM is entered
    private static IDateTime readDateTime(String prompt) {
        while (true) {
            String text = readLine(prompt);
            try {
                return DateTime.parse(text);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid date/time. Please use MM/DD/YYYY HH:MM.");
            }
        }
    }

    // Reads a pickup and a drop-off date/time; null (with a message) if pickup is not before drop-off
    private static ITimeSlot readTimeSlot() {
        IDateTime start = readDateTime("Enter pickup date/time (MM/DD/YYYY HH:MM): ");
        IDateTime end = readDateTime("Enter drop-off date/time (MM/DD/YYYY HH:MM): ");
        try {
            return new TimeSlot(start, end);
        } catch (IllegalArgumentException e) {
            System.out.println("Failed: the pickup date/time must be before the drop-off date/time.");
            return null;
        }
    }

    // Asks again until a valid vehicle type is entered
    private static VehicleType readVehicleType() {
        VehicleType[] types = VehicleType.values();
        String options = "";
        for (int i = 0; i < types.length; i++)
            options = options + (i > 0 ? ", " : "") + types[i];
        while (true) {
            String text = readLine("Enter vehicle type (" + options + "): ");
            try {
                return VehicleType.valueOf(text.toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid vehicle type.");
            }
        }
    }
}
