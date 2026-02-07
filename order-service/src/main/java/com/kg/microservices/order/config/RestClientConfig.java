package com.kg.microservices.order.config;

import com.kg.microservices.order.client.InventoryClient;
import io.micrometer.observation.ObservationRegistry;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
@RequiredArgsConstructor
public class RestClientConfig {

  private final ObservationRegistry observationRegistry;

  @Value("${inventory_service.url}")
  private String inventoryServiceUrl;

  @Bean
  public InventoryClient inventoryServiceRestClient() {
    RestClient restClient = RestClient.builder()
        .baseUrl(inventoryServiceUrl)
        .requestFactory(getClientRequestFactory())
        .observationRegistry(observationRegistry)
        .build();

    var restClientAdapter = RestClientAdapter.create(restClient);
    var httpServiceProxyFactory = HttpServiceProxyFactory.builderFor(restClientAdapter).build();
    return httpServiceProxyFactory.createClient(InventoryClient.class);
  }

  private ClientHttpRequestFactory getClientRequestFactory() {
    SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
    factory.setConnectTimeout(Duration.ofSeconds(3));
    factory.setReadTimeout(Duration.ofSeconds(3));
    return factory;
  }
}
