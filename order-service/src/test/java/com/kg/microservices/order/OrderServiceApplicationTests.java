package com.kg.microservices.order;

import com.kg.microservices.order.stub.InventoryStub;
import io.restassured.RestAssured;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.testcontainers.containers.MySQLContainer;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@AutoConfigureWireMock(port = 0)
class OrderServiceApplicationTests {
  @ServiceConnection
	static MySQLContainer mySQLContainer = new MySQLContainer("mysql:8.3.0");

  @LocalServerPort
  private Integer port;

  @BeforeEach
  void setUp() {
    RestAssured.baseURI = "http://localhost";
    RestAssured.port = port;
  }

  static {
    mySQLContainer.start();
  }

  @Test
  void shouldPlaceOrder() {
    String requestPayload = """
        {
        	"id": 0,
        	"orderNumber": "ON-123",
        	"skuCode": "SKU-110",
        	"price": 23.67,
        	"quantity": 10
        }
        """;

    InventoryStub.stubInventoryPositive("SKU-110", 10);

    RestAssured.given()
        .contentType("application/json")
        .body(requestPayload)
        .when()
        .post("/api/order")
        .then()
        .statusCode(201)
        .body("id", Matchers.notNullValue())
        .body("orderNumber", Matchers.equalTo("ON-123"))
        .body("skuCode", Matchers.equalTo("SKU-110"))
        .body("price", Matchers.equalTo(23.67F))
        .body("quantity", Matchers.equalTo(10));
  }


  @Test
  void shouldNotPlaceOrderWhenOutOfStock() {
    String requestPayload = """
        {
        	"id": 0,
        	"orderNumber": "ON-123",
        	"skuCode": "SKU-110",
        	"price": 23.67,
        	"quantity": 10
        }
        """;

    InventoryStub.stubInventoryNegative("SKU-110", 10);

    RestAssured.given()
        .contentType("application/json")
        .body(requestPayload)
        .when()
        .post("/api/order")
        .then()
        .statusCode(500)
        .body("id", Matchers.nullValue());
  }
}