package com.clt.mic.grpc;

import com.clt.common.security.JwtServerInterceptor;
import com.clt.mic.dto.request.OrderItemRequest;
import com.clt.mic.dto.request.OrderRequest;
import com.clt.mic.dto.response.CustomerResponse;
import com.clt.mic.dto.response.OrderResponse;
import com.clt.mic.dto.response.OrderWithCustomerResponse;
import com.clt.mic.dto.response.ProductResponse;
import com.clt.mic.service.OrderService;
import com.clt.proto.order.CreateOrderRequest;
import com.clt.proto.order.CustomerInfo;
import com.clt.proto.order.DeleteOrderRequest;
import com.clt.proto.order.GetAllOrdersRequest;
import com.clt.proto.order.OrderItem;
import com.clt.proto.order.OrderReply;
import com.clt.proto.order.OrderServiceGrpc;
import com.clt.proto.order.OrderWithCustomer;
import com.clt.proto.order.OrderWithCustomerListReply;
import com.google.protobuf.Empty;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.function.Consumer;

/** Thin transport adapter over {@link OrderService}; protected per-service with {@link JwtServerInterceptor}. */
@GrpcService(interceptors = JwtServerInterceptor.class)
@RequiredArgsConstructor
public class OrderGrpcService extends OrderServiceGrpc.OrderServiceImplBase {

    private final OrderService orders;

    @Override
    public void getAllOrders(GetAllOrdersRequest r, StreamObserver<OrderWithCustomerListReply> out) {
        int page = r.getPage() == 0 ? 1 : r.getPage();
        int limit = r.getLimit() == 0 ? 10 : r.getLimit();
        OrderWithCustomerListReply.Builder reply = OrderWithCustomerListReply.newBuilder();
        orders.getAllOrdersWithCustomer(page, limit).forEach(o -> reply.addOrders(toProto(o)));
        out.onNext(reply.build());
        out.onCompleted();
    }

    @Override
    public void createOrder(CreateOrderRequest r, StreamObserver<OrderReply> out) {
        OrderRequest request = new OrderRequest(r.getCustomerId(), r.getItemsList().stream()
                .map(i -> new OrderItemRequest(i.getId(), i.getQuantity(), i.hasDiscount() ? i.getDiscount() : null))
                .toList());
        out.onNext(toProto(orders.createOrder(request)));
        out.onCompleted();
    }

    @Override
    public void deleteOrder(DeleteOrderRequest r, StreamObserver<Empty> out) {
        orders.deleteOrder(r.getOrderId());
        out.onNext(Empty.getDefaultInstance());
        out.onCompleted();
    }

    private static OrderWithCustomer toProto(OrderWithCustomerResponse o) {
        OrderWithCustomer.Builder b = OrderWithCustomer.newBuilder();
        ifPresent(o.getOrderId(), b::setOrderId);
        ifPresent(o.getCreatedAt(), v -> b.setCreatedAt(v.toString()));
        ifPresent(o.getTotalAmount(), v -> b.setTotalAmount(v.toPlainString()));
        ifPresent(o.getCustomer(), c -> b.setCustomer(toProto(c)));
        return b.build();
    }

    private static CustomerInfo toProto(CustomerResponse c) {
        CustomerInfo.Builder b = CustomerInfo.newBuilder();
        ifPresent(c.getId(), b::setId);
        ifPresent(c.getName(), b::setName);
        ifPresent(c.getEmail(), b::setEmail);
        ifPresent(c.getPhone(), b::setPhone);
        ifPresent(c.getProvince(), b::setProvince);
        ifPresent(c.getDistrict(), b::setDistrict);
        ifPresent(c.getCommune(), b::setCommune);
        ifPresent(c.getAddress(), b::setAddress);
        ifPresent(c.getHouseType(), b::setHouseType);
        return b.build();
    }

    private static OrderReply toProto(OrderResponse o) {
        OrderReply.Builder b = OrderReply.newBuilder();
        ifPresent(o.getOrderId(), b::setOrderId);
        ifPresent(o.getCustomerId(), b::setCustomerId);
        ifPresent(o.getCreatedAt(), v -> b.setCreatedAt(v.toString()));
        ifPresent(o.getTotalAmount(), v -> b.setTotalAmount(v.toPlainString()));
        o.getItems().forEach(p -> b.addItems(toProto(p)));
        return b.build();
    }

    private static OrderItem toProto(ProductResponse p) {
        OrderItem.Builder b = OrderItem.newBuilder();
        ifPresent(p.getId(), b::setId);
        ifPresent(p.getName(), b::setName);
        ifPresent(p.getSize(), b::setSize);
        ifPresent(p.getColor(), b::setColor);
        ifPresent(p.getPrice(), b::setPrice);
        ifPresent(p.getQuantity(), b::setQuantity);
        ifPresent(p.getDiscount(), b::setDiscount);
        return b.build();
    }

    static <T> void ifPresent(T value, Consumer<T> setter) {
        if (value != null) {
            setter.accept(value);
        }
    }
}
