# Petstore API Test Automation Framework

Enterprise-grade API test automation framework for [Petstore Swagger API](https://petstore.swagger.io/) pet endpoints, built with Java 21, REST Assured, TestNG, and Allure.

---

## Tech Stack

| Technology | Version | Purpose |
|---|---|---|
| Java | 21 | Language |
| Maven | 3.x | Build & dependency management |
| REST Assured | 5.4.0 | HTTP client for API testing |
| TestNG | 7.10.2 | Test framework |
| Allure | 2.29.0 | Test reporting with request/response attachments |
| Lombok | 1.18.34 | POJO boilerplate reduction |
| Jackson | 2.17.0 | JSON serialization/deserialization |
| JavaFaker | 1.0.2 | Randomized test data generation |
| AssertJ | 3.26.3 | Fluent assertion library |
| Log4j2 | 2.24.3 | Logging |

---

## Architecture

The framework follows a 7-layer architecture with interface-driven design and manual constructor injection via `TestContext`.

```
 +-------------------------------------------------------------+
 |  TEST LAYER                                                  |
 |  BaseApiTest, 7 test classes, DataProviders, Listeners       |
 |  Orchestrates all layers via TestContext                      |
 +----------------------------+---------------------------------+
                              |
 +----------------------------v---------------------------------+
 |  ASSERTION LAYER                                             |
 |  ResponseAssert (fluent) + PetResponseAssert (fluent)        |
 |  Status code, body field, schema, response time assertions   |
 +----------------------------+---------------------------------+
                              |
 +----------------------------v---------------------------------+
 |  SERVICE LAYER                                               |
 |  PetApi interface --> PetClient                               |
 |  Endpoint mapping, @Step annotations, test data reporting    |
 +----------------------------+---------------------------------+
                              |
 +----------------------------v---------------------------------+
 |  HTTP LAYER                                                  |
 |  HttpClient interface --> RestAssuredHttpClient                |
 |  SafeResponseFilter + ErrorResponseExtractor                 |
 |  Handles REST Assured 4xx/5xx exception (GitHub #1534)       |
 +----------------------------+---------------------------------+
                              |
 +----------------------------v---------------------------------+
 |  REPORTING LAYER                                             |
 |  RequestReporter interface --> AllureRequestReporter           |
 |  Raw request/response Allure attachments for ALL scenarios   |
 +--------------------------------------------------------------+

 +--------------------------------------------------------------+
 |  DATA PREP LAYER                                             |
 |  PetDataFactory interface --> FakerPetDataFactory              |
 |  Models: Pet, Category, Tag, ApiResponse                     |
 +--------------------------------------------------------------+

 +--------------------------------------------------------------+
 |  CONFIG LAYER                                                |
 |  ApiConfig interface --> PropertiesApiConfig                   |
 |  Environment, Constants, Enums                               |
 +--------------------------------------------------------------+
```

### Request Flow

```
Test --> dataFactory().randomPet()     (Data Prep)
     --> petApi().createPet(pet)       (Service Layer)
         --> httpClient.execute()      (HTTP Layer)
             --> SafeResponseFilter    (catches 4xx/5xx)
                 --> AllureRequestReporter.reportRequest()
                 --> REST Assured HTTP call
                 --> AllureRequestReporter.reportResponse()
     --> ResponseAssert.assertThat()   (Assertion Layer)
```

### Dependency Injection

All dependencies are wired via `TestContext` using manual constructor injection:

```java
TestContext context = new TestContext();
//  ApiConfig ------> PropertiesApiConfig
//  RequestReporter -> AllureRequestReporter
//  HttpClient -----> RestAssuredHttpClient(config, reporter)
//  PetApi ---------> PetClient(httpClient, reporter)
//  PetDataFactory -> FakerPetDataFactory
```

For custom/test configurations:
```java
TestContext context = new TestContext(customConfig, mockReporter, mockHttpClient, mockPetApi, mockDataFactory);
```

---

## Project Structure

```
petstore-api-tests/
|-- pom.xml
|-- README.md
|-- src/
|   |-- main/java/com/petstore/
|   |   |-- config/
|   |   |   |-- ApiConfig.java                  # Configuration interface
|   |   |   |-- PropertiesApiConfig.java         # Properties file implementation
|   |   |   |-- ApiConfigFactory.java            # Factory with -Denv support
|   |   |   |-- Environment.java                 # Environment enum
|   |   |-- http/
|   |   |   |-- HttpClient.java                  # HTTP execution interface
|   |   |   |-- RestAssuredHttpClient.java        # REST Assured implementation
|   |   |   |-- SafeResponseFilter.java           # Catches 4xx/5xx, reports to Allure
|   |   |   |-- ErrorResponseExtractor.java       # Extracts Response from RA exceptions
|   |   |-- client/
|   |   |   |-- PetApi.java                       # Pet endpoint contract
|   |   |   |-- PetClient.java                    # Implementation with @Step annotations
|   |   |-- reporting/
|   |   |   |-- RequestReporter.java              # Reporting interface
|   |   |   |-- AllureRequestReporter.java         # Allure attachment implementation
|   |   |-- assertions/
|   |   |   |-- ResponseAssert.java               # Fluent HTTP response assertions
|   |   |   |-- PetResponseAssert.java            # Fluent pet-specific assertions
|   |   |-- data/
|   |   |   |-- PetDataFactory.java               # Test data generation interface
|   |   |   |-- FakerPetDataFactory.java           # JavaFaker-based implementation
|   |   |-- context/
|   |   |   |-- TestContext.java                  # Manual DI wiring
|   |   |-- models/
|   |   |   |-- Pet.java                          # Pet POJO (Lombok @Builder)
|   |   |   |-- Category.java                    # Category POJO
|   |   |   |-- Tag.java                          # Tag POJO
|   |   |   |-- ApiResponse.java                  # API error response POJO
|   |   |-- enums/
|   |   |   |-- PetStatus.java                    # available, pending, sold
|   |   |-- constants/
|   |   |   |-- EndpointConstants.java            # API endpoint paths
|   |   |   |-- HttpStatusConstants.java          # HTTP status codes
|   |   |   |-- ApiConstants.java                 # Headers, params, content types
|   |   |-- utils/
|   |       |-- LogUtils.java                     # Log4j2 wrapper
|   |-- main/resources/
|   |   |-- log4j2.properties                     # Logging configuration
|   |-- test/java/com/petstore/
|   |   |-- base/
|   |   |   |-- BaseApiTest.java                  # Test base class with TestContext
|   |   |-- tests/
|   |   |   |-- CreatePetTest.java                # POST /pet (10 positive, 10 negative)
|   |   |   |-- GetPetByIdTest.java               # GET /pet/{id} (5 positive, 6 negative)
|   |   |   |-- FindPetByStatusTest.java          # GET /pet/findByStatus (6 positive, 6 negative)
|   |   |   |-- UpdatePetTest.java                # PUT /pet (7 positive, 7 negative)
|   |   |   |-- UpdatePetFormTest.java            # POST /pet/{id} form (4 positive, 3 negative)
|   |   |   |-- DeletePetTest.java                # DELETE /pet/{id} (4 positive, 7 negative)
|   |   |   |-- PetCrudLifecycleTest.java         # E2E ordered: Create>Read>Update>Delete
|   |   |-- dataproviders/
|   |   |   |-- PetDataProvider.java              # TestNG @DataProvider methods
|   |   |-- listeners/
|   |       |-- TestListener.java                 # Test lifecycle logging
|   |       |-- RetryAnalyzer.java                # Configurable test retry
|   |-- test/resources/
|       |-- config/
|       |   |-- config.properties                 # Default configuration
|       |-- schemas/
|       |   |-- pet-schema.json                   # Single pet JSON schema
|       |   |-- pet-array-schema.json             # Pet array JSON schema
|       |   |-- api-response-schema.json          # Error response JSON schema
|       |-- suites/
|       |   |-- smoke-suite.xml                   # Quick validation (~18 tests)
|       |   |-- regression-suite.xml              # Full coverage (~94 tests)
|       |   |-- crud-lifecycle-suite.xml          # E2E lifecycle only
|       |-- allure.properties
```

---

## API Coverage

| Endpoint | Method | Positive | Negative | Total |
|---|---|---|---|---|
| `/pet` | POST | 10 | 10 | 20 |
| `/pet/{petId}` | GET | 5 | 6 | 11 |
| `/pet/findByStatus` | GET | 6 | 6 | 12 |
| `/pet` | PUT | 7 | 7 | 14 |
| `/pet/{petId}` | POST (form) | 4 | 3 | 7 |
| `/pet/{petId}` | DELETE | 4 | 7 | 11 |
| CRUD Lifecycle | E2E | 10 | - | 10 |
| **Total** | | **46** | **39** | **85+** |

---

## Prerequisites

- **Java 21** or higher
- **Maven 3.6+**
- **Allure CLI** (optional, for viewing reports locally)

### Install Allure CLI

```bash
# macOS
brew install allure

# Windows (Scoop)
scoop install allure

# Linux
sudo apt-add-repository ppa:qameta/allure
sudo apt-get update
sudo apt-get install allure
```

---

## How to Run Tests

### Run Smoke Suite (quick validation)

```bash
cd petstore-api-tests
mvn clean test -Dsuite.xml=src/test/resources/suites/smoke-suite.xml
```

### Run Full Regression Suite

```bash
mvn clean test -Dsuite.xml=src/test/resources/suites/regression-suite.xml
```

### Run CRUD Lifecycle Only

```bash
mvn clean test -Dsuite.xml=src/test/resources/suites/crud-lifecycle-suite.xml
```

### Run with Environment Override

```bash
# Use staging configuration (loads config-staging.properties)
mvn clean test -Denv=staging -Dsuite.xml=src/test/resources/suites/regression-suite.xml

# Override specific properties
mvn clean test -DBASE_URL=https://custom-petstore.example.com/v2
```

### Run a Single Test Class

```bash
mvn clean test -Dtest=CreatePetTest
```

---

## How to View Allure Reports

### Option 1: Allure CLI (recommended)

```bash
# Generate and open report in browser
mvn clean test -Dsuite.xml=src/test/resources/suites/regression-suite.xml
allure serve target/allure-results
```

### Option 2: Maven Allure Plugin

```bash
# Generate report
mvn allure:report

# Serve report (opens browser automatically)
mvn allure:serve
```

### What You'll See in Allure

Each test case includes:

- **Test metadata**: Epic, Feature, Story, Severity, Description
- **Execution steps**: `@Step` annotated method calls (e.g., "Create a new pet", "Delete pet by ID: 123")
- **Test data attachment**: JSON representation of the Pet object used in the test
- **Request attachment**: `Request [POST]` / `Request [GET]` / etc. with method, URI, headers, body
- **Response attachment**: `Response [200]` / `Response [404]` with full response body
- **Error responses**: 4xx/5xx responses are captured the same as successful ones

---

## Configuration

Default configuration is in `src/test/resources/config/config.properties`:

```properties
BASE_URL=https://petstore.swagger.io/v2
API_KEY=special-key
CONNECT_TIMEOUT=10000
READ_TIMEOUT=30000
LOG_REQUEST=true
LOG_RESPONSE=true
RETRY_COUNT=1
ENVIRONMENT=dev
MAX_RESPONSE_TIME_MS=5000
```

### Environment-Specific Config

Create `config-{env}.properties` files and run with `-Denv={env}`:

```
src/test/resources/config/
  config.properties           # default
  config-staging.properties   # -Denv=staging
  config-prod.properties      # -Denv=prod
```

---

## Design Principles

### SOLID Compliance

| Principle | Implementation |
|---|---|
| **Single Responsibility** | Each class has one job: `SafeResponseFilter` handles error recovery, `AllureRequestReporter` handles reporting, `ErrorResponseExtractor` handles reflection |
| **Open/Closed** | New API entities (Store, User) are added by creating new `XxxApi` interface + `XxxClient` without modifying existing code |
| **Liskov Substitution** | `PetApi` interface allows swapping `PetClient` with a mock implementation |
| **Interface Segregation** | Separate interfaces: `ApiConfig`, `HttpClient`, `PetApi`, `RequestReporter`, `PetDataFactory` |
| **Dependency Inversion** | All layers depend on interfaces, not concrete classes. `TestContext` wires implementations |

### Key Architectural Decisions

**REST Assured 4xx/5xx Handling**: REST Assured throws `HttpResponseException` for non-2xx responses before `.then().extract().response()` can execute ([GitHub #1534](https://github.com/rest-assured/rest-assured/issues/1534)). This is solved by `SafeResponseFilter` which catches the exception in the filter pipeline and uses `ErrorResponseExtractor` to build a proper `Response` object.

**No DI Framework**: Manual constructor injection via `TestContext` keeps the framework lightweight. The dependency graph is small (5 objects) and fully explicit.

**Allure over AllureRestAssured**: The default `AllureRestAssured` filter cannot capture error responses. `SafeResponseFilter` + `AllureRequestReporter` ensures ALL request/response data is attached to reports.

---

## Extending the Framework

### Adding a New API Entity (e.g., Store)

1. Create `StoreApi` interface in `client/`
2. Create `StoreClient` implementing `StoreApi` in `client/`
3. Create `StoreDataFactory` interface + `FakerStoreDataFactory` in `data/`
4. Add `storeApi()` and `storeDataFactory()` to `TestContext`
5. Create test classes in `tests/`

### Adding a New Test

```java
@Epic("Pet Store API")
@Feature("Create Pet")
public class MyNewTest extends BaseApiTest {

    @Test(groups = {"positive"})
    @Severity(SeverityLevel.NORMAL)
    @Story("My new scenario")
    @Description("Verify that ...")
    public void myNewTest() {
        // 1. Prepare data
        Pet pet = dataFactory().randomPet();

        // 2. Execute API call
        Response response = petApi().createPet(pet);

        // 3. Assert response
        ResponseAssert.assertThat(response)
                .hasStatusCode(200)
                .hasContentType("application/json");

        PetResponseAssert.assertThat(response)
                .matchesPet(pet)
                .hasStatus("available");
    }
}
```
