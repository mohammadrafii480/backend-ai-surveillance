package com.video.analysis.video_analysis_mdw.model.request;

import java.util.List;

import com.video.analysis.video_analysis_mdw.model.RequestGambar;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class HumanBodyRequest {
    private String name;
    private String gender;
    private String description;
    private boolean isWatchlist;
    private List<RequestGambar> imageData;
}
