package com.example.college_explorer.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.college_explorer.dto.CollegeRequest;
import com.example.college_explorer.response.CollegeResponse;
import com.example.college_explorer.service.CollegeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private CollegeService collegeService;

    @GetMapping("/test")
    public String testAdmin() {
        return "Admin access granted!";
    }

    @PostMapping("/colleges")
    public ResponseEntity<CollegeResponse> addCollege(@Valid @RequestBody CollegeRequest request) {
        CollegeResponse response = collegeService.addCollege(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/colleges/{id}")
    public ResponseEntity<CollegeResponse> updateCollege(
            @PathVariable Long id,
            @Valid @RequestBody CollegeRequest collegeRequest) {
        CollegeResponse response = collegeService.updateCollege(id, collegeRequest);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/colleges/{id}")
    public ResponseEntity<String> deleteCollege(@PathVariable Long id) {
        collegeService.deleteCollege(id);
        return ResponseEntity.ok("College deleted successfully");
    }
}
