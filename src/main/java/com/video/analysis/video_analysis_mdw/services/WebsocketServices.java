package com.video.analysis.video_analysis_mdw.services;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.video.analysis.video_analysis_mdw.model.response.LogCameraResponse;
import com.video.analysis.video_analysis_mdw.websocket.WebSocketHandler;
import java.util.Set;
import java.util.UUID;
import java.util.List;


@Service
public class WebsocketServices {

    private final WebSocketHandler webSocketHandler;

    private final LogCameraServices logCameraServices;

    public WebsocketServices(WebSocketHandler webSocketHandler, LogCameraServices logCameraServices) {
        this.webSocketHandler = webSocketHandler;
        this.logCameraServices = logCameraServices;
    }

    @Scheduled(fixedRate = 50000) // Kirim data setiap 5 detik
    public void sendCameraData() {
        Set<String> activeCameras = webSocketHandler.getActiveCameras();
        for (String idCamera : activeCameras) {
            System.out.println("Sent data to idCamera " + idCamera);
            List<LogCameraResponse> list = logCameraServices.serviceGetWebsocket(UUID.fromString(idCamera), 0, 5);
            System.out.println("list findAllDataFiltered " + list.toString());
            // Kirim data ke client yang sesuai
            webSocketHandler.sendMessageToCamera(idCamera, list.toString());
        }
    }
}
