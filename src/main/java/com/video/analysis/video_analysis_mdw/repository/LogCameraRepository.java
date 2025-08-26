package com.video.analysis.video_analysis_mdw.repository;

import java.util.Date;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;

import com.video.analysis.video_analysis_mdw.entity.LogCamera;

import io.swagger.v3.oas.annotations.Hidden;

@Hidden
public interface LogCameraRepository extends JpaRepository<LogCamera,Integer> {
    Optional<LogCamera> findByUuid(UUID uuid);
    
    @Query(nativeQuery = true, value = "SELECT * FROM log_camera WHERE id_camera = :uuidCamera ORDER BY id DESC")
    Page<LogCamera> findAllData(@Param("uuidCamera") UUID uuidCamera, Pageable pageable);

    @Query(nativeQuery = true, value = "SELECT * FROM log_camera WHERE id_camera = :uuidCamera AND date_created BETWEEN :startDate AND :endDate ORDER BY id DESC")
    Page<LogCamera> findAllDataFiltered(@Param("uuidCamera") UUID uuidCamera, @Param("startDate") Date startDate, @Param("endDate") Date endDate, Pageable pageable);
}
