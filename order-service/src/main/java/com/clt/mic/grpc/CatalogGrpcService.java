package com.clt.mic.grpc;

import com.clt.common.security.JwtServerInterceptor;
import com.clt.mic.dto.response.ProductCategoryResponse;
import com.clt.mic.dto.response.ProductResponse;
import com.clt.mic.service.ProductCategoryService;
import com.clt.mic.service.ProductService;
import com.clt.proto.catalog.CatalogServiceGrpc;
import com.clt.proto.catalog.Category;
import com.clt.proto.catalog.CategoryListReply;
import com.clt.proto.catalog.CategoryProductsRequest;
import com.clt.proto.catalog.ProductInfo;
import com.clt.proto.catalog.ProductListReply;
import com.clt.proto.catalog.SearchProductsRequest;
import com.google.protobuf.Empty;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.List;

import static com.clt.mic.grpc.OrderGrpcService.ifPresent;

/** Thin gRPC adapter for catalog reads (categories & products); every call requires a valid JWT. */
@GrpcService(interceptors = JwtServerInterceptor.class)
@RequiredArgsConstructor
public class CatalogGrpcService extends CatalogServiceGrpc.CatalogServiceImplBase {

    private final ProductCategoryService categories;
    private final ProductService products;

    @Override
    public void getAllCategories(Empty request, StreamObserver<CategoryListReply> out) {
        CategoryListReply.Builder reply = CategoryListReply.newBuilder();
        categories.getAllCategories().forEach(c -> reply.addCategories(toProto(c)));
        out.onNext(reply.build());
        out.onCompleted();
    }

    @Override
    public void getProductsByCategory(CategoryProductsRequest r, StreamObserver<ProductListReply> out) {
        out.onNext(toProductList(products.getProductsByCategoryName(r.getCategoryName())));
        out.onCompleted();
    }

    @Override
    public void searchProducts(SearchProductsRequest r, StreamObserver<ProductListReply> out) {
        int page = r.getPage() == 0 ? 1 : r.getPage();
        int limit = r.getLimit() == 0 ? 10 : r.getLimit();
        List<ProductResponse> result = products.searchProducts(
                r.getCategoryName(),
                r.hasQuery() ? r.getQuery() : null,
                r.hasPriceMin() ? r.getPriceMin() : null,
                r.hasPriceMax() ? r.getPriceMax() : null,
                r.hasSortBy() ? r.getSortBy() : null,
                page,
                limit);
        out.onNext(toProductList(result));
        out.onCompleted();
    }

    private static Category toProto(ProductCategoryResponse c) {
        Category.Builder b = Category.newBuilder();
        ifPresent(c.getId(), b::setId);
        ifPresent(c.getName(), b::setName);
        return b.build();
    }

    private static ProductListReply toProductList(List<ProductResponse> list) {
        ProductListReply.Builder reply = ProductListReply.newBuilder();
        list.forEach(p -> reply.addProducts(toProto(p)));
        return reply.build();
    }

    private static ProductInfo toProto(ProductResponse p) {
        ProductInfo.Builder b = ProductInfo.newBuilder();
        ifPresent(p.getId(), b::setId);
        ifPresent(p.getName(), b::setName);
        ifPresent(p.getSize(), b::setSize);
        ifPresent(p.getColor(), b::setColor);
        ifPresent(p.getPrice(), b::setPrice);
        return b.build();
    }
}
