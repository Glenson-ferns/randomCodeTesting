import swiftbot.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.util.Scanner;

// =============================================================================
//  MAIN  entry point
// =============================================================================
public class Main {

    private static final String RESET  = "\u001B[0m";
    private static final String BOLD   = "\u001B[1m";
    private static final String CYAN   = "\u001B[36m";
    private static final String YELLOW = "\u001B[33m";
    private static final String GREEN  = "\u001B[32m";
    private static final String WHITE  = "\u001B[37m";

    public static void main(String[] args) {
        printBanner();
        SwiftBotController controller;
        try {
            controller = new SwiftBotController();
        } catch (Exception e) {
            System.out.println("Could not start SwiftBot. Exiting.");
            return;
        }
        Scanner sc = new Scanner(System.in);
        LogManager.log("Application started");
        boolean running = true;
        while (running) {
            System.out.println(WHITE + "\nWhat would you like to do?" + RESET);
            System.out.println(YELLOW + " [1] " + GREEN + "Run Dance from QR Code" + RESET);
            System.out.println(YELLOW + " [2] " + GREEN + "Hardware Test Menu"      + RESET);
            System.out.println(YELLOW + " [0] " + GREEN + "Exit"                    + RESET);
            System.out.print(WHITE + "Enter choice: " + RESET);
            String choice = sc.next().trim();
            LogManager.log("Main menu selection: " + choice);
            switch (choice) {
                case "1":
                    LogManager.log("Dance mode selected");
                    controller.runDanceFromQR();
                    break;
                case "2":
                    LogManager.log("Test mode selected");
                    runTestMenu(controller, sc);
                    break;
                case "0":
                    System.out.println(GREEN + "Goodbye!" + RESET);
                    LogManager.log("Application exited by user");
                    LogManager.writeSortedHex();   // sort & save all hex codes scanned
                    running = false;
                    break;
                default:
                    System.out.println(YELLOW + "Please enter 1, 2, or 0." + RESET);
            }
        }
        sc.close();
    }

    static void runTestMenu(SwiftBotController ctrl, Scanner sc) {
        LogManager.log("Hardware test menu opened");
        boolean inMenu = true;
        while (inMenu) {
            System.out.println();
            System.out.println(CYAN + BOLD + "--- HARDWARE TEST MENU ---" + RESET);
            System.out.println(YELLOW + " [1] " + GREEN + "Test Camera"           + RESET);
            System.out.println(YELLOW + " [2] " + GREEN + "Test Button Lights"    + RESET);
            System.out.println(YELLOW + " [3] " + GREEN + "Test Ultrasound"       + RESET);
            System.out.println(YELLOW + " [4] " + GREEN + "Test Left Wheel"       + RESET);
            System.out.println(YELLOW + " [5] " + GREEN + "Test Right Wheel"      + RESET);
            System.out.println(YELLOW + " [6] " + GREEN + "Test Buttons Input"    + RESET);
            System.out.println(YELLOW + " [7] " + GREEN + "Test Underlights"      + RESET);
            System.out.println(YELLOW + " [8] " + GREEN + "Test QR Code"          + RESET);
            System.out.println(YELLOW + " [9] " + GREEN + "Scan QR Hex Converter" + RESET);
            System.out.println(YELLOW + " [0] " + GREEN + "Back"                  + RESET);
            System.out.print(WHITE + "Enter choice: " + RESET);
            String choice = sc.next().trim();
            LogManager.log("Test menu selection: " + choice);
            switch (choice) {
                case "1": ctrl.testCamera();         break;
                case "2": ctrl.testButtonLights();   break;
                case "3": ctrl.testUltrasound();     break;
                case "4": ctrl.testWheel("left");    break;
                case "5": ctrl.testWheel("right");   break;
                case "6": ctrl.testButtons();        break;
                case "7": ctrl.testUnderlights();    break;
                case "8": ctrl.testQRCode();         break;
                case "9": ctrl.scanQRHex();          break;
                case "0":
                    System.out.println(GREEN + "Returning to main menu..." + RESET);
                    LogManager.log("Hardware test menu closed");
                    inMenu = false;
                    break;
                default:
                    System.out.println(YELLOW + "Please enter a number from 0-9." + RESET);
            }
        }
    }

    private static void printBanner() {
        System.out.println();
        System.out.println(CYAN + BOLD + "*****************************************************" + RESET);
        System.out.println(CYAN + BOLD + "*          SWIFTBOT DANCE APPLICATION               *" + RESET);
        System.out.println(CYAN + BOLD + "*****************************************************" + RESET);
        System.out.println();
    }
}

// =============================================================================
//  SWIFTBOT CONTROLLER  wraps all hardware calls
// =============================================================================
class SwiftBotController {

    private static final String RESET  = "\u001B[0m";
    private static final String GREEN  = "\u001B[32m";
    private static final String RED    = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";
    private static final String CYAN   = "\u001B[36m";

    final SwiftBotAPI swiftBot;

    SwiftBotController() throws Exception {
        try {
            swiftBot = SwiftBotAPI.INSTANCE;
            LogManager.log("SwiftBotController initialised");
        } catch (Exception e) {
            System.out.println(RED + "ERROR: Could not connect to SwiftBot. Is I2C enabled?" + RESET);
            LogManager.log("SwiftBotController init failed: " + e.getMessage());
            throw e;
        }
    }

    // ---- Camera ----
    void testCamera() {
        System.out.println(CYAN + "--- Testing Camera ---" + RESET);
        LogManager.log("testCamera: started");
        try {
            BufferedImage colour = swiftBot.takeStill(ImageSize.SQUARE_720x720);
            BufferedImage grey   = swiftBot.takeGrayscaleStill(ImageSize.SQUARE_720x720);
            if (colour == null || grey == null) {
                System.out.println(RED + "FAIL: camera returned null image." + RESET);
                LogManager.log("testCamera: null image");
                return;
            }
            ImageIO.write(grey,   "png", new File("/data/home/pi/bwImage.png"));
            ImageIO.write(colour, "png", new File("/data/home/pi/colourImage.png"));
            System.out.println(GREEN + "PASS: images saved." + RESET);
            LogManager.log("testCamera: passed");
        } catch (Exception e) {
            System.out.println(RED + "FAIL: " + e.getMessage() + RESET);
            System.out.println("Tip: run  sudo raspi-config nonint do_camera 0  then reboot.");
            LogManager.log("testCamera: exception  " + e.getMessage());
        }
    }

    // ---- Ultrasound ----
    void testUltrasound() {
        System.out.println(CYAN + "--- Testing Ultrasound ---" + RESET);
        LogManager.log("testUltrasound: started");
        try {
            double dist = swiftBot.useUltrasound();
            System.out.printf("Distance reading: %s%.2f cm%s%n", GREEN, dist, RESET);
            LogManager.log("testUltrasound: " + dist + " cm");
        } catch (Exception e) {
            System.out.println(RED + "FAIL: " + e.getMessage() + RESET);
            LogManager.log("testUltrasound: exception  " + e.getMessage());
        }
    }

    // ---- Wheels ----
    void testWheel(String wheel) {
        boolean isLeft = wheel.equalsIgnoreCase("left");
        System.out.println(CYAN + "--- Testing " + (isLeft ? "Left" : "Right") + " Wheel ---" + RESET);
        LogManager.log("testWheel: " + wheel);
        try {
            int l = isLeft ? 100 : 0, r = isLeft ? 0 : 100;
            System.out.println("Forward 3 s...");
            swiftBot.move(l, r, 3000);
            System.out.println("Reverse 3 s...");
            swiftBot.move(-l, -r, 3000);
            System.out.println(GREEN + "PASS: " + wheel + " wheel done." + RESET);
            LogManager.log("testWheel: " + wheel + " passed");
        } catch (Exception e) {
            System.out.println(RED + "FAIL: " + e.getMessage() + RESET);
            LogManager.log("testWheel: exception  " + e.getMessage());
        }
    }

    // ---- Button lights ----
    void testButtonLights() {
        System.out.println(CYAN + "--- Testing Button Lights ---" + RESET);
        LogManager.log("testButtonLights: started");
        try {
            for (Button btn : new Button[]{Button.A, Button.B, Button.X, Button.Y}) {
                swiftBot.setButtonLight(btn, true);  Thread.sleep(800);
                swiftBot.toggleButtonLight(btn);     Thread.sleep(200);
                swiftBot.setButtonLight(btn, false);
                System.out.println("  " + btn + ": " + GREEN + "OK" + RESET);
                LogManager.log("testButtonLights: " + btn + " OK");
            }
            swiftBot.fillButtonLights();  Thread.sleep(2000);
            swiftBot.disableButtonLights();
            System.out.println(GREEN + "PASS: all button lights tested." + RESET);
            LogManager.log("testButtonLights: passed");
        } catch (Exception e) {
            System.out.println(RED + "FAIL: " + e.getMessage() + RESET);
            LogManager.log("testButtonLights: exception  " + e.getMessage());
        }
    }

    // ---- Button inputs ----
    void testButtons() {
        System.out.println(CYAN + "--- Testing Buttons (10 s) ---" + RESET);
        System.out.println("Press A / B / X / Y within 10 seconds...");
        LogManager.log("testButtons: started");
        try {
            long end = System.currentTimeMillis() + 10_000;
            swiftBot.enableButton(Button.A, () -> { System.out.println(YELLOW + "A pressed" + RESET); LogManager.log("Button A"); swiftBot.disableButton(Button.A); });
            swiftBot.enableButton(Button.B, () -> { System.out.println(YELLOW + "B pressed" + RESET); LogManager.log("Button B"); swiftBot.disableButton(Button.B); });
            swiftBot.enableButton(Button.X, () -> { System.out.println(YELLOW + "X pressed" + RESET); LogManager.log("Button X"); swiftBot.disableButton(Button.X); });
            swiftBot.enableButton(Button.Y, () -> { System.out.println(YELLOW + "Y pressed" + RESET); LogManager.log("Button Y"); swiftBot.disableButton(Button.Y); });
            while (System.currentTimeMillis() < end) Thread.sleep(100);
            swiftBot.disableAllButtons();
            System.out.println(GREEN + "PASS: button window closed." + RESET);
            LogManager.log("testButtons: closed");
        } catch (Exception e) {
            System.out.println(RED + "FAIL: " + e.getMessage() + RESET);
            LogManager.log("testButtons: exception  " + e.getMessage());
        }
    }

    // ---- Underlights ----
    void testUnderlights() {
        System.out.println(CYAN + "--- Testing Underlights ---" + RESET);
        LogManager.log("testUnderlights: started");
        try {
            for (int[] c : new int[][]{{255,0,0},{0,255,0},{0,0,255},{255,255,255}}) {
                swiftBot.fillUnderlights(c); Thread.sleep(300);
            }
            swiftBot.disableUnderlights();
            Underlight[] lights = {Underlight.BACK_LEFT, Underlight.BACK_RIGHT,
                                   Underlight.MIDDLE_LEFT, Underlight.MIDDLE_RIGHT,
                                   Underlight.FRONT_LEFT,  Underlight.FRONT_RIGHT};
            for (Underlight ul : lights) {
                System.out.println("  Testing: " + ul);
                swiftBot.setUnderlight(ul, new int[]{255,0,0}); Thread.sleep(150);
                swiftBot.setUnderlight(ul, new int[]{0,255,0}); Thread.sleep(150);
                swiftBot.setUnderlight(ul, new int[]{0,0,255}); Thread.sleep(150);
                LogManager.log("testUnderlights: " + ul + " OK");
            }
            Thread.sleep(1000);
            swiftBot.disableUnderlights();
            System.out.println(GREEN + "PASS: underlight test complete." + RESET);
            LogManager.log("testUnderlights: passed");
        } catch (Exception e) {
            System.out.println(RED + "FAIL: " + e.getMessage() + RESET);
            LogManager.log("testUnderlights: exception  " + e.getMessage());
        }
    }

    // ---- QR Code basic test ----
    void testQRCode() {
        System.out.println(CYAN + "--- Testing QR Code Detection ---" + RESET);
        LogManager.log("testQRCode: started");
        for (int i = 1; i <= 10; i++) {
            System.out.println("Attempt " + i + " / 10 ...");
            try {
                BufferedImage img = swiftBot.getQRImage();
                String msg = swiftBot.decodeQRImage(img);
                if (msg != null && !msg.isEmpty()) {
                    System.out.println(GREEN + "PASS: QR decoded  " + msg + RESET);
                    LogManager.log("testQRCode: " + msg);
                    return;
                }
            } catch (Exception e) {
                LogManager.log("testQRCode: attempt " + i + "  " + e.getMessage());
            }
        }
        System.out.println(YELLOW + "No QR code found after 10 attempts." + RESET);
        LogManager.log("testQRCode: not found");
    }

    // ---- QR Hex scan  processor ----
    void scanQRHex() {
        System.out.println(CYAN + "--- Scanning QR Code for Hex Data ---" + RESET);
        LogManager.log("scanQRHex: started");
        for (int i = 1; i <= 10; i++) {
            System.out.println("Attempt " + i + " / 10 ...");
            try {
                BufferedImage img     = swiftBot.getQRImage();
                String        decoded = swiftBot.decodeQRImage(img);
                if (decoded != null && !decoded.isEmpty()) {
                    System.out.println(GREEN + "QR decoded: " + decoded + RESET);
                    LogManager.log("scanQRHex: raw  " + decoded);
                    QRCodeProcessor.process(decoded);
                    return;
                }
            } catch (Exception e) {
                LogManager.log("scanQRHex: attempt " + i + "  " + e.getMessage());
            }
        }
        System.out.println(YELLOW + "No QR code found after 10 attempts." + RESET);
        LogManager.log("scanQRHex: not found");
    }

    // ---- Dance from QR  reads binary right-to-left to drive physical moves ----
    void runDanceFromQR() {
        System.out.println(CYAN + "--- Dance from QR Code ---" + RESET);
        System.out.println("Hold a QR code with hex data (e.g. 1A&B3) in front of the camera...");
        LogManager.log("runDanceFromQR: started");
        for (int i = 1; i <= 10; i++) {
            System.out.println("Attempt " + i + " / 10 ...");
            try {
                BufferedImage img     = swiftBot.getQRImage();
                String        decoded = swiftBot.decodeQRImage(img);
                if (decoded != null && !decoded.isEmpty()) {
                    System.out.println(GREEN + "QR decoded: " + decoded + RESET);
                    LogManager.log("runDanceFromQR: raw  " + decoded);
                    QRCodeProcessor.processAndDance(decoded, swiftBot);
                    return;
                }
            } catch (Exception e) {
                LogManager.log("runDanceFromQR: attempt " + i + "  " + e.getMessage());
            }
        }
        System.out.println(YELLOW + "No QR code found after 10 attempts." + RESET);
        LogManager.log("runDanceFromQR: not found");
    }
}

// =============================================================================
//  QR CODE PROCESSOR  hex string decoder (no built-in conversion methods)
// =============================================================================
class QRCodeProcessor {

    private static final String RESET  = "\u001B[0m";
    private static final String GREEN  = "\u001B[32m";
    private static final String RED    = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";
    private static final String CYAN   = "\u001B[36m";
    private static final String BOLD   = "\u001B[1m";

    /**
     * Splits rawQR on '&', processes up to 5 tokens.
     * Each token must be 1-2 hex chars (0-9, A-F).
     * Converts each valid token to Decimal, Octal, Binary
     * WITHOUT using Integer.parseInt / toBinaryString / toOctalString.
     */
    static void process(String rawQR) {
        System.out.println(CYAN + BOLD + "\n=== QR Hex Processor ===" + RESET);
        LogManager.log("QRCodeProcessor.process: " + rawQR);
        if (rawQR == null || rawQR.trim().isEmpty()) {
            System.out.println(RED + "ERROR: empty QR string." + RESET);
            return;
        }
        String[] tokens = rawQR.trim().split("&");
        int count = tokens.length < 5 ? tokens.length : 5; // max 5 tokens
        System.out.println("Processing " + count + " of " + tokens.length + " token(s).");

        for (int i = 0; i < count; i++) {
            String token = tokens[i].trim().toUpperCase();
            System.out.println("\n" + YELLOW + "Token [" + (i + 1) + "]: " + token + RESET);
            if (!isValidHex(token)) {
                System.out.println(RED + "  INVALID  must be 1-2 hex chars (0-9, A-F)." + RESET);
                LogManager.log("QRCodeProcessor: invalid token '" + token + "'");
                continue;
            }
            LogManager.addHex(token);   // record valid hex for sorted session log
            int    dec = hexToDecimal(token);
            String oct = decimalToOctal(dec);
            String bin = decimalToBinary(dec);
            System.out.printf("  Decimal: %s%d%s%n",  GREEN, dec, RESET);
            System.out.printf("  Octal:   %s%s%s%n",  GREEN, oct, RESET);
            System.out.printf("  Binary:  %s%s%s%n",  GREEN, bin, RESET);
            LogManager.log("QRCodeProcessor: " + token + " dec=" + dec + " oct=" + oct + " bin=" + bin);
        }
        System.out.println(CYAN + "\n=== Done ===" + RESET);
        LogManager.log("QRCodeProcessor.process: finished");
    }

    // Validates 1-2 character hex string (already uppercased)
    private static boolean isValidHex(String token) {
        if (token.length() < 1 || token.length() > 2) return false;
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            boolean digit     = (c >= '0' && c <= '9');
            boolean hexLetter = (c >= 'A' && c <= 'F');
            if (!digit && !hexLetter) return false;
        }
        return true;
    }

    // Hex  Decimal using Horner's method: multiply running total by 16, add digit value.
    // Maps '0'-'9' via (c - '0') and 'A'-'F' via (c - 'A' + 10). No parseInt used.
    private static int hexToDecimal(String hex) {
        int decimal = 0;
        for (int i = 0; i < hex.length(); i++) {
            char c = hex.charAt(i);
            // Map character to face value 0-15 manually
            int digitValue = (c >= '0' && c <= '9') ? (c - '0') : (c - 'A' + 10);
            // Accumulate: shift existing value left one hex position, add new digit
            decimal = decimal * 16 + digitValue;
        }
        return decimal;
    }

    // Decimal  Octal via repeated division by 8.
    // Each remainder (% 8) is the next octal digit, built right-to-left.
    private static String decimalToOctal(int decimal) {
        if (decimal == 0) return "0";
        StringBuilder reversed = new StringBuilder();
        int value = decimal;
        while (value > 0) {
            reversed.append((char)('0' + value % 8)); // remainder 0-7  char '0'-'7'
            value = value / 8;
        }
        return reversed.reverse().toString();
    }

    // Decimal  Binary via repeated division by 2.
    // Each remainder (% 2) is the next bit (0 or 1), built right-to-left.
    private static String decimalToBinary(int decimal) {
        if (decimal == 0) return "0";
        StringBuilder reversed = new StringBuilder();
        int value = decimal;
        while (value > 0) {
            reversed.append((char)('0' + value % 2)); // bit 0 or 1  char '0' or '1'
            value = value / 2;
        }
        return reversed.reverse().toString();
    }

    /**
     * Full QR dance pipeline (called from main menu option 1):
     *   1. Split rawQR on '&', process up to 5 tokens.
     *   2. For each valid 1-2 hex char token:
     *        - Convert hex  decimal (Horner's method, no parseInt)
     *        - Convert decimal  octal  (repeated /8)
     *        - Convert decimal  binary (repeated /2)
     *        - Derive speed: 30% + (decimal * 70) / 255
     *        - Derive RGB colour: R=dec, G=(dec*3)%256, B=(255-dec)
     *        - Execute steps reading binary string RIGHT-TO-LEFT:
     *            '1' = FORWARD at calculated speed
     *            '0' = SPIN   at calculated speed (alternates CW/CCW)
     *   3. Records each valid hex code via LogManager.addHex().
     */
    static void processAndDance(String rawQR, SwiftBotAPI bot) {
        System.out.println(CYAN + BOLD + "\n=== QR Dance Sequence ===" + RESET);
        LogManager.log("QRCodeProcessor.processAndDance: " + rawQR);
        if (rawQR == null || rawQR.trim().isEmpty()) {
            System.out.println(RED + "ERROR: empty QR string." + RESET);
            return;
        }
        String[] tokens = rawQR.trim().split("&");
        int count = tokens.length < 5 ? tokens.length : 5;
        System.out.println("Found " + count + " token(s).");

        for (int i = 0; i < count; i++) {
            String token = tokens[i].trim().toUpperCase();
            System.out.println("\n" + YELLOW + "Token [" + (i + 1) + "]: " + token + RESET);

            if (!isValidHex(token)) {
                System.out.println(RED + "  INVALID  must be 1-2 hex chars (0-9, A-F)." + RESET);
                LogManager.log("processAndDance: invalid token '" + token + "'");
                continue;
            }

            // --- Conversions (no built-in conversion methods) ---
            LogManager.addHex(token);   // record for sorted session log
            int    dec = hexToDecimal(token);
            String oct = decimalToOctal(dec);
            String bin = decimalToBinary(dec);

            System.out.printf("  Decimal: %s%d%s%n", GREEN, dec, RESET);
            System.out.printf("  Octal:   %s%s%s%n", GREEN, oct, RESET);
            System.out.printf("  Binary:  %s%s%s%n", GREEN, bin, RESET);
            LogManager.log("processAndDance: " + token
                           + " dec=" + dec + " oct=" + oct + " bin=" + bin);

            // --- Derive movement parameters EXACTLY per assignment ---

            // 1. Calculate Speed from Octal (safely parsing the octal string manually)
            int octalVal = 0;
            for (char c : oct.toCharArray()) {
                octalVal = octalVal * 10 + (c - '0');
            }
            int speed = octalVal;
            if (speed < 50) speed += 50;
            if (speed > 100) speed = 100; // Cap at max hardware speed

            // 2. Calculate RGB per assignment rules (capped at 255 for hardware safety)
            int r = Math.min(dec, 255);
            int g = Math.min((dec % 80) * 3, 255);
            int b = Math.min(Math.max(r, g), 255);

            // 3. Calculate Duration based on Hex length
            int durationMs = (token.length() == 1) ? 1000 : 500;

            System.out.printf("  Speed: %s%d%%%s   Colour: R=%d G=%d B=%d  Duration: %dms%n",
                              GREEN, speed, RESET, r, g, b, durationMs);
            LogManager.log("processAndDance: speed=" + speed
                           + " rgb=(" + r + "," + g + "," + b + ")"
                           + " duration=" + durationMs + "ms");

            // --- Execute steps: read binary string RIGHT-TO-LEFT ---
            System.out.println(CYAN + "  Steps (right-to-left of '" + bin + "'):" + RESET);
            try {
                for (int j = bin.length() - 1; j >= 0; j--) {
                    char bit = bin.charAt(j);

                    if (bit == '1') {
                        // FORWARD MOVEMENT WITH OBSTACLE DETECTION (Custom Feature)
                        System.out.println("    [" + (bin.length() - j) + "] FORWARD at " + speed + "%");
                        LogManager.log("processAndDance: step FORWARD");

                        // Check ultrasound before moving (<100ms latency)
                        double distance = bot.useUltrasound();
                        if (distance > 0 && distance < 15.0) {
                            System.out.println(YELLOW + "    [WARNING] Obstacle at "
                                               + distance + "cm! Turning right!" + RESET);
                            LogManager.log("processAndDance: obstacle evaded at " + distance + "cm");
                            // Sudden 90-degree turn right to clear the obstacle
                            bot.move(100, -100, 250);
                            Thread.sleep(100);
                        }

                        bot.fillUnderlights(new int[]{r, g, b});
                        bot.move(speed, speed, durationMs);

                    } else {
                        // SPIN MOVEMENT
                        System.out.println("    [" + (bin.length() - j) + "] SPIN at " + speed + "%");
                        LogManager.log("processAndDance: step SPIN");

                        bot.fillUnderlights(new int[]{r, g, b});
                        // Left wheel forward, right wheel backward = spin in place
                        bot.move(speed, -speed, durationMs);
                    }
                    bot.disableUnderlights();
                    Thread.sleep(200);   // brief pause between steps
                }
            } catch (Exception e) {
                System.out.println(RED + "  Move error: " + e.getMessage() + RESET);
                LogManager.log("processAndDance: move exception  " + e.getMessage());
            }
        }
        System.out.println(CYAN + "\n=== Dance Complete ===" + RESET);
        LogManager.log("processAndDance: finished");
    }
}
