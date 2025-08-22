import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Utils {
    public static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Scanner sc = new Scanner(System.in);

    public static LocalDate parseDate(String s) {
        try {
            return LocalDate.parse(s, DF);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine();
    }

    public static int readInt(String prompt) {
        while (true) {
            try {
                String l = readLine(prompt);
                return Integer.parseInt(l.trim());
            } catch (Exception e) {
                System.out.println("Invalid integer. Try again.");
            }
        }
    }

    public static double readDouble(String prompt) {
        while (true) {
            try {
                String l = readLine(prompt);
                return Double.parseDouble(l.trim());
            } catch (Exception e) {
                System.out.println("Invalid number. Try again.");
            }
        }
    }
}
