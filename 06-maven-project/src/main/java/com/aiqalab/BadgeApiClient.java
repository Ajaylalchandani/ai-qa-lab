package com.aiqalab;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class BadgeApiClient {
    private final HttpClient httpClient;
    private final URI baseUri;

    public BadgeApiClient(URI baseUri) {
        this.httpClient = HttpClient.newHttpClient();
        this.baseUri = baseUri;
    }

    public ApiResponse requestApproval(String badgeId) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(approvalUri(badgeId))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{}"))
                .build();
        return send(request);
    }

    public ApiResponse getApprovalStatus(String badgeId) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(approvalUri(badgeId))
                .GET()
                .build();
        return send(request);
    }

    private URI approvalUri(String badgeId) {
        return baseUri.resolve("/badges/" + badgeId + "/approval");
    }

    private ApiResponse send(HttpRequest request) throws IOException, InterruptedException {
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return new ApiResponse(response.statusCode(), response.body());
    }

    public record ApiResponse(int statusCode, String body) {
    }
}
