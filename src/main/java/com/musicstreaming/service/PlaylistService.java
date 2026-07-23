package com.musicstreaming.service;

import com.musicstreaming.model.Playlist;
import com.musicstreaming.model.PlaylistSong;
import com.musicstreaming.model.Song;
import com.musicstreaming.model.User;
import com.musicstreaming.repository.PlaylistRepository;
import com.musicstreaming.repository.PlaylistSongRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PlaylistService {

    @Autowired
    private PlaylistRepository playlistRepository;

    @Autowired
    private PlaylistSongRepository playlistSongRepository;

    @Autowired
    private SongService songService;

    public Playlist createPlaylist(String name, User user) {
        Playlist playlist = new Playlist(name, user);
        return playlistRepository.save(playlist);
    }

    public Playlist getPlaylistById(Long id) {
        return playlistRepository.findById(id).orElse(null);
    }

    public List<Song> getSongsInPlaylist(Long playlistId) {
        return playlistSongRepository.findByPlaylistId(playlistId)
                .stream().map(PlaylistSong::getSong).toList();
    }

    public boolean addSongToPlaylist(Long playlistId, Long songId) {
        Playlist playlist = playlistRepository.findById(playlistId).orElse(null);
        Song song = songService.getSongById(songId);
        if (playlist != null && song != null) {
            if (playlistSongRepository.findByPlaylistId(playlistId).stream().noneMatch(ps -> ps.getSong().getId().equals(songId))) {
                PlaylistSong ps = new PlaylistSong(playlist, song);
                playlistSongRepository.save(ps);
            }
            return true;
        }
        return false;
    }

    public boolean removeSongFromPlaylist(Long playlistId, Long songId) {
        if (playlistRepository.existsById(playlistId) && songService.getSongById(songId) != null) {
            playlistSongRepository.deleteByPlaylistIdAndSongId(playlistId, songId);
            return true;
        }
        return false;
    }

    public List<Playlist> getAllPlaylists() {
        return playlistRepository.findAll();
    }

    public List<Playlist> getPlaylistsByUser(Long userId) {
        return playlistRepository.findByUserId(userId);
    }
}