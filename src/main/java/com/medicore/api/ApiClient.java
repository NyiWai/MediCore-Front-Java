package com.medicore.api;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.medicore.util.SessionManager;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ApiClient {

    public static final String BASE_URL = "http://localhost/hospital_v3/api";

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private static final Gson GSON = new GsonBuilder().serializeNulls().create();


    public static ApiResponse get(String endpoint) {
        HttpRequest request = requestBuilder(endpoint)
                .GET()
                .build();
        return send(request);
    }

    public static ApiResponse post(String endpoint, Object body) {
        String json = GSON.toJson(body);
        HttpRequest request = requestBuilder(endpoint)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return send(request);
    }

    public static ApiResponse put(String endpoint, Object body) {
        String json = GSON.toJson(body);
        HttpRequest request = requestBuilder(endpoint)
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return send(request);
    }

    public static ApiResponse delete(String endpoint) {
        HttpRequest request = requestBuilder(endpoint)
                .DELETE()
                .build();
        return send(request);
    }


    private static HttpRequest.Builder requestBuilder(String endpoint) {
        String url = BASE_URL + "/" + endpoint;
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json");

        String token = SessionManager.getInstance().getToken();
        if (token != null && !token.isBlank()) {
            builder.header("Authorization", "Bearer " + token);
        }

        return builder;
    }

    private static ApiResponse send(HttpRequest request) {
        try {
            HttpResponse<String> response = HTTP.send(
                request,
                HttpResponse.BodyHandlers.ofString()
            );

            String body = response.body();
            if (body == null || body.isBlank()) {
                return errorResponse("Empty response from server (HTTP " + response.statusCode() + ")");
            }

            ApiResponse apiResponse = GSON.fromJson(body, ApiResponse.class);
            return apiResponse != null ? apiResponse : errorResponse("Could not parse server response");

        } catch (java.net.ConnectException e) {
            return errorResponse("Cannot connect to server. Is XAMPP running?");
        } catch (java.net.http.HttpTimeoutException e) {
            return errorResponse("Request timed out. Check your network.");
        } catch (Exception e) {
            return errorResponse("Error: " + e.getMessage());
        }
    }

    private static ApiResponse errorResponse(String message) {
        String json = "{\"success\":false,\"message\":\"" +
                message.replace("\"", "'") + "\",\"data\":null}";
        return GSON.fromJson(json, ApiResponse.class);
    }

    public static String toJson(Object obj) {
        return GSON.toJson(obj);
    }

    public static <T> T fromJson(com.google.gson.JsonElement el, Class<T> type) {
        return GSON.fromJson(el, type);
    }

    public static <T> T[] fromJsonArray(com.google.gson.JsonElement el, Class<T[]> type) {
        return GSON.fromJson(el, type);
    }
}
