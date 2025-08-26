package com.video.analysis.video_analysis_mdw.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import com.video.analysis.video_analysis_mdw.entity.User;

import io.swagger.v3.oas.annotations.Hidden;

@Hidden
public interface AuthRepository extends JpaRepository<User, Integer> {
    Optional<User> findByEmail(String email);

    Optional<User> findByUuid(UUID uuid);
}
