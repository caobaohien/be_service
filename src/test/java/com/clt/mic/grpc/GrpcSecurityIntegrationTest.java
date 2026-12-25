package com.clt.mic.grpc;

import com.clt.identity.repository.AppUserRepository;
import com.clt.proto.catalog.CatalogServiceGrpc;
import com.clt.proto.catalog.CategoryProductsRequest;
import com.clt.proto.catalog.SearchProductsRequest;
import com.clt.proto.identity.AuthReply;
import com.clt.proto.identity.IdentityServiceGrpc;
import com.clt.proto.identity.LoginRequest;
import com.clt.proto.identity.RefreshRequest;
import com.clt.proto.identity.RegisterRequest;
import com.clt.proto.menu.MenuServiceGrpc;
import com.clt.proto.order.DeleteOrderRequest;
import com.clt.proto.order.GetAllOrdersRequest;
import com.clt.proto.order.OrderServiceGrpc;
import com.google.protobuf.Empty;
import io.grpc.ManagedChannel;
import io.grpc.Metadata;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.stub.AbstractStub;
import io.grpc.stub.MetadataUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static com.clt.common.security.JwtServerInterceptor.AUTHORIZATION;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * End-to-end through the real gRPC pipeline (interceptors + advice) using an in-process server,
 * so JWT protection and error mapping are covered by the build, not only by manual testing.
 */
@SpringBootTest
class GrpcSecurityIntegrationTest {

    private static final String PASSWORD = "abc12345";

    @Autowired
    private AppUserRepository users;

    private ManagedChannel channel;
    private IdentityServiceGrpc.IdentityServiceBlockingStub identity;
    private String email;

    @BeforeEach
    void setUp() {
        channel = InProcessChannelBuilder.forName("be-service-test").directExecutor().build();
        identity = IdentityServiceGrpc.newBlockingStub(channel);
        email = "it-" + UUID.randomUUID() + "@example.com";
    }

    @AfterEach
    void tearDown() {
        channel.shutdownNow();
        users.findByEmail(email).ifPresent(users::delete); // refresh_token rows cascade
    }

    @Test
    void orderService_rejectsMissingOrInvalidToken_andAcceptsValidOne() {
        var orders = OrderServiceGrpc.newBlockingStub(channel);
        DeleteOrderRequest request = DeleteOrderRequest.newBuilder().setOrderId(Integer.MAX_VALUE).build();

        assertCode(Status.Code.UNAUTHENTICATED, () -> orders.deleteOrder(request));
        assertCode(Status.Code.UNAUTHENTICATED, () -> withToken(orders, "invalid.token.value").deleteOrder(request));

        // valid token passes the interceptor; the unknown id is then reported by the domain (404 equivalent)
        assertCode(Status.Code.NOT_FOUND, () -> withToken(orders, registerAndLogin(false).getAccessToken()).deleteOrder(request));
    }

    @Test
    void catalogService_requiresValidToken() {
        var catalog = CatalogServiceGrpc.newBlockingStub(channel);
        Empty empty = Empty.getDefaultInstance();
        var byCategory = CategoryProductsRequest.newBuilder().setCategoryName("x").build();
        var search = SearchProductsRequest.newBuilder().setCategoryName("x").build();

        // all three catalog RPCs reject missing / invalid tokens
        assertCode(Status.Code.UNAUTHENTICATED, () -> catalog.getAllCategories(empty));
        assertCode(Status.Code.UNAUTHENTICATED, () -> catalog.getProductsByCategory(byCategory));
        assertCode(Status.Code.UNAUTHENTICATED, () -> catalog.searchProducts(search));
        assertCode(Status.Code.UNAUTHENTICATED, () -> withToken(catalog, "invalid.token.value").getAllCategories(empty));

        // a valid token is accepted
        var authed = withToken(catalog, registerAndLogin(false).getAccessToken());
        assertThat(authed.getAllCategories(empty).getCategoriesList()).isNotEmpty();
    }

    @Test
    void menuService_requiresValidToken_andReturnsRecursiveTreeWithButtons() {
        var menus = MenuServiceGrpc.newBlockingStub(channel);
        Empty empty = Empty.getDefaultInstance();

        assertCode(Status.Code.UNAUTHENTICATED, () -> menus.getMenuTree(empty));

        var items = withToken(menus, registerAndLogin(false).getAccessToken()).getMenuTree(empty).getMenusList();
        var root = items.stream().filter(m -> m.getLevel() == 1 && m.getName().equals("Quản lý đơn hàng")).findFirst().orElseThrow();
        var child = items.stream().filter(m -> m.getPath().equals("/orders")).findFirst().orElseThrow();

        assertThat(root.hasParentId()).isFalse();
        assertThat(child.getLevel()).isEqualTo(2);
        assertThat(child.getParentId()).isEqualTo(root.getId());
        assertThat(child.getComponent()).isEqualTo("OrderListPage");
        assertThat(child.getButtonsList()).extracting(b -> b.getCode()).containsExactly("create", "delete");
        assertThat(items.indexOf(root)).isLessThan(items.indexOf(child)); // depth-first order
    }

    @Test
    void orderService_getAllOrders_requiresValidToken() {
        var orders = OrderServiceGrpc.newBlockingStub(channel);
        GetAllOrdersRequest request = GetAllOrdersRequest.newBuilder().setPage(1).setLimit(1).build();

        assertCode(Status.Code.UNAUTHENTICATED, () -> orders.getAllOrders(request));
        assertThat(withToken(orders, registerAndLogin(false).getAccessToken()).getAllOrders(request).getOrdersList())
                .hasSizeLessThanOrEqualTo(1);
    }

    @Test
    void identity_validationAndDuplicateErrors() {
        assertCode(Status.Code.INVALID_ARGUMENT, () -> identity.register(RegisterRequest.newBuilder()
                .setEmail("not-an-email").setPassword("x").setFirstName("").setLastName("").build()));

        registerAndLogin(false);
        assertCode(Status.Code.ALREADY_EXISTS, () -> identity.register(registerRequest()));
        assertCode(Status.Code.UNAUTHENTICATED, () -> identity.login(LoginRequest.newBuilder()
                .setEmail(email).setPassword("wrong-password1").build()));
    }

    @Test
    void identity_rememberMeControlsRefreshToken() {
        assertThat(registerAndLogin(false).getRefreshToken()).isEmpty();
        AuthReply remembered = login(true);
        assertThat(remembered.getRefreshToken()).isNotEmpty();
        assertThat(remembered.getAccessExpiresIn()).isEqualTo(900);
    }

    @Test
    void identity_refreshRotation_andReuseRevokesWholeFamily() {
        String first = registerAndLogin(true).getRefreshToken();

        AuthReply rotated = identity.refresh(RefreshRequest.newBuilder().setRefreshToken(first).build());
        assertThat(rotated.getRefreshToken()).isNotEqualTo(first);

        // replaying the already-used token = theft signal -> rejected and the whole family is revoked
        assertCode(Status.Code.UNAUTHENTICATED,
                () -> identity.refresh(RefreshRequest.newBuilder().setRefreshToken(first).build()));
        assertCode(Status.Code.UNAUTHENTICATED,
                () -> identity.refresh(RefreshRequest.newBuilder().setRefreshToken(rotated.getRefreshToken()).build()));
    }

    // ---- helpers -------------------------------------------------------------------------------------------

    private RegisterRequest registerRequest() {
        return RegisterRequest.newBuilder().setEmail(email).setPassword(PASSWORD)
                .setFirstName("It").setLastName("Test").build();
    }

    private AuthReply registerAndLogin(boolean rememberMe) {
        identity.register(registerRequest());
        return login(rememberMe);
    }

    private AuthReply login(boolean rememberMe) {
        return identity.login(LoginRequest.newBuilder().setEmail(email).setPassword(PASSWORD)
                .setRememberMe(rememberMe).build());
    }

    private static <S extends AbstractStub<S>> S withToken(S stub, String token) {
        Metadata headers = new Metadata();
        headers.put(AUTHORIZATION, "Bearer " + token);
        return stub.withInterceptors(MetadataUtils.newAttachHeadersInterceptor(headers));
    }

    private static void assertCode(Status.Code expected, Runnable call) {
        assertThatThrownBy(call::run)
                .isInstanceOfSatisfying(StatusRuntimeException.class,
                        e -> assertThat(e.getStatus().getCode()).isEqualTo(expected));
    }
}
