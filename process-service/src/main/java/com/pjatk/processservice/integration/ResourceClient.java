package com.pjatk.processservice.integration;

import com.pjatk.grpc.resource.*;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

@Service
public class ResourceClient {

    @GrpcClient("resource-service")
    private ResourceServiceGrpcGrpc.ResourceServiceGrpcBlockingStub resourceStub;

    public ItemResponse getItem(String itemId) {
        try {
            return resourceStub.getItem(GetItemRequest.newBuilder().setItemId(itemId).build());
        } catch (Exception e) {
            // W prawdziwym systemie: mapowanie błędów gRPC na własne wyjątki biznesowe
            return null;
        }
    }

    public boolean lockItem(String itemId) {
        try {
            LockItemResponse response = resourceStub.lockItem(LockItemRequest.newBuilder().setItemId(itemId).build());
            return response.getSuccess();
        } catch (Exception e) {
            return false;
        }
    }
}
