package payment;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

final class PaymentHelpers {

    static String readJson(String path) {
        try (InputStream is = PaymentHelpers.class.getClassLoader()
                .getResourceAsStream(path)) {
            if (is == null) throw new IllegalArgumentException("Resource not found: " + path);
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    static String basicAuth() {
        return "Basic " + Base64.getEncoder()
                .encodeToString((RestConfig.MID + ":" + RestConfig.MKEY).getBytes());
    }

    private PaymentHelpers() {}
}