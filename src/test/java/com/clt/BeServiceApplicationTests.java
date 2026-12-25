package com.clt;

import com.clt.identity.grpc.IdentityGrpcService;
import com.clt.mic.grpc.CatalogGrpcService;
import com.clt.mic.grpc.OrderGrpcService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class BeServiceApplicationTests {

    @Autowired
    private IdentityGrpcService identityGrpcService;

    @Autowired
    private OrderGrpcService orderGrpcService;

    @Autowired
    private CatalogGrpcService catalogGrpcService;

    @Test
    void contextLoadsAllGrpcServicesTogether() {
        assertThat(identityGrpcService).isNotNull();
        assertThat(orderGrpcService).isNotNull();
        assertThat(catalogGrpcService).isNotNull();
    }
}
