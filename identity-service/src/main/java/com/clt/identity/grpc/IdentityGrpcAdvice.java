package com.clt.identity.grpc;

import com.clt.identity.exception.AppException;
import io.grpc.Status;
import net.devh.boot.grpc.server.advice.GrpcAdvice;
import net.devh.boot.grpc.server.advice.GrpcExceptionHandler;

/** Domain-specific gRPC error mapping for identity-service. */
@GrpcAdvice
public class IdentityGrpcAdvice {

    @GrpcExceptionHandler(AppException.class)
    public Status handle(AppException e) {
        return e.code().toStatus().withDescription(e.getMessage());
    }
}
