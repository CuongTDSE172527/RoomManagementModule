public class Main {
    public static void main(String[] args) {
        RoomManager rm = new RoomManager();
        GuestManager gm = new GuestManager(rm);
        // try load data at start
        rm.loadRoomsFromFile();
        gm.loadGuests();
        Menu menu = new Menu(rm, gm);
        menu.loop();
    }
}