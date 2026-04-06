package com.petstore.constants;

import lombok.Getter;

/**
 * Type-safe references to JSON schema files used for response validation.
 * Eliminates magic strings for schema paths across the test layer.
 */
@Getter
public enum SchemaPath {

    PET("schemas/pet-schema.json"),
    PET_ARRAY("schemas/pet-array-schema.json"),
    API_RESPONSE("schemas/api-response-schema.json");

    private final String path;

    SchemaPath(String path) {
        this.path = path;
    }
}
