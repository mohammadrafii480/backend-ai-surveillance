package com.video.analysis.video_analysis_mdw;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class VideoAnalysisMdwApplication {

	public static void main(String[] args) {
		SpringApplication.run(VideoAnalysisMdwApplication.class, args);
	}

}
