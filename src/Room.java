
import java.util.Objects;

public class Room {
    private String id;
    private String name;
    private String type;
    private double dailyRate;
    private int capacity;
    private String furniture;
    private boolean occupied = false; // helper flag

    public Room(String id, String name, String type, double dailyRate, int capacity, String furniture) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Room ID required");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Room name required");
        if (type == null || type.isBlank()) throw new IllegalArgumentException("Room type required");
        if (dailyRate <= 0) throw new IllegalArgumentException("Daily rate must be > 0");
        if (capacity <= 0) throw new IllegalArgumentException("Capacity must be > 0");
        this.id = id.trim();
        this.name = name.trim();
        this.type = type.trim();
        this.dailyRate = dailyRate;
        this.capacity = capacity;
        this.furniture = furniture == null ? "" : furniture.trim();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getType() { return type; }
    public double getDailyRate() { return dailyRate; }
    public int getCapacity() { return capacity; }
    public String getFurniture() { return furniture; }

    public boolean isOccupied() { return occupied; }
    public void setOccupied(boolean occupied) { this.occupied = occupied; }

    @Override
    public String toString() {
        return String.format("%s | %s | %s | %.2f | %d | %s%s",
                id, name, type, dailyRate, capacity, furniture, (occupied ? " | OCCUPIED" : ""));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Room)) return false;
        Room room = (Room) o;
        return id.equals(room.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}