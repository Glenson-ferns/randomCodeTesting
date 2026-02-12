package year1;
import swiftbot.*;
import java.util.Scanner;

public class Calibration_approach_one {
     static SwiftBotAPI swiftBot;
    
    public static void main(String[] args) {
        try {
            swiftBot = SwiftBotAPI.INSTANCE;
        } catch (Exception e) {
            System.exit(5);
        }
        
        // SETTINGS: 2 seconds per run
        int timeSeconds = 2;
        int[] speeds = {30, 40, 50, 60, 70, 80, 90, 100};
        
        System.out.println("APPROACH 1: FIXED TIME (" + timeSeconds + "s)");
        System.out.println("Place robot at start. Press Button X to run next speed.");

        // This effectively loops through every speed in the list
        for (int speed : speeds) {
            // 1. Wait for user to press X
            System.out.println("\nREADY: Press 'X' for " + speed + "% speed.");
            swiftBot.enableButton(Button.X, () -> {}); 
            // (The program pauses here automatically until button is clicked)
            
            // 2. Disable button so we don't press it twice by accident
            swiftBot.disableButton(Button.X); 

            // 3. MOVE: The robot handles the timing (2000ms = 2s)
            System.out.println("MOVING...");
            swiftBot.move(speed, speed, timeSeconds * 1000);
            
            // 4. STOP & MEASURE
            System.out.println("STOPPED. Measure distance now.");
            try { Thread.sleep(1000); } catch (Exception e) {} // Small pause
        }
        
        System.out.println("\nDONE. Enter data into Excel.");
        System.exit(0);
    }

}
