package com.video.analysis.video_analysis_mdw.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.video.analysis.video_analysis_mdw.entity.ImageDataPerson;


import io.swagger.v3.oas.annotations.Hidden;
import java.util.UUID;


@Hidden
public interface ImageDataPersonRepository extends JpaRepository<ImageDataPerson, Integer>{
    List<ImageDataPerson> findByUuidPersonData(UUID uuidPersonData);

    @Modifying
    @Transactional
    @Query(nativeQuery = true,value = "DELETE FROM image_data_person WHERE uuid_person_data = :uuidPersonData")
    void deleteByUuidPersonData(@Param("uuidPersonData") UUID uuidPersonData);

}
