package com.video.analysis.video_analysis_mdw.model.request;
import java.util.List;
public class FaceRecognitionRequest {

    public static class VerifyFace {
        private String imageFace1;
        private String imageFace2;

        public VerifyFace(String imageFace1, String imageFace2) {
            this.imageFace1 = imageFace1;
            this.imageFace2 = imageFace2;
        }

        public String getImageFace1() { return imageFace1; }
        public String getImageFace2() { return imageFace2; }
    }

    public static class RegisterFace {
        private String personId;
        private String imageFace;
        private String tenantId;

        public RegisterFace(String personId, String imageFace, String tenantId) {
            this.personId = personId;
            this.imageFace = imageFace;
            this.tenantId = tenantId;
        }

        public String getPersonId() { return personId; }
        public String getImageFace() { return imageFace; }
        public String getTenantId() { return tenantId; }
    }

    public static class RegisterMultipleFace {
        private String personId;
        private List<String> imageFaces;
        private String tenantId;

        public RegisterMultipleFace(String personId, List<String> imageFaces, String tenantId) {
            this.personId = personId;
            this.imageFaces = imageFaces;
            this.tenantId = tenantId;
        }

        public String getPersonId() { return personId; }
        public List<String> getImageFaces() { return imageFaces; }
        public String getTenantId() { return tenantId; }
    }

    public static class IdentifyFace {
        private String trxId;
        private String imageFace;
        private String tenantId;

        public IdentifyFace(String trxId, String imageFace, String tenantId) {
            this.trxId = trxId;
            this.imageFace = imageFace;
            this.tenantId = tenantId;
        }

        public String getTrxId() { return trxId; }
        public String getImageFace() { return imageFace; }
        public String getTenantId() { return tenantId; }
    }

    public static class DeleteFace {
        private String tenantId;
        private String personId;

        public DeleteFace(String tenantId, String personId) {
            this.tenantId = tenantId;
            this.personId = personId;
        }

        public String getTenantId() { return tenantId; }
        public String getPersonId() { return personId; }
    }
}
