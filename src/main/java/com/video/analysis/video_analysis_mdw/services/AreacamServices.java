package com.video.analysis.video_analysis_mdw.services;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.video.analysis.video_analysis_mdw.config.JwtUtil;
import com.video.analysis.video_analysis_mdw.entity.Areacam;
import com.video.analysis.video_analysis_mdw.entity.CameraIp;
import com.video.analysis.video_analysis_mdw.model.request.AreacamRequest;
import com.video.analysis.video_analysis_mdw.model.response.AreacamResponse;
import com.video.analysis.video_analysis_mdw.repository.AreacamRepository;
import com.video.analysis.video_analysis_mdw.repository.CameraRepository;

@Service
public class AreacamServices {

    @Autowired
    private AreacamRepository areacamRepository;

    @Autowired
    private CameraRepository cameraRepository;


    private JwtUtil jwtUtil;

    public AreacamServices(AreacamRepository areacamRepository, CameraRepository cameraRepository, JwtUtil jwtUtil) {
        this.areacamRepository = areacamRepository;
        this.cameraRepository = cameraRepository;
        this.jwtUtil = jwtUtil;
    }

    public ResponseEntity<LinkedHashMap<String, Object>> createNewArea(AreacamRequest areacamRequest,HttpServletRequest request) {
        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        String uuid_user_login = jwtUtil.getUuidFromToken(request);
        try {
            if (areacamRequest.getAreaName().isEmpty() || 
            areacamRequest.getAreaName() == null) {
                String message = "Invalid Request";
                response.put("status", "ERROR");
                response.put("message", message);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            } else {
                String message = "Create data successfully";
                Date currentDate = new Date();
                areacamRepository.save(mappingData(uuid_user_login, areacamRequest, currentDate, currentDate));
                response.put("status", "SUKSES");
                response.put("message", message);
                return ResponseEntity.status(HttpStatus.OK).body(response);
            }
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    public ResponseEntity<LinkedHashMap<String, Object>> serviceGetListData(HttpServletRequest request, Integer page,
            Integer size) {
        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        String uuid_user_login = jwtUtil.getUuidFromToken(request);
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Areacam> list = areacamRepository.findAllData(UUID.fromString(uuid_user_login), pageable);
            List<AreacamResponse> listResponse = new ArrayList<>();

            for (Areacam areacam : list) {
                AreacamResponse areacamResponse = new AreacamResponse();
                areacamResponse.setId(areacam.getUuid());
                areacamResponse.setAreaName(areacam.getArea_name());
                listResponse.add(areacamResponse);
            }
            String message = "Succes Get Data";
            response.put("status", "SUKSES");
            response.put("message", message);
            response.put("data", listResponse);
            response.putAll(getPageInfo(list));
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    public ResponseEntity<LinkedHashMap<String, Object>> serviceUpdateData(UUID uuid, AreacamRequest areacamRequest,
            HttpServletRequest request) {
        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        String uuid_user_login = jwtUtil.getUuidFromToken(request);
        try {
            if (uuid != null &&
                    !uuid.toString().isEmpty() && areacamRequest.getAreaName() != null &&
                    !areacamRequest.getAreaName().isEmpty()) {
                Optional<Areacam> optional = areacamRepository.findByUuid(uuid);
                if (optional.isPresent()) {
                    String message = "Update Data Succes";
                    Date currentDate = new Date();
                    Areacam existingData = optional.get();
                    Areacam updateData = mappingData(uuid_user_login, areacamRequest, existingData.getDate_created(),
                            currentDate);

                    // Set Value
                    updateData.setId(existingData.getId());
                    updateData.setUuid(uuid);

                    // save the update entity
                    updateData = areacamRepository.save(updateData);
                    response.put("status", "SUKSES");
                    response.put("message", message);
                    return ResponseEntity.status(HttpStatus.OK).body(response);
                } else {
                    String message = "Data Not Found";
                    response.put("status", "ERROR");
                    response.put("message", message);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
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

    public ResponseEntity<LinkedHashMap<String, Object>> serviceDeleteData(UUID uuid) {
        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        try {
            if (uuid != null &&
                    !uuid.toString().isEmpty()) {
                Optional<Areacam> optional = areacamRepository.findByUuid(uuid);
                if (optional.isPresent()) {
                    List<CameraIp> cameraIp = cameraRepository.findByUuidArea(uuid);   
                    if (cameraIp.size() > 0) {
                        String message = "Failed delete data, because this data is used in menu camera";
                        response.put("status", "ERROR");
                        response.put("message", message);
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
                    }
                    else{
                        String message = "Success Delete";
                        areacamRepository.delete(optional.get());
                        response.put("status", "SUKSES");
                        response.put("message", message);
                        return ResponseEntity.status(HttpStatus.OK).body(response);
                    }
                } else {
                    String message = "Data Not Found";
                    response.put("status", "ERROR");
                    response.put("message", message);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                }
            } else {
                String message = "Invalid Request";
                response.put("status", "ERROR");
                response.put("message", message);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
        } 
        catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    private Areacam mappingData(String uuidUser, AreacamRequest areacamRequest, Date createdDate, Date updatedDate) {
        Areacam areacam = new Areacam();
        areacam.setUuid(UUID.randomUUID());
        areacam.setUuid_user(UUID.fromString(uuidUser));
        areacam.setArea_name(areacamRequest.getAreaName());
        areacam.setDate_created(createdDate);
        areacam.setDate_modified(updatedDate);
        areacam.setLast_modified_by(UUID.fromString(uuidUser));
        return areacam;
    }

    private LinkedHashMap<String, Object> getPageInfo(Page<Areacam> listIntent) {
        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        response.put("size", listIntent.getSize());
        response.put("totalItems", listIntent.getTotalElements());
        response.put("totalPages", listIntent.getTotalPages());
        response.put("currentPage", listIntent.getNumber());
        return response;
    }

}
