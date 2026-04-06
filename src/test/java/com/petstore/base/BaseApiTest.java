package com.petstore.base;

import com.petstore.client.PetApi;
import com.petstore.config.ApiConfig;
import com.petstore.context.TestContext;
import com.petstore.data.PetDataFactory;
import com.petstore.listeners.TestListener;
import com.petstore.models.Pet;
import com.petstore.utils.LogUtils;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Listeners;

/**
 * Base class for all API test classes.
 * Provides access to the test framework layers via {@link TestContext}
 * and common test helpers.
 */
@Listeners({TestListener.class})
public abstract class BaseApiTest {

    private TestContext context;

    @BeforeSuite(alwaysRun = true)
    public void suiteSetup() {
        LogUtils.info("========== Test Suite Starting ==========");
    }

    @BeforeClass(alwaysRun = true)
    public void classSetup() {
        context = new TestContext();
        LogUtils.info("TestContext initialized for: {}", this.getClass().getSimpleName());
    }

    protected PetApi petApi() {
        return context.petApi();
    }

    protected PetDataFactory dataFactory() {
        return context.dataFactory();
    }

    protected ApiConfig config() {
        return context.config();
    }

    /**
     * Creates a pet via the API and returns its generated ID.
     * Common helper to eliminate the "create pet then extract ID" boilerplate.
     */
    @Step("Create pet and extract ID")
    protected long createAndGetPetId(Pet pet) {
        Response response = petApi().createPet(pet);
        return response.jsonPath().getLong("id");
    }

    /**
     * Creates a random pet and returns its generated ID.
     * Shorthand for tests that only need a persisted pet ID.
     */
    @Step("Create random pet and extract ID")
    protected long createRandomPetAndGetId() {
        return createAndGetPetId(dataFactory().randomPet());
    }
}
