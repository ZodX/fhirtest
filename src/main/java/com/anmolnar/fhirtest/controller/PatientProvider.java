package com.anmolnar.fhirtest.controller;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.rest.annotation.*;
import ca.uhn.fhir.rest.api.MethodOutcome;
import ca.uhn.fhir.rest.param.StringParam;
import ca.uhn.fhir.rest.server.IResourceProvider;
import ca.uhn.fhir.rest.server.exceptions.InvalidRequestException;
import ca.uhn.fhir.rest.server.exceptions.ResourceNotFoundException;
import com.anmolnar.fhirtest.service.OrganizationService;
import com.anmolnar.fhirtest.service.PatientService;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.IdType;
import org.hl7.fhir.r4.model.OperationOutcome;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class PatientProvider implements IResourceProvider {

    private static final Logger logger = LoggerFactory.getLogger(PatientProvider.class);

    private final PatientService patientService;
    private final OrganizationService organizationService;
    private final FhirContext fhirContext;

    public PatientProvider(PatientService patientService,
                          OrganizationService organizationService,
                          FhirContext fhirContext) {
        this.patientService = patientService;
        this.organizationService = organizationService;
        this.fhirContext = fhirContext;
    }

    @Override
    public Class<? extends IBaseResource> getResourceType() {
        return org.hl7.fhir.r4.model.Patient.class;
    }

    @Read()
    public org.hl7.fhir.r4.model.Patient read(@IdParam IdType id) {
        logger.info("GET /fhir/r4/Patient/{} - Read Patient", id.getIdPart());
        Long patientId = id.getIdPartAsLong();
        Optional<org.hl7.fhir.r4.model.Patient> patient = patientService.getPatientById(patientId);

        if (patient.isEmpty()) {
            logger.warn("Patient not found with ID: {}", patientId);
            throw new ResourceNotFoundException("Patient not found with ID: " + id);
        }

        return patient.get();
    }

    @Search()
    public List<org.hl7.fhir.r4.model.Patient> searchPatients() {
        logger.info("GET /fhir/r4/Patient - List All Patients");
        return patientService.getAllPatients();
    }

    @Search()
    public List<org.hl7.fhir.r4.model.Patient> searchByFamilyName(@OptionalParam(name = "family") StringParam family) {
        if (family != null && family.getValue() != null) {
            logger.info("GET /fhir/r4/Patient?family={} - Search Patients by Family Name", family.getValue());
            if (family.getValue().length() >= 3) {
                return patientService.searchPatientsByFamilyName(family.getValue());
            } else {
                logger.warn("Family name too short (minimum 3 characters): {}", family.getValue());
                throw new InvalidRequestException("Family name must be at least 3 characters long. Provided: '" + family.getValue() + "'");
            }
        } else {
            throw new InvalidRequestException("Family name parameter is required for this search. Use /fhir/r4/Patient?family={familyName}");
        }
    }

    @Create()
    public MethodOutcome createPatient(@ResourceParam org.hl7.fhir.r4.model.Patient fhirPatient) {
        logger.info("POST /fhir/r4/Patient - Create New Patient: {}", fhirPatient.getName().isEmpty() ? "Unknown" : fhirPatient.getName().get(0).getText());
        return patientService.createPatient(fhirPatient);
    }

    @Update()
    public MethodOutcome updatePatient(@IdParam IdType id, @ResourceParam org.hl7.fhir.r4.model.Patient fhirPatient) {
        logger.info("PUT /fhir/r4/Patient/{} - Update Patient: {}", id.getIdPart(), fhirPatient.getName().isEmpty() ? "Unknown" : fhirPatient.getName().get(0).getText());
        Long patientId = id.getIdPartAsLong();

        if (patientService.getPatientById(patientId).isEmpty()) {
            logger.warn("Patient not found for update with ID: {}", patientId);
            throw new ResourceNotFoundException("Patient with ID " + patientId + " not found for update.");
        }
        return patientService.updatePatient(patientId, fhirPatient);
    }

    @Delete()
    public MethodOutcome deletePatient(@IdParam IdType id) {
        logger.info("DELETE /fhir/r4/Patient/{} - Delete Patient", id.getIdPart());
        Long patientId = id.getIdPartAsLong();

        if (!patientService.getPatientById(patientId).isPresent()) {
            logger.warn("Patient not found for deletion with ID: {}", patientId);
            throw new ResourceNotFoundException(id);
        }

        patientService.deletePatient(patientId);
        logger.info("Patient deleted successfully: ID={}", patientId);

        MethodOutcome outcome = new MethodOutcome();
        outcome.setId(id);
        // Add narrative/human-readable message
        outcome.setOperationOutcome(createOperationOutcome("Patient with ID " + patientId + " has been successfully deleted."));

        return outcome;
    }

    private org.hl7.fhir.r4.model.OperationOutcome createOperationOutcome(String message) {
        org.hl7.fhir.r4.model.OperationOutcome outcome = new org.hl7.fhir.r4.model.OperationOutcome();
        org.hl7.fhir.r4.model.OperationOutcome.OperationOutcomeIssueComponent issue = new org.hl7.fhir.r4.model.OperationOutcome.OperationOutcomeIssueComponent();
        issue.setSeverity(org.hl7.fhir.r4.model.OperationOutcome.IssueSeverity.INFORMATION);
        issue.setCode(org.hl7.fhir.r4.model.OperationOutcome.IssueType.INFORMATIONAL);
        issue.setDiagnostics(message);
        outcome.addIssue(issue);
        return outcome;
    }
}


