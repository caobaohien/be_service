package com.clt.common.security;

import io.grpc.Metadata;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import io.grpc.Status;
import io.jsonwebtoken.JwtException;

/** Rejects every gRPC call that does not carry a valid "authorization: Bearer &lt;jwt&gt;" metadata. */
public class JwtServerInterceptor implements ServerInterceptor {

    public static final Metadata.Key<String> AUTHORIZATION =
            Metadata.Key.of("authorization", Metadata.ASCII_STRING_MARSHALLER);

    private final JwtVerifier verifier;

    public JwtServerInterceptor(JwtVerifier verifier) {
        this.verifier = verifier;
    }

    @Override
    public <Q, R> ServerCall.Listener<Q> interceptCall(ServerCall<Q, R> call, Metadata headers,
                                                       ServerCallHandler<Q, R> next) {
        String header = headers.get(AUTHORIZATION);
        try {
            if (header == null || !header.startsWith("Bearer ")) {
                throw new JwtException("missing bearer token");
            }
            verifier.verify(header.substring(7));
        } catch (JwtException | IllegalArgumentException e) {
            call.close(Status.UNAUTHENTICATED.withDescription("Invalid or expired token"), new Metadata());
            return new ServerCall.Listener<>() {};
        }
        return next.startCall(call, headers);
    }
}
