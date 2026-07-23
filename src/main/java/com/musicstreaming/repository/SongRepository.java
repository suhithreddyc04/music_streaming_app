package com.musicstreaming.repository;

import com.musicstreaming.model.Song;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SongRepository extends JpaRepository<Song, Long> {

    List<Song> findByTitleContainingIgnoreCase(String title);
    List<Song> findByAlbumArtistNameContainingIgnoreCase(String artistName);
    List<Song> findByAlbumArtistId(Long artistId);
}