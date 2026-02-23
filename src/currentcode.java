package DanceCodeSample;
import swiftbot.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Scanner;

public class currentcode {
    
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
            if (!looksLikeHex(cleanedToken)) {
                System.out.println(YELLOW + "  hmm — doesn't look like hex. I'll strip non-hex chars and try again." + RESET);
                cleanedToken = cleanedToken.replaceAll("[^0-9A-F]", "");
                System.out.println("  after strip: '" + cleanedToken + "'");
                if (cleanedToken.isEmpty()) {
                    System.out.println(RED + "  okay, nothing usable here — skipping." + RESET);
                    continue;
                }
            }

         
             Integer decimalValue = convertHexToDecimal(cleanedToken);
            if (decimalValue == null) {
                System.out.println(RED + "  I couldn't convert that token — skipping." + RESET);
                continue;
            }

            

        }   
            }  
     }
