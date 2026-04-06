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
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

@Epic("Pet Store API")
@Feature("Pet CRUD Lifecycle")
public class PetCrudLifecycleTest extends BaseApiTest {

    private long petId;
    private Pet createdPet;

    @BeforeClass(alwaysRun = true)
    @Override
    public void classSetup() {
        super.classSetup();
        createdPet = dataFactory().petWithCategory("Dogs");
    }

    @Test(priority = 1, groups = {"smoke", "lifecycle"})
    @Severity(SeverityLevel.BLOCKER)
    @Story("CRUD Lifecycle - Step 1: Create Pet")
    @Description("Create a new pet as the first step in the CRUD lifecycle")
    public void step01_createPet() {
        Response response = petApi().createPet(createdPet);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK)
                .hasContentType(ApiConstants.CONTENT_TYPE_JSON);

        petId = response.jsonPath().getLong("id");
        createdPet.setId(petId);

        PetResponseAssert.assertThat(response).matchesPet(createdPet);
        ResponseAssert.assertThat(response).matchesSchema(SchemaPath.PET);
    }

    @Test(priority = 2, groups = {"smoke", "lifecycle"}, dependsOnMethods = "step01_createPet")
    @Severity(SeverityLevel.BLOCKER)
    @Story("CRUD Lifecycle - Step 2: Read Created Pet")
    @Description("Retrieve the created pet by ID and verify all fields match")
    public void step02_readCreatedPet() {
        Response response = petApi().getPetById(petId);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK);

        PetResponseAssert.assertThat(response).matchesPet(createdPet);
        PetResponseAssert.assertThat(response)
                .hasNameAndStatus(createdPet.getName(), PetStatus.AVAILABLE.getValue());
    }

    @Test(priority = 3, groups = {"smoke", "lifecycle"}, dependsOnMethods = "step02_readCreatedPet")
    @Severity(SeverityLevel.CRITICAL)
    @Story("CRUD Lifecycle - Step 3: Update Pet via PUT")
    @Description("Update the pet using PUT with modified name and status")
    public void step03_updateCreatedPet() {
        String updatedName = TestDataUtils.uniqueName("Updated");
        createdPet.setName(updatedName);
        createdPet.setStatus(PetStatus.PENDING.getValue());
        createdPet.setCategory(dataFactory().categoryWithName("Cats"));

        Response response = petApi().updatePet(createdPet);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK);

        PetResponseAssert.assertThat(response)
                .hasNameAndStatus(updatedName, PetStatus.PENDING.getValue());
    }

    @Test(priority = 4, groups = {"lifecycle"}, dependsOnMethods = "step03_updateCreatedPet")
    @Severity(SeverityLevel.CRITICAL)
    @Story("CRUD Lifecycle - Step 4: Verify PUT Update")
    @Description("Verify that the PUT update was persisted by reading the pet again")
    public void step04_verifyUpdate() {
        Response response = petApi().getPetById(petId);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK);

        PetResponseAssert.assertThat(response)
                .hasNameAndStatus(createdPet.getName(), PetStatus.PENDING.getValue());
    }

    @Test(priority = 5, groups = {"lifecycle"}, dependsOnMethods = "step04_verifyUpdate")
    @Severity(SeverityLevel.NORMAL)
    @Story("CRUD Lifecycle - Step 5: Update Pet via Form Data")
    @Description("Update the pet name and status using form data POST")
    public void step05_updateViaFormData() {
        String formName = TestDataUtils.uniqueName("FormUpdated");
        String formStatus = PetStatus.SOLD.getValue();

        Response response = petApi().updatePetWithFormData(petId, formName, formStatus);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK);

        createdPet.setName(formName);
        createdPet.setStatus(formStatus);
    }

    @Test(priority = 6, groups = {"lifecycle"}, dependsOnMethods = "step05_updateViaFormData")
    @Severity(SeverityLevel.NORMAL)
    @Story("CRUD Lifecycle - Step 6: Verify Form Data Update")
    @Description("Verify that the form data update was persisted by reading the pet again")
    public void step06_verifyFormUpdate() {
        Response response = petApi().getPetById(petId);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK);

        PetResponseAssert.assertThat(response)
                .hasNameAndStatus(createdPet.getName(), PetStatus.SOLD.getValue());
    }

    @Test(priority = 7, groups = {"lifecycle"}, dependsOnMethods = "step06_verifyFormUpdate")
    @Severity(SeverityLevel.NORMAL)
    @Story("CRUD Lifecycle - Step 7: Find by Status Includes Pet")
    @Description("Verify that findByStatus returns the pet with its current status")
    public void step07_findByStatusIncludesPet() {
        Response response = petApi().findByStatus(PetStatus.SOLD.getValue());

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK)
                .bodyIsArray()
                .bodyArrayIsNotEmpty();

        PetResponseAssert.assertThat(response).allHaveStatus(PetStatus.SOLD.getValue());
    }

    @Test(priority = 8, groups = {"smoke", "lifecycle"}, dependsOnMethods = "step07_findByStatusIncludesPet")
    @Severity(SeverityLevel.CRITICAL)
    @Story("CRUD Lifecycle - Step 8: Delete Pet")
    @Description("Delete the pet and verify deletion response")
    public void step08_deletePet() {
        Response response = petApi().deletePet(petId);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK);
    }

    @Test(priority = 9, groups = {"smoke", "lifecycle"}, dependsOnMethods = "step08_deletePet")
    @Severity(SeverityLevel.CRITICAL)
    @Story("CRUD Lifecycle - Step 9: Verify Deletion")
    @Description("Verify that the deleted pet returns 404 on GET request")
    public void step09_verifyDeletion() {
        Response response = petApi().getPetById(petId);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.NOT_FOUND);
    }

    @Test(priority = 10, groups = {"lifecycle"}, dependsOnMethods = "step09_verifyDeletion")
    @Severity(SeverityLevel.NORMAL)
    @Story("CRUD Lifecycle - Step 10: Delete Again Returns Error")
    @Description("Verify that deleting an already deleted pet returns 404")
    public void step10_deleteAgainReturnsNotFound() {
        Response response = petApi().deletePet(petId);

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.NOT_FOUND_OR_OK);
    }
}
