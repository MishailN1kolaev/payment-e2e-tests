package payment;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;

class RestConfig {

    protected static final String MID  = "4327306933PP";
    protected static final String MKEY = "fhzdkytO}8nGw23";

    @BeforeAll
    static void configureRestAssured() {
        RestAssured.baseURI = "https://test-app-ext.2ip.in";
        RestAssured.useRelaxedHTTPSValidation();
    }
}