package com.musicstreaming.service;

import com.musicstreaming.model.Song;
import java.util.List;

public interface RecommendationStrategy {

    List<Song> recommend(Long userId);
}