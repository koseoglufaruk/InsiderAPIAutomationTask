package com.petstore.assertions;

import io.restassured.response.Response;
import org.assertj.core.api.Assertions;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

public class ResponseAssert {

    private final Response response;

    private ResponseAssert(Response response) {
        this.response = response;
    }

    public static ResponseAssert assertThat(Response response) {
        return new ResponseAssert(response);
    }

    public ResponseAssert hasStatusCode(int expectedStatusCode) {
        Assertions.assertThat(response.getStatusCode())
                .as("Expected status code %d but got %d", expectedStatusCode, response.getStatusCode())
                .isEqualTo(expectedStatusCode);
        return this;
    }

    /**
     * Asserts that the response status code is one of the expected values.
     * Accepts either individual codes ({@code hasStatusCodeIn(200, 404)})
     * or a predefined group from {@link com.petstore.constants.HttpStatusConstants}.
     */
    public ResponseAssert hasStatusCodeIn(int... expectedStatusCodes) {
        Assertions.assertThat(response.getStatusCode())
                .as("Expected status code to be one of %s but got %d",
                        java.util.Arrays.toString(expectedStatusCodes), response.getStatusCode())
                .isIn(java.util.Arrays.stream(expectedStatusCodes).boxed().toArray());
        return this;
    }

    public ResponseAssert hasContentType(String expectedContentType) {
        Assertions.assertThat(response.getContentType())
                .as("Expected content type to contain '%s'", expectedContentType)
                .contains(expectedContentType);
        return this;
    }

    public ResponseAssert hasResponseTimeLessThan(long maxMillis) {
        Assertions.assertThat(response.getTime())
                .as("Expected response time to be less than %d ms but was %d ms", maxMillis, response.getTime())
                .isLessThan(maxMillis);
        return this;
    }

    public ResponseAssert hasHeaderPresent(String headerName) {
        Assertions.assertThat(response.getHeader(headerName))
                .as("Expected header '%s' to be present", headerName)
                .isNotNull();
        return this;
    }

    public ResponseAssert hasBodyField(String jsonPath, Object expectedValue) {
        Object actualValue = response.jsonPath().get(jsonPath);
        Assertions.assertThat(actualValue)
                .as("Expected '%s' to be '%s' but was '%s'", jsonPath, expectedValue, actualValue)
                .isEqualTo(expectedValue);
        return this;
    }

    public ResponseAssert hasBodyFieldNotNull(String jsonPath) {
        Object actualValue = response.jsonPath().get(jsonPath);
        Assertions.assertThat(actualValue)
                .as("Expected '%s' to be not null", jsonPath)
                .isNotNull();
        return this;
    }

    public ResponseAssert bodyFieldContains(String jsonPath, String expectedSubstring) {
        String actualValue = response.jsonPath().getString(jsonPath);
        Assertions.assertThat(actualValue)
                .as("Expected '%s' to contain '%s'", jsonPath, expectedSubstring)
                .contains(expectedSubstring);
        return this;
    }

    public ResponseAssert matchesSchema(String schemaPath) {
        response.then().assertThat().body(matchesJsonSchemaInClasspath(schemaPath));
        return this;
    }

    /**
     * Type-safe schema validation using {@link com.petstore.constants.SchemaPath}.
     */
    public ResponseAssert matchesSchema(com.petstore.constants.SchemaPath schemaPath) {
        return matchesSchema(schemaPath.getPath());
    }

    public ResponseAssert bodyIsArray() {
        Assertions.assertThat(response.jsonPath().getList("$"))
                .as("Expected response body to be a JSON array")
                .isNotNull();
        return this;
    }

    public ResponseAssert bodyArrayIsNotEmpty() {
        Assertions.assertThat(response.jsonPath().getList("$"))
                .as("Expected response array to be not empty")
                .isNotEmpty();
        return this;
    }

    public ResponseAssert bodyArrayHasSize(int expectedSize) {
        Assertions.assertThat(response.jsonPath().getList("$"))
                .as("Expected response array size to be %d", expectedSize)
                .hasSize(expectedSize);
        return this;
    }

    public Response getResponse() {
        return response;
    }
}
