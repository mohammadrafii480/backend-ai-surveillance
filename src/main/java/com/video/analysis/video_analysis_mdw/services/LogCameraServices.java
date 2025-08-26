package com.video.analysis.video_analysis_mdw.services;

import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.video.analysis.video_analysis_mdw.entity.LogCamera;
import com.video.analysis.video_analysis_mdw.model.request.LogCameraRequest;
import com.video.analysis.video_analysis_mdw.model.response.LogCameraResponse;
import com.video.analysis.video_analysis_mdw.repository.LogCameraRepository;

@Service
public class LogCameraServices {


    @Autowired
    private LogCameraRepository reportRepository;

    public LogCameraServices(LogCameraRepository reportRepository) {
        this.reportRepository = reportRepository;
    }


   public void createNewLog(LogCameraRequest logCameraRequest){
        Date currentDate = new Date();
        reportRepository.save(mappingData(logCameraRequest, currentDate, currentDate));
    }

    public List<LogCameraResponse> serviceGetWebsocket(UUID uuidCamera, Integer page,
    Integer size){
        Pageable pageable = PageRequest.of(page, size);
        Page<LogCamera> list = reportRepository.findAllData(uuidCamera, pageable);

        System.out.println("list findAllDataFiltered " + list.toString());

        List<LogCameraResponse> listResponse = new ArrayList<>();
        for (LogCamera report : list) {
            LogCameraResponse reportResponse = new LogCameraResponse();
            reportResponse.setId(report.getUuid());
            reportResponse.setIdCamera(report.getIdCamera());
            reportResponse.setImageCrop(Base64.getEncoder().encodeToString(report.getImageCrop()));
            reportResponse.setAnalysis(report.getResultsAnalysis());
            reportResponse.setAiType(report.getAiType());
            reportResponse.setIdSimilarity(report.getIdSimilarity());
            reportResponse.setDate_created(report.getDate_created());
            listResponse.add(reportResponse);
        }
        return listResponse;
    }

    public ResponseEntity<LinkedHashMap<String, Object>> serviceGetListData(UUID uuidCamera, Integer page,
            Integer size) {
        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<LogCamera> list = reportRepository.findAllData(uuidCamera, pageable);
            List<LogCameraResponse> listResponse = new ArrayList<>();

            for (LogCamera report : list) {
                LogCameraResponse reportResponse = new LogCameraResponse();
                reportResponse.setId(report.getUuid());
                reportResponse.setIdCamera(report.getIdCamera());
                reportResponse.setImageCrop(Base64.getEncoder().encodeToString(report.getImageCrop()));
                reportResponse.setAnalysis(report.getResultsAnalysis());
                reportResponse.setAiType(report.getAiType());
                reportResponse.setIdSimilarity(report.getIdSimilarity());
                reportResponse.setDate_created(report.getDate_created());
                listResponse.add(reportResponse);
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

    private LogCamera mappingData (LogCameraRequest logCameraRequest, Date createdDate, Date updatedDate){
        LogCamera logCamera = new LogCamera();
        logCamera.setUuid(UUID.randomUUID());
        logCamera.setIdCamera(logCameraRequest.getIdCamera());
        logCamera.setImageCrop(Base64.getDecoder().decode(logCameraRequest.getImageCrop()));
        logCamera.setResultsAnalysis(logCameraRequest.getAnalysis());
        logCamera.setAiType(logCameraRequest.getAiType());
        logCamera.setIdSimilarity(logCameraRequest.getIdSimilarity());
        logCamera.setDate_created(createdDate);
        logCamera.setDate_modified(updatedDate);
        logCamera.setLast_modified_by(UUID.randomUUID());
        return logCamera;
    }

    private LinkedHashMap<String, Object> getPageInfo(Page<LogCamera> listIntent) {
        LinkedHashMap<String, Object> response = new LinkedHashMap<>();
        response.put("size", listIntent.getSize());
        response.put("totalItems", listIntent.getTotalElements());
        response.put("totalPages", listIntent.getTotalPages());
        response.put("currentPage", listIntent.getNumber());
        return response;
    }
}
