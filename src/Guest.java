import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class Guest implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nationalId; // unique
    private String fullName;
    private LocalDate birthDate;
    private String gender;
    private String phone;
    private String roomId;
    private int rentalDays;
    private LocalDate startDate;
    private String coTenant;

    public Guest(String nationalId, String fullName, LocalDate birthDate, String gender,
                 String phone, String roomId, int rentalDays, LocalDate startDate, String coTenant) {
        if (nationalId == null || !nationalId.matches("\\d{12}"))
            throw new IllegalArgumentException("National ID must be exactly 12 digits (CCCD)");
        if (fullName == null || fullName.isBlank()) throw new IllegalArgumentException("Full name required");
        if (birthDate == null) throw new IllegalArgumentException("Birth date required");
        if (gender == null || !gender.matches("(Nam|Nu)")) throw new IllegalArgumentException("Gender must be 'Nam' or 'Nu'");
        if (phone == null || phone.isBlank()) throw new IllegalArgumentException("Phone required");
        if (roomId == null || roomId.isBlank()) throw new IllegalArgumentException("Room ID required");
        if (rentalDays <= 0) throw new IllegalArgumentException("Rental days must be > 0");
        if (startDate == null) throw new IllegalArgumentException("Start date required");
        this.nationalId = nationalId.trim();
        this.fullName = fullName.trim();
        this.birthDate = birthDate;
        this.gender = gender == null ? "" : gender.trim();
        this.phone = phone.trim();
        this.roomId = roomId.trim();
        this.rentalDays = rentalDays;
        this.startDate = startDate;
        this.coTenant = coTenant == null ? "" : coTenant.trim();
    }

    public String getNationalId() { return nationalId; }
    public String getFullName() { return fullName; }
    public LocalDate getBirthDate() { return birthDate; }
    public String getGender() { return gender; }
    public String getPhone() { return phone; }
    public String getRoomId() { return roomId; }
    public int getRentalDays() { return rentalDays; }
    public LocalDate getStartDate() { return startDate; }
    public String getCoTenant() { return coTenant; }

    public LocalDate getCheckoutDate() {
        return startDate.plusDays(rentalDays);
    }

    public double totalCost(double roomDailyRate) {
        return roomDailyRate * rentalDays;
    }

    @Override
    public String toString() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return String.format("%s | %s | %s | %s | %s | Room:%s | Days:%d | Start:%s | Checkout:%s | Cotenant:%s",
                nationalId, fullName, birthDate.format(f), gender, phone, roomId, rentalDays, startDate.format(f), getCheckoutDate().format(f), coTenant);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Guest)) return false;
        Guest guest = (Guest) o;
        return nationalId.equals(guest.nationalId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nationalId);
    }
}