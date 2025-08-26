package com.video.analysis.video_analysis_mdw.model.response;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CameraResponse {
    private UUID id;
    private UUID idArea;
    private String areaName;
    private String cameraName;
    private String flagModel;
    private String rtspCamera;
}
