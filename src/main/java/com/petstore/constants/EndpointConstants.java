package com.petstore.constants;

public final class EndpointConstants {

    private EndpointConstants() {
    }

    public static final String PET = "/pet";
    public static final String PET_BY_ID = "/pet/{petId}";
    public static final String PET_FIND_BY_STATUS = "/pet/findByStatus";
    public static final String PET_FIND_BY_TAGS = "/pet/findByTags";
    public static final String PET_UPLOAD_IMAGE = "/pet/{petId}/uploadImage";
}
