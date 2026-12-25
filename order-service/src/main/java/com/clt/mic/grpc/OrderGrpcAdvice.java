package com.clt.mic.grpc;

import com.clt.mic.exception.BadRequestException;
import com.clt.mic.exception.ResourceNotFoundException;
import io.grpc.Status;
import net.devh.boot.grpc.server.advice.GrpcAdvice;
import net.devh.boot.grpc.server.advice.GrpcExceptionHandler;

/** Domain-specific gRPC error mapping for order-service. */
@GrpcAdvice
public class OrderGrpcAdvice {

    @GrpcExceptionHandler(ResourceNotFoundException.class)
    public Status handle(ResourceNotFoundException e) {
        return Status.NOT_FOUND.withDescription(e.getMessage());
    }

    @GrpcExceptionHandler(BadRequestException.class)
    public Status handle(BadRequestException e) {
        return Status.INVALID_ARGUMENT.withDescription(e.getMessage());
    }
}
