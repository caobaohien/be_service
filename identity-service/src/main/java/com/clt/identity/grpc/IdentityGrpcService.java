package com.clt.identity.grpc;

import com.clt.identity.entity.AppUser;
import com.clt.identity.service.AuthService;
import com.clt.identity.service.AuthService.AuthResult;
import com.clt.identity.service.AuthService.LoginCommand;
import com.clt.identity.service.AuthService.RegisterCommand;
import com.clt.proto.identity.AuthReply;
import com.clt.proto.identity.IdentityServiceGrpc;
import com.clt.proto.identity.LoginRequest;
import com.clt.proto.identity.LogoutRequest;
import com.clt.proto.identity.RefreshRequest;
import com.clt.proto.identity.RegisterRequest;
import com.clt.proto.identity.UserInfo;
import com.google.protobuf.Empty;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.function.Supplier;

/** Thin transport adapter: proto <-> domain mapping only, no business logic. */
@GrpcService
@RequiredArgsConstructor
public class IdentityGrpcService extends IdentityServiceGrpc.IdentityServiceImplBase {

    private final AuthService auth;

    @Override
    public void register(RegisterRequest r, StreamObserver<UserInfo> out) {
        respond(out, () -> toProto(auth.register(
                new RegisterCommand(r.getEmail(), r.getPassword(), r.getFirstName(), r.getLastName()))));
    }

    @Override
    public void login(LoginRequest r, StreamObserver<AuthReply> out) {
        respond(out, () -> toProto(auth.login(
                new LoginCommand(r.getEmail(), r.getPassword(), r.getRememberMe(), r.getDeviceInfo()))));
    }

    @Override
    public void refresh(RefreshRequest r, StreamObserver<AuthReply> out) {
        respond(out, () -> toProto(auth.refresh(r.getRefreshToken())));
    }

    @Override
    public void logout(LogoutRequest r, StreamObserver<Empty> out) {
        respond(out, () -> {
            auth.logout(r.getRefreshToken());
            return Empty.getDefaultInstance();
        });
    }

    private static <T> void respond(StreamObserver<T> out, Supplier<T> action) {
        out.onNext(action.get());
        out.onCompleted();
    }

    private static UserInfo toProto(AppUser u) {
        return UserInfo.newBuilder().setId(u.getId().toString()).setFirstName(u.getFirstName())
                .setLastName(u.getLastName()).setCreatedAt(u.getCreatedAt().toString()).build();
    }

    private static AuthReply toProto(AuthResult r) {
        AuthReply.Builder b = AuthReply.newBuilder().setAccessToken(r.accessToken())
                .setAccessExpiresIn(r.accessExpiresIn()).setRefreshExpiresIn(r.refreshExpiresIn())
                .setUser(toProto(r.user()));
        if (r.refreshToken() != null) {
            b.setRefreshToken(r.refreshToken());
        }
        return b.build();
    }
}
