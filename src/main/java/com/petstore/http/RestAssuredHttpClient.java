package com.petstore.http;

import com.petstore.config.ApiConfig;
import com.petstore.reporting.RequestReporter;
import com.petstore.utils.LogUtils;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.http.Method;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

/**
 * REST Assured-based implementation of {@link HttpClient}.
 * <p>
 * Configures a base {@link RequestSpecification} with:
 * <ul>
 *   <li>Base URI from {@link ApiConfig}</li>
 *   <li>JSON content type</li>
 *   <li>{@link SafeResponseFilter} for error handling and Allure reporting</li>
 * </ul>
 */
public class RestAssuredHttpClient implements HttpClient {

    private final RequestSpecification baseSpec;

    public RestAssuredHttpClient(ApiConfig config, RequestReporter reporter) {
        ErrorResponseExtractor extractor = new ErrorResponseExtractor();
        SafeResponseFilter safeFilter = new SafeResponseFilter(reporter, extractor);

        this.baseSpec = new RequestSpecBuilder()
                .setBaseUri(config.getBaseUrl())
                .setContentType(ContentType.JSON)
                .addFilter(safeFilter)
                .build();

        LogUtils.info("RestAssuredHttpClient initialized - base URL: {}", config.getBaseUrl());
    }

    @Override
    public RequestSpecification getBaseSpec() {
        return baseSpec;
    }

    @Override
    public Response execute(RequestSpecification spec, Method method, String endpoint) {
        return switch (method) {
            case GET -> spec.get(endpoint);
            case POST -> spec.post(endpoint);
            case PUT -> spec.put(endpoint);
            case DELETE -> spec.delete(endpoint);
            case PATCH -> spec.patch(endpoint);
            default -> throw new IllegalArgumentException("Unsupported HTTP method: " + method);
        };
    }
}
