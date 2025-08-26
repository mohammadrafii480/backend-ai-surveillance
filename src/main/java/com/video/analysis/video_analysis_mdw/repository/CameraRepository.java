package com.video.analysis.video_analysis_mdw.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;

import com.video.analysis.video_analysis_mdw.entity.CameraIp;

import io.swagger.v3.oas.annotations.Hidden;

@Hidden
public interface CameraRepository extends JpaRepository<CameraIp,Integer>{
    Optional<CameraIp> findByUuid(UUID uuid);

    List<CameraIp> findByUuidArea(UUID uuid);    

    @Query(nativeQuery = true, value = "SELECT * FROM camera WHERE uuid_user = :uuidUser ORDER BY id DESC")
    Page<CameraIp> findAllData(@Param("uuidUser") UUID uuidUser, Pageable pageable);
}
