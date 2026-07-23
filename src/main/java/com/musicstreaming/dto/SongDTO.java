package com.musicstreaming.dto;

import java.time.Duration;

public class SongDTO {

    private Long id;
    private String title;
    private Duration duration;
    private String albumTitle;
    private String artistName;

    // Constructors
    public SongDTO() {}

    public SongDTO(Long id, String title, Duration duration, String albumTitle, String artistName) {
        this.id = id;
        this.title = title;
        this.duration = duration;
        this.albumTitle = albumTitle;
        this.artistName = artistName;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Duration getDuration() { return duration; }
    public void setDuration(Duration duration) { this.duration = duration; }

    public String getAlbumTitle() { return albumTitle; }
    public void setAlbumTitle(String albumTitle) { this.albumTitle = albumTitle; }

    public String getArtistName() { return artistName; }
    public void setArtistName(String artistName) { this.artistName = artistName; }
}