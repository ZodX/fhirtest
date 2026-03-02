package com.anmolnar.fhirtest.controller;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.rest.annotation.*;
import ca.uhn.fhir.rest.server.IResourceProvider;
import ca.uhn.fhir.rest.server.exceptions.ResourceNotFoundException;
import ca.uhn.fhir.rest.api.MethodOutcome;
import com.anmolnar.fhirtest.entity.Organization;
import com.anmolnar.fhirtest.service.OrganizationService;
import org.hl7.fhir.r4.model.*;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class OrganizationProvider implements IResourceProvider {

    private static final Logger logger = LoggerFactory.getLogger(OrganizationProvider.class);

    private final OrganizationService organizationService;
    private final FhirContext fhirContext;

    public OrganizationProvider(OrganizationService organizationService, FhirContext fhirContext) {
        this.organizationService = organizationService;
        this.fhirContext = fhirContext;
    }

    @Override
    public Class<? extends IBaseResource> getResourceType() {
        return org.hl7.fhir.r4.model.Organization.class;
    }

    @Read()
    public org.hl7.fhir.r4.model.Organization read(@IdParam IdType id) {
        logger.info("GET /fhir/r4/Organization/{} - Read Organization", id.getIdPart());
        Long orgId = id.getIdPartAsLong();
        Optional<org.hl7.fhir.r4.model.Organization> organization = organizationService.getFhirOrganizationById(orgId);

        if (organization.isEmpty()) {
            logger.warn("Organization not found with ID: {}", orgId);
            throw new ResourceNotFoundException(id);
        }

        logger.info("Organization retrieved: ID={}, Name={}", orgId, organization.get().getName());
        return organization.get();
    }

    @Search()
    public List<org.hl7.fhir.r4.model.Organization> searchOrganizations() {
        logger.info("GET /fhir/r4/Organization - List All Organizations");
        List<org.hl7.fhir.r4.model.Organization> organizations = organizationService.getAllOrganizations();
        logger.info("Retrieved {} organizations", organizations.size());
        return organizations;
    }

    @Create()
    public MethodOutcome createOrganization(@ResourceParam org.hl7.fhir.r4.model.Organization fhirOrganization) {
        logger.info("POST /fhir/r4/Organization - Create New Organization: {}", fhirOrganization.getName());
        return organizationService.createOrganization(fhirOrganization);
    }

    @Update()
    public MethodOutcome updateOrganization(@IdParam IdType id, @ResourceParam org.hl7.fhir.r4.model.Organization fhirOrganization) {
        logger.info("PUT /fhir/r4/Organization/{} - Update Organization: {}", id.getIdPart(), fhirOrganization.getName());
        Long orgId = id.getIdPartAsLong();

        if (!organizationService.getOrganizationById(orgId).isPresent()) {
            logger.warn("Organization not found for update with ID: {}", orgId);
            throw new ResourceNotFoundException(id);
        }

        return organizationService.updateOrganization(orgId, fhirOrganization);
    }

    @Delete()
    public MethodOutcome deleteOrganization(@IdParam IdType id) {
        logger.info("DELETE /fhir/r4/Organization/{} - Delete Organization", id.getIdPart());
        return organizationService.deleteOrganization(id);
    }
}




