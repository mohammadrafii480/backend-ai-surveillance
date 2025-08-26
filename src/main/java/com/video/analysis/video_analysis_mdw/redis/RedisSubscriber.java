package com.video.analysis.video_analysis_mdw.redis;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.video.analysis.video_analysis_mdw.model.request.LogCameraRequest;
import com.video.analysis.video_analysis_mdw.services.LogCameraServices;
import com.fasterxml.jackson.databind.JsonNode;

@Service
public class RedisSubscriber implements MessageListener {


    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private final LogCameraServices logCameraServices;

    public RedisSubscriber(LogCameraServices logCameraServices){
        this.logCameraServices = logCameraServices;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            LogCameraRequest logCameraRequest = new LogCameraRequest();
            String jsonString = new String(message.getBody()); // Konversi message ke String
            JsonNode jsonNode = objectMapper.readTree(jsonString); // Parsing JSON

            String idCamera = jsonNode.get("idCamera").asText();
            String base64Crop = jsonNode.get("base64Crop").asText();
            String aiType = jsonNode.get("aiType").asText();
            System.out.println("Extracted => idCamera: " + idCamera+" | aiType: "+aiType);

            logCameraRequest.setIdCamera(UUID.fromString(idCamera));
            logCameraRequest.setImageCrop(base64Crop);
            logCameraRequest.setAnalysis("-");
            logCameraRequest.setAiType(aiType);
            logCameraRequest.setIdSimilarity(null);

            // Save
            logCameraServices.createNewLog(logCameraRequest);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
