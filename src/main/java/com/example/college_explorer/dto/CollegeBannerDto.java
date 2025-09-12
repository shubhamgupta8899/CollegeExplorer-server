package com.example.college_explorer.dto;

public class CollegeBannerDto {

    private String name;
    private String image;
    private String tagline;
    private String website;
    private String rating;
    private String placement;
    private String ranking;

    // No-args constructor
    public CollegeBannerDto() {
    }

    // All-args constructor
    public CollegeBannerDto(String name, String image, String tagline, String website, String rating, String placement, String ranking) {
        this.name = name;
        this.image = image;
        this.tagline = tagline;
        this.website = website;
        this.rating = rating;
        this.placement = placement;
        this.ranking = ranking;
    }

    // ----- Getters and Setters -----
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getImage() {
        return image;
    }
    public void setImage(String image) {
        this.image = image;
    }

    public String getTagline() {
        return tagline;
    }
    public void setTagline(String tagline) {
        this.tagline = tagline;
    }

    public String getWebsite() {
        return website;
    }
    public void setWebsite(String website) {
        this.website = website;
    }

    public String getRating() {
        return rating;
    }
    public void setRating(String rating) {
        this.rating = rating;
    }

    public String getPlacement() {
        return placement;
    }
    public void setPlacement(String placement) {
        this.placement = placement;
    }

    public String getRanking() {
        return ranking;
    }
    public void setRanking(String ranking) {
        this.ranking = ranking;
    }
}
