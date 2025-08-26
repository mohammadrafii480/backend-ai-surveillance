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

import com.video.analysis.video_analysis_mdw.model.request.CameraRequest;
import com.video.analysis.video_analysis_mdw.services.CameraServices;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@Validated
@CrossOrigin(maxAge = 3600)
@RequestMapping("/api/camera")
@Tag(name = "Camera", description = "")
public class CameraController {

    @Autowired
    private final CameraServices cameraServices;

    public CameraController(CameraServices cameraServices) {
        this.cameraServices = cameraServices;
    }

    @PostMapping("/create")
    @Operation(summary = "Create Camera Baru", description = "Endpoint Add Camera")
    public ResponseEntity<LinkedHashMap<String, Object>> createCamera(@RequestBody CameraRequest cameraRequest,
            HttpServletRequest request) {
        return cameraServices.createNewCamera(cameraRequest, request);
    }

    @GetMapping("/get-list")
    @Operation(summary = "Get Camera List", description = "Endpoint Get Camera List")
    public ResponseEntity<LinkedHashMap<String, Object>> getCamera(@RequestParam(required = true, defaultValue = "0") Integer page, @RequestParam(required = true, defaultValue = "20") Integer size, HttpServletRequest request) {
        return cameraServices.serviceGetListData(request, page, size);
    }

    @PostMapping("/update/{uuid}")
    @Operation(summary = "Update Camera", description = "Endpoint Update Camera")
    public ResponseEntity<LinkedHashMap<String, Object>> updateCamera(@RequestBody CameraRequest cameraRequest,
            HttpServletRequest request,
            @PathVariable UUID uuid) {
        return cameraServices.serviceUpdateData(uuid, cameraRequest, request);
    }

    @PostMapping("/delete/{uuid}")
    @Operation(summary = "Delete Camera", description = "Endpoint Delete Camera")
    public ResponseEntity<LinkedHashMap<String, Object>> deleteCamera(
            @PathVariable UUID uuid) {
        return cameraServices.serviceDeleteData(uuid);
    }
    
}
