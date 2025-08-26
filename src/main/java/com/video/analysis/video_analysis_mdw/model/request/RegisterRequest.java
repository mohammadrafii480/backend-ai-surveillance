package com.video.analysis.video_analysis_mdw.model.request;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class RegisterRequest {
    private String full_name;
    private String email;
    private String password;
}
