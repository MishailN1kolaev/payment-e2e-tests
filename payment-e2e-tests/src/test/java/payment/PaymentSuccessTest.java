package payment;

import io.github.bonigarcia.wdm.WebDriverManager;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static payment.PaymentHelpers.basicAuth;
import static payment.PaymentHelpers.readJson;


@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PaymentSuccessTest extends RestConfig {

    private static String operationId;
    private static String confirmUrl;

    @Test @Order(1) @DisplayName("Create payment")
    void createPayment() {

        String body = readJson("json/payment_create_valid.json");

        ValidatableResponse rsp = given()
                .contentType(ContentType.JSON)
                .header("Authorization", basicAuth())
                .body(body)
                .post("/api/payment/create")
                .then()
                .statusCode(200)
                .body("status", equalTo("success"))
                .body("result.operation.status", equalTo("created"));

        operationId = rsp.extract().path("result.operation.id");

        String uri               = rsp.extract().path("result.location.uri");
        Map<String,String> param = rsp.extract().path("result.location.parameters[0]");

        confirmUrl = uri + "?" + param.get("name") + "=" + param.get("value");
    }

    @Test @Order(2) @DisplayName("Confirm in UI")
    void confirmInBrowser() {

        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));

        WebDriverManager.chromedriver().setup();
        ChromeOptions opts = new ChromeOptions()
                .addArguments("--ignore-certificate-errors");
        if (headless) opts.addArguments("--headless=new");

        WebDriver driver = new ChromeDriver(opts);
        try {
            driver.get(confirmUrl);

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@id='code' and @type='text']")))
                    .sendKeys("1234");

            driver.findElement(By.xpath("//button[@type='submit']")).click();
            wait.until(ExpectedConditions.titleContains("Success"));
        } finally {
            driver.quit();
        }
    }

    @Test @Order(3) @DisplayName("Wait for DONE status")
    void waitForDoneStatus() throws InterruptedException {

        long deadline = System.currentTimeMillis() + 15_000; // 15 s

        while (System.currentTimeMillis() < deadline) {
            String status = given()
                    .get("/api/payment/status/{id}", operationId)
                    .then().statusCode(200)
                    .extract().path("result.operation.status");

            if ("done".equals(status)) return;
        }
        Assertions.fail("Operation didn't reach DONE with in 15 seconds");
    }
}