package com.petstore.tests;

import com.petstore.assertions.PetResponseAssert;
import com.petstore.assertions.ResponseAssert;
import com.petstore.base.BaseApiTest;
import com.petstore.constants.HttpStatusConstants;
import com.petstore.constants.SchemaPath;
import com.petstore.dataproviders.PetDataProvider;
import com.petstore.enums.PetStatus;
import com.petstore.listeners.RetryAnalyzer;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.testng.annotations.Test;

@Epic("Pet Store API")
@Feature("Find Pet By Status")
public class FindPetByStatusTest extends BaseApiTest {

    // ==================== POSITIVE TESTS ====================

    @Test(groups = {"smoke", "positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.CRITICAL)
    @Story("Find pets by available status")
    @Description("Verify that pets with 'available' status can be retrieved")
    public void findPetsByAvailableStatus() {
        Response response = petApi().findByStatus(PetStatus.AVAILABLE.getValue());

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK)
                .bodyIsArray()
                .bodyArrayIsNotEmpty();

        PetResponseAssert.assertThat(response).allHaveStatus(PetStatus.AVAILABLE.getValue());
    }

    @Test(groups = {"positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Find pets by pending status")
    @Description("Verify that pets with 'pending' status can be retrieved")
    public void findPetsByPendingStatus() {
        Response response = petApi().findByStatus(PetStatus.PENDING.getValue());

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK)
                .bodyIsArray();

        PetResponseAssert.assertThat(response).allHaveStatus(PetStatus.PENDING.getValue());
    }

    @Test(groups = {"positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Find pets by sold status")
    @Description("Verify that pets with 'sold' status can be retrieved")
    public void findPetsBySoldStatus() {
        Response response = petApi().findByStatus(PetStatus.SOLD.getValue());

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK)
                .bodyIsArray();

        PetResponseAssert.assertThat(response).allHaveStatus(PetStatus.SOLD.getValue());
    }

    @Test(groups = {"positive"}, dataProvider = "validPetStatuses", dataProviderClass = PetDataProvider.class,
            retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Find pets by status - Data driven")
    @Description("Data-driven test to verify find by status works for all valid status values")
    public void findPetsByStatusDataDriven(String status) {
        Response response = petApi().findByStatus(status);

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK)
                .bodyIsArray();
    }

    @Test(groups = {"positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Find pets by status - Schema validation")
    @Description("Verify that find by status response matches the expected JSON schema")
    public void findPetsByStatusSchemaValidation() {
        Response response = petApi().findByStatus(PetStatus.AVAILABLE.getValue());

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK);

        ResponseAssert.assertThat(response).matchesSchema(SchemaPath.PET_ARRAY);
    }

    @Test(groups = {"positive"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Find pets by multiple statuses")
    @Description("Verify that pets can be retrieved by multiple status values")
    public void findPetsByMultipleStatuses() {
        Response response = petApi().findByStatuses(
                PetStatus.AVAILABLE.getValue(), PetStatus.PENDING.getValue());

        ResponseAssert.assertThat(response)
                .hasStatusCode(HttpStatusConstants.OK)
                .bodyIsArray()
                .bodyArrayIsNotEmpty();
    }

    // ==================== NEGATIVE TESTS ====================

    @Test(groups = {"negative"}, dataProvider = "invalidStatuses", dataProviderClass = PetDataProvider.class,
            retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Find pets by invalid status")
    @Description("Verify API behavior when searching with invalid status values")
    public void findPetsByInvalidStatus(String invalidStatus, String description) {
        Response response = petApi().findByStatus(invalidStatus);

        // Petstore API may return 200 with empty array for invalid statuses
        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.OK_OR_BAD_REQUEST);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.NORMAL)
    @Story("Find pets without status parameter")
    @Description("Verify API behavior when status parameter is missing")
    public void findPetsByNoStatusParam() {
        Response response = petApi().findByStatusWithoutParam();

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.OK_OR_BAD_REQUEST);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.MINOR)
    @Story("Find pets by uppercase status")
    @Description("Verify API behavior with case-sensitive status value (AVAILABLE)")
    public void findPetsByCaseSensitiveStatus() {
        Response response = petApi().findByStatus("AVAILABLE");

        // Verify the API handles case sensitivity
        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.OK_OR_BAD_REQUEST);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.MINOR)
    @Story("Find pets by numeric status")
    @Description("Verify API behavior when status is a numeric value")
    public void findPetsByNumericStatus() {
        Response response = petApi().findByStatus("123");

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.OK_OR_BAD_REQUEST);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.MINOR)
    @Story("Find pets by status with special characters")
    @Description("Verify API behavior when status contains special characters")
    public void findPetsByStatusWithSpecialChars() {
        Response response = petApi().findByStatus("avail%00able");

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.OK_OR_BAD_REQUEST);
    }

    @Test(groups = {"negative"}, retryAnalyzer = RetryAnalyzer.class)
    @Severity(SeverityLevel.MINOR)
    @Story("Find pets by empty status")
    @Description("Verify API behavior when status is an empty string")
    public void findPetsByEmptyStatus() {
        Response response = petApi().findByStatus("");

        ResponseAssert.assertThat(response)
                .hasStatusCodeIn(HttpStatusConstants.OK_OR_BAD_REQUEST);
    }
}
