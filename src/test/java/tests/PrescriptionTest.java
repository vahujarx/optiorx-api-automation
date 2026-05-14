package tests;

import base.BaseTest;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.basePath;
import static io.restassured.RestAssured.given;

public class PrescriptionTest extends BaseTest {

    private static final String ENDPOINT = "/v2/prescriptions/prescription-details";
    private static final String CLIENT_NAME = "Noom";
    private static final String CLIENT_KEY = "D9EE6C264C701E1CB80DABBB847EFA65A3019B47";

    // Happy Path
    @Test
    public void testValidPrescription() {
        Response response = getResponse("ACKO_2_0a052fc9-51bf-4206-a898-524789a13ee0");
        Assert.assertEquals(response.statusCode(), 200);
        Assert.assertNotNull(response.body().asString());
    }

    // Missing acknowledgementId
    @Test
    public void testMissingAcknowledgementId() {
        Response response = given()
                .header("X-client-name", CLIENT_NAME)
                .header("X-client-key", CLIENT_KEY)
                .when().log().all()
                .get(ENDPOINT);
        System.out.println(response.getBody().asString());
        Assert.assertEquals(response.statusCode(), 400);
    }

    // Invalid acknowledgementId
    @Test
    public void testInvalidAcknowledgementId() {
        Response response = getResponse("ACKO_2_0a052fc9-51bf-4206-a898-524789a13ee0.");

        Assert.assertTrue(response.statusCode() == 400 || response.statusCode() == 500);
        System.out.println(response.getBody().asString());
    }

    // Missing Headers
    @Test
    public void testMissingHeaders() {
        Response response = given()
                .queryParam("acknowledgementId", "ACKO_3_some-id")
                .when()
                .get(ENDPOINT);

        Assert.assertTrue(response.statusCode() == 401 || response.statusCode() == 400);
        System.out.println(response.getBody().asString());
    }

    // Invalid Client Key
    @Test
    public void testInvalidClientKey() {
        Response response = given()
                .header("X-client-name", CLIENT_NAME)
                .header("X-client-key", "INVALID_KEY")
                .queryParam("acknowledgementId", "ACKO_2_0a052fc9-51bf-4206-a898-524789a13ee0")
                .when()
                .get(ENDPOINT);

        Assert.assertTrue(response.statusCode() == 401 || response.statusCode() == 400);
        System.out.println(response.getBody().asString());
    }

    // Response Time Check
    @Test
    public void testResponseTime() {
        Response response = getResponse("ACKO_3_valid-id");

        Assert.assertTrue(response.time() < 2000);
        System.out.println(response.getBody().asString());
    }

    private Response getResponse(String ackId) {
        return given()
                .header("X-client-name", CLIENT_NAME)
                .header("X-client-key", CLIENT_KEY)
                .queryParam("acknowledgementId", ackId)
                .when()
                .get(ENDPOINT)
                .then()
                .extract()
                .response();
    }
}