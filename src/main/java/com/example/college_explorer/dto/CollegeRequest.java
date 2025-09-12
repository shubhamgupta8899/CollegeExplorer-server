package com.example.college_explorer.dto;

public class CollegeRequest {
    private String name;
    private String location;
    private String website;
    private String imageUrl;
    private String topPackage;
    private String category; // e.g., TOP_COLLEGE, TOP_ACADEMICS, TOP_PLACEMENTS

    // New fields
    private Integer ranking;
    private String description;
    private Integer established;

    private boolean homeTop;
    
    // Getters and Setters
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }
    public void setLocation(String location) {
        this.location = location;
    }

    public String getWebsite() {
        return website;
    }
    public void setWebsite(String website) {
        this.website = website;
    }

    public String getImageUrl() {
        return imageUrl;
    }
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getTopPackage() {
        return topPackage;
    }
    public void setTopPackage(String topPackage) {
        this.topPackage = topPackage;
    }

    public String getCategory() {
        return category;
    }
    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getRanking() {
        return ranking;
    }
    public void setRanking(Integer ranking) {
        this.ranking = ranking;
    }

    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getEstablished() {
        return established;
    }
    public void setEstablished(Integer established) {
        this.established = established;
    }

    public boolean isHomeTop() {
        return homeTop;
    }

    public void setHomeTop(boolean homeTop) {
        this.homeTop = homeTop;
    }
}
