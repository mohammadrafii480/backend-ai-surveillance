package com.video.analysis.video_analysis_mdw.controller;

import java.util.LinkedHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.video.analysis.video_analysis_mdw.model.request.LoginRequest;
import com.video.analysis.video_analysis_mdw.model.request.RegisterRequest;
import com.video.analysis.video_analysis_mdw.services.AuthServices;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@Validated
@CrossOrigin(maxAge = 3600)
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "")
public class AuthController {
    
    @Autowired
    private final AuthServices authService;

    public AuthController(AuthServices authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Login User", description = "Endpoint Login User")
    public ResponseEntity<LinkedHashMap<String, Object>> login(@RequestBody LoginRequest loginRequest,
            HttpServletRequest request) {
        return authService.loginUser(loginRequest, request);
    }

    @PostMapping("/register")
    @Operation(summary = "Login User", description = "Endpoint Register User")
    public ResponseEntity<LinkedHashMap<String, Object>> registerUser(@RequestBody RegisterRequest registerRequest,
            HttpServletRequest request) {
        return authService.registerUser(registerRequest, request);
    }
}
