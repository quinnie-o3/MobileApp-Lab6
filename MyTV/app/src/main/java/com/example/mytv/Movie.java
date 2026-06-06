package com.example.mytv;

import java.io.Serializable;

public class Movie implements Serializable {
    private long id;
    private String title;
    private String studio;
    private String description;
    private String cardImageUrl;
    private String backgroundImageUrl;
    private String videoUrl;

    public Movie() {
    }

    public Movie(long id, String title, String studio, String description,
                 String cardImageUrl, String backgroundImageUrl, String videoUrl) {
        this.id = id;
        this.title = title;
        this.studio = studio;
        this.description = description;
        this.cardImageUrl = cardImageUrl;
        this.backgroundImageUrl = backgroundImageUrl;
        this.videoUrl = videoUrl;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getStudio() {
        return studio;
    }

    public String getDescription() {
        return description;
    }

    public String getCardImageUrl() {
        return cardImageUrl;
    }

    public String getBackgroundImageUrl() {
        return backgroundImageUrl;
    }

    public String getVideoUrl() {
        return videoUrl;
    }
}