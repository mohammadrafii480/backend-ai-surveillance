package com.video.analysis.video_analysis_mdw.model.request;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class LogCameraRequest {
    private UUID idCamera;
    private String imageCrop;
    private String analysis;
    private String aiType;
    private UUID idSimilarity;
}
