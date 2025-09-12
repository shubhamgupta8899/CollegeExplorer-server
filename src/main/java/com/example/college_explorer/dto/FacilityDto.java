package com.example.college_explorer.dto;

import com.example.college_explorer.model.Facility;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class FacilityDto {
    private Long id;
    private String name;
    private Facility.FacilityType type;
    private String description;
    
    @JsonProperty("isStandard")
    private Boolean isStandard = false;
    
    private String standardType;
}