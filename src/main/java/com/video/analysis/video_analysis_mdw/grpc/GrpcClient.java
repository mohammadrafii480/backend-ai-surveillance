package com.video.analysis.video_analysis_mdw.grpc;

import io.face.engine.v2.DeleteFaceRequest;
import io.face.engine.v2.DeleteFaceResponse;
import io.face.engine.v2.GrpcProtoGrpc;
import io.face.engine.v2.IdentifyFaceRequest;
import io.face.engine.v2.IdentifyFaceRespones;
import io.face.engine.v2.RegisterFaceRequest;
import io.face.engine.v2.RegisterFaceResponse;
import io.face.engine.v2.RegisterMultipleFaceRequest;
import io.face.engine.v2.VerifyFaceRequest;
import io.face.engine.v2.VerifyResponse;
import io.grpc.ManagedChannel;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.video.analysis.video_analysis_mdw.model.RequestGambar;

import io.grpc.ManagedChannelBuilder;

@Service
public class GrpcClient {

    private final GrpcProtoGrpc.GrpcProtoBlockingStub stub;
    
    public GrpcClient() {
        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", 1235)
                .usePlaintext()
                .build();
        stub = GrpcProtoGrpc.newBlockingStub(channel);
    }

    public VerifyResponse verifyFace(String imageFace1, String imageFace2) {
        VerifyFaceRequest request = VerifyFaceRequest.newBuilder()
                .setImageFace1(imageFace1)
                .setImageFace2(imageFace2)
                .build();
        return stub.verifyFace(request);
    }

    public RegisterFaceResponse registerFace(String personId, String imageFace, String tenantId) {
        RegisterFaceRequest request = RegisterFaceRequest.newBuilder()
                .setPersonId(personId)
                .setImageFace(imageFace)
                .setTenantId(tenantId)
                .build();
        return stub.registerFace(request);
    }

    public RegisterFaceResponse registerMultipleFace(String personId, List<String> imageFaces, String tenantId) {
        RegisterMultipleFaceRequest request = RegisterMultipleFaceRequest.newBuilder()
                .setPersonId(personId)
                .addAllImageFace(imageFaces)
                .setTenantId(tenantId)
                .build();
        return stub.registerMultipleFace(request);
    }

    public IdentifyFaceRespones identifyFace(String trxId, String imageFace, String tenantId) {
        IdentifyFaceRequest request = IdentifyFaceRequest.newBuilder()
                .setTrxId(trxId)
                .setImageFace(imageFace)
                .setTenantId(tenantId)
                .build();
        return stub.identifyFace(request);
    }

    public DeleteFaceResponse deleteFace(String tenantId, String personId) {
        DeleteFaceRequest request = DeleteFaceRequest.newBuilder()
                .setTenantId(tenantId)
                .setPersonId(personId)
                .build();
        return stub.deleteFace(request);
    }
}
