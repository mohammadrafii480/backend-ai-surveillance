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

import com.video.analysis.video_analysis_mdw.model.request.HumanBodyRequest;
import com.video.analysis.video_analysis_mdw.services.HumanBodyServices;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@Validated
@CrossOrigin(maxAge = 3600)
@RequestMapping("/api/human-body-enrollment")
@Tag(name = "Human Body Enrollment", description = "")
public class HumanBodyController {
    @Autowired
    private final HumanBodyServices humanBodyServices;

    public HumanBodyController(HumanBodyServices humanBodyServices){
        this.humanBodyServices = humanBodyServices;
    }

    @PostMapping("/create")
    @Operation(summary = "Create Human Body Identity Baru", description = "Endpoint Add Human Body")
    public ResponseEntity<LinkedHashMap<String, Object>> createHumanBody(@RequestBody HumanBodyRequest humanBodyRequest,
            HttpServletRequest request) {
        return humanBodyServices.createNewHumanBody(humanBodyRequest, request);
    }

    @GetMapping("/get-list")
    @Operation(summary = "Get Human Body Identity List", description = "Endpoint Get Human Body Identity List")
    public ResponseEntity<LinkedHashMap<String, Object>> getHumanBodyList(@RequestParam(required = true, defaultValue = "0") Integer page, @RequestParam(required = true, defaultValue = "20") Integer size, HttpServletRequest request) {
        return humanBodyServices.serviceGetListData(request, page, size);
    }

    @GetMapping("/get-list/image/{uuid}")
    @Operation(summary = "Get Human Body Identity Image List", description = "Endpoint Get Human Body Image Identity List")
    public ResponseEntity<LinkedHashMap<String, Object>> getImagePersonDataList(@PathVariable UUID uuid) {
        return humanBodyServices.serviceGetListDataImage(uuid);
    }

    @PostMapping("/update/{uuid}")
    @Operation(summary = "Update Human Body Identity", description = "Endpoint Update Human Body Identity")
    public ResponseEntity<LinkedHashMap<String, Object>> updateHumanBody(@RequestBody HumanBodyRequest humanBodyRequest,
            HttpServletRequest request,
            @PathVariable UUID uuid) {
        return humanBodyServices.serviceUpdateData(uuid, humanBodyRequest, request);
    }

    @PostMapping("/delete/{uuid}")
    @Operation(summary = "Delete Human Body Identity", description = "Endpoint Delete Human Body Identity")
    public ResponseEntity<LinkedHashMap<String, Object>> deletePersonData(
            @PathVariable UUID uuid) {
        return humanBodyServices.serviceDeleteData(uuid);
    }
}
