package com.petstore.constants;

public final class ApiConstants {

    private ApiConstants() {
    }

    // Content types
    public static final String CONTENT_TYPE_JSON = "application/json";
    public static final String CONTENT_TYPE_FORM = "application/x-www-form-urlencoded";

    // Headers
    public static final String API_KEY_HEADER = "api_key";
    public static final String CONTENT_TYPE_HEADER = "Content-Type";

    // Request parameters
    public static final String PET_ID_PATH_PARAM = "petId";
    public static final String STATUS_QUERY_PARAM = "status";

    // JSON path fields (used by assertions and test data extraction)
    public static final String FIELD_ID = "id";
    public static final String FIELD_NAME = "name";
    public static final String FIELD_STATUS = "status";
    public static final String FIELD_CATEGORY_NAME = "category.name";
}
