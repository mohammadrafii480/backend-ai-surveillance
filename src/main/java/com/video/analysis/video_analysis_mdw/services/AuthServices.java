package com.video.analysis.video_analysis_mdw.services;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.UUID;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.video.analysis.video_analysis_mdw.config.JwtUtil;
import com.video.analysis.video_analysis_mdw.entity.User;
import com.video.analysis.video_analysis_mdw.model.request.LoginRequest;
import com.video.analysis.video_analysis_mdw.model.request.RegisterRequest;
import com.video.analysis.video_analysis_mdw.model.response.LoginResponse;
import com.video.analysis.video_analysis_mdw.repository.AuthRepository;

@Service
public class AuthServices {

    @Autowired
    private AuthRepository authRepository;

    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthServices(AuthRepository authRepository, BCryptPasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.authRepository = authRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public ResponseEntity<LinkedHashMap<String, Object>> registerUser(RegisterRequest registerRequest,
            HttpServletRequest request) {
        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        try {
            if (!registerRequest.getEmail().isEmpty() && 
            !registerRequest.getFull_name().isEmpty() && 
            !registerRequest.getPassword().isEmpty() && 

            registerRequest.getEmail() != null && 
            registerRequest.getFull_name() != null &&
            registerRequest.getEmail() != null &&
            registerRequest.getPassword() != null) {

                if (authRepository.findByEmail(registerRequest.getEmail().trim()).isPresent()) {
                    String message = "Email Already Exist";
                    response.put("status", "ERROR");
                    response.put("message", message);
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
                } else {
                    String message = "Register Successfully";
                    Date currentDate = new Date();
                    authRepository.save(mappingData(registerRequest, currentDate, currentDate));
                    response.put("status", "SUKSES");
                    response.put("message", message);
                    return ResponseEntity.status(HttpStatus.OK).body(response);
                }

            } else {
                String message = "Invalid Request";
                response.put("status", "ERROR");
                response.put("message", message);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    public ResponseEntity<LinkedHashMap<String, Object>> loginUser(LoginRequest loginRequest,
            HttpServletRequest request) {
        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        try {
            if (!loginRequest.getEmail().isEmpty() && 
            !loginRequest.getPassword().isEmpty() &&
            loginRequest.getEmail() != null &&
            loginRequest.getPassword() != null) {

                User user = authRepository.findByEmail(loginRequest.getEmail())
                        .orElse(null);
                if (user == null || !passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
                    String message = "Invalid Email or Password";
                    response.put("status", "ERROR");
                    response.put("message", message);
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
                } else {
                    String message = "Login Successfully";
                    String token = jwtUtil.createToken(user.getUuid().toString());
                    response.put("status", "SUKSES");
                    response.put("message", message);
                    response.put("data", buildResponseData(user, token));
                    return ResponseEntity.status(HttpStatus.OK).body(response);
                }
            } else {
                String message = "Invalid Request";
                response.put("status", "ERROR");
                response.put("message", message);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    private User mappingData(RegisterRequest registerRequest, Date createdDate, Date updatedDate) {
        User entity = new User();
        entity.setUuid(UUID.randomUUID());
        entity.setFull_name(registerRequest.getFull_name());
        entity.setEmail(registerRequest.getEmail());
        entity.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        entity.setDate_created(createdDate);
        entity.setDate_modified(updatedDate);
        entity.setLast_modified_by(entity.getUuid());
        return entity;
    }

    private LoginResponse buildResponseData(User user, String token) {
        LoginResponse entity = new LoginResponse();
        entity.setId(user.getUuid());
        entity.setFull_name(user.getFull_name());
        entity.setToken(token);
        entity.setEmail(user.getEmail());
        return entity;
    }

}
