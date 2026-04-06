package com.petstore.http;

import io.restassured.http.Method;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * Abstraction for HTTP request execution.
 * Implementations handle the underlying HTTP library, error recovery,
 * and reporting. All responses (including 4xx/5xx) are returned as
 * proper {@link Response} objects - never thrown as exceptions.
 */
public interface HttpClient {

    Response execute(RequestSpecification spec, Method method, String endpoint);

    RequestSpecification getBaseSpec();
}
