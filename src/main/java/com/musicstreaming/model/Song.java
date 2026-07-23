package com.musicstreaming.model;

import jakarta.persistence.*;
import java.time.Duration;

@Entity
@Table(name = "songs")
public class Song {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column
    private Duration duration;

    @Column
    private String filePath; // Path to audio file

    @ManyToOne
    @JoinColumn(name = "album_id")
    private Album album;

    // Constructors
    public Song() {
    }

    public Song(String title, Duration duration, String filePath, Album album) {
        this.title = title;
        this.duration = duration;
        this.filePath = filePath;
        this.album = album;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Duration getDuration() {
        return duration;
    }

    public void setDuration(Duration duration) {
        this.duration = duration;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public Album getAlbum() {
        return album;
    }

    public void setAlbum(Album album) {
        this.album = album;
    }

    // Builder Pattern
    public static class Builder {
        private String title;
        private Duration duration;
        private String filePath;
        private Album album;

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder duration(Duration duration) {
            this.duration = duration;
            return this;
        }

        public Builder filePath(String filePath) {
            this.filePath = filePath;
            return this;
        }

        public Builder album(Album album) {
            this.album = album;
            return this;
        }

        public Song build() {
            return new Song(title, duration, filePath, album);
        }
    }
}