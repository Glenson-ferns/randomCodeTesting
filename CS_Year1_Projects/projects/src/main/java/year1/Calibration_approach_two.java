package year1;
import swiftbot.*;
import java.util.Scanner;

public class Calibration_approach_two {
    
    static SwiftBotAPI swiftBot;
    // --- SETTINGS ---
    static final double TRACK_DISTANCE_CM = 100.0; 
    static boolean isRunning = false;
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // 1. Initialize Robot
        try {
            swiftBot = SwiftBotAPI.INSTANCE;
        } catch (Exception e) {
            System.out.println("Robot not connected!");
            System.exit(5);
        }
        
        System.out.println("=== APPROACH 2: MENU MODE ===");
        System.out.println("Instructions:");
        System.out.println("- Enter a POWER percentage (e.g. 20) to test.");
        System.out.println("- Type 'exit' to quit.");
        System.out.println("------------------------------------------------");

        // 2. Menu Loop
        while (true) {
            // UPDATED TEXT: Now asks for 20-100
            System.out.print("\n>>> Enter Power (20-100) or 'exit': ");
            String input = scanner.nextLine().trim().toLowerCase();

            // Check for Exit
            if (input.equals("exit") || input.equals("quit")) {
                System.out.println("Exiting... Goodbye!");
                break;
            }

            // Check for Valid Number
            try {
                int speed = Integer.parseInt(input);
                
                // UPDATED CHECK: strictly allowing 0 to 100
                if (speed < 0 || speed > 100) {
                    System.out.println("Error: Power must be between 0 and 100.");
                } else {
                    // Valid speed entered -> Run the test
                    prepareAndRunTest(speed);
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
        
        System.exit(0);
    }
    
    // Helper to setup the run
    public static void prepareAndRunTest(int speed) {
        System.out.println("---------------------------------");
        System.out.println("Selected Power: " + speed + "%");
        System.out.println("1. Place robot at START line.");
        System.out.println("2. Press ENTER to START moving.");
        
        // Wait for user to hit Enter to START
        scanner.nextLine();
        
        // Go!
        runTestForSpeed(speed);
    }

    public static void runTestForSpeed(int speed) {
        isRunning = true;
        
        System.out.println(">>> ROBOT MOVING! (Press ENTER to STOP at finish line)");
        
        // --- BACKGROUND INPUT THREAD ---
        // This waits for you to press Enter while the robot moves
        Thread inputThread = new Thread(() -> {
            scanner.nextLine(); // Pauses here until you hit Enter
            isRunning = false;  // Stops the loop below
        });
        inputThread.start();
        
        long startTime = System.currentTimeMillis();
        
        // --- MOVEMENT LOOP ---
        // Keeps moving until the thread above changes 'isRunning' to false
        while(isRunning) {
            swiftBot.move(speed, speed, 50); // Move in tiny bursts
        }
        
        long endTime = System.currentTimeMillis();
        
        // --- RESULTS ---
        
        double timeTakenSeconds = (endTime - startTime) / 1000.0;
        
        System.out.println(">>> STOPPED.");
        System.out.printf(" Time:   %.2f seconds%n", timeTakenSeconds);
        System.out.printf(" Speed:  %.2f cm/s%n", (TRACK_DISTANCE_CM / timeTakenSeconds));
        System.out.println("---------------------------------");
        
        // Small pause so you can read the result before the menu pops up again
        try { Thread.sleep(1000); } catch (Exception e){}
    }
}