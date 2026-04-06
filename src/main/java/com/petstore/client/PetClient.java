package com.petstore.client;

import com.petstore.constants.ApiConstants;
import com.petstore.constants.EndpointConstants;
import com.petstore.http.HttpClient;
import com.petstore.models.Pet;
import com.petstore.reporting.RequestReporter;
import com.petstore.utils.LogUtils;
import io.qameta.allure.Step;
import io.restassured.http.Method;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

/**
 * Implementation of {@link PetApi} for the Petstore pet endpoints.
 * Uses composition with {@link HttpClient} for HTTP execution
 * and {@link RequestReporter} for test data reporting.
 */
public class PetClient implements PetApi {

    private final HttpClient httpClient;
    private final RequestReporter reporter;

    public PetClient(HttpClient httpClient, RequestReporter reporter) {
        this.httpClient = httpClient;
        this.reporter = reporter;
        LogUtils.info("PetClient initialized");
    }

    // ==================== CREATE ====================

    @Override
    @Step("Create a new pet")
    public Response createPet(Pet pet) {
        LogUtils.info("Creating pet with name: {}", pet.getName());
        reporter.reportTestData("Pet Data", pet);
        return httpClient.execute(
                given().spec(httpClient.getBaseSpec()).body(pet),
                Method.POST,
                EndpointConstants.PET
        );
    }

    @Override
    @Step("Create a pet with raw JSON body")
    public Response createPetRaw(String jsonBody) {
        LogUtils.info("Creating pet with raw JSON body");
        reporter.reportTestData("Raw JSON Body", jsonBody);
        return httpClient.execute(
                given().spec(httpClient.getBaseSpec()).body(jsonBody),
                Method.POST,
                EndpointConstants.PET
        );
    }

    // ==================== READ ====================

    @Override
    @Step("Get pet by ID: {petId}")
    public Response getPetById(long petId) {
        LogUtils.info("Getting pet by ID: {}", petId);
        return httpClient.execute(
                given().spec(httpClient.getBaseSpec())
                        .pathParam(ApiConstants.PET_ID_PATH_PARAM, petId),
                Method.GET,
                EndpointConstants.PET_BY_ID
        );
    }

    @Override
    @Step("Get pet by raw ID: {petId}")
    public Response getPetByIdRaw(String petId) {
        LogUtils.info("Getting pet by raw ID: {}", petId);
        return httpClient.execute(
                given().spec(httpClient.getBaseSpec()),
                Method.GET,
                EndpointConstants.PET + "/" + petId
        );
    }

    @Override
    @Step("Find pets by status: {status}")
    public Response findByStatus(String status) {
        LogUtils.info("Finding pets by status: {}", status);
        return httpClient.execute(
                given().spec(httpClient.getBaseSpec())
                        .queryParam(ApiConstants.STATUS_QUERY_PARAM, status),
                Method.GET,
                EndpointConstants.PET_FIND_BY_STATUS
        );
    }

    @Override
    @Step("Find pets by multiple statuses")
    public Response findByStatuses(String... statuses) {
        LogUtils.info("Finding pets by multiple statuses: {}", (Object) statuses);
        return httpClient.execute(
                given().spec(httpClient.getBaseSpec())
                        .queryParam(ApiConstants.STATUS_QUERY_PARAM, (Object[]) statuses),
                Method.GET,
                EndpointConstants.PET_FIND_BY_STATUS
        );
    }

    @Override
    @Step("Find pets by status without query parameter")
    public Response findByStatusWithoutParam() {
        LogUtils.info("Finding pets without status parameter");
        return httpClient.execute(
                given().spec(httpClient.getBaseSpec()),
                Method.GET,
                EndpointConstants.PET_FIND_BY_STATUS
        );
    }

    // ==================== UPDATE ====================

    @Override
    @Step("Update an existing pet")
    public Response updatePet(Pet pet) {
        LogUtils.info("Updating pet with ID: {}", pet.getId());
        reporter.reportTestData("Updated Pet Data", pet);
        return httpClient.execute(
                given().spec(httpClient.getBaseSpec()).body(pet),
                Method.PUT,
                EndpointConstants.PET
        );
    }

    @Override
    @Step("Update pet with raw JSON body")
    public Response updatePetRaw(String jsonBody) {
        LogUtils.info("Updating pet with raw JSON body");
        reporter.reportTestData("Raw JSON Body", jsonBody);
        return httpClient.execute(
                given().spec(httpClient.getBaseSpec()).body(jsonBody),
                Method.PUT,
                EndpointConstants.PET
        );
    }

    @Override
    @Step("Update pet {petId} with form data - name: {name}, status: {status}")
    public Response updatePetWithFormData(long petId, String name, String status) {
        LogUtils.info("Updating pet {} with form data - name: {}, status: {}", petId, name, status);
        return httpClient.execute(
                given().spec(httpClient.getBaseSpec())
                        .contentType(ApiConstants.CONTENT_TYPE_FORM)
                        .pathParam(ApiConstants.PET_ID_PATH_PARAM, petId)
                        .formParam("name", name)
                        .formParam("status", status),
                Method.POST,
                EndpointConstants.PET_BY_ID
        );
    }

    @Override
    @Step("Update pet with form data using raw ID: {petId}")
    public Response updatePetWithFormDataRaw(String petId, String name, String status) {
        LogUtils.info("Updating pet with raw ID {} using form data", petId);
        return httpClient.execute(
                given().spec(httpClient.getBaseSpec())
                        .contentType(ApiConstants.CONTENT_TYPE_FORM)
                        .formParam("name", name)
                        .formParam("status", status),
                Method.POST,
                EndpointConstants.PET + "/" + petId
        );
    }

    // ==================== DELETE ====================

    @Override
    @Step("Delete pet by ID: {petId}")
    public Response deletePet(long petId) {
        LogUtils.info("Deleting pet with ID: {}", petId);
        return httpClient.execute(
                given().spec(httpClient.getBaseSpec())
                        .pathParam(ApiConstants.PET_ID_PATH_PARAM, petId),
                Method.DELETE,
                EndpointConstants.PET_BY_ID
        );
    }

    @Override
    @Step("Delete pet by ID: {petId} with API key: {apiKey}")
    public Response deletePetWithApiKey(long petId, String apiKey) {
        LogUtils.info("Deleting pet with ID: {} using API key", petId);
        return httpClient.execute(
                given().spec(httpClient.getBaseSpec())
                        .pathParam(ApiConstants.PET_ID_PATH_PARAM, petId)
                        .header(ApiConstants.API_KEY_HEADER, apiKey),
                Method.DELETE,
                EndpointConstants.PET_BY_ID
        );
    }

    @Override
    @Step("Delete pet by raw ID: {petId}")
    public Response deletePetRaw(String petId) {
        LogUtils.info("Deleting pet with raw ID: {}", petId);
        return httpClient.execute(
                given().spec(httpClient.getBaseSpec()),
                Method.DELETE,
                EndpointConstants.PET + "/" + petId
        );
    }
}
