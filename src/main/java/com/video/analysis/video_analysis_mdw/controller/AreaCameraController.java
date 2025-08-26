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

import com.video.analysis.video_analysis_mdw.model.request.AreacamRequest;
import com.video.analysis.video_analysis_mdw.services.AreacamServices;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@Validated
@CrossOrigin(maxAge = 3600)
@RequestMapping("/api/area-cam")
@Tag(name = "Area Camera", description = "")
public class AreaCameraController {

    @Autowired
    private final AreacamServices areacamServices;

    public AreaCameraController(AreacamServices areacamServices) {
        this.areacamServices = areacamServices;
    }

    @PostMapping("/create")
    @Operation(summary = "Create Area Camera Baru", description = "Endpoint Add Area Camera")
    public ResponseEntity<LinkedHashMap<String, Object>> createIntent(@RequestBody AreacamRequest areacamRequest,
            HttpServletRequest request) {
        return areacamServices.createNewArea(areacamRequest, request);
    }

    @GetMapping("/get-list")
    @Operation(summary = "Get Area Camera List", description = "Endpoint Get Area Camera List")
    public ResponseEntity<LinkedHashMap<String, Object>> getIntent(@RequestParam(required = true, defaultValue = "0") Integer page, @RequestParam(required = true, defaultValue = "20") Integer size, HttpServletRequest request) {
        return areacamServices.serviceGetListData(request, page, size);
    }

    @PostMapping("/update/{uuid}")
    @Operation(summary = "Update Area Camera", description = "Endpoint Update Area Camera")
    public ResponseEntity<LinkedHashMap<String, Object>> updateIntent(@RequestBody AreacamRequest areacamRequest,
            HttpServletRequest request,
            @PathVariable UUID uuid) {
        return areacamServices.serviceUpdateData(uuid, areacamRequest, request);
    }

    @PostMapping("/delete/{uuid}")
    @Operation(summary = "Delete Intent", description = "Endpoint Delete Intent")
    public ResponseEntity<LinkedHashMap<String, Object>> deleteIntent(
            @PathVariable UUID uuid) {
        return areacamServices.serviceDeleteData(uuid);
    }

}
