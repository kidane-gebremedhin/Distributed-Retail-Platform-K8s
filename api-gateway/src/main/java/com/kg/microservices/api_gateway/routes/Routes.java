package com.kg.microservices.api_gateway.routes;

import static org.springframework.cloud.gateway.server.mvc.filter.FilterFunctions.setPath;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;

import java.net.URI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.server.mvc.filter.CircuitBreakerFilterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

@Configuration
public class Routes {
  @Value("${product_service.url}")
  private String productServiceUrl;

  @Value("${order_service.url}")
  private String orderServiceUrl;

  @Value("${inventory_service.url}")
  private String inventoryServiceUrl;

  @Value("${circuit-breaker.fallback-endpoint}")
  private String circuitBreakerFallbackEndpoint;

  @Bean
  public RouterFunction<ServerResponse> productServiceRoutes() {
    RouterFunction<ServerResponse> apiRoutes = route("product_service_api")
        .route(RequestPredicates.path("/api/product/**"), HandlerFunctions.http(productServiceUrl))
        .filter(CircuitBreakerFilterFunctions.circuitBreaker("productServiceCircuitBreaker", URI.create("forward:"+circuitBreakerFallbackEndpoint)))
        .build();

    RouterFunction<ServerResponse> swaggerRoutes = route("product_service_swagger")
        .route(RequestPredicates.path("/swagger-aggregate/product-service/v3/api-docs"), HandlerFunctions.http(productServiceUrl))
        .filter(CircuitBreakerFilterFunctions.circuitBreaker("productServiceSwaggerCircuitBreaker", URI.create("forward:"+circuitBreakerFallbackEndpoint)))
        .filter(setPath("/v3/api-docs"))
        .build();

    return apiRoutes.and(swaggerRoutes);
  }

  @Bean
  public RouterFunction<ServerResponse> orderServiceRoutes() {
    RouterFunction<ServerResponse> apiRoutes = route("order_service")
        .route(RequestPredicates.path("/api/order/**"), HandlerFunctions.http(orderServiceUrl))
        .filter(CircuitBreakerFilterFunctions.circuitBreaker("orderServiceCircuitBreaker", URI.create("forward:"+circuitBreakerFallbackEndpoint)))
        .build();

    RouterFunction<ServerResponse> swaggerRoutes = route("order_service_swagger")
        .route(RequestPredicates.path("/swagger-aggregate/order-service/v3/api-docs"), HandlerFunctions.http(orderServiceUrl))
        .filter(CircuitBreakerFilterFunctions.circuitBreaker("orderServiceSwaggerCircuitBreaker", URI.create("forward:"+circuitBreakerFallbackEndpoint)))
        .filter(setPath("/v3/api-docs"))
        .build();

    return apiRoutes.and(swaggerRoutes);
  }

  @Bean
  public RouterFunction<ServerResponse> inventoryServiceRoutes() {
    RouterFunction<ServerResponse> apiRoutes = route("inventory_service")
        .route(RequestPredicates.path("/api/inventory/**"), HandlerFunctions.http(inventoryServiceUrl))
        .filter(CircuitBreakerFilterFunctions.circuitBreaker("inventoryServiceCircuitBreaker", URI.create("forward:"+circuitBreakerFallbackEndpoint)))
        .build();

    RouterFunction<ServerResponse> swaggerRoutes = route("inventory_service_swagger")
        .route(RequestPredicates.path("/swagger-aggregate/inventory-service/v3/api-docs"), HandlerFunctions.http(inventoryServiceUrl))
        .filter(CircuitBreakerFilterFunctions.circuitBreaker("inventoryServiceSwaggerCircuitBreaker", URI.create("forward:"+circuitBreakerFallbackEndpoint)))
        .filter(setPath("/v3/api-docs"))
        .build();

    return apiRoutes.and(swaggerRoutes);
  }

  @Bean
  public RouterFunction<ServerResponse> circuitBreakerFallbackEndpoint() {
    return route("circuitBreakerFallbackEndpoint")
        .GET(circuitBreakerFallbackEndpoint, request -> ServerResponse.status(HttpStatus.SERVICE_UNAVAILABLE)
            .body("Service Unavailable, please try again later."))
        .build();
  }
}