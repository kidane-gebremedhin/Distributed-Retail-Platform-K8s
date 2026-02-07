package com.kg.microservices.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import net.minidev.json.JSONObject;
import net.minidev.json.parser.JSONParser;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.MySQLContainer;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class InventoryServiceApplicationTests {

	@ServiceConnection
	static MySQLContainer mySQLContainer = new MySQLContainer("mysql:8.3.0");

	static {
		mySQLContainer.start();
	}

	@LocalServerPort
	private Integer port;

	@BeforeEach
	public void setUp() {
		RestAssured.baseURI = "http://localhost";
		RestAssured.port = port;
	}

	@Test
	void shouldCheckStockLevel() {
		testCreateInventory();
		testCheckStockLevel();
		testGetInventories();
	}

	void testCreateInventory() {
		String requestPayload = """
        {
        	"id": 0,
        	"skuCode": "SKU-001",
        	"price": 23.67,
        	"quantity": 10
        }
        """;
		RestAssured.given()
				.contentType("application/json")
				.body(requestPayload)
				.when()
				.post("/api/inventory")
				.then()
				.statusCode(201)
				.body("id", Matchers.notNullValue())
				.body("skuCode", Matchers.equalTo("SKU-001"))
				.body("quantity", Matchers.equalTo(10));
	}

	void testCheckStockLevel() {
		Response response = RestAssured.given()
				.when()
				.get("/api/inventory/is-in-stock/SKU-001/10")
				.then()
				.statusCode(200)
				.extract()
				.response();

		assertTrue(response.as(Boolean.class));

		Response response2 = RestAssured.given()
				.when()
				.get("/api/inventory/is-in-stock/SKU-001/20")
				.then()
				.statusCode(200)
				.extract()
				.response();

		assertFalse(response2.as(Boolean.class));
	}

	void testGetInventories() {
		String expectedResponseString = """
					[{
				     "id": 1,
				     "skuCode": "SKU-001",
				     "quantity": 10
				 }]
				""";

		Response response = RestAssured.when()
				.get("/api/inventory?page=0&size=10")
				.then()
				.statusCode(200)
				.extract()
				.response();

		JsonArray expectedJsonArray = JsonParser.parseString(expectedResponseString).getAsJsonArray();
		JsonArray actualJsonArray = JsonParser.parseString(response.body().asString()).getAsJsonArray();
		assertEquals(expectedJsonArray, actualJsonArray);
	}
}
