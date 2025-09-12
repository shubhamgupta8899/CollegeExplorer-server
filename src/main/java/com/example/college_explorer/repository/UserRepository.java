// UserRepository.java
package com.example.college_explorer.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.college_explorer.model.Role;
import com.example.college_explorer.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByRole(Role role);

     User findByResetToken(String resetToken);
}
