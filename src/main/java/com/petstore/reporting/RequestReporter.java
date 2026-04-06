package com.petstore.reporting;

import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;

/**
 * Abstraction for reporting HTTP request/response data.
 * Implementations attach raw data to reporting tools (e.g., Allure)
 * for both success and error scenarios.
 */
public interface RequestReporter {

    void reportRequest(FilterableRequestSpecification requestSpec);

    void reportResponse(Response response);

    void reportError(String method, String endpoint, Exception exception);

    void reportTestData(String label, Object data);
}
