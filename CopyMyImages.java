import java.nio.file.*;

public class CopyMyImages {
    public static void main(String[] args) {
        try {
            String sourceDir = "C:\\Users\\Ashwini sonmali\\.gemini\\antigravity\\brain\\2d98ce87-fcbf-46b9-a088-8fff2e4f23c1\\";
            String targetDir = "c:\\Users\\Ashwini sonmali\\OneDrive\\Изображения\\OneDrive\\Desktop\\PuneMetroApp\\PuneMetroApp\\src\\images\\";

            Files.copy(Paths.get(sourceDir + "shaniwar_1775516968690.png"), Paths.get(targetDir + "shaniwar.png"), StandardCopyOption.REPLACE_EXISTING);
            Files.copy(Paths.get(sourceDir + "temple_1775516985927.png"), Paths.get(targetDir + "temple.png"), StandardCopyOption.REPLACE_EXISTING);
            Files.copy(Paths.get(sourceDir + "palace_1775517001703.png"), Paths.get(targetDir + "palace.png"), StandardCopyOption.REPLACE_EXISTING);

            System.out.println("Images successfully copied!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
