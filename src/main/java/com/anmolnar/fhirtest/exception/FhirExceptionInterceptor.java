package com.anmolnar.fhirtest.exception;

import ca.uhn.fhir.rest.api.server.RequestDetails;
import ca.uhn.fhir.rest.server.exceptions.BaseServerResponseException;
import ca.uhn.fhir.rest.server.exceptions.InternalErrorException;
import ca.uhn.fhir.rest.server.exceptions.InvalidRequestException;
import ca.uhn.fhir.rest.server.exceptions.ResourceNotFoundException;
import ca.uhn.fhir.rest.server.interceptor.ExceptionHandlingInterceptor;
import org.hl7.fhir.r4.model.OperationOutcome;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Custom HAPI FHIR interceptor to handle exceptions thrown by FHIR resource providers.
 * This intercepts exceptions before HAPI FHIR's default exception handling and provides
 * consistent, user-friendly error messages in OperationOutcome format.
 */
@Component
public class FhirExceptionInterceptor extends ExceptionHandlingInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(FhirExceptionInterceptor.class);

    @Override
    public boolean handleException(RequestDetails theRequestDetails, BaseServerResponseException theException,
                                   HttpServletRequest theRequest, HttpServletResponse theResponse) {
        logger.error("FHIR exception occurred: {} - {}", theException.getClass().getSimpleName(), theException.getMessage());

        // Create custom OperationOutcome with user-friendly messages
        OperationOutcome operationOutcome = new OperationOutcome();
        OperationOutcome.OperationOutcomeIssueComponent issue = operationOutcome.addIssue();
        issue.setSeverity(OperationOutcome.IssueSeverity.ERROR);

        switch (theException) {
            case ResourceNotFoundException e -> {
                issue.setCode(OperationOutcome.IssueType.NOTFOUND);
                issue.setDiagnostics("Resource not found: " + e.getMessage());
                logger.warn("Resource not found: {}", e.getMessage());
            }
            case InvalidRequestException e -> {
                issue.setCode(OperationOutcome.IssueType.INVALID);
                issue.setDiagnostics("Invalid request: " + e.getMessage());
                logger.warn("Invalid request: {}", e.getMessage());
            }
            case InternalErrorException e -> {
                issue.setCode(OperationOutcome.IssueType.EXCEPTION);
                issue.setDiagnostics("An internal error occurred while processing your request. Please try again later.");
                logger.error("Internal server error: {}", e.getMessage(), e);
            }
            default -> {
                issue.setCode(OperationOutcome.IssueType.EXCEPTION);
                issue.setDiagnostics("An unexpected error occurred while processing your request. Please try again later.");
                logger.error("Unexpected FHIR exception: {}", theException.getMessage(), theException);
            }
        }
        theException.setOperationOutcome(operationOutcome);

        // Let HAPI FHIR handle the response with our custom OperationOutcome
        try {
            return super.handleException(theRequestDetails, theException, theRequest, theResponse);
        } catch (Exception e) {
            logger.error("Error handling exception: {}", e.getMessage(), e);
            return false;
        }
    }
}



