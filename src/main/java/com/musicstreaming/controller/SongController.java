package com.musicstreaming.controller;

import com.musicstreaming.model.Song;
import com.musicstreaming.service.SongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/songs")
public class SongController {

    @Autowired
    private SongService songService;

    @GetMapping("/search")
    public ResponseEntity<List<Song>> searchSongs(@RequestParam String query) {
        List<Song> songs = songService.searchSongs(query);
        return ResponseEntity.ok(songs);
    }

    @GetMapping
    public ResponseEntity<List<Song>> getAllSongs() {
        List<Song> songs = songService.getAllSongs();
        return ResponseEntity.ok(songs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Song> getSong(@PathVariable Long id) {
        return songService.findSongById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasRole('ARTIST') or hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<?> createSong(
            @RequestParam String title,
            @RequestParam(required = false) Long albumId,
            @RequestParam(defaultValue = "0") Long durationSeconds,
            @RequestParam(required = false) String filePath
    ) {
        if (title == null || title.isBlank()) {
            return ResponseEntity.badRequest().body("Title is required");
        }
        
        // Using Builder Pattern
        Song.Builder builder = new Song.Builder()
                .title(title)
                .duration(java.time.Duration.ofSeconds(durationSeconds))
                .filePath(filePath);
                
        if (albumId != null) {
            songService.getAlbumById(albumId).ifPresent(builder::album);
        }
        
        Song song = builder.build();
        Song saved = songService.saveSong(song);
        return ResponseEntity.ok(saved);
    }

    @PreAuthorize("hasRole('ARTIST') or hasRole('ADMIN')")
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Song> uploadSong(
            @RequestParam String title,
            @RequestParam(required = false) Long albumId,
            @RequestParam(defaultValue = "0") Long durationSeconds,
            @RequestParam("file") MultipartFile file
    ) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            Path storageDir = Paths.get("audio-storage").toAbsolutePath();
            Files.createDirectories(storageDir);
            String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path target = storageDir.resolve(filename);
            file.transferTo(target);

            // Using Builder Pattern
            Song.Builder builder = new Song.Builder()
                    .title(title)
                    .duration(java.time.Duration.ofSeconds(durationSeconds))
                    .filePath(target.toString());
                    
            if (albumId != null) {
                songService.getAlbumById(albumId).ifPresent(builder::album);
            }
            
            Song song = builder.build();
            Song saved = songService.saveSong(song);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(null);
        }
    }

    @GetMapping("/{id}/stream")
    public ResponseEntity<Resource> streamSong(@PathVariable Long id) {
        var songOptional = songService.findSongById(id);
        if (songOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Song song = songOptional.get();
        try {
            Path path = Paths.get(song.getFilePath());
            if (!Files.exists(path)) {
                return ResponseEntity.notFound().build();
            }
            Resource resource = new UrlResource(path.toUri());
            String contentType = Files.probeContentType(path);
            if (contentType == null) {
                contentType = "audio/mpeg";
            }
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + path.getFileName().toString() + "\"")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @PreAuthorize("hasRole('ARTIST') or hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateSong(
            @PathVariable Long id,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Long albumId,
            @RequestParam(required = false) Long durationSeconds,
            @RequestParam(required = false) String filePath
    ) {
        Song existing = songService.getSongById(id);
        if (existing == null) {
            return ResponseEntity.status(404).body("Song not found");
        }
        if (title != null) existing.setTitle(title);
        if (durationSeconds != null) existing.setDuration(java.time.Duration.ofSeconds(durationSeconds));
        if (filePath != null) existing.setFilePath(filePath);
        if (albumId != null) {
            songService.getAlbumById(albumId).ifPresent(existing::setAlbum);
        }
        Song updated = songService.saveSong(existing);
        return ResponseEntity.ok(updated);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSong(@PathVariable Long id) {
        boolean deleted = songService.deleteSong(id);
        if (deleted) {
            return ResponseEntity.ok("Song deleted successfully");
        }
        return ResponseEntity.status(404).body("Song not found");
    }
}