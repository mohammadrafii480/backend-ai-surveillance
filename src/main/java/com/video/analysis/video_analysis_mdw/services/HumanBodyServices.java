package com.video.analysis.video_analysis_mdw.services;
import java.util.ArrayList;
import java.util.Base64;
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
import com.video.analysis.video_analysis_mdw.entity.ImageDataHuman;
import com.video.analysis.video_analysis_mdw.entity.HumanBodyTemplate;
import com.video.analysis.video_analysis_mdw.model.RequestGambar;
import com.video.analysis.video_analysis_mdw.model.request.HumanBodyRequest;
import com.video.analysis.video_analysis_mdw.model.response.ImageDataResponse;
import com.video.analysis.video_analysis_mdw.model.response.HumanBodyResponse;
import com.video.analysis.video_analysis_mdw.repository.ImageDataHumanRepository;
import com.video.analysis.video_analysis_mdw.repository.HumanBodyRepository;

@Service
public class HumanBodyServices {
    @Autowired
    private HumanBodyRepository humanBodyRepository;

    @Autowired
    private ImageDataHumanRepository imageDataHumanRepository;

    private JwtUtil jwtUtil;

    public HumanBodyServices(HumanBodyRepository humanBodyRepository, ImageDataHumanRepository imageDataHumanRepository, JwtUtil jwtUtil) {
        this.humanBodyRepository = humanBodyRepository;
        this.imageDataHumanRepository = imageDataHumanRepository;
        this.jwtUtil = jwtUtil;
    }

    public ResponseEntity<LinkedHashMap<String, Object>> createNewHumanBody(HumanBodyRequest humanBodyRequest, HttpServletRequest request) {
        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        String uuid_user_login = jwtUtil.getUuidFromToken(request);
        try {
            if (humanBodyRequest.getName().isEmpty() || 
            humanBodyRequest.getName() == null ||
            humanBodyRequest.getGender().isEmpty() ||
            humanBodyRequest.getGender() == null ||
            humanBodyRequest.getDescription().isEmpty() ||
            humanBodyRequest.getDescription() == null) {
                String message = "Invalid Request";
                response.put("status", "ERROR");
                response.put("message", message);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            } else {
                String message = "Successfuly create data";
                Date currentDate = new Date();
                HumanBodyTemplate humanBodyTemplate = mappingData(uuid_user_login, humanBodyRequest, currentDate, currentDate);
                if (humanBodyRequest.getImageData().size() > 0) {
                    for(RequestGambar gambar : humanBodyRequest.getImageData()){
                        imageDataHumanRepository.save(mappingDataImageData(uuid_user_login,humanBodyTemplate.getUuid(),gambar.getImageBase64(),gambar.getFileName(),currentDate,currentDate));
                    }
                }
                humanBodyRepository.save(humanBodyTemplate);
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

    public ResponseEntity<LinkedHashMap<String, Object>> serviceUpdateData(UUID uuid, HumanBodyRequest humanBodyRequest,
            HttpServletRequest request) {
        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        String uuid_user_login = jwtUtil.getUuidFromToken(request);
        try {
            if (uuid != null &&
                    !uuid.toString().isEmpty() && 
                    humanBodyRequest.getName() != null &&
                    !humanBodyRequest.getName().isEmpty() &&
                    !humanBodyRequest.getGender().isEmpty() &&
                    humanBodyRequest.getGender() != null &&
                    !humanBodyRequest.getDescription().isEmpty() &&
                    humanBodyRequest.getDescription() != null) {
                Optional<HumanBodyTemplate> optional = humanBodyRepository.findByUuid(uuid);
                if (optional.isPresent()) {
                    List<ImageDataHuman> listImage = imageDataHumanRepository.findByUuidHumanBody(uuid);
                    if (listImage.size() > 0) {
                        imageDataHumanRepository.deleteByUuidHumanBody(uuid);
                    }
                    String message = "Update Data Succes";
                    Date currentDate = new Date();
                    HumanBodyTemplate existingData = optional.get();
                    HumanBodyTemplate updateData = mappingData(uuid_user_login, humanBodyRequest, existingData.getDate_created(),
                            currentDate);
    
                    // Set Value
                    updateData.setId(existingData.getId());
                    updateData.setUuid(uuid);
                    if (humanBodyRequest.getImageData().size() > 0) {
                        for(RequestGambar gambar : humanBodyRequest.getImageData()){
                            imageDataHumanRepository.save(mappingDataImageData(uuid_user_login,updateData.getUuid(),gambar.getImageBase64(),gambar.getFileName(),currentDate,currentDate));
                        }
                    }
                    // save the update entity
                    updateData = humanBodyRepository.save(updateData);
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
                Optional<HumanBodyTemplate> optional = humanBodyRepository.findByUuid(uuid);
                if (optional.isPresent()) {
                    List<ImageDataHuman> listImage = imageDataHumanRepository.findByUuidHumanBody(uuid);
                    if (listImage.size() > 0) {
                        imageDataHumanRepository.deleteByUuidHumanBody(uuid);
                    }
                    String message = "Success Delete";
                    humanBodyRepository.delete(optional.get());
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
        } 
        catch (Exception e) {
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
            Page<HumanBodyTemplate> list = humanBodyRepository.findAllData(UUID.fromString(uuid_user_login), pageable);
            List<HumanBodyResponse> listResponse = new ArrayList<>();

            for (HumanBodyTemplate humanBodyTemplate : list) {
                HumanBodyResponse humanBodyResponse = new HumanBodyResponse();
                humanBodyResponse.setId(humanBodyTemplate.getUuid());
                humanBodyResponse.setName(humanBodyTemplate.getName());
                humanBodyResponse.setGender(humanBodyTemplate.getGender());
                humanBodyResponse.setDescription(humanBodyTemplate.getDescription());
                humanBodyResponse.setWatchlist(humanBodyTemplate.isWatchlist());
                listResponse.add(humanBodyResponse);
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

    public ResponseEntity<LinkedHashMap<String, Object>> serviceGetListDataImage(UUID uuid) {
        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        try {
            List<ImageDataHuman> listImage = imageDataHumanRepository.findByUuidHumanBody(uuid);
            List<ImageDataResponse> listResponse = new ArrayList<>();

            for (ImageDataHuman imageDataHuman : listImage) {
                ImageDataResponse imageDataResponse = new ImageDataResponse();
                imageDataResponse.setId(imageDataHuman.getUuid());
                imageDataResponse.setImage(Base64.getEncoder().encodeToString(imageDataHuman.getImageData()));
                imageDataResponse.setFileName(imageDataHuman.getImageFileName());
                listResponse.add(imageDataResponse);
            }
            String message = "Succes Get Data";
            response.put("status", "SUKSES");
            response.put("message", message);
            response.put("data", listResponse);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    private HumanBodyTemplate mappingData(String uuidUser, HumanBodyRequest humanBodyRequest, Date createdDate, Date updatedDate) {
        HumanBodyTemplate humanBodyTemplate = new HumanBodyTemplate();
        humanBodyTemplate.setUuid(UUID.randomUUID());
        humanBodyTemplate.setUuid_user(UUID.fromString(uuidUser));
        humanBodyTemplate.setName(humanBodyRequest.getName());
        humanBodyTemplate.setGender(humanBodyRequest.getGender());
        humanBodyTemplate.setDescription(humanBodyRequest.getDescription());
        humanBodyTemplate.setWatchlist(humanBodyRequest.isWatchlist());
        humanBodyTemplate.setDate_created(createdDate);
        humanBodyTemplate.setDate_modified(updatedDate);
        humanBodyTemplate.setLast_modified_by(UUID.fromString(uuidUser));
        return humanBodyTemplate;
    }

    private ImageDataHuman mappingDataImageData(String uuidUser, UUID uuidHumanBody, String imageData, String fileName, Date createdDate, Date updatedDate) {
        ImageDataHuman imageDataHuman = new ImageDataHuman();
        imageDataHuman.setUuid(UUID.randomUUID());
        imageDataHuman.setUuid_user(UUID.fromString(uuidUser));
        imageDataHuman.setImageData(Base64.getDecoder().decode(imageData));
        imageDataHuman.setImageFileName(fileName);
        imageDataHuman.setUuidHumanBody(uuidHumanBody);
        imageDataHuman.setDate_created(createdDate);
        imageDataHuman.setDate_modified(updatedDate);
        imageDataHuman.setLast_modified_by(UUID.fromString(uuidUser));
        return imageDataHuman;
    }

    private LinkedHashMap<String, Object> getPageInfo(Page<HumanBodyTemplate> listIntent) {
        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        response.put("size", listIntent.getSize());
        response.put("totalItems", listIntent.getTotalElements());
        response.put("totalPages", listIntent.getTotalPages());
        response.put("currentPage", listIntent.getNumber());
        return response;
    }
}
