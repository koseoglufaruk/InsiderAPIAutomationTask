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
@Feature("Create Pet")
public class CreatePetTest extends BaseApiTest {

    // ==================== POSITIVE TESTS ====================

    @Test(groups = {"smoke", "positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.CRITICAL)
    @Story("Create pet with all fields")
    @Description("Verify that a pet can be created with all fields populated")
    public void createPetWithAllFields() {
        Pet pet = dataFactory().randomPet();

        Response response = petApi().createPet(pet);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK)
                .hasContentType(ApiConstants.CONTENT_TYPE_JSON)
                .matchesSchema(SchemaPath.PET);

        PetResponseAssert.assertThat(response).matchesPet(pet);
    }

    @Test(groups = {"smoke", "positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.CRITICAL)
    @Story("Create pet with required fields only")
    @Description("Verify that a pet can be created with only required fields (name, photoUrls)")
    public void createPetWithRequiredFieldsOnly() {
        Pet pet = dataFactory().minimalPet();

        Response response = petApi().createPet(pet);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK)
                .hasBodyFieldNotNull(ApiConstants.FIELD_ID);

        PetResponseAssert.assertThat(response).hasId().hasName(pet.getName());
    }

    @Test(groups = {"positive"}, dataProvider = "validPetStatuses", dataProviderClass = PetDataProvider.class,
            retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Create pet with valid statuses")
    @Description("Verify that a pet can be created with each valid status value")
    public void createPetWithValidStatus(String status) {
        Pet pet = dataFactory().petWithStatus(status);

        Response response = petApi().createPet(pet);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK)
                .hasBodyField(ApiConstants.FIELD_STATUS, status);
    }

    @Test(groups = {"positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Create pet with multiple photo URLs")
    @Description("Verify that a pet can be created with multiple photo URLs")
    public void createPetWithMultiplePhotoUrls() {
        Pet pet = dataFactory().petWithMultiplePhotoUrls();

        Response response = petApi().createPet(pet);

        ResponseAssert.assertThat(response).hasStatusCode(HttpStatusConstants.OK);
        PetResponseAssert.assertThat(response).matchesPet(pet);
    }

    @Test(groups = {"positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Create pet with multiple tags")
    @Description("Verify that a pet can be created with multiple tags")
    public void createPetWithMultipleTags() {
        Pet pet = dataFactory().petWithMultipleTags();

        Response response = petApi().createPet(pet);

        ResponseAssert.assertThat(response).hasStatusCode(HttpStatusConstants.OK);
        PetResponseAssert.assertThat(response).matchesPet(pet);
    }

    @Test(groups = {"positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Create pet with special characters in name")
    @Description("Verify that a pet can be created with special characters in the name field")
    public void createPetWithSpecialCharactersInName() {
        Pet pet = dataFactory().petWithSpecialCharacters();

        Response response = petApi().createPet(pet);

        ResponseAssert.assertThat(response).hasStatusCode(HttpStatusConstants.OK);
        PetResponseAssert.assertThat(response).hasName(pet.getName());
    }

    @Test(groups = {"positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.MINOR)
    @Story("Create pet with long name")
    @Description("Verify that a pet can be created with a very long name (500+ characters)")
    public void createPetWithLongName() {
        Pet pet = dataFactory().petWithLongName();

        Response response = petApi().createPet(pet);

        ResponseAssert.assertThat(response).hasStatusCode(HttpStatusConstants.OK);
        PetResponseAssert.assertThat(response).hasName(pet.getName());
    }

    @Test(groups = {"positive", "performance"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Create pet response time")
    @Description("Verify that create pet response time is within acceptable limits")
    public void createPetVerifyResponseTime() {
        Pet pet = dataFactory().randomPet();

        Response response = petApi().createPet(pet);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK)
                .hasResponseTimeLessThan(config().getMaxResponseTime());
    }

    @Test(groups = {"positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Create pet schema validation")
    @Description("Verify that create pet response matches the expected JSON schema")
    public void createPetSchemaValidation() {
        Pet pet = dataFactory().randomPet();

        Response response = petApi().createPet(pet);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK)
                .matchesSchema(SchemaPath.PET);
    }

    // ==================== NEGATIVE TESTS ====================

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Create pet without name")
    @Description("Verify API behavior when creating a pet without the required 'name' field")
    public void createPetWithoutName() {
        Pet pet = dataFactory().petWithoutName();

        Response response = petApi().createPet(pet);

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.LENIENT_INVALID_INPUT);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Create pet without photoUrls")
    @Description("Verify API behavior when creating a pet without the required 'photoUrls' field")
    public void createPetWithoutPhotoUrls() {
        Pet pet = dataFactory().petWithoutPhotoUrls();

        Response response = petApi().createPet(pet);

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.LENIENT_INVALID_INPUT);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Create pet with empty body")
    @Description("Verify API behavior when creating a pet with an empty JSON body")
    public void createPetWithEmptyBody() {
        Response response = petApi().createPetRaw(dataFactory().emptyJsonPayload());

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.LENIENT_INVALID_INPUT);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Create pet with invalid JSON")
    @Description("Verify API returns error for malformed JSON body")
    public void createPetWithInvalidJsonFormat() {
        Response response = petApi().createPetRaw(dataFactory().malformedJsonPayload());

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.LENIENT_MALFORMED_REQUEST);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.MINOR)
    @Story("Create pet with invalid status value")
    @Description("Verify API behavior when creating a pet with an invalid status value")
    public void createPetWithInvalidStatusValue() {
        Pet pet = dataFactory().petWithStatus("invalid_status");

        Response response = petApi().createPet(pet);

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.OK_OR_BAD_REQUEST);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.MINOR)
    @Story("Create pet with negative ID")
    @Description("Verify API behavior when creating a pet with a negative ID")
    public void createPetWithNegativeId() {
        Pet pet = dataFactory().petWithId(-1);

        Response response = petApi().createPet(pet);

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.OK_OR_BAD_REQUEST);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.MINOR)
    @Story("Create pet with empty name")
    @Description("Verify API behavior when creating a pet with an empty string name")
    public void createPetWithEmptyName() {
        Pet pet = dataFactory().petWithEmptyName();

        Response response = petApi().createPet(pet);

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.OK_OR_BAD_REQUEST);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.MINOR)
    @Story("Create pet with empty photoUrls array")
    @Description("Verify API behavior when creating a pet with an empty photoUrls array")
    public void createPetWithEmptyPhotoUrls() {
        Pet pet = dataFactory().petWithEmptyPhotoUrls();

        Response response = petApi().createPet(pet);

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.OK_OR_BAD_REQUEST);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.MINOR)
    @Story("Create pet with null body")
    @Description("Verify API behavior when sending a null/empty string body")
    public void createPetWithNullBody() {
        Response response = petApi().createPetRaw(dataFactory().nullJsonPayload());

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.LENIENT_NULL_BODY);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.MINOR)
    @Story("Create pet with null field values in JSON")
    @Description("Verify API behavior when sending explicit null values for required fields")
    public void createPetWithNullFieldValues() {
        Response response = petApi().createPetRaw(dataFactory().petPayloadWithNullFields());

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.LENIENT_NULL_FIELDS);
    }
}
