import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

public class GuestManager {
    private List<Guest> guests = new ArrayList<>();
    private String guestDataPath = "src/data/guestInfo.dat";
    private RoomManager roomManager;

    public GuestManager(RoomManager rm) {
        this.roomManager = rm;
    }

    public void loadGuests() {
        try {
            guests = FileHandler.loadGuests(guestDataPath);
            System.out.println("Loaded guests: " + guests.size());
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("No guest data found (or failed to load). Starting empty.");
            guests = new ArrayList<>();
        }
    }

    public void saveGuests() {
        try {
            FileHandler.saveGuests(guestDataPath, guests);
            System.out.println("Guests saved to " + guestDataPath);
        } catch (IOException e) {
            System.out.println("Failed to save guests: " + e.getMessage());
        }
    }

    public boolean addGuest(Guest g) {
        if (findByNationalId(g.getNationalId()) != null) return false;
        // check room exists
        Room r = roomManager.findById(g.getRoomId());
        if (r == null) throw new IllegalArgumentException("Room does not exist: " + g.getRoomId());
        // Kiểm tra overlap: không cho phép đặt trùng phòng trong cùng một khoảng thời gian
        for (Guest ex : guests) {
            if (!ex.getRoomId().equals(g.getRoomId())) continue; // Chỉ kiểm tra các booking cùng phòng
            LocalDate s1 = ex.getStartDate();
            LocalDate e1 = ex.getCheckoutDate();
            LocalDate s2 = g.getStartDate();
            LocalDate e2 = g.getCheckoutDate();
            // Nếu khoảng thời gian mới giao với bất kỳ booking nào đã có thì báo lỗi
            if (!(e2.isBefore(s1) || s2.isAfter(e1.minusDays(1)))) {
                // Nếu overlap, báo lỗi và không cho đặt
                throw new IllegalArgumentException("Room is already booked for overlapping dates.");
            }
        }
        guests.add(g);
        saveGuests(); // <-- Auto-save after add
        return true;
    }

    public Guest findByNationalId(String id) {
        for (Guest g : guests) if (g.getNationalId().equals(id)) return g;
        return null;
    }

    public List<Guest> searchByName(String q) {
        String low = q.toLowerCase();
        return guests.stream().filter(g -> g.getFullName().toLowerCase().contains(low)).collect(Collectors.toList());
    }

    public boolean deleteGuest(String nationalId) {
        Guest g = findByNationalId(nationalId);
        if (g == null) return false;
        if (!g.getStartDate().isAfter(LocalDate.now())) {
            // cannot delete started or past bookings
            return false;
        }
        guests.remove(g);
        // Tự động lưu vào file sau khi xóa guest
        saveGuests(); // <-- Auto-save after delete
        return true;
    }

    public List<Guest> getAllGuests() { return guests; }

    // revenue: count nights that fall within month/year and sum dailyRate
    public double revenueForMonth(int month, int year) {
        YearMonth ym = YearMonth.of(year, month);
        double total = 0.0;
        for (Guest g : guests) {
            Room r = roomManager.findById(g.getRoomId());
            if (r == null) continue; // skip
            LocalDate s = g.getStartDate();
            LocalDate e = g.getCheckoutDate(); // exclusive
            LocalDate cur = s;
            for (; cur.isBefore(e); cur = cur.plusDays(1)) {
                if (cur.getMonthValue() == month && cur.getYear() == year) total += r.getDailyRate();
            }
        }
        return total;
    }

    public Map<String, Double> revenueByRoomType(Integer month, Integer year) {
        Map<String, Double> map = new HashMap<>();
        for (Guest g : guests) {
            Room r = roomManager.findById(g.getRoomId());
            if (r == null) continue;
            double sum = 0.0;
            LocalDate s = g.getStartDate();
            LocalDate e = g.getCheckoutDate();
            for (LocalDate cur = s; cur.isBefore(e); cur = cur.plusDays(1)) {
                if (month != null && year != null) {
                    if (cur.getMonthValue() != month || cur.getYear() != year) continue;
                }
                sum += r.getDailyRate();
            }
            map.put(r.getType(), map.getOrDefault(r.getType(), 0.0) + sum);
        }
        return map;
    }

    /**
     * Returns a list of rooms that are available (not booked) for the given date range.
     */
    public List<Room> getAvailableRooms(LocalDate startDate, LocalDate endDate) {
        List<Room> available = new ArrayList<>();
        for (Room room : roomManager.getAllRooms()) {
            boolean isAvailable = true;
            for (Guest g : guests) {
                if (!g.getRoomId().equals(room.getId())) continue;
                LocalDate s1 = g.getStartDate();
                LocalDate e1 = g.getCheckoutDate();
                // Kiểm tra overlap: nếu phòng đã có khách đặt trùng/lấn với khoảng thời gian chọn thì không cho chọn
                if (!(endDate.isBefore(s1) || startDate.isAfter(e1.minusDays(1)))) {
                    isAvailable = false; // Nếu có overlap, phòng này không trống
                    break;
                }
            }
            if (isAvailable) available.add(room); // Chỉ thêm phòng thực sự trống
        }
        return available;
    }

    /**
     * Tìm kiếm khách có thời gian lưu trú giao với khoảng [from, to]
     */
    public List<Guest> searchByDateRange(LocalDate from, LocalDate to) {
        List<Guest> result = new ArrayList<>();
        for (Guest g : guests) {
            LocalDate guestStart = g.getStartDate();
            LocalDate guestEnd = g.getCheckoutDate().minusDays(1); // checkoutDate là exclusive
            // Nếu khoảng thời gian của khách giao với [from, to]
            if (!(guestEnd.isBefore(from) || guestStart.isAfter(to))) {
                result.add(g);
            }
        }
        return result;
    }
    
}