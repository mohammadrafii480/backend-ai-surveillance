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
import com.video.analysis.video_analysis_mdw.model.request.CameraRequest;
import com.video.analysis.video_analysis_mdw.model.response.CameraResponse;
import com.video.analysis.video_analysis_mdw.repository.AreacamRepository;
import com.video.analysis.video_analysis_mdw.repository.CameraRepository;


@Service
public class CameraServices {

    @Autowired
    private CameraRepository cameraRepository;

    @Autowired
    private AreacamRepository areacamRepository;

    private JwtUtil jwtUtil;

    public CameraServices(AreacamRepository areacamRepository, CameraRepository cameraRepository, JwtUtil jwtUtil) {
        this.cameraRepository = cameraRepository;
        this.areacamRepository = areacamRepository;
        this.jwtUtil = jwtUtil;
    }

    public ResponseEntity<LinkedHashMap<String, Object>> createNewCamera(CameraRequest cameraRequest,
            HttpServletRequest request) {
        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        String uuid_user_login = jwtUtil.getUuidFromToken(request);
        try {
            if (
            cameraRequest.getCameraName().isEmpty() || 
            cameraRequest.getCameraName() == null || 
            cameraRequest.getFlagModel().isEmpty() || 
            cameraRequest.getFlagModel() == null || 
            cameraRequest.getRtspCamera().isEmpty() ||
            cameraRequest.getRtspCamera() == null) {
                String message = "Invalid Request";
                response.put("status", "ERROR");
                response.put("message", message);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            } else {
                String message = "Create data successfully";
                Date currentDate = new Date();
                cameraRepository.save(mappingData(uuid_user_login, cameraRequest, currentDate, currentDate));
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
            Page<CameraIp> list = cameraRepository.findAllData(UUID.fromString(uuid_user_login), pageable);
            List<CameraResponse> listResponse = new ArrayList<>();

            for (CameraIp cameraIp : list) {
                CameraResponse areacamResponse = new CameraResponse();
                Areacam areacam = areacamRepository.findByUuid(cameraIp.getUuidArea()).orElse(null);
                areacamResponse.setId(cameraIp.getUuid());
                areacamResponse.setIdArea(cameraIp.getUuidArea());
                areacamResponse.setCameraName(cameraIp.getCamera_name());
                areacamResponse.setRtspCamera(cameraIp.getRtsp_camera());
                areacamResponse.setFlagModel(cameraIp.getFlag_model());
                areacamResponse.setAreaName(areacam != null ? areacam.getArea_name() : "");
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

    public ResponseEntity<LinkedHashMap<String, Object>> serviceUpdateData(UUID uuid, CameraRequest cameraRequest,
            HttpServletRequest request) {
        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        String uuid_user_login = jwtUtil.getUuidFromToken(request);
        try {
            if (uuid != null &&
                    !uuid.toString().isEmpty() && cameraRequest.getIdArea() != null &&
                    !cameraRequest.getIdArea().toString().isEmpty() &&
                    !cameraRequest.getCameraName().isEmpty() &&
                    cameraRequest.getCameraName() != null &&
                    !cameraRequest.getFlagModel().isEmpty() &&
                    cameraRequest.getFlagModel() != null &&
                    !cameraRequest.getRtspCamera().isEmpty() &&
                    cameraRequest.getRtspCamera() != null) {
                Optional<CameraIp> optional = cameraRepository.findByUuid(uuid);
                if (optional.isPresent()) {
                    String message = "Update Data Succes";
                    Date currentDate = new Date();
                    CameraIp existingData = optional.get();
                    CameraIp updateData = mappingData(uuid_user_login, cameraRequest, existingData.getDate_created(),
                            currentDate);

                    // Set Value
                    updateData.setId(existingData.getId());
                    updateData.setUuid(uuid);

                    // save the update entity
                    updateData = cameraRepository.save(updateData);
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
                Optional<CameraIp> optional = cameraRepository.findByUuid(uuid);
                if (optional.isPresent()) {
                    String message = "Success Delete";
                    cameraRepository.delete(optional.get());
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

    private CameraIp mappingData(String uuidUser, CameraRequest cameraRequest, Date createdDate, Date updatedDate) {
        CameraIp camera = new CameraIp();
        camera.setUuid(UUID.randomUUID());
        camera.setUuid_user(UUID.fromString(uuidUser));
        camera.setUuidArea(cameraRequest.getIdArea());
        camera.setCamera_name(cameraRequest.getCameraName());
        camera.setRtsp_camera(cameraRequest.getRtspCamera());
        camera.setFlag_model(cameraRequest.getFlagModel());
        camera.setDate_created(createdDate);
        camera.setDate_modified(updatedDate);
        camera.setLast_modified_by(UUID.fromString(uuidUser));
        return camera;
    }

    private LinkedHashMap<String, Object> getPageInfo(Page<CameraIp> listIntent) {
        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        response.put("size", listIntent.getSize());
        response.put("totalItems", listIntent.getTotalElements());
        response.put("totalPages", listIntent.getTotalPages());
        response.put("currentPage", listIntent.getNumber());
        return response;
    }
}
