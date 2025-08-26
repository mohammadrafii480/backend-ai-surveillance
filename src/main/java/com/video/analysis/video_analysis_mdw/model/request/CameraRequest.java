package com.video.analysis.video_analysis_mdw.model.request;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CameraRequest {
    private UUID idArea;
    private String cameraName;
    private String flagModel;
    private String rtspCamera;
}
