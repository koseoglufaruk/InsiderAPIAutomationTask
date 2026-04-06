package com.petstore.tests;

import com.petstore.assertions.PetResponseAssert;
import com.petstore.assertions.ResponseAssert;
import com.petstore.base.BaseApiTest;
import com.petstore.constants.ApiConstants;
import com.petstore.constants.HttpStatusConstants;
import com.petstore.constants.SchemaPath;
import com.petstore.enums.PetStatus;
import com.petstore.listeners.RetryAnalyzer;
import com.petstore.models.Pet;
import com.petstore.utils.TestDataUtils;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

@Epic("Pet Store API")
@Feature("Update Pet")
public class UpdatePetTest extends BaseApiTest {

    // ==================== POSITIVE TESTS ====================

    @Test(groups = {"smoke", "positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.CRITICAL)
    @Story("Update pet with all fields")
    @Description("Verify that all fields of an existing pet can be updated")
    public void updatePetAllFields() {
        long petId = createRandomPetAndGetId();

        Pet updatedPet = dataFactory().petWithIdAndStatus(petId, PetStatus.SOLD.getValue());

        Response response = petApi().updatePet(updatedPet);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK);

        PetResponseAssert.assertThat(response).matchesPet(updatedPet);
    }

    @Test(groups = {"positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Update pet name only")
    @Description("Verify that only the pet name can be updated while keeping other fields")
    public void updatePetNameOnly() {
        Pet pet = dataFactory().petWithStatus(PetStatus.AVAILABLE.getValue());
        long petId = createAndGetPetId(pet);

        String newName = TestDataUtils.uniqueName("NameUpdated", 6);
        pet.setId(petId);
        pet.setName(newName);

        Response response = petApi().updatePet(pet);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK);

        PetResponseAssert.assertThat(response).hasName(newName);
    }

    @Test(groups = {"positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Update pet status only")
    @Description("Verify that pet status can be changed from available to sold")
    public void updatePetStatusOnly() {
        Pet pet = dataFactory().petWithStatus(PetStatus.AVAILABLE.getValue());
        long petId = createAndGetPetId(pet);

        pet.setId(petId);
        pet.setStatus(PetStatus.SOLD.getValue());

        Response response = petApi().updatePet(pet);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK);

        PetResponseAssert.assertThat(response).hasStatus(PetStatus.SOLD.getValue());
    }

    @Test(groups = {"positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Update pet category")
    @Description("Verify that pet category can be updated")
    public void updatePetCategory() {
        String newCategoryName = "new-category";
        Pet pet = dataFactory().randomPet();
        long petId = createAndGetPetId(pet);

        pet.setId(petId);
        pet.setCategory(dataFactory().categoryWithName(newCategoryName));

        Response response = petApi().updatePet(pet);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK)
                .hasBodyField(ApiConstants.FIELD_CATEGORY_NAME, newCategoryName);
    }

    @Test(groups = {"positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Update pet tags")
    @Description("Verify that pet tags can be updated")
    public void updatePetTags() {
        Pet pet = dataFactory().randomPet();
        long petId = createAndGetPetId(pet);

        pet.setId(petId);
        pet.setTags(dataFactory().namedTags("new-tag-1", "new-tag-2"));

        Response response = petApi().updatePet(pet);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK);
    }

    @Test(groups = {"positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Update pet photoUrls")
    @Description("Verify that pet photo URLs can be updated")
    public void updatePetPhotoUrls() {
        Pet pet = dataFactory().randomPet();
        long petId = createAndGetPetId(pet);

        pet.setId(petId);
        pet.setPhotoUrls(dataFactory().photoUrls(2));

        Response response = petApi().updatePet(pet);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK);
    }

    @Test(groups = {"positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Update pet - Schema validation")
    @Description("Verify that update pet response matches the expected JSON schema")
    public void updatePetSchemaValidation() {
        Pet pet = dataFactory().randomPet();
        long petId = createAndGetPetId(pet);

        pet.setId(petId);
        pet.setName(TestDataUtils.uniqueName("SchemaTest", 6));

        Response response = petApi().updatePet(pet);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK);

        ResponseAssert.assertThat(response).matchesSchema(SchemaPath.PET);
    }

    // ==================== NEGATIVE TESTS ====================

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Update pet with non-existent ID")
    @Description("Verify API behavior when updating a pet with a non-existent ID")
    public void updatePetWithNonExistentId() {
        Pet pet = dataFactory().petWithId(dataFactory().nonExistentId());

        Response response = petApi().updatePet(pet);

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.NOT_FOUND_OR_OK);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Update pet without ID")
    @Description("Verify API behavior when updating a pet without the ID field")
    public void updatePetWithoutId() {
        Pet pet = dataFactory().minimalPet();

        Response response = petApi().updatePet(pet);

        // Petstore may create a new pet or return error
        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.LENIENT_INVALID_INPUT);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Update pet without required name")
    @Description("Verify API behavior when updating a pet without the required name field")
    public void updatePetWithoutRequiredName() {
        Pet pet = dataFactory().petWithoutName();

        Response response = petApi().updatePet(pet);

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.LENIENT_INVALID_INPUT);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Update pet with empty body")
    @Description("Verify API behavior when sending an empty JSON body for update")
    public void updatePetWithEmptyBody() {
        Response response = petApi().updatePetRaw(dataFactory().emptyJsonPayload());

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.LENIENT_INVALID_INPUT);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Update pet with invalid JSON")
    @Description("Verify API returns error for malformed JSON body on update")
    public void updatePetWithInvalidJson() {
        Response response = petApi().updatePetRaw(dataFactory().malformedJsonPayload());

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.LENIENT_MALFORMED_REQUEST);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.MINOR)
    @Story("Update pet with invalid status")
    @Description("Verify API behavior when updating a pet with an invalid status value")
    public void updatePetWithInvalidStatus() {
        Pet pet = dataFactory().randomPet();
        long petId = createAndGetPetId(pet);

        pet.setId(petId);
        pet.setStatus("invalid_status_xyz");

        Response response = petApi().updatePet(pet);

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.OK_OR_BAD_REQUEST);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.MINOR)
    @Story("Update pet with negative ID")
    @Description("Verify API behavior when updating a pet with a negative ID")
    public void updatePetWithNegativeId() {
        Pet pet = dataFactory().petWithId(-5);

        Response response = petApi().updatePet(pet);

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.OK_OR_BAD_REQUEST);
    }
}
