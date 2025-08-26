package com.video.analysis.video_analysis_mdw.model.response;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class PersonDataResponse {
    private UUID id;
    private String name;
    private String gender;
    private String description;
    private boolean isWatchlist;
}
