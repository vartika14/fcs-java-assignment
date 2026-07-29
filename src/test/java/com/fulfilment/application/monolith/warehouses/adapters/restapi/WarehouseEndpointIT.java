package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.core.IsNot.not;

import io.quarkus.test.junit.QuarkusIntegrationTest;
import org.junit.jupiter.api.Test;

@QuarkusIntegrationTest
public class WarehouseEndpointIT {

  @Test
  public void testSimpleListWarehouses() {

    final String path = "warehouse";

    // List all, should have all 3 products the database has initially:
    given()
        .when()
        .get(path)
        .then()
        .statusCode(200)

        .body(containsString("MWH.001"), containsString("MWH.012"), containsString("MWH.023"));
  }

  @Test
  public void testSimpleCheckingArchivingWarehouses() {

    final String path = "warehouse";

    // List all, should have all 3 products the database has initially:
    given()
        .when()
        .get(path)
        .then()
        .statusCode(200)
        .body(
            containsString("MWH.001"),
            containsString("MWH.012"),
            containsString("MWH.023"),
            containsString("ZWOLLE-001"),
            containsString("AMSTERDAM-001"),
            containsString("TILBURG-001"));

    // Archive the ZWOLLE-001:
    given().when().delete(path + "/1").then().statusCode(204);

    // List all, ZWOLLE-001 should be missing now:
    given()
        .when()
        .get(path)
        .then()
        .statusCode(200)
        .body(
            not(containsString("ZWOLLE-001")),
            containsString("AMSTERDAM-001"),
            containsString("TILBURG-001"));
  }

  @Test
  public void testCreateAndReplaceWarehouse() {

    final String path = "warehouse";

    String newWarehouse =
        "{\"businessUnitCode\":\"MWH.999\",\"location\":\"HELMOND-001\",\"capacity\":30,\"stock\":10}";

    given()
        .contentType("application/json")
        .body(newWarehouse)
        .when()
        .post(path)
        .then()
        .statusCode(200)
        .body(containsString("MWH.999"), containsString("HELMOND-001"));

    // creating the exact same business unit code again should be rejected:
    given().contentType("application/json").body(newWarehouse).when().post(path).then().statusCode(400);

    String replacement =
        "{\"location\":\"HELMOND-001\",\"capacity\":35,\"stock\":10}";

    given()
        .contentType("application/json")
        .body(replacement)
        .when()
        .post(path + "/MWH.999/replacement")
        .then()
        .statusCode(200)
        .body(containsString("MWH.999"), containsString("35"));
  }
}
