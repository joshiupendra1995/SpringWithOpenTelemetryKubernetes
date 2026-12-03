package com.spring.otel;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "management.otlp.metrics.export.enabled=false",
        "management.opentelemetry.tracing.export.otlp.enabled=false",
        "management.opentelemetry.logging.export.otlp.enabled=false"
})
class OtelDemoApplicationTests {
    @LocalServerPort
    int port;

    @Test
    void roomsAndHealthAreAvailable() throws Exception {
        var client = HttpClient.newHttpClient();
        var rooms = get(client, "/v1/room");
        assertThat(rooms.statusCode()).isEqualTo(200);
        assertThat(rooms.body()).contains("Conference Room");

        var health = get(client, "/actuator/health");
        assertThat(health.statusCode()).isEqualTo(200);
        assertThat(health.body()).contains("\"status\":\"UP\"");
    }

    private HttpResponse<String> get(HttpClient client, String path) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).GET().build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
