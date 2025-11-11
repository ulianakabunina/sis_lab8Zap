import java.io.*;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.file.*;

public class Main {

    private static final String IN_FILE_TXT = "inFile.txt";
    private static final String PATH_TO_MUSIC = "music/";

    public static void main(String[] args) {
        try {
            Files.createDirectories(Paths.get(PATH_TO_MUSIC));

            try (BufferedReader musicFile = new BufferedReader(new FileReader(IN_FILE_TXT))) {
                String musicUrl;
                int count = 0;

                while ((musicUrl = musicFile.readLine()) != null) {
                    String savePath = PATH_TO_MUSIC + "track" + count + ".mp3";
                    System.out.println("Скачиваю: " + musicUrl);
                    try {
                        downloadUsingNIO(musicUrl, savePath);
                        System.out.println("Сохранено: " + savePath);
                        count++;
                    } catch (IOException e) {
                        System.err.println("⚠ Не удалось скачать: " + musicUrl + " — " + e.getMessage());
                    }
                }
            }

            System.out.println("Все файлы успешно скачаны!");

            Path musicDir = Paths.get(PATH_TO_MUSIC);
            try {
                Path firstTrack = Files.list(musicDir)
                        .filter(p -> p.toString().toLowerCase().endsWith(".mp3"))
                        .findFirst()
                        .orElse(null);

                if (firstTrack != null) {
                    System.out.println("Открываю современный медиаплеер Windows: " + firstTrack);
                    openWithDefaultMediaPlayer(firstTrack.toFile());
                } else {
                    System.out.println("⚠ В папке music нет mp3-файлов для воспроизведения.");
                }
            } catch (IOException e) {
                System.err.println("Ошибка при поиске mp3-файлов: " + e.getMessage());
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void downloadUsingNIO(String strUrl, String file) throws IOException {
        URL url = new URL(strUrl);
        java.net.URLConnection connection = url.openConnection();
        connection.setRequestProperty("User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
                        + "(KHTML, like Gecko) Chrome/124.0 Safari/537.36");

        try (ReadableByteChannel byteChannel = Channels.newChannel(connection.getInputStream());
             FileOutputStream stream = new FileOutputStream(file)) {
            stream.getChannel().transferFrom(byteChannel, 0, Long.MAX_VALUE);
        }
    }

    private static void openWithDefaultMediaPlayer(File file) {
        try {
            java.awt.Desktop.getDesktop().open(file);
        } catch (IOException e) {
            System.err.println("⚠ Не удалось открыть медиаплеер: " + e.getMessage());
        }
    }
}
