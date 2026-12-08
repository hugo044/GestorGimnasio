package com.gymmanager.client.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

/** Cliente HTTP mínimo para la API REST de GymManager. */
public class ApiClient {

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    private final String baseUrl;

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    public String baseUrl() {
        return baseUrl;
    }

    // ---- Socios ----
    public List<Dtos.Member> members() {
        return send("GET", "/api/members", null, new TypeReference<>() { });
    }

    public Dtos.Member createMember(Dtos.MemberRequest r) {
        return send("POST", "/api/members", r, new TypeReference<>() { });
    }

    public Dtos.Member updateMember(long id, Dtos.MemberRequest r) {
        return send("PUT", "/api/members/" + id, r, new TypeReference<>() { });
    }

    public void deleteMember(long id) {
        send("DELETE", "/api/members/" + id, null, null);
    }

    // ---- Clases ----
    public List<Dtos.GymClass> classes() {
        return send("GET", "/api/classes", null, new TypeReference<>() { });
    }

    public Dtos.GymClass createClass(Dtos.GymClassRequest r) {
        return send("POST", "/api/classes", r, new TypeReference<>() { });
    }

    public Dtos.GymClass updateClass(long id, Dtos.GymClassRequest r) {
        return send("PUT", "/api/classes/" + id, r, new TypeReference<>() { });
    }

    public void deleteClass(long id) {
        send("DELETE", "/api/classes/" + id, null, null);
    }

    // ---- Reservas ----
    public List<Dtos.Booking> bookings() {
        return send("GET", "/api/bookings", null, new TypeReference<>() { });
    }

    public Dtos.Booking book(Dtos.BookingRequest r) {
        return send("POST", "/api/bookings", r, new TypeReference<>() { });
    }

    public void cancelBooking(long id) {
        send("DELETE", "/api/bookings/" + id, null, null);
    }

    // ---- Infraestructura ----
    private <T> T send(String method, String path, Object body, TypeReference<T> type) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(baseUrl + path))
                    .timeout(Duration.ofSeconds(10))
                    .header("Accept", "application/json");
            if (body != null) {
                builder.header("Content-Type", "application/json");
                builder.method(method, HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)));
            } else {
                builder.method(method, HttpRequest.BodyPublishers.noBody());
            }

            HttpResponse<String> response = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw new ApiException(response.statusCode(), extractMessage(response));
            }
            if (type == null || response.body() == null || response.body().isBlank()) {
                return null;
            }
            return mapper.readValue(response.body(), type);
        } catch (ApiException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException("Operación interrumpida", e);
        } catch (IOException e) {
            throw new ApiException("No se puede conectar con el servidor (" + baseUrl + ")", e);
        }
    }

    private String extractMessage(HttpResponse<String> response) {
        try {
            JsonNode node = mapper.readTree(response.body());
            StringBuilder message = new StringBuilder();
            if (node.hasNonNull("detail")) {
                message.append(node.get("detail").asText());
            }
            if (node.has("errors")) {
                node.get("errors").fields().forEachRemaining(
                        e -> message.append("\n- ").append(e.getKey()).append(": ").append(e.getValue().asText()));
            }
            if (!message.isEmpty()) {
                return message.toString();
            }
        } catch (JsonProcessingException ignored) {
            // cuerpo no JSON: se usa el mensaje genérico
        }
        return "Error " + response.statusCode();
    }
}
