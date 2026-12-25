package com.clt.grpc;

import io.grpc.Status;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.advice.GrpcAdvice;
import net.devh.boot.grpc.server.advice.GrpcExceptionHandler;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.stream.Collectors;

/**
 * Shared gRPC exception handlers across all modules.
 * Domain modules only declare @GrpcAdvice for their own domain exceptions (no duplicate mappings).
 */
@Slf4j
@GrpcAdvice
public class GlobalGrpcAdvice {

    @GrpcExceptionHandler(ConstraintViolationException.class)
    public Status handle(ConstraintViolationException e) {
        String msg = e.getConstraintViolations().stream()
                .map(v -> v.getPropertyPath().toString().replaceAll(".*\\.", "") + ": " + v.getMessage())
                .collect(Collectors.joining("; "));
        return Status.INVALID_ARGUMENT.withDescription(msg);
    }

    @GrpcExceptionHandler(DataIntegrityViolationException.class)
    public Status handle(DataIntegrityViolationException e) {
        log.warn("Data integrity violation", e);
        return Status.ALREADY_EXISTS.withDescription("Data integrity violation");
    }

    @GrpcExceptionHandler(Exception.class)
    public Status handleOthers(Exception e) {
        log.error("Unexpected error", e);
        return Status.INTERNAL.withDescription("Internal error");
    }
}
