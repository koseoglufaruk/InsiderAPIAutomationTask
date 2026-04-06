package com.petstore.context;

import com.petstore.client.PetApi;
import com.petstore.client.PetClient;
import com.petstore.config.ApiConfig;
import com.petstore.config.ApiConfigFactory;
import com.petstore.data.FakerPetDataFactory;
import com.petstore.data.PetDataFactory;
import com.petstore.http.HttpClient;
import com.petstore.http.RestAssuredHttpClient;
import com.petstore.reporting.AllureRequestReporter;
import com.petstore.reporting.RequestReporter;

/**
 * Manual dependency injection container for the test framework.
 * Wires all layers together via constructor injection.
 * <p>
 * Default constructor creates production dependencies.
 * Overloaded constructor accepts custom dependencies for testing.
 */
public class TestContext {

    private final ApiConfig config;
    private final RequestReporter reporter;
    private final HttpClient httpClient;
    private final PetApi petApi;
    private final PetDataFactory dataFactory;

    public TestContext() {
        this.config = ApiConfigFactory.create();
        this.reporter = new AllureRequestReporter();
        this.httpClient = new RestAssuredHttpClient(config, reporter);
        this.petApi = new PetClient(httpClient, reporter);
        this.dataFactory = new FakerPetDataFactory();
    }

    public TestContext(ApiConfig config, RequestReporter reporter,
                       HttpClient httpClient, PetApi petApi, PetDataFactory dataFactory) {
        this.config = config;
        this.reporter = reporter;
        this.httpClient = httpClient;
        this.petApi = petApi;
        this.dataFactory = dataFactory;
    }

    public ApiConfig config() {
        return config;
    }

    public PetApi petApi() {
        return petApi;
    }

    public PetDataFactory dataFactory() {
        return dataFactory;
    }

    public HttpClient httpClient() {
        return httpClient;
    }

    public RequestReporter reporter() {
        return reporter;
    }
}
