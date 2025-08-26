package com.video.analysis.video_analysis_mdw.model.response;
import java.util.Date;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class LogCameraResponse {
    private UUID id;
    private UUID idCamera;
    private String imageCrop;
    private String analysis;
    private String aiType;
    private UUID idSimilarity;
    private Date date_created;
}
