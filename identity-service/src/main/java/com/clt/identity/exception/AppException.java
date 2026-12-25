package com.clt.identity.exception;

import io.grpc.Status;

/** Business error carrying the canonical gRPC code it should be reported with. */
public class AppException extends RuntimeException {

    private final Status.Code code;

    public AppException(Status.Code code, String message) {
        super(message);
        this.code = code;
    }

    public Status.Code code() {
        return code;
    }

    public static AppException unauthenticated(String message) {
        return new AppException(Status.Code.UNAUTHENTICATED, message);
    }
}
