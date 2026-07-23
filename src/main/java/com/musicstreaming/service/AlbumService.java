package com.musicstreaming.service;

import com.musicstreaming.model.Album;
import com.musicstreaming.repository.AlbumRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AlbumService {

    @Autowired
    private AlbumRepository albumRepository;

    public Album saveAlbum(Album album) {
        return albumRepository.save(album);
    }

    public java.util.Optional<com.musicstreaming.model.Album> getAlbumById(Long id) {
        return albumRepository.findById(id);
    }
}