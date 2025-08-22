import java.io.IOException;
import java.util.*;

public class RoomManager {
    private Map<String, Room> rooms = new HashMap<>();
    private String roomsPath = "src/data/Active_Room_List.txt";
    private String invalidLog = "src/logs/invalid_rooms.log";

    public RoomManager() { }

    public void loadRoomsFromFile() {
        try {
            List<String> lines = FileHandler.readAllLines(roomsPath);
            int success = 0, fail = 0;
            for (String line : lines) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(";");
                if (parts.length < 6) {
                    FileHandler.appendLog(invalidLog, "Invalid columns: " + line);
                    fail++;
                    continue;
                }
                String id = parts[0].trim();
                String name = parts[1].trim();
                String type = parts[2].trim();
                double rate;
                int cap;
                try {
                    rate = Double.parseDouble(parts[3].trim());
                    cap = Integer.parseInt(parts[4].trim());
                } catch (NumberFormatException nfe) {
                    FileHandler.appendLog(invalidLog, "Invalid number: " + line);
                    fail++;
                    continue;
                }
                String furniture = parts[5].trim();
                if (rooms.containsKey(id)) {
                    FileHandler.appendLog(invalidLog, "Duplicate ID: " + line);
                    fail++;
                    continue;
                }
                try {
                    Room r = new Room(id, name, type, rate, cap, furniture);
                    rooms.put(id, r);
                    success++;
                } catch (IllegalArgumentException iae) {
                    FileHandler.appendLog(invalidLog, "Validation fail: " + iae.getMessage() + " => " + line);
                    fail++;
                }
            }
            System.out.printf("Loaded rooms: %d succeeded, %d failed.\n", success, fail);
        } catch (IOException e) {
            System.out.println("Rooms file not found at '" + roomsPath + "'. Create data/Active_Room_List.txt and try again.");
        }
    }

    public Collection<Room> getAllRooms() { return rooms.values(); }

    public Room findById(String id) { return rooms.get(id); }

    public List<Room> getVacantRooms(List<Guest> guests) {
        Set<String> occupied = new HashSet<>();
        for (Guest g : guests) occupied.add(g.getRoomId());
        List<Room> result = new ArrayList<>();
        for (Room r : rooms.values()) if (!occupied.contains(r.getId())) result.add(r);
        return result;
    }

    /**
     * Thêm phòng mới và tự động lưu vào file
     */
    public boolean addRoom(Room r) {
        if (rooms.containsKey(r.getId())) return false;
        rooms.put(r.getId(), r);
        saveRooms(); // <-- Auto-save after add
        return true;
    }

    /**
     * Lưu danh sách phòng vào file
     */
    public void saveRooms() {
        try {
            List<String> lines = new ArrayList<>();
            for (Room r : rooms.values()) {
                lines.add(String.format("%s; %s; %s; %.2f; %d; %s",
                    r.getId(), r.getName(), r.getType(), r.getDailyRate(), r.getCapacity(), r.getFurniture()));
            }
            FileHandler.writeAllLines(roomsPath, lines);
            System.out.println("Rooms saved to " + roomsPath);
        } catch (Exception e) {
            System.out.println("Failed to save rooms: " + e.getMessage());
        }
    }
}