package com.example.college_explorer.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.college_explorer.dto.CollegeRequest;
import com.example.college_explorer.model.Category;
import com.example.college_explorer.model.College;
import com.example.college_explorer.response.CollegeResponse;
import com.example.college_explorer.service.CollegeService;

@RestController
@RequestMapping("/api/colleges")
@CrossOrigin(origins = "http://localhost:5173", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})  // allow React frontend
public class CollegeController {

    @Autowired
    private CollegeService collegeService;

    // Add college (Admin Only)
    @PostMapping("/add")
    public ResponseEntity<CollegeResponse> addCollege(@RequestBody CollegeRequest request) {
        CollegeResponse saved = collegeService.addCollege(request);
        return ResponseEntity.ok(saved);
    }

    // Get all colleges
    @GetMapping
    public ResponseEntity<List<CollegeResponse>> getAllColleges() {
        List<CollegeResponse> colleges = collegeService.getAllColleges()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(colleges);
    }

    // Get colleges by category (safely handle invalid category)
    @GetMapping("/category/{category}")
    public ResponseEntity<List<CollegeResponse>> getCollegesByCategory(@PathVariable String category) {
        Category cat;
        try {
            cat = Category.valueOf(category.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }

        List<CollegeResponse> colleges = collegeService.getCollegesByCategory(cat)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(colleges);
    }


    @GetMapping("/homeTopColleges")
    public List<College> getHomeTopColleges(){

        return collegeService.getHomeTopColleges();
    }

    @PutMapping("/{id}/markAsHomeTop")
    public College markAsHomeTop(@PathVariable Long id, @RequestParam boolean homeTop){

        return collegeService.markAsHomeTop(id, homeTop);
    }

    // Convert College → CollegeResponse (include new fields)
    private CollegeResponse mapToResponse(College college) {
        CollegeResponse response = new CollegeResponse();
        response.setId(college.getId());
        response.setName(college.getName());
        response.setImageUrl(college.getImageUrl());
        response.setWebsite(college.getWebsite());
        response.setLocation(college.getLocation());
        response.setTopPackage(college.getTopPackage());
        response.setCategory(college.getCategory().name());

        // New fields
        response.setRanking(college.getRanking());
        response.setDescription(college.getDescription());
        response.setEstablished(college.getEstablished());
        response.setHomeTop(college.isHomeTop());

        return response;
    }
}