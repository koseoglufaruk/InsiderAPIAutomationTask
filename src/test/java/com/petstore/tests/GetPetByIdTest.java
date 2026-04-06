package com.petstore.tests;

import com.petstore.assertions.PetResponseAssert;
import com.petstore.assertions.ResponseAssert;
import com.petstore.base.BaseApiTest;
import com.petstore.constants.ApiConstants;
import com.petstore.constants.HttpStatusConstants;
import com.petstore.constants.SchemaPath;
import com.petstore.dataproviders.PetDataProvider;
import com.petstore.listeners.RetryAnalyzer;
import com.petstore.models.Pet;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

@Epic("Pet Store API")
@Feature("Get Pet By ID")
public class GetPetByIdTest extends BaseApiTest {

    // ==================== POSITIVE TESTS ====================

    @Test(groups = {"smoke", "positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.CRITICAL)
    @Story("Get pet by valid ID")
    @Description("Verify that a pet can be retrieved by its valid ID after creation")
    public void getPetByValidId() {
        Pet pet = dataFactory().randomPet();
        long petId = createAndGetPetId(pet);

        Response response = petApi().getPetById(petId);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK)
                .hasContentType(ApiConstants.CONTENT_TYPE_JSON);

        PetResponseAssert.assertThat(response).matchesPet(pet);
    }

    @Test(groups = {"positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Get pet by ID - Schema validation")
    @Description("Verify that the get pet response matches the expected JSON schema")
    public void getPetByIdSchemaValidation() {
        long petId = createRandomPetAndGetId();

        Response response = petApi().getPetById(petId);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK);

        ResponseAssert.assertThat(response).matchesSchema(SchemaPath.PET);
    }

    @Test(groups = {"positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Get pet by ID - Verify all fields")
    @Description("Verify that all fields are correctly returned when getting a pet by ID")
    public void getPetByIdVerifyAllFields() {
        Pet pet = dataFactory().randomPet();
        long petId = createAndGetPetId(pet);

        Response response = petApi().getPetById(petId);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK)
                .hasBodyFieldNotNull(ApiConstants.FIELD_ID)
                .hasBodyFieldNotNull(ApiConstants.FIELD_NAME)
                .hasBodyFieldNotNull("photoUrls");

        PetResponseAssert.assertThat(response)
                .hasNameAndStatus(pet.getName(), pet.getStatus());
    }

    @Test(groups = {"positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.MINOR)
    @Story("Get pet by ID - Response headers")
    @Description("Verify that the response contains proper Content-Type header")
    public void getPetByIdResponseHeaders() {
        long petId = createRandomPetAndGetId();

        Response response = petApi().getPetById(petId);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK)
                .hasHeaderPresent(ApiConstants.CONTENT_TYPE_HEADER)
                .hasContentType(ApiConstants.CONTENT_TYPE_JSON);
    }

    @Test(groups = {"positive", "performance"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Get pet by ID - Response time")
    @Description("Verify that get pet response time is within acceptable limits")
    public void getPetByIdResponseTime() {
        long petId = createRandomPetAndGetId();

        Response response = petApi().getPetById(petId);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK)
                .hasResponseTimeLessThan(config().getMaxResponseTime());
    }

    // ==================== NEGATIVE TESTS ====================

    @Test(groups = {"smoke", "negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.CRITICAL)
    @Story("Get pet by non-existent ID")
    @Description("Verify that 404 is returned when getting a pet with a non-existent ID")
    public void getPetByNonExistentId() {
        long nonExistentId = dataFactory().nonExistentId();

        Response response = petApi().getPetById(nonExistentId);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.NOT_FOUND);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Get pet by zero ID")
    @Description("Verify API behavior when getting a pet with ID 0")
    public void getPetByZeroId() {
        Response response = petApi().getPetById(0L);

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.NOT_FOUND_OR_BAD_REQUEST);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Get pet by negative ID")
    @Description("Verify API behavior when getting a pet with a negative ID")
    public void getPetByNegativeId() {
        Response response = petApi().getPetById(-1L);

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.NOT_FOUND_OR_BAD_REQUEST);
    }

    @Test(groups = {"negative"}, dataProvider = "invalidPetIdFormats", dataProviderClass = PetDataProvider.class,
            retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Get pet by invalid ID format")
    @Description("Verify API returns appropriate error for invalid ID formats")
    public void getPetByInvalidIdFormat(String invalidId, String description) {
        Response response = petApi().getPetByIdRaw(invalidId);

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.NOT_FOUND_OR_BAD_REQUEST_OR_METHOD_NOT_ALLOWED);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Get pet by max long ID")
    @Description("Verify API behavior when getting a pet with Long.MAX_VALUE ID")
    public void getPetByMaxLongId() {
        Response response = petApi().getPetById(Long.MAX_VALUE);

        // Petstore may return 200 with a default/cached pet for extreme IDs
        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.OK_OR_NOT_FOUND_OR_BAD_REQUEST);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Get deleted pet by ID")
    @Description("Verify that 404 is returned when getting a pet that has been deleted")
    public void getPetByDeletedId() {
        long petId = createRandomPetAndGetId();

        petApi().deletePet(petId);

        Response response = petApi().getPetById(petId);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.NOT_FOUND);
    }
}
