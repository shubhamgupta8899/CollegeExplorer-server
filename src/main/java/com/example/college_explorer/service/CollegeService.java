// File: CollegeService.java
package com.example.college_explorer.service;

import com.example.college_explorer.dto.CollegeRequest;
import com.example.college_explorer.model.Category;
import com.example.college_explorer.model.College;
import com.example.college_explorer.repository.CollegeRepository;
import com.example.college_explorer.response.CollegeResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CollegeService {

    @Autowired
    private CollegeRepository collegeRepository;

    // Add new college
    public CollegeResponse addCollege(CollegeRequest request) {
        College college = new College();
        college.setName(request.getName());
        college.setLocation(request.getLocation());
        college.setWebsite(request.getWebsite());
        college.setTopPackage(request.getTopPackage());
        college.setImageUrl(request.getImageUrl());

        // New fields
        college.setRanking(request.getRanking());
        college.setDescription(request.getDescription());
        college.setEstablished(request.getEstablished());
        college.setHomeTop(request.isHomeTop()); // ✅ add homeTop flag

        // Convert String → Enum safely
        try {
            college.setCategory(Category.valueOf(request.getCategory().toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid category: " + request.getCategory());
        }

        College saved = collegeRepository.save(college);
        return mapToResponse(saved);
    }

    // Update existing college
    public CollegeResponse updateCollege(Long id, CollegeRequest request) {
        College college = collegeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("College not found with id " + id));

        college.setName(request.getName());
        college.setLocation(request.getLocation());
        college.setWebsite(request.getWebsite());
        college.setTopPackage(request.getTopPackage());
        college.setImageUrl(request.getImageUrl());

        // New fields
        college.setRanking(request.getRanking());
        college.setDescription(request.getDescription());
        college.setEstablished(request.getEstablished());
        college.setHomeTop(request.isHomeTop()); // ✅ update homeTop

        try {
            college.setCategory(Category.valueOf(request.getCategory().toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid category: " + request.getCategory());
        }

        College updated = collegeRepository.save(college);
        return mapToResponse(updated);
    }

    // Delete
    public void deleteCollege(Long id) {
        if (!collegeRepository.existsById(id)) {
            throw new RuntimeException("College not found with id " + id);
        }
        collegeRepository.deleteById(id);
    }

    // Get by category
    public List<College> getCollegesByCategory(Category category) {
        return collegeRepository.findByCategory(category);
    }

    public List<College> getAllColleges() {
        return collegeRepository.findAll();
    }

    // ✅ Get Home Top Colleges
    public List<College> getHomeTopColleges() {
        return collegeRepository.findByHomeTopTrue();
    }

    // ✅ Admin can update any college to appear on home page
    public College markAsHomeTop(Long id, boolean homeTop) {
        College college = collegeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("College not found"));
        college.setHomeTop(homeTop);
        return collegeRepository.save(college);
    }

    // Convert entity → response
    private CollegeResponse mapToResponse(College college) {
        CollegeResponse response = new CollegeResponse();
        response.setId(college.getId());
        response.setName(college.getName());
        response.setLocation(college.getLocation());
        response.setWebsite(college.getWebsite());
        response.setTopPackage(college.getTopPackage());
        response.setImageUrl(college.getImageUrl());
        response.setCategory(college.getCategory().name());

        // New fields
        response.setRanking(college.getRanking());
        response.setDescription(college.getDescription());
        response.setEstablished(college.getEstablished());
        response.setHomeTop(college.isHomeTop()); 

        return response;
    }
}