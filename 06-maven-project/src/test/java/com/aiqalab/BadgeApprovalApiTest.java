package com.aiqalab;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.Duration;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BadgeApprovalApiTest {
    private static final String BADGE_ID = "badge-123";

    private MockWebServer server;
    private BadgeApiClient client;

    @BeforeEach
    void startServer() throws IOException {
        server = new MockWebServer();
        server.start();
        client = new BadgeApiClient(server.url("/").uri());
    }

    @AfterEach
    void stopServer() throws IOException {
        server.shutdown();
    }

    @Test
    void waitsForAsynchronousApprovalWithoutFixedSleep() throws Exception {
        server.enqueue(jsonResponse(202, "{\"status\":\"PENDING\"}"));
        server.enqueue(jsonResponse(200, "{\"status\":\"PENDING\"}"));
        server.enqueue(jsonResponse(200, "{\"status\":\"APPROVED\"}"));

        BadgeApiClient.ApiResponse accepted = client.requestApproval(BADGE_ID);
        assertEquals(202, accepted.statusCode());

        await().atMost(Duration.ofSeconds(3))
                .pollInterval(Duration.ofMillis(25))
                .untilAsserted(() -> {
                    BadgeApiClient.ApiResponse status = client.getApprovalStatus(BADGE_ID);
                    assertEquals(200, status.statusCode());
                    assertTrue(status.body().contains("\"status\":\"APPROVED\""));
                });

        assertEquals(4, server.getRequestCount());
    }

    @Test
    void reportsBlockedApprovalRequest() throws Exception {
        server.enqueue(jsonResponse(403, "{\"error\":\"Approval blocked\"}"));

        BadgeApiClient.ApiResponse response = client.requestApproval(BADGE_ID);

        assertEquals(403, response.statusCode());
        assertTrue(response.body().contains("Approval blocked"));
        assertEquals(1, server.getRequestCount());
    }

    private MockResponse jsonResponse(int status, String body) {
        return new MockResponse()
                .setResponseCode(status)
                .addHeader("Content-Type", "application/json")
                .setBody(body);
    }
}
