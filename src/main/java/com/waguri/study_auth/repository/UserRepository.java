package com.waguri.study_auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.waguri.study_auth.entity.User;
import java.util.Optional;


public interface UserRepository extends JpaRepository<User, Integer> {
     Optional<User> findByEmail(String email);
     Boolean existsByEmail(String email);
}
