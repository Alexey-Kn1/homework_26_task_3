import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class Main {
    private static final String SAVES_DIR_PATH = ".";
    private static final String ARCHIEVE_NAME = "compressed saves.zip";
    private static final String SAVE_TO_RECCOVER_NAME = "save1.dat";
    private static final String PATH_SEPARATOR = System.getProperty("file.separator");

    public static void main(String[] args) throws Exception {
        openZip(SAVES_DIR_PATH + PATH_SEPARATOR + ARCHIEVE_NAME, SAVES_DIR_PATH);

        System.out.println(openProgress(SAVES_DIR_PATH + PATH_SEPARATOR + SAVE_TO_RECCOVER_NAME).toString());
    }

    private static GameProgress openProgress(String savePath) throws IOException, ClassNotFoundException {
        try (ObjectInputStream s = new ObjectInputStream(new FileInputStream(savePath))) {
            return (GameProgress) s.readObject();
        }
    }

    private static void openZip(String archievePath, String extractTo) throws FileNotFoundException, IOException {
        try (ZipInputStream arc = new ZipInputStream(new FileInputStream(archievePath))) {
            while (true) {
                ZipEntry entry = arc.getNextEntry();

                if (entry == null) {
                    break;
                }

                File f = new File(extractTo + PATH_SEPARATOR + entry.getName());

                if (!f.createNewFile()) {
                    throw new IOException(String.format("failed to create file '%s%s%s'", extractTo, PATH_SEPARATOR,
                            entry.getName()));
                }

                try (FileOutputStream writer = new FileOutputStream(f)) {
                    for (int b = arc.read(); b != -1; b = arc.read()) {
                        writer.write(b);
                    }
                }

                arc.closeEntry();
            }
        }
    }
}
