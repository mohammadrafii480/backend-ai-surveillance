package com.video.analysis.video_analysis_mdw.controller;

import java.util.LinkedHashMap;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.video.analysis.video_analysis_mdw.model.request.PersonDataRequest;
import com.video.analysis.video_analysis_mdw.services.PersonDataServices;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@Validated
@CrossOrigin(maxAge = 3600)
@RequestMapping("/api/face-enrollment")
@Tag(name = "Face Identity Enrollment", description = "")
public class PersonDataController {

    @Autowired
    private final PersonDataServices personDataServices;

    public PersonDataController(PersonDataServices personDataServices){
        this.personDataServices = personDataServices;
    }

    @PostMapping("/create")
    @Operation(summary = "Create Person Identity Baru", description = "Endpoint Add Face Identity")
    public ResponseEntity<LinkedHashMap<String, Object>> createPersonData(@RequestBody PersonDataRequest personDataRequest,
            HttpServletRequest request) {
        return personDataServices.createNewPersonData(personDataRequest, request);
    }

    @GetMapping("/get-list")
    @Operation(summary = "Get Person Identity List", description = "Endpoint Get Person Identity List")
    public ResponseEntity<LinkedHashMap<String, Object>> getPersonDataList(@RequestParam(required = true, defaultValue = "0") Integer page, @RequestParam(required = true, defaultValue = "20") Integer size, HttpServletRequest request) {
        return personDataServices.serviceGetListData(request, page, size);
    }

    @GetMapping("/get-list/image/{uuid}")
    @Operation(summary = "Get Person Identity Image List", description = "Endpoint Get Person Image Identity List")
    public ResponseEntity<LinkedHashMap<String, Object>> getImagePersonDataList(@PathVariable UUID uuid) {
        return personDataServices.serviceGetListDataImage(uuid);
    }

    @PostMapping("/update/{uuid}")
    @Operation(summary = "Update Person Identity", description = "Endpoint Update Person Identity")
    public ResponseEntity<LinkedHashMap<String, Object>> updatePersonData(@RequestBody PersonDataRequest personDataRequest,
            HttpServletRequest request,
            @PathVariable UUID uuid) {
        return personDataServices.serviceUpdateData(uuid, personDataRequest, request);
    }

    @PostMapping("/delete/{uuid}")
    @Operation(summary = "Delete Person Identity", description = "Endpoint Delete Person Identity")
    public ResponseEntity<LinkedHashMap<String, Object>> deletePersonData(
            @PathVariable UUID uuid) {
        return personDataServices.serviceDeleteData(uuid);
    }
}
