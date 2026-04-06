package com.petstore.http;

import com.petstore.utils.LogUtils;
import io.restassured.internal.RestAssuredResponseImpl;
import io.restassured.internal.ResponseParserRegistrar;
import io.restassured.response.Response;
import org.apache.http.HttpEntity;
import org.apache.http.util.EntityUtils;

import java.lang.reflect.Field;

/**
 * Isolates the reflection-based extraction of HTTP response data from
 * REST Assured's internal {@code HttpResponseException}.
 * <p>
 * REST Assured's Groovy-based HTTPBuilder throws {@code HttpResponseException}
 * for 4xx/5xx responses (GitHub Issue #1534). The exception wraps an
 * {@code HttpResponseDecorator} containing the full response data.
 * This class extracts that data and constructs a proper REST Assured {@link Response}.
 * <p>
 * This is the ONLY class that uses reflection on REST Assured internals.
 * When REST Assured fixes #1534, only this class needs to change.
 */
public class ErrorResponseExtractor {

    private static final String HTTP_RESPONSE_EXCEPTION_CLASS =
            "io.restassured.internal.http.HttpResponseException";

    public boolean canHandle(Exception exception) {
        return exception.getClass().getName().equals(HTTP_RESPONSE_EXCEPTION_CLASS);
    }

    /**
     * Extracts a REST Assured {@link Response} from the caught exception.
     * Falls back to a minimal response if full extraction fails.
     */
    public Response extract(Exception exception) {
        try {
            Object decorator = getResponseDecorator(exception);
            return buildFullResponse(decorator);
        } catch (ReflectiveOperationException reflectionError) {
            LogUtils.warn("Reflection-based extraction failed: {}", reflectionError.getMessage());
            return buildMinimalResponse(exception);
        } catch (Exception unexpectedError) {
            LogUtils.error("Unexpected error during response extraction: {}", unexpectedError.getMessage());
            return buildMinimalResponse(exception);
        }
    }

    private Object getResponseDecorator(Exception exception) throws ReflectiveOperationException {
        Field field = exception.getClass().getDeclaredField("response");
        field.setAccessible(true);
        return field.get(exception);
    }

    private Response buildFullResponse(Object decorator) throws ReflectiveOperationException {
        int statusCode = invoke(decorator, "getStatus", 0);
        Object statusLine = invoke(decorator, "getStatusLine", null);
        String contentType = invoke(decorator, "getContentType", null);
        Object data = invoke(decorator, "getData", null);
        String body = resolveBody(decorator, data);

        RestAssuredResponseImpl response = new RestAssuredResponseImpl();
        response.setStatusCode(statusCode);
        response.setStatusLine(statusLine != null ? statusLine.toString() : "HTTP/1.1 " + statusCode);
        response.setContentType(contentType != null ? contentType : "");
        response.setContent(body);
        response.setHasExpectations(false);
        response.setRpr(new ResponseParserRegistrar());

        try {
            Object headers = decorator.getClass().getMethod("getHeaders").invoke(decorator);
            response.setResponseHeaders(headers);
        } catch (Exception ignored) {
            // Some error responses have no parseable headers
        }

        return response;
    }

    private Response buildMinimalResponse(Exception exception) {
        int statusCode = extractStatusCode(exception);

        RestAssuredResponseImpl response = new RestAssuredResponseImpl();
        response.setStatusCode(statusCode);
        response.setStatusLine("HTTP/1.1 " + statusCode);
        response.setContentType("");
        response.setContent("");
        response.setHasExpectations(false);
        response.setRpr(new ResponseParserRegistrar());
        return response;
    }

    private int extractStatusCode(Exception exception) {
        if (exception instanceof org.apache.http.client.HttpResponseException httpEx) {
            return httpEx.getStatusCode();
        }
        return 0;
    }

    @SuppressWarnings("unchecked")
    private <T> T invoke(Object target, String methodName, T defaultValue) {
        try {
            Object result = target.getClass().getMethod(methodName).invoke(target);
            return result != null ? (T) result : defaultValue;
        } catch (Exception e) {
            return defaultValue;
        }
    }

    private String resolveBody(Object decorator, Object parsedData) {
        if (parsedData != null) {
            return parsedData.toString();
        }
        try {
            HttpEntity entity = invoke(decorator, "getEntity", null);
            if (entity != null) {
                return EntityUtils.toString(entity);
            }
        } catch (Exception e) {
            LogUtils.debug("Could not extract body from HttpEntity: {}", e.getMessage());
        }
        return "";
    }
}
