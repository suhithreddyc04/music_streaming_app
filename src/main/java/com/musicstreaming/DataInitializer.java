package com.musicstreaming;

import com.musicstreaming.model.*;
import com.musicstreaming.service.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserService userService;
    private final ArtistService artistService;
    private final AlbumService albumService;
    private final SongService songService;

    public DataInitializer(UserService userService, ArtistService artistService, AlbumService albumService, SongService songService) {
        this.userService = userService;
        this.artistService = artistService;
        this.albumService = albumService;
        this.songService = songService;
    }

    @Override
    public void run(String... args) throws Exception {
        if (userService.findByUsername("admin") == null) {
            userService.registerUser("admin", "adminpass", "admin@example.com", Role.ADMIN);
            System.out.println("Created default admin user: admin/adminpass");
        }

        if (songService.getAllSongs().isEmpty()) {
            seedSampleSongs();
        }
    }

    private void seedSampleSongs() {
        Path storageDir = Paths.get("audio-storage").toAbsolutePath();
        if (!Files.exists(storageDir)) {
            return;
        }

        try (Stream<Path> files = Files.list(storageDir)) {
            List<Path> audioFiles = files
                    .filter(Files::isRegularFile)
                    .filter(this::isAudioFile)
                    .limit(5)
                    .toList();

            int index = 1;
            for (Path file : audioFiles) {
                Song song = new Song.Builder()
                        .title("Sample Track " + index)
                        .duration(Duration.ofSeconds(180 + (index * 10L)))
                        .filePath(file.toAbsolutePath().toString())
                        .build();

                songService.saveSong(song);
                index++;
            }

            if (!audioFiles.isEmpty()) {
                System.out.println("Seeded " + audioFiles.size() + " sample songs from audio-storage.");
            }
        } catch (Exception ex) {
            System.out.println("Sample song seeding skipped: " + ex.getMessage());
        }
    }

    private boolean isAudioFile(Path file) {
        String name = file.getFileName().toString().toLowerCase();
        return name.endsWith(".mp3") || name.endsWith(".mpeg") || name.endsWith(".wav") || name.endsWith(".m4a");
    }
}
