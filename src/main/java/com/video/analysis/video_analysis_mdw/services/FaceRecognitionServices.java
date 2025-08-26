package com.video.analysis.video_analysis_mdw.services;
import java.util.LinkedHashMap;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.video.analysis.video_analysis_mdw.config.JwtUtil;
import com.video.analysis.video_analysis_mdw.entity.PersonTemplate;
import com.video.analysis.video_analysis_mdw.grpc.GrpcClient;
import com.video.analysis.video_analysis_mdw.model.request.FaceRecognitionRequest;
import com.video.analysis.video_analysis_mdw.model.response.PersonDataResponse;
import com.video.analysis.video_analysis_mdw.repository.PersonDataRepository;

import io.face.engine.v2.IdentifyFaceRespones;
import io.face.engine.v2.VerifyResponse;
import org.springframework.beans.factory.annotation.Autowired;

@Service
public class FaceRecognitionServices {

    private JwtUtil jwtUtil;
    
    @Autowired
    private GrpcClient client = new GrpcClient();

    @Autowired
    private PersonDataRepository personDataRepository;

    public FaceRecognitionServices(JwtUtil jwtUtil,GrpcClient client,PersonDataRepository personDataRepository){
        this.jwtUtil = jwtUtil;
        this.client = client;
        this.personDataRepository = personDataRepository;
    }

    public ResponseEntity<LinkedHashMap<String, Object>> verifyFace(FaceRecognitionRequest.VerifyFace verifyRequest){
        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        try {
            if (verifyRequest.getImageFace1().trim().isEmpty() || 
            verifyRequest.getImageFace1() == null ||
            verifyRequest.getImageFace2().trim().isEmpty() || 
            verifyRequest.getImageFace2() == null
            ) {
                String message = "Invalid Request";
                response.put("status", "ERROR");
                response.put("message", message);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            } else {
                String message = "Succesfully verified";
                VerifyResponse response_rpc = client.verifyFace(verifyRequest.getImageFace1(), verifyRequest.getImageFace2());
                if (response_rpc.getStatusCode().trim().equals("True")) {
                    response.put("status", "SUKSES");
                    response.put("message", message);
                    response.put("confidenceScore", Float.parseFloat(response_rpc.getSimilarityScore()));
                    return ResponseEntity.status(HttpStatus.OK).body(response);
                }
                else{
                    response.put("status", "ERROR");
                    response.put("message", response_rpc.getMessage());
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
                }
            }
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    public ResponseEntity<LinkedHashMap<String, Object>> identifyFace(FaceRecognitionRequest.IdentifyFace identifyFaceRequest){
        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        try {
            if (identifyFaceRequest.getImageFace().trim().isEmpty() || 
            identifyFaceRequest.getImageFace() == null ||
            identifyFaceRequest.getTenantId().trim().isEmpty() || 
            identifyFaceRequest.getTenantId() == null
            ) {
                String message = "Invalid Request";
                response.put("status", "ERROR");
                response.put("message", message);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            } else {
                String message = "Succesfully verified";
                IdentifyFaceRespones response_rpc = client.identifyFace(
                    identifyFaceRequest.getTrxId().trim().isEmpty() ? UUID.randomUUID().toString() : identifyFaceRequest.getTrxId(), 
                    identifyFaceRequest.getImageFace(),identifyFaceRequest.getTenantId());
                if (response_rpc.getStatusCode().trim().equals("True")) {
                    Float conf = Float.parseFloat(response_rpc.getSimilarityScore());
                    if (conf > 0.55) {
                        Optional<PersonTemplate> optional = personDataRepository.findByUuid(UUID.fromString(response_rpc.getPersonId()));
                        if (optional.isPresent()) {
                            PersonDataResponse response_person = new PersonDataResponse();
                            response_person.setId(optional.get().getUuid());
                            response_person.setName(optional.get().getName());
                            response_person.setGender(optional.get().getGender());
                            response_person.setDescription(optional.get().getDescription());
                            response_person.setWatchlist(optional.get().isWatchlist());

                            response.put("status", "SUKSES");
                            response.put("message", message);
                            response.put("confidenceScore", conf);
                            response.put("data", response_person);
                            return ResponseEntity.status(HttpStatus.OK).body(response);
                        }
                        else{
                            response.put("status", "SUKSES");
                            response.put("message", message);
                            response.put("confidenceScore", 0.0);
                            response.put("data", null);
                            return ResponseEntity.status(HttpStatus.OK).body(response);
                        }
                    }
                    else{
                        response.put("status", "SUKSES");
                        response.put("message", message);
                        response.put("confidenceScore", 0.0);
                        response.put("data", null);
                        return ResponseEntity.status(HttpStatus.OK).body(response);
                    }
                }
                else{
                    response.put("status", "ERROR");
                    response.put("message", response_rpc.getMessage());
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
                }
            }
        } catch (Exception e) {
            response.put("status", "ERROR");
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

}
