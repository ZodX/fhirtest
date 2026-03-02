package com.anmolnar.fhirtest.service;

import ca.uhn.fhir.rest.api.MethodOutcome;
import ca.uhn.fhir.rest.server.exceptions.ResourceNotFoundException;
import com.anmolnar.fhirtest.entity.Organization;
import com.anmolnar.fhirtest.repository.OrganizationRepository;
import org.hl7.fhir.r4.model.Address;
import org.hl7.fhir.r4.model.ContactPoint;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.OperationOutcome;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class OrganizationService {

    private static final Logger logger = LoggerFactory.getLogger(OrganizationService.class);

    private final OrganizationRepository organizationRepository;

    public OrganizationService(OrganizationRepository organizationRepository) {
        this.organizationRepository = organizationRepository;
    }

    public MethodOutcome createOrganization(org.hl7.fhir.r4.model.Organization organization) {
        Organization savedOrganization = organizationRepository.save(convertFhirToOrganization(organization));

        logger.info("Organization created successfully: ID={}, Name={}", savedOrganization.getId(), savedOrganization.getName());

        MethodOutcome outcome = new MethodOutcome();
        outcome.setId(new IdType("Organization", savedOrganization.getId()));
        outcome.setCreated(true);
        outcome.setResource(convertOrganizationToFhir(savedOrganization));
        outcome.setOperationOutcome(createOperationOutcome("Organization successfully created with ID: " + savedOrganization.getId()));

        return outcome;
    }

    public Optional<Organization> getOrganizationById(Long id) {
        return organizationRepository.findById(id);
    }

    public Optional<org.hl7.fhir.r4.model.Organization> getFhirOrganizationById(Long id) {
        return organizationRepository.findById(id).map(this::convertOrganizationToFhir);
    }

    public List<org.hl7.fhir.r4.model.Organization> getAllOrganizations() {
        return organizationRepository.findAll().stream().map(this::convertOrganizationToFhir).toList();
    }

    public MethodOutcome updateOrganization(Long id, org.hl7.fhir.r4.model.Organization fhirOrganization) {
        Organization organization = convertFhirToOrganization(fhirOrganization);
        Organization savedOrganization = organizationRepository.findById(id).map(existing -> {
            if (organization.getName() != null) {
                existing.setName(organization.getName());
            }
            if (organization.getAddress() != null) {
                existing.setAddress(organization.getAddress());
            }
            if (organization.getTelephoneNumber() != null) {
                existing.setTelephoneNumber(organization.getTelephoneNumber());
            }
            return organizationRepository.save(existing);
        }).orElseThrow(() -> new RuntimeException("Organization not found with id: " + id));

        logger.info("Organization updated successfully: ID={}, Name={}", id, savedOrganization.getName());

        MethodOutcome outcome = new MethodOutcome();
        outcome.setId(new IdType("Organization", savedOrganization.getId()));
        outcome.setResource(convertOrganizationToFhir(savedOrganization));
        outcome.setOperationOutcome(createOperationOutcome("Organization with ID " + id + " successfully updated."));

        return outcome;
    }

    public MethodOutcome deleteOrganization(IdType id) {
        Long orgId = id.getIdPartAsLong();
        if (getOrganizationById(orgId).isEmpty()) {
            logger.warn("Organization not found for deletion with ID: {}", orgId);
            throw new ResourceNotFoundException(id);
        }

        logger.info("Organization deleted successfully: ID={}", orgId);

        MethodOutcome outcome = new MethodOutcome();
        outcome.setId(id);
        outcome.setOperationOutcome(createOperationOutcome("Organization with ID " + id + " has been successfully deleted."));

        organizationRepository.deleteById(orgId);

        return outcome;
    }

    private org.hl7.fhir.r4.model.Organization convertOrganizationToFhir(Organization organization) {
        org.hl7.fhir.r4.model.Organization fhirOrg = new org.hl7.fhir.r4.model.Organization();
        fhirOrg.setId(String.valueOf(organization.getId()));

        if (organization.getName() != null) {
            fhirOrg.setName(organization.getName());
        }

        if (organization.getAddress() != null) {
            Address address = new Address();
            address.setText(organization.getAddress());
            fhirOrg.addAddress(address);
        }

        if (organization.getTelephoneNumber() != null) {
            ContactPoint telecom = new ContactPoint();
            telecom.setSystem(ContactPoint.ContactPointSystem.PHONE);
            telecom.setValue(organization.getTelephoneNumber());
            fhirOrg.addTelecom(telecom);
        }

        return fhirOrg;
    }

    private Organization convertFhirToOrganization(org.hl7.fhir.r4.model.Organization fhirOrg) {
        Organization organization = new Organization();

        if (fhirOrg.hasName()) {
            organization.setName(fhirOrg.getName());
        }

        if (!fhirOrg.getAddress().isEmpty()) {
            organization.setAddress(fhirOrg.getAddress().get(0).getText());
        }

        if (!fhirOrg.getTelecom().isEmpty()) {
            organization.setTelephoneNumber(fhirOrg.getTelecom().get(0).getValue());
        }

        return organization;
    }

    private OperationOutcome createOperationOutcome(String message) {
        OperationOutcome outcome = new OperationOutcome();
        OperationOutcome.OperationOutcomeIssueComponent issue = new OperationOutcome.OperationOutcomeIssueComponent();
        issue.setSeverity(OperationOutcome.IssueSeverity.INFORMATION);
        issue.setCode(OperationOutcome.IssueType.INFORMATIONAL);
        issue.setDiagnostics(message);
        outcome.addIssue(issue);
        return outcome;
    }
}

