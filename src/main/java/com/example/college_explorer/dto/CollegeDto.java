package com.example.college_explorer.dto;

import java.util.Date;
import java.util.List;

import com.example.college_explorer.model.Category;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class CollegeDto {
    private Long id;
    private String name;
    private String location;
    private String website;
    private String topPackage;

    // ✅ Core fields
    private String imageUrl;      // matches College.imageUrl
    private Integer ranking;      // matches College.ranking
    private String description;   // matches College.description
    private Integer established;  // matches College.established
    private Category category;    // matches College.category

    // ✅ Basic branding
    private String logoUrl;
    private String bannerUrl;

    // ✅ Optional details
    private String naacRating;
    private String approval;
    private String contactEmail;
    private String contactPhone;
    private String address;

    // ✅ Flags
    @JsonProperty("isFeatured")
    private Boolean isFeatured = false;

    private String featuredSection;
    private Integer featuredPriority;
    private String featuredLabel;

    @JsonProperty("isBanner")
    private Boolean isBanner = false;

    @JsonProperty("showInHomepageBanner")
    private Boolean showInHomepageBanner = false;

    @JsonProperty("isSponsored")
    private Boolean isSponsored = false;

    private Date sponsorshipEndDate;

    // ✅ Extra data (optional for details page)
    private List<CourseDto> courses;
    private List<FacilityDto> facilities;
    private List<GalleryImageDto> galleryImages;

    // ✅ System fields
    private Date createdAt;
    private Date updatedAt;
}
