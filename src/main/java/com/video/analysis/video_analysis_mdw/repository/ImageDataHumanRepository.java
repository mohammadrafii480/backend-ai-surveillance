package com.video.analysis.video_analysis_mdw.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.video.analysis.video_analysis_mdw.entity.ImageDataHuman;

import io.swagger.v3.oas.annotations.Hidden;

@Hidden
public interface ImageDataHumanRepository extends JpaRepository<ImageDataHuman, Integer>{
    List<ImageDataHuman> findByUuidHumanBody(UUID uuidHumanBody);

    @Modifying
    @Transactional
    @Query(nativeQuery = true,value = "DELETE FROM image_data_human WHERE uuid_human_body = :uuidHumanBody")
    void deleteByUuidHumanBody(@Param("uuidHumanBody") UUID uuidHumanBody);
}
