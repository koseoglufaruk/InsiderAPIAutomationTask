package com.petstore.client;

import com.petstore.models.Pet;
import io.restassured.response.Response;

/**
 * Contract for Petstore pet endpoint operations.
 * Implementations handle endpoint mapping, request construction,
 * and delegate HTTP execution to the HTTP layer.
 */
public interface PetApi {

    // CREATE
    Response createPet(Pet pet);

    Response createPetRaw(String jsonBody);

    // READ
    Response getPetById(long petId);

    Response getPetByIdRaw(String petId);

    Response findByStatus(String status);

    Response findByStatuses(String... statuses);

    Response findByStatusWithoutParam();

    // UPDATE
    Response updatePet(Pet pet);

    Response updatePetRaw(String jsonBody);

    Response updatePetWithFormData(long petId, String name, String status);

    Response updatePetWithFormDataRaw(String petId, String name, String status);

    // DELETE
    Response deletePet(long petId);

    Response deletePetWithApiKey(long petId, String apiKey);

    Response deletePetRaw(String petId);
}
