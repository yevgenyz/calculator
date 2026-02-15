package org.xyz.taboola.calculator;

import com.google.gson.Gson;
import com.google.inject.Guice;
import com.google.inject.Injector;
import io.javalin.Javalin;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.xyz.taboola.calculator.web.WebServer;
import org.xyz.taboola.calculator.web.api.CalculateResponse;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("End-to-end API test")
@Tag("integration")
class CalculatorApiTest {
    private static Javalin app;
    private static int port;
    private final HttpClient client = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    @BeforeAll
    static void startServer() {
        Injector injector = Guice.createInjector(new CalculatorModule());
        WebServer webServer = injector.getInstance(WebServer.class);

        app = webServer.start(0);
        port = app.port();
    }

    @AfterAll
    static void stopServer() {
        app.stop();
    }

    @DisplayName("Positive path should work")
    @Test
    void testCalculateEndpoint() throws Exception {
        HttpResponse<String> response = runTest(List.of("i=5", "j=++i + 3"));

        assertThat(response.statusCode()).isEqualTo(200);

        CalculateResponse result = gson.fromJson(response.body(), CalculateResponse.class);
        assertThat(result).isEqualTo(new CalculateResponse("(i=6,j=9)", Map.of("i", 6, "j", 9)));
    }

    @DisplayName("HTTP 400 should be returned upon invalid input")
    @Test
    void testInvalidInput() throws Exception {
        HttpResponse<String> response = runTest(List.of("i=5", "j=++i + 3)"));

        assertThat(response.statusCode()).isEqualTo(400);
    }

    private HttpResponse<String> runTest(List<String> expressions) throws IOException, InterruptedException {
        Map<String, List<String>> requestBody = Map.of(
                "expressions", expressions
        );

        HttpRequest request = HttpRequest.newBuilder()
                                         .uri(URI.create("http://localhost:" + port + "/api/calculate"))
                                         .header("Content-Type", "application/json")
                                         .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(requestBody)))
                                         .build();

        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
