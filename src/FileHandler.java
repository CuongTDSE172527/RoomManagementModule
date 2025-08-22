import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {
    public static List<String> readAllLines(String path) throws IOException {
        return Files.readAllLines(Path.of(path));
    }

    public static void appendLog(String path, String line) {
        try {
            Files.createDirectories(Path.of(path).getParent());
            Files.writeString(Path.of(path), line + System.lineSeparator(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Failed to write log: " + e.getMessage());
        }
    }

    public static void saveGuests(String path, List<Guest> guests) throws IOException {
        Files.createDirectories(Path.of(path).getParent());
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path))) {
            oos.writeObject(guests);
        }
    }

    public static List<Guest> loadGuests(String path) throws IOException, ClassNotFoundException {
        File f = new File(path);
        if (!f.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(path))) {
            Object obj = ois.readObject();
            return (List<Guest>) obj;
        }
    }

    public static void writeAllLines(String path, List<String> lines) throws IOException {
        Files.createDirectories(Path.of(path).getParent());
        Files.write(Path.of(path), lines);
    }
}