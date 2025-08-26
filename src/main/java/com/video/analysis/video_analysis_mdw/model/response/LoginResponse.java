package com.video.analysis.video_analysis_mdw.model.response;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class LoginResponse {
    private UUID id;
    private String full_name;
    private String email;
    private String token;
}
