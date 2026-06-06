package com.digitalsociety.society.grpc.server;

import com.digitalsociety.grpc.society.*;
import com.digitalsociety.society.entity.Flat;
import com.digitalsociety.society.entity.Society;
import com.digitalsociety.society.repository.FlatRepository;
import com.digitalsociety.society.repository.SocietyRepository;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import com.digitalsociety.grpc.society.FlatResponse;
import com.digitalsociety.grpc.society.SocietyResponse;

import java.util.Optional;

@GrpcService
@RequiredArgsConstructor
@Slf4j
public class SocietyVisitorGrpcService
        extends SocietyVisitorServiceGrpc.SocietyVisitorServiceImplBase {

    private final SocietyRepository societyRepository;
    private final FlatRepository    flatRepository;

    // ─── GetSocietyById ──────────────────────────────────────────────────────
    // visitor-service calls this to confirm the society exists before
    // creating a visitor record

    @Override
    public void getSocietyById(
            SocietyRequest request,
            StreamObserver<SocietyResponse> responseObserver) {

        long societyId = request.getSocietyId();
        log.debug("gRPC GetSocietyById: societyId={}", societyId);

        Optional<Society> society = societyRepository.findById(societyId);

        SocietyResponse response = society
                .map(s -> SocietyResponse.newBuilder()
                        .setId(s.getId())
                        .setName(s.getName())
                        .setCity(s.getCity() != null ? s.getCity() : "")
                        .setState(s.getState() != null ? s.getState() : "")
                        .setExists(true)
                        .build())
                .orElseGet(() -> {
                    log.warn("Society not found: id={}", societyId);
                    return SocietyResponse.newBuilder()
                            .setExists(false)
                            .build();
                });

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    // ─── GetFlatById ─────────────────────────────────────────────────────────
    // visitor-service calls this to:
    //   1. Confirm flat exists
    //   2. Get flat.societyId to verify it matches the guard's society

    @Override
    public void getFlatById(
            FlatRequest request,
            StreamObserver<FlatResponse> responseObserver) {

        long flatId = request.getFlatId();
        log.debug("gRPC GetFlatById: flatId={}", flatId);

        Optional<Flat> flat = flatRepository.findById(flatId);

        FlatResponse response = flat
                .map(f -> FlatResponse.newBuilder()
                        .setId(f.getId())
                        .setSocietyId(f.getSociety() != null ? f.getSociety().getId() : 0L)
                        .setFlatNumber(f.getFlatNumber())
                        .setBlockName(f.getBlockName() != null ? f.getBlockName() : "")
                        .setFloorNumber(f.getFloorNumber() != null ? f.getFloorNumber() : 0)
                        .setExists(true)
                        .build())
                .orElseGet(() -> {
                    log.warn("Flat not found: id={}", flatId);
                    return FlatResponse.newBuilder()
                            .setExists(false)
                            .build();
                });

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}