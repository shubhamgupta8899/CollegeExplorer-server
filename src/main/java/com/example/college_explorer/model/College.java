package com.example.college_explorer.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class College {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String imageUrl;
    private String website;
    private String location;
    private String topPackage;

    private Integer ranking;      // new field
    private String description;    // new field
    private Integer established;   // new field

    @Enumerated(EnumType.STRING)
    private Category category; // TOP_COLLEGE, TOP_ACADEMICS, TOP_PLACEMENTS

    @Column(name = "home_top")
    private boolean homeTop;
    
    // ----- Getters and Setters -----

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getImageUrl() {
        return imageUrl;
    }
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getWebsite() {
        return website;
    }
    public void setWebsite(String website) {
        this.website = website;
    }

    public String getLocation() {
        return location;
    }
    public void setLocation(String location) {
        this.location = location;
    }

    public String getTopPackage() {
        return topPackage;
    }
    public void setTopPackage(String topPackage) {
        this.topPackage = topPackage;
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

    public Category getCategory() {
        return category;
    }
    public void setCategory(Category category) {
        this.category = category;
    }

    public boolean isHomeTop(){

        return homeTop;
    }

    public void setHomeTop(boolean homeTop){

        this.homeTop = homeTop;
    }
}
