package com.collectorexchange.resource.grpc;

import com.collectorexchange.grpc.resource.GetItemRequest;
import com.collectorexchange.grpc.resource.ItemResponse;
import com.collectorexchange.grpc.resource.LockItemRequest;
import com.collectorexchange.grpc.resource.LockItemResponse;
import com.collectorexchange.grpc.resource.ResourceServiceGrpc;
import com.collectorexchange.resource.model.Item;
import com.collectorexchange.resource.repository.ItemRepository;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService // Adnotacja rejestrująca bean jako serwer gRPC
@RequiredArgsConstructor
public class ResourceGrpcService extends ResourceServiceGrpc.ResourceServiceImplBase {

    private final ItemRepository itemRepository;

    @Override
    public void getItem(GetItemRequest request, StreamObserver<ItemResponse> responseObserver) {
        itemRepository.findById(request.getItemId()).ifPresentOrElse(
                item -> {
                    ItemResponse response = ItemResponse.newBuilder()
                            .setItemId(item.getId())
                            .setOwnerId(item.getOwnerId())
                            .setName(item.getName())
                            .setIsAvailable(item.isAvailable())
                            .build();
                    responseObserver.onNext(response);
                    responseObserver.onCompleted();
                },
                () -> responseObserver.onError(Status.NOT_FOUND
                        .withDescription("Item not found with ID: " + request.getItemId())
                        .asRuntimeException())
        );
    }

    @Override
    public void lockItem(LockItemRequest request, StreamObserver<LockItemResponse> responseObserver) {
        // Uproszczona logika: w prawdziwym systemie użylibyśmy transakcji Mongo lub Distributed Lock
        itemRepository.findById(request.getItemId()).ifPresentOrElse(
                item -> {
                    if (item.isAvailable()) {
                        item.setAvailable(false);
                        itemRepository.save(item);

                        responseObserver.onNext(LockItemResponse.newBuilder()
                                .setSuccess(true)
                                .setMessage("Item locked successfully")
                                .build());
                    } else {
                        responseObserver.onNext(LockItemResponse.newBuilder()
                                .setSuccess(false)
                                .setMessage("Item is already locked/unavailable")
                                .build());
                    }
                    responseObserver.onCompleted();
                },
                () -> responseObserver.onError(Status.NOT_FOUND.asRuntimeException())
        );
    }
}