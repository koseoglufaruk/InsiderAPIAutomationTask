package com.petstore.assertions;

import com.petstore.models.Pet;
import io.restassured.response.Response;
import org.assertj.core.api.Assertions;

import java.util.List;

/**
 * Fluent assertion class for Pet-specific response validation.
 * Follows the same builder pattern as {@link ResponseAssert}.
 */
public class PetResponseAssert {

    private final Response response;

    private PetResponseAssert(Response response) {
        this.response = response;
    }

    public static PetResponseAssert assertThat(Response response) {
        return new PetResponseAssert(response);
    }

    public PetResponseAssert matchesPet(Pet expected) {
        Pet actual = response.as(Pet.class);

        if (expected.getId() != null) {
            assertFieldEquals("id", expected.getId(), actual.getId());
        }
        assertFieldEquals("name", expected.getName(), actual.getName());

        if (expected.getStatus() != null) {
            assertFieldEquals("status", expected.getStatus(), actual.getStatus());
        }
        if (expected.getPhotoUrls() != null) {
            Assertions.assertThat(actual.getPhotoUrls())
                    .as("Pet photoUrls mismatch")
                    .containsExactlyElementsOf(expected.getPhotoUrls());
        }
        if (expected.getCategory() != null) {
            assertFieldEquals("category", expected.getCategory(), actual.getCategory());
        }
        if (expected.getTags() != null) {
            Assertions.assertThat(actual.getTags())
                    .as("Pet tags mismatch")
                    .containsExactlyElementsOf(expected.getTags());
        }
        return this;
    }

    public PetResponseAssert hasId() {
        Long id = response.jsonPath().getLong("id");
        Assertions.assertThat(id)
                .as("Expected pet to have a non-null positive ID")
                .isNotNull()
                .isGreaterThan(0);
        return this;
    }

    public PetResponseAssert hasName(String expectedName) {
        assertJsonPathEquals("name", expectedName);
        return this;
    }

    public PetResponseAssert hasStatus(String expectedStatus) {
        assertJsonPathEquals("status", expectedStatus);
        return this;
    }

    /**
     * Compound assertion for common name+status verification pattern.
     */
    public PetResponseAssert hasNameAndStatus(String expectedName, String expectedStatus) {
        return hasName(expectedName).hasStatus(expectedStatus);
    }

    public PetResponseAssert listIsNotEmpty() {
        List<?> pets = response.jsonPath().getList("$");
        Assertions.assertThat(pets)
                .as("Expected pet list to not be empty")
                .isNotEmpty();
        return this;
    }

    public PetResponseAssert allHaveStatus(String expectedStatus) {
        List<String> statuses = response.jsonPath().getList("status");
        Assertions.assertThat(statuses)
                .as("Expected all pets to have status '%s'", expectedStatus)
                .allMatch(expectedStatus::equals);
        return this;
    }

    // ==================== Private helpers ====================

    private void assertJsonPathEquals(String jsonPath, String expected) {
        String actual = response.jsonPath().getString(jsonPath);
        Assertions.assertThat(actual)
                .as("Pet %s mismatch", jsonPath)
                .isEqualTo(expected);
    }

    private void assertFieldEquals(String fieldName, Object expected, Object actual) {
        Assertions.assertThat(actual)
                .as("Pet %s mismatch", fieldName)
                .isEqualTo(expected);
    }
}
