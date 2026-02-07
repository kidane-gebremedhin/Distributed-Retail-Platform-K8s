package com.kg.microservices.order.stub;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

public class InventoryStub {
  public static void stubInventoryPositive(String skuCode, int quantity) {
    stubFor(get(urlEqualTo("/api/inventory/is-in-stock/"+skuCode+"/"+quantity))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody("true")));
  }

  public static void stubInventoryNegative(String skuCode, int quantity) {
    stubFor(get(urlEqualTo("/api/inventory/is-in-stock/"+skuCode+"/"+quantity))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody("false")));
  }
}