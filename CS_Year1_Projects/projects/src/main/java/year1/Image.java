package year1;

import swiftbot.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

public class Image {
    public static void main(String[] args) throws Exception {
        SwiftBotAPI sb = SwiftBotAPI.INSTANCE;

        BufferedImage img = sb.takeStill(ImageSize.SQUARE_1080x1080);
        File imageFile = new File("/data/home/pi/test-image.jpg");

        ImageIO.write(img, "jpg", imageFile);  // format is "png" (no dot) [1](https://brunel365-my.sharepoint.com/personal/2528692_brunel_ac_uk/_layouts/15/Doc.aspx?sourcedoc=%7BCB3E3E91-E277-4258-B910-F835C84ED07F%7D&file=CS1604%20Worksheet%202%20-%20Image%20Processing%20v2%20(2025-2026)%20(1).docx&action=default&mobileredirect=true)%20(1).docx&action=default&mobileredirect=true)%20(1).docx&action=default&mobileredirect=true)
        System.out.println("\nProgram has been saved to the path: " + imageFile.getAbsolutePath());
        System.exit(0);
    }
}