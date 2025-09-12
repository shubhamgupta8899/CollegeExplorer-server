package com.example.college_explorer.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.college_explorer.model.Category;
import com.example.college_explorer.model.College;

public interface CollegeRepository extends JpaRepository<College, Long> {
    List<College> findByCategory(Category category);

    List<College> findByHomeTopTrue();
}
