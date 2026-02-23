import java.io.BufferedWriter;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;

public class LogManager {

    private static final String LOG_DIR  = "logs";
    private static final String LOG_FILE = LOG_DIR + "/swiftbot_history.log";
    private static final String HEX_FILE = LOG_DIR + "/sorted_hex_codes.txt";

    // Accumulates every valid hex code scanned during the session
    private static final ArrayList<String> scannedHexCodes = new ArrayList<>();

    // ---- General timestamped logger ----
    public static synchronized void log(String msg) {
        try {
            Files.createDirectories(Path.of(LOG_DIR));
        } catch (Exception ignored) {}

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(LOG_FILE, true))) {
            bw.write("[" + LocalDateTime.now() + "] " + msg);
            bw.newLine();
        } catch (Exception e) {
            System.err.println("LogManager write error: " + e.getMessage());
        }
    }

    // ---- Add a valid hex code to the session list ----
    public static synchronized void addHex(String hexCode) {
        scannedHexCodes.add(hexCode.toUpperCase());
        log("Hex recorded: " + hexCode.toUpperCase());
    }

    // ---- Sort all recorded hex codes and write them to the output file ----
    // Called when the user exits the application.
    public static synchronized void writeSortedHex() {
        try {
            Files.createDirectories(Path.of(LOG_DIR));
            Collections.sort(scannedHexCodes);      // alphabetic / hex-ascending sort

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(HEX_FILE, false))) {
                bw.write("=== Hex Codes Scanned This Session (Sorted Ascending) ===");
                bw.newLine();
                if (scannedHexCodes.isEmpty()) {
                    bw.write("(none)");
                    bw.newLine();
                } else {
                    for (String code : scannedHexCodes) {
                        bw.write(code);
                        bw.newLine();
                    }
                }
            }
            log("writeSortedHex: wrote " + scannedHexCodes.size()
                + " code(s) to " + HEX_FILE);
            System.out.println("Sorted hex codes written to: " + HEX_FILE);
        } catch (Exception e) {
            System.err.println("LogManager writeSortedHex error: " + e.getMessage());
        }
    }
}
