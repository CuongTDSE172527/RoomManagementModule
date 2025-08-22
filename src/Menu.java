import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class Menu {
    private RoomManager rm;
    private GuestManager gm;

    public Menu(RoomManager rm, GuestManager gm) {
        this.rm = rm; this.gm = gm;
    }

    public void loop() {
        String menu = "\n================== ROOM MANAGEMENT MENU =====================\n" +
                "|  1. Load rooms from file (data/Active_Room_List.txt)       |\n" +
                "|  2. Display all rooms                                      |\n" +
                "|  3. Display vacant rooms                                   |\n" +
                "|  4. Add guest booking                                      |\n" +
                "|  5. List bookings                                          |\n" +
                "|  6. Search booking by name                                 |\n" +
                "|  7. Search bookings by date range                          |\n" +
                "|  8. Add new room                                           |\n" + // Thêm dòng này
                "|  9. Delete a booking (only future bookings)                |\n" +
                "| 10. Monthly revenue report (MM/YYYY)                       |\n" +
                "| 11. Revenue by room type (optional month filter)           |\n" +
                "| 12. Save guests to file                                    |\n" +
                "|  0. Exit                                                   |\n" +
                "=============================================================";
        while (true) {
            System.out.println(menu);
            String choice = Utils.readLine("Choose option: ").trim();
            try {
                switch (choice) {
                    case "1" -> rm.loadRoomsFromFile();
                    case "2" -> displayAllRooms();
                    case "3" -> displayVacantRooms();
                    case "4" -> addBooking();
                    case "5" -> listBookings();
                    case "6" -> searchBookingByName();
                    case "7" -> searchBookingByDateRange();
                    case "8" -> addNewRoom(); // Thêm dòng này
                    case "9" -> deleteBooking();
                    case "10" -> monthlyRevenue();
                    case "11" -> revenueByType();
                    case "12" -> gm.saveGuests();
                    case "0" -> {
                        System.out.println("Bye."); return;
                    }
                    default -> System.out.println("Unknown option");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void displayAllRooms() {
        System.out.println("\n-------------------- ALL ROOMS ---------------------");
        System.out.printf("%-6s | %-18s | %-10s | %-8s | %-8s | %-30s\n", "ID", "Name", "Type", "Rate", "Cap.", "Furniture");
        System.out.println("---------------------------------------------------------------------------------------------");
        for (Room r : rm.getAllRooms()) {
            System.out.printf("%-6s | %-18s | %-10s | %8.2f | %8d | %-30s\n",
                r.getId(), r.getName(), r.getType(), r.getDailyRate(), r.getCapacity(), r.getFurniture());
        }
        System.out.println("---------------------------------------------------\n");
    }

    private void displayVacantRooms() {
        System.out.println("\n------------------- VACANT ROOMS ------------------");
        System.out.printf("%-6s | %-18s | %-10s | %-8s | %-8s | %-30s\n", "ID", "Name", "Type", "Rate", "Cap.", "Furniture");
        System.out.println("---------------------------------------------------------------------------------------------");
        List<Room> v = rm.getVacantRooms(gm.getAllGuests());
        if (v.isEmpty()) System.out.println("No vacant rooms.");
        for (Room r : v) {
            System.out.printf("%-6s | %-18s | %-10s | %8.2f | %8d | %-30s\n",
                r.getId(), r.getName(), r.getType(), r.getDailyRate(), r.getCapacity(), r.getFurniture());
        }
        System.out.println("---------------------------------------------------\n");
    }


    private void addBooking() {
        System.out.println("\n------------------- ADD GUEST BOOKING -------------------");
        String sstr = Utils.readLine("Start date (dd/MM/yyyy): ").trim();
        LocalDate sd = Utils.parseDate(sstr);
        String estr = Utils.readLine("End date (dd/MM/yyyy): ").trim();
        LocalDate ed = Utils.parseDate(estr);
        if (sd == null || ed == null || !ed.isAfter(sd)) {
            System.out.println("Invalid date range. End date must be after start date.");
            return;
        }
        int days = (int) (ed.toEpochDay() - sd.toEpochDay());
        System.out.println("Rental days: " + days);
        List<Room> availableRooms = gm.getAvailableRooms(sd, ed);
        if (availableRooms.isEmpty()) {
            System.out.println("No rooms available for the selected dates.");
            return;
        }
        System.out.println("Available rooms:");
        for (int i = 0; i < availableRooms.size(); i++) {
            System.out.printf("%d. %s\n", i + 1, availableRooms.get(i));
        }
        int roomChoice = -1;
        while (roomChoice < 1 || roomChoice > availableRooms.size()) {
            roomChoice = Utils.readInt("Choose room (number): ");
        }
        Room chosenRoom = availableRooms.get(roomChoice - 1);
        String roomId = chosenRoom.getId();
        String nid = Utils.readLine("National ID (digits): ").trim();
        String name = Utils.readLine("Full name: ").trim();
        String bstr = Utils.readLine("Birth date (dd/MM/yyyy): ").trim();
        LocalDate bd = Utils.parseDate(bstr);
        String gender = Utils.readLine("Gender: ").trim();
        String phone = Utils.readLine("Phone: ").trim();
        String cot = Utils.readLine("Co-tenant (or blank): ").trim();
        if (bd == null) { System.out.println("Invalid birth date. Aborting."); return; }
        Guest g = new Guest(nid, name, bd, gender, phone, roomId, days, sd, cot);
        boolean ok = gm.addGuest(g);
        if (ok) System.out.println("Booking added."); else System.out.println("Booking failed (duplicate national ID?).");
        System.out.println("---------------------------------------------------\n");
    }

    private void listBookings() {
        System.out.println("\n------------------- ALL BOOKINGS -------------------");
        System.out.printf("%-14s | %-20s | %-10s | %-10s | %-12s | %-6s | %-10s | %-10s | %-10s | %-15s\n",
            "NationalID", "Full Name", "BirthDate", "Gender", "Phone", "Room", "Days", "Start", "Checkout", "Co-tenant");
        System.out.println("------------------------------------------------------------------------------------------------------------------------------------------");
        for (Guest g : gm.getAllGuests()) System.out.println(formatGuestRow(g));
        System.out.println("---------------------------------------------------\n");
    }

    private String formatGuestRow(Guest g) {
        return String.format("%-14s | %-20s | %-10s | %-10s | %-12s | %-6s | %-10d | %-10s | %-10s | %-15s",
            g.getNationalId(), g.getFullName(),
            g.getBirthDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                g.getGender(), g.getPhone(), g.getRoomId(), g.getRentalDays(),
            g.getStartDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
            g.getCheckoutDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
            g.getCoTenant());
    }

    // Thay thế hàm searchBooking bằng searchBookingByName
    private void searchBookingByName() {
        System.out.println("\n----------------- SEARCH BOOKING BY NAME -----------------");
        String name = Utils.readLine("Enter (part of) guest name: ").trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }
        var list = gm.searchByName(name);
        if (list.isEmpty()) System.out.println("No bookings found.");
        else {
            System.out.printf("%-14s | %-20s | %-10s | %-10s | %-12s | %-6s | %-10s | %-10s | %-10s | %-15s\n",
                "NationalID", "Full Name", "BirthDate", "Gender", "Phone", "Room", "Days", "Start", "Checkout", "Co-tenant");
            System.out.println("------------------------------------------------------------------------------------------------------------------------------------------");
            for (Guest gg : list) System.out.println(formatGuestRow(gg));
        }
        System.out.println("---------------------------------------------------\n");
    }

    private void searchBookingByDateRange() {
        System.out.println("\n----------- SEARCH BOOKINGS BY DATE RANGE -----------");
        String fromStr = Utils.readLine("From date (dd/MM/yyyy): ").trim();
        String toStr = Utils.readLine("To date (dd/MM/yyyy): ").trim();
        LocalDate from = Utils.parseDate(fromStr);
        LocalDate to = Utils.parseDate(toStr);
        if (from == null || to == null || from.isAfter(to)) {
            System.out.println("Invalid date range.");
            return;
        }
        List<Guest> found = gm.searchByDateRange(from, to);
        if (found.isEmpty()) {
            System.out.println("No bookings found in this date range.");
        } else {
            System.out.printf("%-14s | %-20s | %-10s | %-10s | %-12s | %-6s | %-10s | %-10s | %-10s | %-15s\n",
                "NationalID", "Full Name", "BirthDate", "Gender", "Phone", "Room", "Days", "Start", "Checkout", "Co-tenant");
            System.out.println("------------------------------------------------------------------------------------------------------------------------------------------");
            for (Guest g : found) System.out.println(formatGuestRow(g));
        }
        System.out.println("---------------------------------------------------\n");
    }

    private void deleteBooking() {
        String nid = Utils.readLine("National ID: ").trim();
        boolean ok = gm.deleteGuest(nid);
        if (ok) System.out.println("Booking deleted."); else System.out.println("Cannot delete (not found or started/past).");
    }

    private void monthlyRevenue() {
        String in = Utils.readLine("Enter month/year (MM/YYYY): ").trim();
        try {
            String[] p = in.split("/");
            int m = Integer.parseInt(p[0]);
            int y = Integer.parseInt(p[1]);
            double rev = gm.revenueForMonth(m, y);
            System.out.printf("Revenue for %02d/%d = %.2f\n", m, y, rev);
        } catch (Exception e) {
            System.out.println("Invalid format.");
        }
    }

    private void revenueByType() {
        String opt = Utils.readLine("Filter by month? (Y/N): ").trim().toUpperCase();
        Integer m = null, y = null;
        if (opt.equals("Y")) {
            String in = Utils.readLine("Enter month/year (MM/YYYY): ").trim();
            try {
                String[] p = in.split("/");
                m = Integer.parseInt(p[0]); y = Integer.parseInt(p[1]);
            } catch (Exception e) { System.out.println("Invalid. Using no filter."); }
        }
        Map<String, Double> map = gm.revenueByRoomType(m, y);
        if (map.isEmpty()) System.out.println("No revenue data.");
        else for (var k : map.entrySet()) System.out.printf("%s: %.2f\n", k.getKey(), k.getValue());
    }

    // Thêm hàm mới
    private void addNewRoom() {
        System.out.println("\n------------------- ADD NEW ROOM -------------------");
        String id;
        while (true) {
            id = Utils.readLine("Room ID: ").trim();
            if (id.isEmpty()) {
                System.out.println("Room ID cannot be empty.");
                continue;
            }
            if (rm.findById(id) != null) {
                System.out.println("Room ID already exists. Please enter a different ID.");
                continue;
            }
            break;
        }
        String name = Utils.readLine("Room name: ").trim();
        String type = Utils.readLine("Room type: ").trim();
        double rate = Utils.readDouble("Daily rate: ");
        int cap = Utils.readInt("Capacity: ");
        String furniture = Utils.readLine("Furniture: ").trim();
        try {
            Room r = new Room(id, name, type, rate, cap, furniture);
            boolean ok = rm.addRoom(r);
            if (ok) System.out.println("Room added and saved to file.");
            else System.out.println("Room ID already exists."); // Trường hợp này gần như không xảy ra nữa
        } catch (Exception e) {
            System.out.println("Failed to add room: " + e.getMessage());
        }
        System.out.println("---------------------------------------------------\n");
    }
}
