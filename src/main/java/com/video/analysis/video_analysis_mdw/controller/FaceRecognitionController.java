package com.video.analysis.video_analysis_mdw.controller;

import java.util.LinkedHashMap;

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

import com.video.analysis.video_analysis_mdw.grpc.GrpcClient;
import com.video.analysis.video_analysis_mdw.model.request.FaceRecognitionRequest;
import com.video.analysis.video_analysis_mdw.services.FaceRecognitionServices;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;


@RestController
@Validated
@CrossOrigin(maxAge = 3600)
@RequestMapping("/api/face-recognition")
@Tag(name = "Face Recognition", description = "")
public class FaceRecognitionController {
    
    @Autowired
    FaceRecognitionServices faceRecognitionServices;

    public FaceRecognitionController(FaceRecognitionServices faceRecognitionServices) {
       this.faceRecognitionServices = faceRecognitionServices;
    }

    @PostMapping("/verifyFace")
    @Operation(summary = "Verify Face 1:1", description = "Endpoint Verifikasi Antar Wajah")
    public ResponseEntity<LinkedHashMap<String, Object>> verifyFaceEngine(@RequestBody FaceRecognitionRequest.VerifyFace verifyFaceRequest) {
        return faceRecognitionServices.verifyFace(verifyFaceRequest);
    }

    @PostMapping("/identifyFace")
    @Operation(summary = "Verify Face 1:N", description = "Endpoint Identifikasi Antar Wajah")
    public ResponseEntity<LinkedHashMap<String, Object>> identifyFaceEngine(@RequestBody FaceRecognitionRequest.IdentifyFace identifyFaceRequest) {
        return faceRecognitionServices.identifyFace(identifyFaceRequest);
    }
}
