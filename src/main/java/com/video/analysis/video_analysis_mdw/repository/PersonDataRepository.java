package com.video.analysis.video_analysis_mdw.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.video.analysis.video_analysis_mdw.entity.PersonTemplate;

import org.springframework.data.domain.Pageable;
import io.swagger.v3.oas.annotations.Hidden;

@Hidden
public interface PersonDataRepository extends JpaRepository<PersonTemplate, Integer>{
    Optional<PersonTemplate> findByUuid(UUID uuid);

    @Query(nativeQuery = true, value = "SELECT * FROM person_data WHERE uuid_user = :uuidUser ORDER BY id DESC")
    Page<PersonTemplate> findAllData(@Param("uuidUser") UUID uuidUser, Pageable pageable);
}
