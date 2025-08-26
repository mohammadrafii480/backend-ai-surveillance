package com.video.analysis.video_analysis_mdw.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import com.video.analysis.video_analysis_mdw.entity.Areacam;

import io.swagger.v3.oas.annotations.Hidden;

@Hidden
public interface AreacamRepository extends JpaRepository<Areacam, Integer> {
    Optional<Areacam> findByUuid(UUID uuid);

    @Query(nativeQuery = true, value = "SELECT * FROM area_cam WHERE uuid_user = :uuidUser ORDER BY id DESC")
    Page<Areacam> findAllData(@Param("uuidUser") UUID uuidUser, Pageable pageable);
}
