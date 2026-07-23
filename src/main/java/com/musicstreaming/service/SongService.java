package com.musicstreaming.service;

import com.musicstreaming.model.Song;
import com.musicstreaming.repository.SongRepository;
import com.musicstreaming.repository.PlaylistSongRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class SongService {

    @Autowired
    private SongRepository songRepository;

    @Autowired
    private PlaylistSongRepository playlistSongRepository;

    @Autowired
    private AlbumService albumService;

    public List<Song> searchSongs(String query) {
        return songRepository.findByTitleContainingIgnoreCase(query);
    }

    public Song getSongById(Long id) {
        return songRepository.findById(id).orElse(null);
    }

    public List<Song> getAllSongs() {
        return songRepository.findAll();
    }

    public Song saveSong(Song song) {
        return songRepository.save(song);
    }

    @Transactional
    public boolean deleteSong(Long id) {
        if (songRepository.existsById(id)) {
            playlistSongRepository.deleteBySongId(id);
            songRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public java.util.Optional<Song> findSongById(Long id) {
        return songRepository.findById(id);
    }

    public List<Song> getSongsByArtist(Long artistId) {
        return songRepository.findByAlbumArtistId(artistId);
    }

    public java.util.Optional<com.musicstreaming.model.Album> getAlbumById(Long id) {
        return albumService.getAlbumById(id);
    }
}