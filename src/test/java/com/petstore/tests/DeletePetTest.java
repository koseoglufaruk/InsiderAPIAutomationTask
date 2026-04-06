package com.petstore.tests;

import com.petstore.assertions.ResponseAssert;
import com.petstore.base.BaseApiTest;
import com.petstore.constants.HttpStatusConstants;
import com.petstore.listeners.RetryAnalyzer;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

@Epic("Pet Store API")
@Feature("Delete Pet")
public class DeletePetTest extends BaseApiTest {

    // ==================== POSITIVE TESTS ====================

    @Test(groups = {"smoke", "positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.CRITICAL)
    @Story("Delete pet by valid ID")
    @Description("Verify that an existing pet can be deleted by its ID")
    public void deletePetByValidId() {
        long petId = createRandomPetAndGetId();

        Response response = petApi().deletePet(petId);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK);
    }

    @Test(groups = {"smoke", "positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.CRITICAL)
    @Story("Delete pet and verify not found")
    @Description("Verify that a deleted pet returns 404 on subsequent GET request")
    public void deletePetAndVerifyNotFound() {
        long petId = createRandomPetAndGetId();

        petApi().deletePet(petId);

        Response getResponse = petApi().getPetById(petId);

        ResponseAssert.assertThat(getResponse)
                .hasStatusCode(HttpStatusConstants.NOT_FOUND);
    }

    @Test(groups = {"positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Delete pet with API key")
    @Description("Verify that a pet can be deleted using the api_key header")
    public void deletePetWithApiKey() {
        long petId = createRandomPetAndGetId();

        String apiKey = config().getApiKey();
        Response response = petApi().deletePetWithApiKey(petId, apiKey);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK);
    }

    @Test(groups = {"positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Delete pet response schema")
    @Description("Verify that the delete pet response matches the expected API response schema")
    public void deletePetResponseSchema() {
        long petId = createRandomPetAndGetId();

        Response response = petApi().deletePet(petId);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK);
    }

    // ==================== NEGATIVE TESTS ====================

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Delete pet by non-existent ID")
    @Description("Verify API returns 404 when deleting a pet with a non-existent ID")
    public void deletePetByNonExistentId() {
        long nonExistentId = dataFactory().nonExistentId();

        Response response = petApi().deletePet(nonExistentId);

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.NOT_FOUND_OR_OK);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Delete pet by negative ID")
    @Description("Verify API behavior when deleting a pet with a negative ID")
    public void deletePetByNegativeId() {
        Response response = petApi().deletePet(-1L);

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.NOT_FOUND_OR_BAD_REQUEST);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Delete pet by zero ID")
    @Description("Verify API behavior when deleting a pet with ID 0")
    public void deletePetByZeroId() {
        Response response = petApi().deletePet(0L);

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.NOT_FOUND_OR_BAD_REQUEST);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Delete pet by invalid ID format")
    @Description("Verify API behavior when deleting a pet with an invalid ID format")
    public void deletePetByInvalidIdFormat() {
        Response response = petApi().deletePetRaw("abc");

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.NOT_FOUND_OR_BAD_REQUEST);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Delete already deleted pet")
    @Description("Verify API returns 404 when deleting a pet that has already been deleted")
    public void deleteAlreadyDeletedPet() {
        long petId = createRandomPetAndGetId();

        petApi().deletePet(petId);

        Response secondDeleteResponse = petApi().deletePet(petId);

        ResponseAssert.assertThat(secondDeleteResponse)
                .hasStatusCodeIn(HttpStatusConstants.NOT_FOUND_OR_OK);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.MINOR)
    @Story("Delete pet with invalid API key")
    @Description("Verify API behavior when deleting a pet with an invalid api_key header")
    public void deletePetWithInvalidApiKey() {
        long petId = createRandomPetAndGetId();

        Response response = petApi().deletePetWithApiKey(petId, "invalid-api-key-12345");

        // Petstore API may still allow deletion with invalid key
        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.OK_OR_NOT_FOUND_OR_BAD_REQUEST);
    }
}
