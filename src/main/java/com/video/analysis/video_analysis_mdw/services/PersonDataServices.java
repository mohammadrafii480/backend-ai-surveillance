package com.video.analysis.video_analysis_mdw.services;

import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedList;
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
import com.video.analysis.video_analysis_mdw.entity.ImageDataPerson;
import com.video.analysis.video_analysis_mdw.entity.PersonTemplate;
import com.video.analysis.video_analysis_mdw.grpc.GrpcClient;
import com.video.analysis.video_analysis_mdw.model.RequestGambar;
import com.video.analysis.video_analysis_mdw.model.request.PersonDataRequest;
import com.video.analysis.video_analysis_mdw.model.response.ImageDataResponse;
import com.video.analysis.video_analysis_mdw.model.response.PersonDataResponse;
import com.video.analysis.video_analysis_mdw.repository.ImageDataPersonRepository;
import com.video.analysis.video_analysis_mdw.repository.PersonDataRepository;

import io.face.engine.v2.DeleteFaceResponse;
import io.face.engine.v2.RegisterFaceResponse;

class requestGamnbar {
    String fileName;
    String imageBase64;
}

@Service
public class PersonDataServices {

    @Autowired
    private PersonDataRepository personDataRepository;

    @Autowired
    private ImageDataPersonRepository imageDataPersonRepository;

    @Autowired
    private GrpcClient client = new GrpcClient();

    private JwtUtil jwtUtil;

    public PersonDataServices(PersonDataRepository personDataRepository, ImageDataPersonRepository imageDataPersonRepository, JwtUtil jwtUtil, GrpcClient client) {
        this.personDataRepository = personDataRepository;
        this.imageDataPersonRepository = imageDataPersonRepository;
        this.jwtUtil = jwtUtil;
        this.client = client;
    }

    public ResponseEntity<LinkedHashMap<String, Object>> createNewPersonData(PersonDataRequest personDataRequest, HttpServletRequest request) {
        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        String uuid_user_login = jwtUtil.getUuidFromToken(request);
        try {
            if (personDataRequest.getName().isEmpty() || 
            personDataRequest.getName() == null ||
            personDataRequest.getGender().isEmpty() ||
            personDataRequest.getGender() == null ||
            personDataRequest.getDescription().isEmpty() ||
            personDataRequest.getDescription() == null) {
                String message = "Invalid Request";
                response.put("status", "ERROR");
                response.put("message", message);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            } else {
                String message = "Successfuly create data";
                Date currentDate = new Date();
                PersonTemplate personTemplate = mappingData(uuid_user_login, personDataRequest, currentDate, currentDate);

                List<String> images_array = new LinkedList<>();
                RegisterFaceResponse response_rpc = null;

                if (personDataRequest.getImageData().size() > 1) {
                    for(RequestGambar gambar : personDataRequest.getImageData()){
                        images_array.add(gambar.getImageBase64());
                    }
                    response_rpc = client.registerMultipleFace(personTemplate.getUuid().toString(), images_array, "LIPPOMALL");
                }
                else if(personDataRequest.getImageData().size() == 1){
                    response_rpc = client.registerFace(personTemplate.getUuid().toString(), personDataRequest.getImageData().get(0).getImageBase64(), "LIPPOMALL");
                }

                if (response_rpc != null) {
                    if (response_rpc.getStatusCode().trim().equals("True")) {
                        if (personDataRequest.getImageData().size() > 0) {
                            for(RequestGambar gambar : personDataRequest.getImageData()){
                                imageDataPersonRepository.save(mappingDataImageData(uuid_user_login,personTemplate.getUuid(),gambar.getImageBase64(), gambar.getFileName(),currentDate,currentDate));
                            }
                        }
                        personDataRepository.save(personTemplate);
                        response.put("status", "SUKSES");
                        response.put("message", message);
                        return ResponseEntity.status(HttpStatus.OK).body(response);
                    }
                    else{
                        response.put("status", "ERROR");
                        response.put("message", response_rpc.getMessage());
                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
                    }
                }
                else{
                    response.put("status", "ERROR");
                    response.put("message", "Failed registered face");
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
                }        
            }
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    public ResponseEntity<LinkedHashMap<String, Object>> serviceUpdateData(UUID uuid, PersonDataRequest personDataRequest,
            HttpServletRequest request) {
        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        String uuid_user_login = jwtUtil.getUuidFromToken(request);
        try {
            if (uuid != null &&
                    !uuid.toString().isEmpty() && 
                    personDataRequest.getName() != null &&
                    !personDataRequest.getName().isEmpty() &&
                    !personDataRequest.getGender().isEmpty() &&
                    personDataRequest.getGender() != null &&
                    !personDataRequest.getDescription().isEmpty() &&
                    personDataRequest.getDescription() != null) {
                Optional<PersonTemplate> optional = personDataRepository.findByUuid(uuid);
                if (optional.isPresent()) {
                    List<ImageDataPerson> listImage = imageDataPersonRepository.findByUuidPersonData(uuid);
                    if (listImage.size() > 0) {
                        imageDataPersonRepository.deleteByUuidPersonData(uuid);
                        client.deleteFace("LIPPOMALL", uuid.toString());
                    }

                    List<String> images_array = new LinkedList<>();
                    RegisterFaceResponse response_rpc = null;

                    if (personDataRequest.getImageData().size() > 1) {
                        for(RequestGambar gambar : personDataRequest.getImageData()){
                            images_array.add(gambar.getImageBase64());
                        }
                        response_rpc = client.registerMultipleFace(uuid.toString(), images_array, "LIPPOMALL");
                    }
                    else if(personDataRequest.getImageData().size() == 1){
                        response_rpc = client.registerFace(uuid.toString(), personDataRequest.getImageData().get(0).getImageBase64(), "LIPPOMALL");
                    }

                    if (response_rpc != null) {
                        if (response_rpc.getStatusCode().trim().equals("True")) {
                            String message = "Update Data Succes";
                            Date currentDate = new Date();
                            PersonTemplate existingData = optional.get();
                            PersonTemplate updateData = mappingData(uuid_user_login, personDataRequest, existingData.getDate_created(),
                                    currentDate);
            
                            // Set Value
                            updateData.setId(existingData.getId());
                            updateData.setUuid(uuid);
                            System.out.println("personDataRequest.getImageData().size() : " + personDataRequest.getImageData().size());
                            if (personDataRequest.getImageData().size() > 0) {
                                for(RequestGambar gambar : personDataRequest.getImageData()){
                                    imageDataPersonRepository.save(mappingDataImageData(uuid_user_login,updateData.getUuid(),gambar.getImageBase64(),gambar.getFileName(),currentDate,currentDate));
                                }
                            }
                            // save the update entity
                            updateData = personDataRepository.save(updateData);
                            response.put("status", "SUKSES");
                            response.put("message", message);
                            return ResponseEntity.status(HttpStatus.OK).body(response);
                        }
                        else{
                            response.put("status", "ERROR");
                            response.put("message", response_rpc.getMessage());
                            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
                        }
                    }
                    else{
                        response.put("status", "ERROR");
                        response.put("message", "Failed updated face data");
                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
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
                Optional<PersonTemplate> optional = personDataRepository.findByUuid(uuid);
                if (optional.isPresent()) {
                    DeleteFaceResponse response_rpc = client.deleteFace("LIPPOMALL", uuid.toString());
                    if (response_rpc.getStatusCode().trim().equals("True")) {
                        List<ImageDataPerson> listImage = imageDataPersonRepository.findByUuidPersonData(uuid);
                        if (listImage.size() > 0) {
                            imageDataPersonRepository.deleteByUuidPersonData(uuid);
                        }
                        String message = "Success Delete";
                        personDataRepository.delete(optional.get());
                        response.put("status", "SUKSES");
                        response.put("message", message);
                        return ResponseEntity.status(HttpStatus.OK).body(response);
                    }
                    else{
                        String message = response_rpc.getMessage();
                        response.put("status", "ERROR");
                        response.put("message", message);
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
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

    public ResponseEntity<LinkedHashMap<String, Object>> serviceGetListData(HttpServletRequest request, Integer page,
            Integer size) {
        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        String uuid_user_login = jwtUtil.getUuidFromToken(request);
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<PersonTemplate> list = personDataRepository.findAllData(UUID.fromString(uuid_user_login), pageable);
            List<PersonDataResponse> listResponse = new ArrayList<>();

            for (PersonTemplate personTemplate : list) {
                PersonDataResponse personDataResponse = new PersonDataResponse();
                personDataResponse.setId(personTemplate.getUuid());
                personDataResponse.setName(personTemplate.getName());
                personDataResponse.setGender(personTemplate.getGender());
                personDataResponse.setDescription(personTemplate.getDescription());
                personDataResponse.setWatchlist(personTemplate.isWatchlist());
                listResponse.add(personDataResponse);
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
            List<ImageDataPerson> listImage = imageDataPersonRepository.findByUuidPersonData(uuid);
            List<ImageDataResponse> listResponse = new ArrayList<>();

            for (ImageDataPerson imageDataPerson : listImage) {
                ImageDataResponse imageDataResponse = new ImageDataResponse();
                imageDataResponse.setId(imageDataPerson.getUuid());
                imageDataResponse.setImage(Base64.getEncoder().encodeToString(imageDataPerson.getImageData()));
                imageDataResponse.setFileName(imageDataPerson.getImageFileName());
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

    private PersonTemplate mappingData(String uuidUser, PersonDataRequest personDataRequest, Date createdDate, Date updatedDate) {
        PersonTemplate personTemplate = new PersonTemplate();
        personTemplate.setUuid(UUID.randomUUID());
        personTemplate.setUuid_user(UUID.fromString(uuidUser));
        personTemplate.setName(personDataRequest.getName());
        personTemplate.setGender(personDataRequest.getGender());
        personTemplate.setDescription(personDataRequest.getDescription());
        personTemplate.setWatchlist(personDataRequest.isWatchlist());
        personTemplate.setDate_created(createdDate);
        personTemplate.setDate_modified(updatedDate);
        personTemplate.setLast_modified_by(UUID.fromString(uuidUser));
        return personTemplate;
    }

    private ImageDataPerson mappingDataImageData( String uuidUser, UUID uuidPersonData, String imageData,String fileName ,Date createdDate, Date updatedDate) {
        ImageDataPerson imageDataPerson = new ImageDataPerson();
        imageDataPerson.setUuid(UUID.randomUUID());
        imageDataPerson.setUuid_user(UUID.fromString(uuidUser));
        imageDataPerson.setImageData(Base64.getDecoder().decode(imageData));
        imageDataPerson.setImageFileName(fileName);
        imageDataPerson.setUuidPersonData(uuidPersonData);
        imageDataPerson.setDate_created(createdDate);
        imageDataPerson.setDate_modified(updatedDate);
        imageDataPerson.setLast_modified_by(UUID.fromString(uuidUser));
        return imageDataPerson;
    }

    private LinkedHashMap<String, Object> getPageInfo(Page<PersonTemplate> listIntent) {
        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        response.put("size", listIntent.getSize());
        response.put("totalItems", listIntent.getTotalElements());
        response.put("totalPages", listIntent.getTotalPages());
        response.put("currentPage", listIntent.getNumber());
        return response;
    }
}
