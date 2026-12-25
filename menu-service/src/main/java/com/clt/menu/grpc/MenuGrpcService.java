package com.clt.menu.grpc;

import com.clt.common.security.JwtServerInterceptor;
import com.clt.menu.service.MenuService;
import com.clt.menu.service.MenuService.MenuNode;
import com.clt.proto.menu.MenuButton;
import com.clt.proto.menu.MenuItem;
import com.clt.proto.menu.MenuListReply;
import com.clt.proto.menu.MenuServiceGrpc;
import com.google.protobuf.Empty;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;

/** Thin gRPC adapter over {@link MenuService}; every call requires a valid JWT. */
@GrpcService(interceptors = JwtServerInterceptor.class)
@RequiredArgsConstructor
public class MenuGrpcService extends MenuServiceGrpc.MenuServiceImplBase {

    private final MenuService menus;

    @Override
    public void getMenuTree(Empty request, StreamObserver<MenuListReply> out) {
        MenuListReply.Builder reply = MenuListReply.newBuilder();
        menus.getMenuTree().forEach(n -> reply.addMenus(toProto(n)));
        out.onNext(reply.build());
        out.onCompleted();
    }

    private static MenuItem toProto(MenuNode n) {
        var m = n.menu();
        MenuItem.Builder b = MenuItem.newBuilder().setId(m.getId()).setName(m.getName()).setLevel(m.getLevel());
        if (m.getParentId() != null) {
            b.setParentId(m.getParentId());
        }
        if (m.getPath() != null) {
            b.setPath(m.getPath());
        }
        if (m.getComponent() != null) {
            b.setComponent(m.getComponent());
        }
        n.buttons().forEach(btn -> b.addButtons(MenuButton.newBuilder()
                .setCode(btn.getCode()).setLabel(btn.getLabel()).setVariant(btn.getVariant())));
        return b.build();
    }
}
