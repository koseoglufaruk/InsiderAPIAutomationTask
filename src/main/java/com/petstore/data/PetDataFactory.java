package com.petstore.data;

import com.petstore.models.Category;
import com.petstore.models.Pet;
import com.petstore.models.Tag;

/**
 * Abstraction for generating test data for Pet entities.
 * Implementations provide different strategies (random, deterministic, edge-case).
 */
public interface PetDataFactory {

    Pet randomPet();

    Pet petWithStatus(String status);

    Pet petWithId(long id);

    Pet minimalPet();

    Pet petWithoutName();

    Pet petWithoutPhotoUrls();

    Pet petWithEmptyName();

    Pet petWithEmptyPhotoUrls();

    Pet petWithSpecialCharacters();

    Pet petWithLongName();

    Pet petWithMultiplePhotoUrls();

    Pet petWithMultipleTags();

    Pet petWithCategory(String categoryName);

    Pet petWithIdAndStatus(long id, String status);

    java.util.List<Tag> namedTags(String... tagNames);

    java.util.List<String> photoUrls(int count);

    Category categoryWithName(String name);

    // ==================== Raw JSON payloads (for negative tests) ====================

    /**
     * Returns an empty JSON object {@code {}}.
     * Used to verify API behavior when no fields are provided.
     */
    String emptyJsonPayload();

    /**
     * Returns a malformed (syntactically invalid) JSON string.
     * Used to verify API behavior on parser errors.
     */
    String malformedJsonPayload();

    /**
     * Returns an empty string body.
     * Used to verify API behavior when the request body is missing.
     */
    String nullJsonPayload();

    /**
     * Returns a JSON object where all required fields are explicit nulls.
     * Used to verify API behavior on null required fields - bypasses
     * the {@code @JsonInclude(NON_NULL)} setting on the {@link Pet} model.
     */
    String petPayloadWithNullFields();

    Category randomCategory();

    Tag randomTag();

    long randomId();

    long nonExistentId();
}
