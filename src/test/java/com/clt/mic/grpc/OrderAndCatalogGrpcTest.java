package com.clt.mic.grpc;

import com.clt.proto.catalog.CategoryListReply;
import com.clt.proto.catalog.CategoryProductsRequest;
import com.clt.proto.catalog.ProductListReply;
import com.clt.proto.catalog.SearchProductsRequest;
import com.clt.proto.order.GetAllOrdersRequest;
import com.clt.proto.order.OrderWithCustomerListReply;
import com.google.protobuf.Empty;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class OrderAndCatalogGrpcTest {

    @Autowired
    private OrderGrpcService orderGrpc;

    @Autowired
    private CatalogGrpcService catalogGrpc;

    @Test
    void getAllOrders_returnsOrdersWithCustomer() {
        OrderWithCustomerListReply reply = call(out -> orderGrpc.getAllOrders(
                GetAllOrdersRequest.newBuilder().setPage(1).setLimit(10).build(), out));
        assertThat(reply.getOrdersList()).isNotEmpty();
        assertThat(reply.getOrders(0).getOrderId()).isPositive();
        assertThat(reply.getOrders(0).getCustomer().getId()).isNotBlank();
    }

    @Test
    void catalogRpc_returnsCategoriesAndProducts() {
        CategoryListReply cats = call(out -> catalogGrpc.getAllCategories(Empty.getDefaultInstance(), out));
        assertThat(cats.getCategoriesList()).isNotEmpty();

        String category = cats.getCategories(0).getName();
        ProductListReply byCat = call(out -> catalogGrpc.getProductsByCategory(
                CategoryProductsRequest.newBuilder().setCategoryName(category).build(), out));
        assertThat(byCat.getProductsList()).isNotEmpty();

        ProductListReply searched = call(out -> catalogGrpc.searchProducts(
                SearchProductsRequest.newBuilder().setCategoryName(category).setPage(1).setLimit(5).build(), out));
        assertThat(searched.getProductsList()).isNotEmpty();
    }

    private static <T> T call(java.util.function.Consumer<StreamObserver<T>> rpc) {
        AtomicReference<T> result = new AtomicReference<>();
        rpc.accept(new StreamObserver<>() {
            @Override public void onNext(T value) { result.set(value); }
            @Override public void onError(Throwable t) { throw new AssertionError(t); }
            @Override public void onCompleted() {}
        });
        return result.get();
    }
}
