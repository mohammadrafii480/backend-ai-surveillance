package com.video.analysis.video_analysis_mdw.controller;

import java.util.LinkedHashMap;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.video.analysis.video_analysis_mdw.services.LogCameraServices;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;


@RestController
@Validated
@CrossOrigin(maxAge = 3600)
@RequestMapping("/api/log-camera")
@Tag(name = "Report Detection", description = "")
public class LogCameraController {

    @Autowired
    private final LogCameraServices reportServices;

    public LogCameraController(LogCameraServices reportServices) {
        this.reportServices = reportServices;
    }

    @GetMapping("/get-list/{uuid_camera}")
    @Operation(summary = "Get Report Person List", description = "Endpoint Get Report Detection List")
    public ResponseEntity<LinkedHashMap<String, Object>> getIntent(@PathVariable UUID uuid_camera, @RequestParam(required = true, defaultValue = "0") Integer page, @RequestParam(required = true, defaultValue = "20") Integer size) {
        return reportServices.serviceGetListData(uuid_camera, page, size);
    }
}
