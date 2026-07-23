package com.musicstreaming.service;

import com.musicstreaming.model.Song;
import com.musicstreaming.repository.SongRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class BasicRecommendationStrategy implements RecommendationStrategy {

    @Autowired
    private SongRepository songRepository;

    @Override
    public List<Song> recommend(Long userId) {
        List<Song> songs = new ArrayList<>(songRepository.findAll());
        Collections.shuffle(songs);
        return songs.stream().limit(8).toList();
    }
}