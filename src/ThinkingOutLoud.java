import java.util.*;
import swiftbot.*;

// Exploratory helper — written like a dev thinking out loud while solving the QR->dance task
public class Main {

    private static final String RESET  = "\u001B[0m";
    private static final String CYAN   = "\u001B[36m";
    private static final String YELLOW = "\u001B[33m";
    private static final String GREEN  = "\u001B[32m";
    private static final String RED    = "\u001B[31m";

    public static void main(String[] args) {
        System.out.println(CYAN + "Thinking out loud: trying to parse QR hex -> dance" + RESET);

        // Try to bind to real SwiftBot hardware if available, otherwise run simulated mode
        SwiftBotAPI swiftBot = null;
        try {
            swiftBot = SwiftBotAPI.INSTANCE;
            System.out.println(GREEN + "SwiftBot API available — running in hardware mode." + RESET);
        } catch (Throwable t) {
            System.out.println(YELLOW + "SwiftBot API not available — running in simulation mode." + RESET);
        }

        // example input - mix of valid and invalid tokens so we can experiment
        String sampleInput = "1A&B3&ZZ&f"; // small sample for testing — mix of good & bad tokens
        System.out.println("Sample QR: " + sampleInput);

        String[] tokenArray = sampleInput.split("&");
        for (String rawToken : tokenArray) {
            String cleanedToken = rawToken.trim().toUpperCase();
            System.out.println("\n-- Looking at '" + cleanedToken + "' --");

            // note: sometimes QR scans are messy. If it doesn't look like hex,
            // I'll try stripping out junk and rechecking. If still empty, move on.
            // Refactor: delegate hex validation to HexUtils for clarity and testing
            if (!HexUtils.looksLikeHex(cleanedToken)) {
                System.out.println(YELLOW + "  hmm — doesn't look like hex. I'll strip non-hex chars and try again." + RESET);
                cleanedToken = cleanedToken.replaceAll("[^0-9A-F]", "");
                System.out.println("  after strip: '" + cleanedToken + "'");
                if (cleanedToken.isEmpty()) {
                    System.out.println(RED + "  okay, nothing usable here — skipping." + RESET);
                    continue;
                }
            }

            // Delegate conversion to HexUtils; convertHexToDecimal returns null for invalid input
            Integer decimalValue = HexUtils.convertHexToDecimal(cleanedToken);
            if (decimalValue == null) {
                System.out.println(RED + "  I couldn't convert that token — skipping." + RESET);
                continue;
            }



            // Build binary string via HexUtils (keeps conversion logic in one place)
            String binaryString = HexUtils.toBinaryStringNoLib(decimalValue);
            System.out.println(GREEN + "  decimal=" + decimalValue + " binary=" + binaryString + RESET);

            // If we have a swiftbot, attempt cautious actions; otherwise just simulate
            if (swiftBot != null) {
                System.out.println(CYAN + "  [hardware] trying a cautious demo sequence" + RESET);
                try {
                    int speed = Math.min(Math.max(decimalValue, 30), 100);
                    int durationMs = (cleanedToken.length() == 1) ? 400 : 200;
                    for (int bitIndex = binaryString.length() - 1; bitIndex >= 0; bitIndex--) {
                        char bit = binaryString.charAt(bitIndex);
                        if (bit == '1') {
                            double distance = swiftBot.useUltrasound();
                            if (distance > 0 && distance < 12.0) {
                                System.out.println(YELLOW + "    [hardware] obstacle at " + distance + "cm — skipping forward" + RESET);
                            } else {
                                swiftBot.fillUnderlights(new int[]{decimalValue, (decimalValue*2)%256, (255-decimalValue)});
                                swiftBot.move(speed, speed, durationMs);
                                swiftBot.disableUnderlights();
                            }
                        } else {
                            swiftBot.fillUnderlights(new int[]{decimalValue, (decimalValue*2)%256, (255-decimalValue)});
                            swiftBot.move(speed, -speed, durationMs);
                            swiftBot.disableUnderlights();
                        }
                        Thread.sleep(100);
                    }
                } catch (Exception e) {
                    System.out.println(RED + "  [hardware] action failed: " + e.getMessage() + RESET);
                }
            } else {
                // No hardware — run a human-readable simulation showing my thoughts as comments
                simulateDanceForToken(binaryString, decimalValue);
            }
        }

        System.out.println(CYAN + "\nDone thinking." + RESET);
    }

    // Quick heuristic: does this look like 1-2 char hex (0-9, A-F)?
    // Student note: I'm keeping this simple and strict on purpose.
    private static boolean looksLikeHex(String s) {
        if (s == null) return false;
        s = s.trim();
        if (s.length() < 1 || s.length() > 2) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean digit = (c >= '0' && c <= '9');
            boolean hexLetter = (c >= 'A' && c <= 'F');
            if (!digit && !hexLetter) return false;
        }
        return true;
    }

    // Convert a short hex string to decimal manually.
    // I prefer to do this by hand to practice — no Integer.parseInt here.
    // Returns null if input is invalid.
    private static Integer convertHexToDecimal(String hex) {
        try {
            if (hex == null || hex.isEmpty()) return null;
            int result = 0;
            for (int i = 0; i < hex.length(); i++) {
                char c = hex.charAt(i);
                int digitValue;
                if (c >= '0' && c <= '9') digitValue = c - '0';
                else if (c >= 'A' && c <= 'F') digitValue = c - 'A' + 10;
                else return null; // unexpected char — bail out
                // multiply previous total by 16 then add the digit (Horner style)
                result = result * 16 + digitValue;
            }
            return result;
        } catch (Exception e) {
            // If something weird happens, show a small debug note and skip
            System.out.println("  [debug] conversion exception: " + e.getMessage());
            return null;
        }
    }

    // Convert decimal to binary string without using built-in helpers.
    // I build the bits right-to-left, then reverse for readability.
    private static String toBinaryStringNoLib(int number) {
        if (number == 0) return "0";
        StringBuilder reversed = new StringBuilder();
        int value = number;
        while (value > 0) {
            reversed.append((char)('0' + (value % 2)));
            value = value / 2;
        }
        return reversed.reverse().toString();
    }

    // Nicely-phrased simulation that prints what I'd do on real hardware.
    // Reads bits right-to-left (that's what the assignment asked for).
    private static void simulateDanceForToken(String binaryString, int decimalValue) {
        System.out.println("  [simulate] reading bits right-to-left of '" + binaryString + "'");
        // Student note: I'm assuming right-to-left mapping to steps — sticking with that.
        for (int bitIndex = binaryString.length() - 1; bitIndex >= 0; bitIndex--) {
            char bit = binaryString.charAt(bitIndex);
            int stepNumber = binaryString.length() - bitIndex;
            if (bit == '1') {
                System.out.println("    [" + stepNumber + "] -> FORWARD  (speed guess based on " + decimalValue + ")");
                System.out.println("      [thought] I'd check the distance sensor here before moving forward...");
            } else {
                System.out.println("    [" + stepNumber + "] -> SPIN (in-place) (speed guess based on " + decimalValue + ")");
                System.out.println("      [thought] maybe alternate spin direction — could keep a small flag for that.");
            }
        }
        System.out.println("  [simulate] end of token steps\n");
    }
}
