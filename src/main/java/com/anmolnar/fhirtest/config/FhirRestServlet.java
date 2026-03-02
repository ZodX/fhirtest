package com.anmolnar.fhirtest.config;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.rest.server.RestfulServer;
import com.anmolnar.fhirtest.controller.OrganizationProvider;
import com.anmolnar.fhirtest.controller.PatientProvider;
import com.anmolnar.fhirtest.exception.FhirExceptionInterceptor;
import jakarta.servlet.ServletException;
import org.springframework.stereotype.Component;

@Component
public class FhirRestServlet extends RestfulServer {

    private final FhirContext fhirContext;
    private final PatientProvider patientProvider;
    private final OrganizationProvider organizationProvider;
    private final FhirExceptionInterceptor fhirExceptionInterceptor;

    public FhirRestServlet(FhirContext fhirContext,
                          PatientProvider patientProvider,
                          OrganizationProvider organizationProvider,
                          FhirExceptionInterceptor fhirExceptionInterceptor) {
        this.fhirContext = fhirContext;
        this.patientProvider = patientProvider;
        this.organizationProvider = organizationProvider;
        this.fhirExceptionInterceptor = fhirExceptionInterceptor;
    }

    @Override
    protected void initialize() throws ServletException {
        setFhirContext(fhirContext);
        registerProvider(patientProvider);
        registerProvider(organizationProvider);
        registerInterceptor(fhirExceptionInterceptor);
        setDefaultResponseEncoding(ca.uhn.fhir.rest.api.EncodingEnum.JSON);
    }
}

