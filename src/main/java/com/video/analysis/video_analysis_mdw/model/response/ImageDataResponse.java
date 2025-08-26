package com.video.analysis.video_analysis_mdw.model.response;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ImageDataResponse {
    private UUID id;
    private String image;
    private String fileName;
}
