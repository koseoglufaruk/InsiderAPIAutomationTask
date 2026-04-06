package com.petstore.http;

import com.petstore.reporting.RequestReporter;
import com.petstore.utils.LogUtils;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

/**
 * REST Assured filter that ensures ALL HTTP responses (including 4xx/5xx)
 * are returned as proper {@link Response} objects and reported to Allure.
 * <p>
 * Replaces the default {@code AllureRestAssured} filter which cannot capture
 * error responses due to REST Assured's {@code HttpResponseException} behavior.
 * <p>
 * Flow:
 * <ol>
 *   <li>Report request to Allure</li>
 *   <li>Execute HTTP call via filter chain</li>
 *   <li>On success: report response to Allure, return response</li>
 *   <li>On error: extract response from exception, report to Allure, return response</li>
 * </ol>
 */
public class SafeResponseFilter implements Filter {

    private final RequestReporter reporter;
    private final ErrorResponseExtractor extractor;

    public SafeResponseFilter(RequestReporter reporter, ErrorResponseExtractor extractor) {
        this.reporter = reporter;
        this.extractor = extractor;
    }

    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {

        reporter.reportRequest(requestSpec);

        try {
            Response response = ctx.next(requestSpec, responseSpec);
            reporter.reportResponse(response);
            return response;
        } catch (Exception e) {
            if (extractor.canHandle(e)) {
                LogUtils.info("Non-2xx response intercepted for {} {} - extracting from exception",
                        requestSpec.getMethod(), requestSpec.getURI());
                Response errorResponse = extractor.extract(e);
                reporter.reportResponse(errorResponse);
                return errorResponse;
            }

            reporter.reportError(requestSpec.getMethod(), requestSpec.getURI(), e);
            throw new RuntimeException("Unexpected HTTP error: " + e.getMessage(), e);
        }
    }
}
