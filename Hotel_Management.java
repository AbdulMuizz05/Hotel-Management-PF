import java.io.*;
import java.time.LocalDateTime;
import java.util.*;

public class Hotel_Management 
{
    // Static Variables for Color
    public static final String RESET = "\u001B[0m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String CYAN = "\u001B[36m";

    // Static Scanner for user input
    static Scanner sc = new Scanner(System.in);

    // Static variables for user credentials and roles
    static String[] usernames = {"admin", "guest"};
    static String[] passwords = {"admin123", "guest123"};

    // admin or guest
    static String role = "";

    // Static variables for restaurant menu and prices
    static String[] menu = {
        "Coffee", "Chai", "Pizza", "Burger", "Chicken Karahi",
        "Biryani", "Sandwich", "Paratha Roll", "Juice", "Ice Cream"
    };
    static double[] prices = {
        150, 80, 1000, 300, 1200, 350, 200, 180, 200, 180
    };

    static double totalRestaurantRevenue = 0;

    // Static variables for room management
    static final int Max_rooms = 10;
    static boolean[] rooms = new boolean[Max_rooms];

    // Static variables for guest information
    static String[] guest_name = new String[Max_rooms];
    static int[] guest_age = new int[Max_rooms];
    static String[] room_type = new String[Max_rooms]; // Added for room types

    // Static variable for bookings and logs
    static String bookingsFile = "bookings.txt";
    private static final String logFile = "hotel.log";

    // Room types
    static String[] roomTypes = {"Suite", "Single Bed", "Double Bed"};


    // Main method to start the application  
    public static void main(String[] args) 
    {
        loadBookingsFromFile();
        for (int i = 0; i < Max_rooms; i++) {
            room_type[i] = "";
        }

        System.out.println(CYAN + "--------------------------");
        System.out.println("Welcome to Hill View Hotel!");
        System.out.println("--------------------------");
        System.out.println("Please login to continue");
        System.out.println("--------------------------");  
        System.out.println("1) Admin Login");
        System.out.println("2) Guest Login");
        System.out.println("Guest username: guest");
        System.out.println("Guest password: guest123");
        System.out.println("3) Exit" + RESET);
        System.out.println("--------------------------");
        login();
    }

    // Login Method
    public static void login() 
    {
        while (true) {
            System.out.print("Enter username (or 3 to exit): ");
            String user = sc.nextLine().trim();
            if (user.equals("3")) {
                Exit();
                return;
            }
            System.out.print("Enter password: ");
            String pass = sc.nextLine().trim();

            if (user.equals("admin") && pass.equals("admin123")) {
                role = "admin";
                MainMenu();
                break;
            } else if (user.equals("guest") && pass.equals("guest123")) {
                role = "guest";
                MainMenu();
                break;
            } else {
                System.out.println(RED + "Invalid Credentials!! Please Try again!" + RESET);
            }
        }
    }

    //Main Menu 
    public static void MainMenu() 
    {
        while (true) {
            displayMenu();
            System.out.print("Enter your choice: ");
            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                System.out.println(RED + "Invalid input. Please enter a number." + RESET);
                continue;
            }

            // Validate choice based on role
            if ((role.equals("admin") && (choice < 1 || choice > 8)) ||
                (role.equals("guest") && (choice < 1 || choice > 4))) {
                System.out.println(RED + "Invalid option. Please try again." + RESET);
                continue;
            }

            if (role.equals("admin")) {
                switch (choice) {
                    case 1: 
                        RoomBooking();
                        break;
                    case 2: 
                        Available_rooms(); 
                        break;
                    case 3: 
                        RestaurantBill(); 
                        break;
                    case 4: 
                        View_Bookings(); 
                        break;
                    case 5: 
                        cancelBooking(); 
                        break;
                    case 6: 
                        editBooking(); 
                        break;
                    case 7: 
                        viewReports(); 
                        break;
                    case 8: 
                        Exit(); 
                        return;
                    default: 
                        System.out.println(RED + "Invalid option" + RESET); 
                        break;
                }
            } else { // guest
                switch (choice) {
                    case 1: 
                        RoomBooking(); 
                        break;
                    case 2: 
                        Available_rooms(); 
                        break;
                    case 3: 
                        RestaurantBill(); 
                        break;
                    case 4: 
                        Exit(); 
                        return;
                    default: 
                        System.out.println(RED + "Invalid option" + RESET); 
                        break;
                }
            }
        }
    }

    // Display Menu
    public static void displayMenu() 
    {
        System.out.println(CYAN + "--------------------------");
        System.out.println("Hill View Hotel Menu"); 
        System.out.println("1) Room Booking");
        System.out.println("2) Available Rooms");
        System.out.println("3) Restaurant");
        if (role.equals("admin")) {
            System.out.println("4) View Bookings");
            System.out.println("5) Cancel Booking");
            System.out.println("6) Edit Booking");
            System.out.println("7) View Reports");
            System.out.println("8) Exit");
        } else {
            System.out.println("4) Exit");
        }
        System.out.println("--------------------------" + RESET);
    }

    //Room Booking
    public static void RoomBooking() 
    {
        System.out.print("Select the room number from (1 -" + Max_rooms + "): ");
        int room;
        try {
            room = Integer.parseInt(sc.nextLine());
        } catch (Exception e) {
            System.out.println(RED + "Invalid input. Please enter a number." + RESET);
            return;
        }
        if (room < 1 || room > Max_rooms) {
            System.out.println(RED + "Room not found. Please Enter a Valid Room Number!" + RESET);
            return;
        }
        room -= 1; // Adjust for 0-based index
        if (rooms[room]) {
            System.out.println(RED + "Room Already booked." + RESET);
            return;
        }

        // Room type selection
        System.out.println("Select room type:");
        for (int i = 0; i < roomTypes.length; i++) {
            System.out.println((i + 1) + ") " + roomTypes[i]);
        }
        int typeChoice;
        try {
            typeChoice = Integer.parseInt(sc.nextLine());
        } catch (Exception e) {
            System.out.println(RED + "Invalid input." + RESET);
            return;
        }
        if (typeChoice < 1 || typeChoice > roomTypes.length) {
            System.out.println(RED + "Invalid room type." + RESET);
            return;
        }
        room_type[room] = roomTypes[typeChoice - 1];

        System.out.print("Enter guest name: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println(RED + "Name cannot be empty" + RESET);
            return;
        }

        System.out.print("Enter guest age: ");
        int age;
        try {
            age = Integer.parseInt(sc.nextLine());
        } catch (Exception e) {
            System.out.println(RED + "Invalid age input." + RESET);
            return;
        }
        if (age < 18 || age > 100) {
            System.out.println(RED + "Invalid age" + RESET);
            return;
        }

        rooms[room] = true;
        guest_name[room] = name;
        guest_age[room] = age;
        saveBookingsToFile(room, name, age, room_type[room]);
        log("Room " + (room + 1) + " booked by " + name + ", Age: " + age + ", Type: " + room_type[room]);
        System.out.println(GREEN + "Room " + (room + 1) + " (" + room_type[room] + ") has been successfully booked for " + name + RESET);
    }

    //Available rooms
   public static void Available_rooms() {
    System.out.println("Available Rooms");
    boolean found = false;
    for (int i = 0; i < Max_rooms; i++) {
        if (!rooms[i]) {
            if (room_type[i] == null || room_type[i].isEmpty()) {
                System.out.println("Room " + (i + 1) + " (Not assigned) is available");
            } else {
                System.out.println("Room " + (i + 1) + " (" + room_type[i] + ") is available");
            }
            found = true;
        }
    }
    if (!found) {
        System.out.println("No rooms available.");
    }
}
    // Restaurant Billing
    public static void RestaurantBill() 
    {
        //Revenue
        double previousRevenue = 0;
    try {
        File revenueFile = new File("restaurant_revenue.txt");
        if (revenueFile.exists()) {
        Scanner fileScanner = new Scanner(revenueFile);
        if (fileScanner.hasNextDouble()) {
            previousRevenue = fileScanner.nextDouble();
        }
        fileScanner.close();
    }
    } 
    catch (IOException e) {
        System.out.println(RED + "Error reading restaurant revenue: " + e.getMessage() + RESET);
    }
        //Restaurant Menu
        System.out.println(CYAN + "Welcome To Hill View Restaurant" + RESET);
        System.out.println(CYAN + "-----------MENU-----------" + RESET);
        for (int i = 0; i < menu.length; i++) {
            System.out.println((i + 1) + ") " + menu[i] + "      Rs " + prices[i]);
        }
        System.out.println("--------------------------" + RESET);

        double total = 0;
        while (true) {
            System.out.print("What would you like to order? (Enter item number or 0 to finish): ");
            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                System.out.println(RED + "Invalid input. Please enter a number." + RESET);
                continue;
            }

            if (choice == 0) break;

            if (choice < 1 || choice > menu.length) {
                System.out.println(RED + "Invalid choice. Try again." + RESET);
                continue;
            }

            System.out.print("Specify the quantity for " + menu[choice - 1] + ": ");
            int qty;
            try {
                qty = Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                System.out.println(RED + "Invalid quantity." + RESET);
                continue;
            }

            if (qty < 1) {
                System.out.println(RED + "Quantity must be at least 1." + RESET);
                continue;
            }

            total += prices[choice - 1] * qty;
            log("Restaurant order: " + menu[choice - 1] + " x" + qty + " = Rs " + (prices[choice - 1] * qty));
        }

        double tax = total * 0.1; // 10% tax
        double netTotal = total + tax;
        totalRestaurantRevenue += netTotal;
        log("Restaurant bill processed: Rs " + netTotal);

        System.out.printf(GREEN + "Total amount = Rs.%.2f\n", total);
        System.out.printf("Tax (10%%) = Rs.%.2f\n", tax);
        System.out.printf("Net Total = Rs.%.2f\n" + RESET, netTotal);

        System.out.println(GREEN + "Thank you for dining with us!" + RESET);
        //Saving to revenue file
    try {
        double updatedRevenue = previousRevenue + netTotal;
        PrintWriter writer = new PrintWriter("restaurant_revenue.txt");
        writer.println("Total revenue generated till now: " + updatedRevenue);
        writer.close();
    }  
    catch (IOException e) {
    System.out.println(RED + "Error writing restaurant revenue: " + e.getMessage() + RESET);
        }
    }

    public static void saveBookingsToFile(int room, String name, int age, String type) 
    {
        try (FileWriter fw = new FileWriter(bookingsFile, true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {
            out.println("Room " + (room + 1) + " (" + type + ") booked by " + name + ", Age: " + age);
        } catch (IOException e) {
            System.out.println(RED + "Error saving booking: " + e.getMessage() + RESET);
        }
    }

    // View Bookings
    public static void View_Bookings() 
    {
        System.out.println(CYAN + "Current Bookings:" + RESET);
        for (int i = 0; i < Max_rooms; i++) {
            if (rooms[i]) { 
                System.out.println("Room " + (i + 1) + " (" + room_type[i] + ") is booked by " + guest_name[i] + ", Age: " + guest_age[i]);
            }
        }
    }

    // Method to Cancel Bookings
    public static void cancelBooking() 
    {
        System.out.print("Enter room number to cancel (1 - " + Max_rooms + "): ");
        int room;
        try {
            room = Integer.parseInt(sc.nextLine());
        } catch (Exception e) {
            System.out.println(RED + "Invalid input." + RESET);
            return;
        }
        if (room < 1 || room > Max_rooms || !rooms[room - 1]) {
            System.out.println(RED + "Invalid room number or room is not booked." + RESET);
            return;
        }

        room -= 1;
        log("Booking cancelled for room " + (room + 1) + " (" + room_type[room] + ")");
        rooms[room] = false;
        guest_name[room] = "";
        guest_age[room] = 0;
        room_type[room] = "";
        updateBookingsFile();
        System.out.println(GREEN + "Booking for Room " + (room + 1) + " has been cancelled." + RESET);
    }

        // to load data from file
    public static void loadBookingsFromFile() {
        try {
            File file = new File(bookingsFile);
            Scanner fileScanner = new Scanner(file);

            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();

                if (line.startsWith("Room")) {
                    // Example: Room 1 (Single) booked by Ali, Age: 22
                    int roomNumber = Integer.parseInt(line.split(" ")[1]) - 1;

                    String type = line.substring(line.indexOf('(') + 1, line.indexOf(')')).trim();
                    String name = line.substring(line.indexOf("by") + 3, line.indexOf(", Age:")).trim();
                    int age = Integer.parseInt(line.substring(line.indexOf("Age: ") + 5).trim());

                    rooms[roomNumber] = true;
                    room_type[roomNumber] = type;
                    guest_name[roomNumber] = name;
                    guest_age[roomNumber] = age;
                }
            }

            fileScanner.close();
        } catch (FileNotFoundException e) {
            System.out.println(RED + "No previous bookings found or file missing: " + e.getMessage() + RESET);
        } catch (Exception e) {
            System.out.println(RED + "Error reading bookings: " + e.getMessage() + RESET);
        }
    }

    public static void editBooking() 
    {
        System.out.print("Enter room number to edit (1 - " + Max_rooms + "): ");
        int room;
        try {
            room = Integer.parseInt(sc.nextLine()) - 1;
        } catch (Exception e) {
            System.out.println(RED + "Invalid input." + RESET);
            return;
        }
        if (room < 0 || room >= Max_rooms || !rooms[room]) {
            System.out.println(RED + "Invalid room or not booked." + RESET);
            return;
        }
        System.out.print("Enter new guest name: ");
        guest_name[room] = sc.nextLine().trim();
        System.out.print("Enter new guest age: ");
        try {
            guest_age[room] = Integer.parseInt(sc.nextLine());
        } catch (Exception e) {
            System.out.println(RED + "Invalid age input." + RESET);
            return;
        }
        log("Booking edited for room " + (room + 1) + " (" + room_type[room] + ")");
        updateBookingsFile();
        System.out.println(GREEN + "Booking updated for room " + (room + 1) + RESET);
    }

    // Method to update bookings.txt after cancel/edit
    public static void updateBookingsFile() 
    {
        try (PrintWriter out = new PrintWriter(new FileWriter(bookingsFile))) {
            for (int i = 0; i < Max_rooms; i++) {
                if (rooms[i]) {
                    out.println("Room " + (i + 1) + " (" + room_type[i] + ") booked by " + guest_name[i] + ", Age: " + guest_age[i]);
                }
            }
        } catch (IOException e) {
            System.out.println(RED + "Error updating bookings file: " + e.getMessage() + RESET);
        }
    }
    // Logs
    public static void log(String message) 
    {
        try (FileWriter fw = new FileWriter(logFile, true)) {
            String timestamp = LocalDateTime.now().toString();
            fw.write(timestamp + " - " + message + System.lineSeparator());
        } catch (IOException e) {
            System.err.println("Failed to write log: " + e.getMessage());
        }
    }

    // Reports
    public static void viewReports() 
    {
        int bookedCount = 0;
        for (boolean b : rooms) {
            if (b) bookedCount++;
        }
        double occupancyRate = (bookedCount * 100.0) / Max_rooms;

        System.out.println(CYAN + "----- Hotel Reports -----" + RESET);
        System.out.println("Total Booked Rooms: " + bookedCount);
        System.out.println("Occupancy Rate: " + String.format("%.2f", occupancyRate) + "%");
        System.out.printf("Restaurant Revenue: Rs. %.2f\n", totalRestaurantRevenue);
        System.out.println("--------------------------");
    }

    // exit
    public static void Exit() 
    {
        System.out.println(GREEN + "Thank you for visiting Hill View Hotel" + RESET);
        System.out.println(GREEN + "Have a great day!" + RESET);
        sc.close();
        System.exit(0);
    }
}