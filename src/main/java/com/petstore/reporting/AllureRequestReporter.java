package com.petstore.reporting;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.petstore.utils.LogUtils;
import io.qameta.allure.Allure;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;

/**
 * Allure-based implementation of {@link RequestReporter}.
 * Attaches raw HTTP request and response data as Allure attachments,
 * ensuring visibility for ALL scenarios including 4xx/5xx error responses.
 */
public class AllureRequestReporter implements RequestReporter {

    private final ObjectMapper objectMapper;

    public AllureRequestReporter() {
        this.objectMapper = new ObjectMapper()
                .enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    public void reportRequest(FilterableRequestSpecification requestSpec) {
        try {
            String method = requestSpec.getMethod();
            String uri = requestSpec.getURI();

            StringBuilder sb = new StringBuilder();
            sb.append(method).append(" ").append(uri).append("\n");
            sb.append("Headers: ").append(requestSpec.getHeaders()).append("\n");

            Object body = requestSpec.getBody();
            String serializedBody = serializeBody(body);

            if (!serializedBody.isEmpty()) {
                sb.append("\nBody:\n").append(serializedBody);
                Allure.addAttachment("Request [" + method + "]", "application/json", serializedBody);
            } else {
                Allure.addAttachment("Request [" + method + "]", "text/plain", sb.toString());
            }
        } catch (Exception e) {
            LogUtils.warn("Failed to report request to Allure: {}", e.getMessage());
        }
    }

    @Override
    public void reportResponse(Response response) {
        try {
            int statusCode = response.getStatusCode();
            String body = "";

            try {
                body = response.getBody() != null ? response.getBody().asString() : "";
            } catch (Exception e) {
                // Some extracted error responses may not have readable body
            }

            if (!body.isEmpty()) {
                String contentType = isJsonResponse(response) ? "application/json" : "text/plain";
                Allure.addAttachment("Response [" + statusCode + "]", contentType, body);
            } else {
                String summary = String.format("Status: %d %s\nContent-Type: %s",
                        statusCode,
                        response.getStatusLine() != null ? response.getStatusLine() : "",
                        response.getContentType() != null ? response.getContentType() : "");
                Allure.addAttachment("Response [" + statusCode + "]", "text/plain", summary);
            }
        } catch (Exception e) {
            LogUtils.warn("Failed to report response to Allure: {}", e.getMessage());
        }
    }

    @Override
    public void reportError(String method, String endpoint, Exception exception) {
        try {
            String errorDetail = String.format(
                    "Method: %s\nEndpoint: %s\nException: %s\nMessage: %s",
                    method, endpoint,
                    exception.getClass().getSimpleName(),
                    exception.getMessage()
            );
            Allure.addAttachment("HTTP Error", "text/plain", errorDetail);
        } catch (Exception e) {
            LogUtils.warn("Failed to report error to Allure: {}", e.getMessage());
        }
    }

    @Override
    public void reportTestData(String label, Object data) {
        try {
            String serialized = serializeBody(data);
            Allure.addAttachment(label, "application/json", serialized);
        } catch (Exception e) {
            LogUtils.warn("Failed to report test data to Allure: {}", e.getMessage());
        }
    }

    /**
     * Serializes request body to JSON string.
     * Handles POJO objects (Pet, Category, etc.), raw strings, and null.
     */
    private String serializeBody(Object body) {
        if (body == null) return "";
        if (body instanceof String str) return str;

        try {
            return objectMapper.writeValueAsString(body);
        } catch (Exception e) {
            return body.toString();
        }
    }

    private boolean isJsonResponse(Response response) {
        String contentType = response.getContentType();
        return contentType != null && contentType.contains("json");
    }
}
