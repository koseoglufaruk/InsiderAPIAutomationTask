package com.petstore.constants;

/**
 * HTTP status code constants and common status code groups used
 * for lenient negative-test assertions where the API may return
 * one of several acceptable codes.
 */
public final class HttpStatusConstants {

    private HttpStatusConstants() {
    }

    // Individual status codes
    public static final int OK = 200;
    public static final int NOT_FOUND = 404;
    public static final int BAD_REQUEST = 400;
    public static final int METHOD_NOT_ALLOWED = 405;
    public static final int UNSUPPORTED_MEDIA_TYPE = 415;
    public static final int INTERNAL_SERVER_ERROR = 500;

    // Status code groups for lenient negative test assertions
    public static final int[] LENIENT_INVALID_INPUT = {
            OK, BAD_REQUEST, METHOD_NOT_ALLOWED
    };

    public static final int[] LENIENT_MALFORMED_REQUEST = {
            BAD_REQUEST, METHOD_NOT_ALLOWED, INTERNAL_SERVER_ERROR
    };

    public static final int[] NOT_FOUND_OR_OK = {
            NOT_FOUND, OK
    };

    public static final int[] NOT_FOUND_OR_BAD_REQUEST = {
            NOT_FOUND, BAD_REQUEST
    };

    public static final int[] NOT_FOUND_OR_BAD_REQUEST_OR_METHOD_NOT_ALLOWED = {
            NOT_FOUND, BAD_REQUEST, METHOD_NOT_ALLOWED
    };

    public static final int[] OK_OR_BAD_REQUEST = {
            OK, BAD_REQUEST
    };

    public static final int[] LENIENT_NULL_BODY = {
            BAD_REQUEST, METHOD_NOT_ALLOWED, UNSUPPORTED_MEDIA_TYPE, INTERNAL_SERVER_ERROR
    };

    public static final int[] LENIENT_NULL_FIELDS = {
            OK, BAD_REQUEST, INTERNAL_SERVER_ERROR
    };

    public static final int[] OK_OR_NOT_FOUND_OR_BAD_REQUEST = {
            OK, NOT_FOUND, BAD_REQUEST
    };

    public static final int[] OK_OR_NOT_FOUND_OR_METHOD_NOT_ALLOWED = {
            OK, NOT_FOUND, METHOD_NOT_ALLOWED
    };
}
