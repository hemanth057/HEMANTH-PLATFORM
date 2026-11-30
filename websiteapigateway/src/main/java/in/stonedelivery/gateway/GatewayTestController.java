package in.stonedelivery.gateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayTestController {

    @Bean
    public RouteLocator gatewayRoutes(
            RouteLocatorBuilder builder) {

        return builder.routes()

                // =====================================================
                // EXISTING FENCING STONE QUOTATION SERVICE
                // =====================================================

                .route("fencing-stone-service", route -> route
                        .path(
                                "/api/quotations",
                                "/api/quotations/**")
                        .uri("http://localhost:8081"))


                // =====================================================
                // PRODUCT SERVICE
                // =====================================================

                .route("products-service", route -> route
                        .path(
                                "/api/products",
                                "/api/products/**")
                        .uri("http://localhost:8084"))


                // =====================================================
                // SELLER / MARKETPLACE SELLER SERVICE
                // =====================================================

                .route("sellers-service", route -> route
                        .path(
                                "/api/sellers",
                                "/api/sellers/**")
                        .uri("http://localhost:8084"))


                // =====================================================
                // AUTHENTICATION SERVICE
                // =====================================================

                .route("authentication-service", route -> route
                        .path(
                                "/api/auth",
                                "/api/auth/**")
                        .uri("http://localhost:8083"))


                // =====================================================
                // ORDER SERVICE
                // =====================================================

                .route("orders-service", route -> route
                        .path(
                                "/api/orders",
                                "/api/orders/**")
                        .uri("http://localhost:8085"))


                // =====================================================
                // PAYMENT SERVICE
                // =====================================================

                .route("payments-service", route -> route
                        .path(
                                "/api/payments",
                                "/api/payments/**")
                        .uri("http://localhost:8086"))


                .build();
    }
}