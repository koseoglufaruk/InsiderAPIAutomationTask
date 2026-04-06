package com.petstore.tests;

import com.petstore.assertions.PetResponseAssert;
import com.petstore.assertions.ResponseAssert;
import com.petstore.base.BaseApiTest;
import com.petstore.constants.HttpStatusConstants;
import com.petstore.enums.PetStatus;
import com.petstore.listeners.RetryAnalyzer;
import com.petstore.models.Pet;
import com.petstore.utils.TestDataUtils;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

@Epic("Pet Store API")
@Feature("Update Pet with Form Data")
public class UpdatePetFormTest extends BaseApiTest {

    // ==================== POSITIVE TESTS ====================

    @Test(groups = {"smoke", "positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.CRITICAL)
    @Story("Update pet name and status with form data")
    @Description("Verify that pet name and status can be updated using form data")
    public void updatePetFormDataNameAndStatus() {
        Pet pet = dataFactory().petWithStatus(PetStatus.AVAILABLE.getValue());
        long petId = createAndGetPetId(pet);

        String newName = TestDataUtils.uniqueName("FormUpdated", 6);
        String newStatus = PetStatus.SOLD.getValue();

        Response response = petApi().updatePetWithFormData(petId, newName, newStatus);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK);
    }

    @Test(groups = {"positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Update pet name only with form data")
    @Description("Verify that only pet name can be updated using form data")
    public void updatePetFormDataNameOnly() {
        Pet pet = dataFactory().petWithStatus(PetStatus.AVAILABLE.getValue());
        long petId = createAndGetPetId(pet);

        String newName = TestDataUtils.uniqueName("NameOnly", 6);

        Response response = petApi().updatePetWithFormData(petId, newName, pet.getStatus());

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK);
    }

    @Test(groups = {"positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Update pet status only with form data")
    @Description("Verify that only pet status can be updated using form data")
    public void updatePetFormDataStatusOnly() {
        Pet pet = dataFactory().petWithStatus(PetStatus.AVAILABLE.getValue());
        long petId = createAndGetPetId(pet);

        Response response = petApi().updatePetWithFormData(petId, pet.getName(), PetStatus.PENDING.getValue());

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK);
    }

    @Test(groups = {"positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Update pet with form data and verify changes")
    @Description("Verify that changes made via form data are persisted by doing a subsequent GET")
    public void updatePetFormDataVerifyChanges() {
        Pet pet = dataFactory().petWithStatus(PetStatus.AVAILABLE.getValue());
        long petId = createAndGetPetId(pet);

        String newName = TestDataUtils.uniqueName("Verified", 6);
        String newStatus = PetStatus.SOLD.getValue();

        petApi().updatePetWithFormData(petId, newName, newStatus);

        Response getResponse = petApi().getPetById(petId);

        ResponseAssert.assertThat(getResponse)
                .hasStatusCode(HttpStatusConstants.OK);

        PetResponseAssert.assertThat(getResponse)
                .hasNameAndStatus(newName, newStatus);
    }

    // ==================== NEGATIVE TESTS ====================

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Update non-existent pet with form data")
    @Description("Verify API behavior when updating a non-existent pet with form data")
    public void updatePetFormDataNonExistentId() {
        long nonExistentId = dataFactory().nonExistentId();

        Response response = petApi().updatePetWithFormData(nonExistentId, "TestName", PetStatus.AVAILABLE.getValue());

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.OK_OR_NOT_FOUND_OR_METHOD_NOT_ALLOWED);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Update pet with form data using invalid ID format")
    @Description("Verify API behavior when using an invalid ID format in form data update")
    public void updatePetFormDataInvalidId() {
        Response response = petApi().updatePetWithFormDataRaw("abc", "TestName", PetStatus.AVAILABLE.getValue());

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.NOT_FOUND_OR_BAD_REQUEST_OR_METHOD_NOT_ALLOWED);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.MINOR)
    @Story("Update pet with form data using empty fields")
    @Description("Verify API behavior when sending empty name and status in form data")
    public void updatePetFormDataEmptyFields() {
        long petId = createRandomPetAndGetId();

        Response response = petApi().updatePetWithFormData(petId, "", "");

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.LENIENT_INVALID_INPUT);
    }
}
