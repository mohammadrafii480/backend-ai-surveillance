package com.video.analysis.video_analysis_mdw.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.video.analysis.video_analysis_mdw.entity.HumanBodyTemplate;

import org.springframework.data.domain.Pageable;
import io.swagger.v3.oas.annotations.Hidden;

@Hidden
public interface HumanBodyRepository extends JpaRepository<HumanBodyTemplate, Integer>{
    Optional<HumanBodyTemplate> findByUuid(UUID uuid);

    @Query(nativeQuery = true, value = "SELECT * FROM human_body WHERE uuid_user = :uuidUser ORDER BY id DESC")
    Page<HumanBodyTemplate> findAllData(@Param("uuidUser") UUID uuidUser, Pageable pageable);
}
