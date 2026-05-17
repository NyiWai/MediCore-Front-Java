package com.medicore.api;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.medicore.util.PatientSession;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;


public class PortalApiClient {

    public static final String BASE_URL = "http://localhost/hospital_v3/api/portal";

    private static final HttpClient HTTP = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10)).build();
    private static final Gson GSON = new GsonBuilder().serializeNulls().create();

    public static ApiResponse get(String endpoint) {
        return send(builder(endpoint).GET().build());
    }

    public static ApiResponse post(String endpoint, Object body) {
        String json = GSON.toJson(body);
        return send(builder(endpoint).POST(HttpRequest.BodyPublishers.ofString(json)).build());
    }

    public static ApiResponse put(String endpoint, Object body) {
        String json = GSON.toJson(body);
        return send(builder(endpoint).PUT(HttpRequest.BodyPublishers.ofString(json)).build());
    }

    public static ApiResponse delete(String endpoint) {
        return send(builder(endpoint).DELETE().build());
    }

    private static HttpRequest.Builder builder(String ep) {
        HttpRequest.Builder b = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + "/" + ep))
            .timeout(Duration.ofSeconds(15))
            .header("Content-Type", "application/json")
            .header("Accept", "application/json");
        String tok = PatientSession.getInstance().getToken();
        if (tok != null && !tok.isBlank()) b.header("Authorization", "Bearer " + tok);
        return b;
    }

    private static ApiResponse send(HttpRequest req) {
        try {
            HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            String body = resp.body();
            if (body == null || body.isBlank())
                return err("Empty server response.");
            ApiResponse r = GSON.fromJson(body, ApiResponse.class);
            return r != null ? r : err("Could not parse response.");
        } catch (java.net.ConnectException e) {
            return err("Cannot connect. Is XAMPP running?");
        } catch (Exception e) {
            return err(e.getMessage());
        }
    }

    private static ApiResponse err(String msg) {
        return GSON.fromJson("{\"success\":false,\"message\":\"" +
            msg.replace("\"","'") + "\",\"data\":null}", ApiResponse.class);
    }

    public static <T> T from(com.google.gson.JsonElement el, Class<T> t) {
        return GSON.fromJson(el, t);
    }

    public static <T> T[] fromArr(com.google.gson.JsonElement el, Class<T[]> t) {
        return GSON.fromJson(el, t);
    }

    public static String toJson(Object o) { return GSON.toJson(o); }
}