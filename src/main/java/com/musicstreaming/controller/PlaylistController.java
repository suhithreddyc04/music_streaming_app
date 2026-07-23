package com.musicstreaming.controller;

import com.musicstreaming.model.Playlist;
import com.musicstreaming.model.Song;
import com.musicstreaming.service.PlaylistService;
import com.musicstreaming.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/playlists")
public class PlaylistController {

    @Autowired
    private PlaylistService playlistService;

    @Autowired
    private UserService userService;

    @PostMapping
    public ResponseEntity<?> createPlaylist(@RequestParam String name) {
        if (name == null || name.isBlank()) {
            return ResponseEntity.badRequest().body("Playlist name is required");
        }
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return ResponseEntity.status(401).body("Authentication required");
        }
        var user = userService.findByUsername(auth.getName());
        if (user == null) {
            return ResponseEntity.status(404).body("User not found");
        }
        Playlist playlist = playlistService.createPlaylist(name, user);
        return ResponseEntity.ok(playlist);
    }

    @PostMapping("/{playlistId}/songs")
    public ResponseEntity<String> addSong(@PathVariable Long playlistId, @RequestParam Long songId) {
        if (songId == null || songId <= 0) {
            return ResponseEntity.badRequest().body("Valid song ID is required");
        }
        boolean added = playlistService.addSongToPlaylist(playlistId, songId);
        return added ? ResponseEntity.ok("Song added to playlist") : ResponseEntity.status(404).body("Playlist or song not found");
    }

    @DeleteMapping("/{playlistId}/songs/{songId}")
    public ResponseEntity<String> removeSong(@PathVariable Long playlistId, @PathVariable Long songId) {
        boolean removed = playlistService.removeSongFromPlaylist(playlistId, songId);
        return removed ? ResponseEntity.ok("Song removed from playlist") : ResponseEntity.status(404).body("Playlist or song not found");
    }

    @GetMapping
    public ResponseEntity<?> getMyPlaylists() {
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return ResponseEntity.status(401).build();
        }
        var user = userService.findByUsername(auth.getName());
        if (user == null) {
            return ResponseEntity.status(404).build();
        }
        List<Playlist> playlists = playlistService.getPlaylistsByUser(user.getId());
        return ResponseEntity.ok(playlists);
    }

    @GetMapping("/{playlistId}/songs")
    public ResponseEntity<List<Song>> getSongs(@PathVariable Long playlistId) {
        Playlist playlist = playlistService.getPlaylistById(playlistId);
        if (playlist == null) {
            return ResponseEntity.notFound().build();
        }
        List<Song> songs = playlistService.getSongsInPlaylist(playlistId);
        return ResponseEntity.ok(songs);
    }
}