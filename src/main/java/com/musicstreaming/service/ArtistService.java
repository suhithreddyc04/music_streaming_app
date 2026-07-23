package com.musicstreaming.service;

import com.musicstreaming.model.Artist;
import com.musicstreaming.repository.ArtistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ArtistService {

    @Autowired
    private ArtistRepository artistRepository;

    public Artist saveArtist(Artist artist) {
        return artistRepository.save(artist);
    }
}