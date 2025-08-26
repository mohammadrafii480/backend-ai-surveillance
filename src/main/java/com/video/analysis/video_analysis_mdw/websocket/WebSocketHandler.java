package com.video.analysis.video_analysis_mdw.websocket;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

public class WebSocketHandler extends TextWebSocketHandler {
    
    private static final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private static final Set<String> activeCameras = new CopyOnWriteArraySet<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String idCamera = getIdCameraFromSession(session);
        if (idCamera != null) {
            sessions.put(idCamera, session);
            activeCameras.add(idCamera);
            System.out.println("New connection for idCamera: " + idCamera);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, org.springframework.web.socket.CloseStatus status) {
        String idCamera = getIdCameraFromSession(session);
        if (idCamera != null) {
            sessions.remove(idCamera);
            activeCameras.remove(idCamera);
            System.out.println("Connection closed for idCamera: " + idCamera);
        }
    }

    private String getIdCameraFromSession(WebSocketSession session) {
        String query = session.getUri().getQuery();
        if (query != null && query.startsWith("idCamera=")) {
            return query.split("=")[1];
        }
        return null;
    }

    public void sendMessageToCamera(String idCamera, String message) {
        WebSocketSession session = sessions.get(idCamera);
        if (session != null && session.isOpen()) {
            try {
                session.sendMessage(new TextMessage(message));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public Set<String> getActiveCameras() {
        return activeCameras;
    }
}
