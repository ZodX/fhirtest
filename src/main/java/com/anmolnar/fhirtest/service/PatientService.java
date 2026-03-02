package com.anmolnar.fhirtest.service;

import ca.uhn.fhir.rest.api.MethodOutcome;
import com.anmolnar.fhirtest.entity.Organization;
import com.anmolnar.fhirtest.entity.Patient;
import com.anmolnar.fhirtest.repository.PatientRepository;
import org.hl7.fhir.r4.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PatientService {

    private static final Logger logger = LoggerFactory.getLogger(PatientService.class);

    private final PatientRepository patientRepository;
    private final OrganizationService organizationService;

    public PatientService(PatientRepository patientRepository, OrganizationService organizationService) {
        this.patientRepository = patientRepository;
        this.organizationService = organizationService;
    }

    public MethodOutcome createPatient(org.hl7.fhir.r4.model.Patient patient) {
        Patient saved = patientRepository.save(convertFhirToPatient(patient));

        logger.info("Created new patient with ID: {}", saved.getId());

        MethodOutcome outcome = new MethodOutcome();
        outcome.setId(new IdType("Patient", saved.getId()));
        outcome.setCreated(true);
        outcome.setResource(convertPatientToFhir(saved));
        outcome.setOperationOutcome(createOperationOutcome("Patient successfully created with ID: " + saved.getId()));
        return outcome;
    }

    public Optional<org.hl7.fhir.r4.model.Patient> getPatientById(Long id) {
        return patientRepository.findById(id).map(this::convertPatientToFhir);
    }

    public List<org.hl7.fhir.r4.model.Patient> getAllPatients() {
        return patientRepository.findAll().stream().map(this::convertPatientToFhir).toList();
    }

    public List<org.hl7.fhir.r4.model.Patient> searchPatientsByFamilyName(String familyName) {
        return patientRepository.findByNameContainingIgnoreCase(familyName).stream().map(this::convertPatientToFhir).toList();
    }

    public MethodOutcome updatePatient(Long patientId, org.hl7.fhir.r4.model.Patient fhirPatient) {
        Patient patient = convertFhirToPatient(fhirPatient);

        Patient updated = patientRepository.findById(patientId).map(existing -> {
            if (patient.getName() != null) {
                existing.setName(patient.getName());
            }
            if (patient.getGender() != null) {
                existing.setGender(patient.getGender());
            }
            if (patient.getBirthDate() != null) {
                existing.setBirthDate(patient.getBirthDate());
            }
            if (patient.getAddress() != null) {
                existing.setAddress(patient.getAddress());
            }
            if (patient.getTelephoneNumber() != null) {
                existing.setTelephoneNumber(patient.getTelephoneNumber());
            }
            if (patient.getManagingOrganization() != null) {
                existing.setManagingOrganization(patient.getManagingOrganization());
            }
            return patientRepository.save(existing);
        }).orElseThrow(() -> new RuntimeException("Patient not found with id: " + patientId));

        logger.info("Patient updated successfully: ID={}, Name={}", patientId, updated.getName());

        MethodOutcome outcome = new MethodOutcome();
        outcome.setId(new IdType("Patient", updated.getId()));
        outcome.setResource(convertPatientToFhir(updated));
        outcome.setOperationOutcome(createOperationOutcome("Patient with ID " + patientId + " successfully updated."));

        return outcome;
    }

    public void deletePatient(Long id) {
        patientRepository.deleteById(id);
    }

    private org.hl7.fhir.r4.model.Patient convertPatientToFhir(Patient patient) {
        org.hl7.fhir.r4.model.Patient fhirPatient = new org.hl7.fhir.r4.model.Patient();
        fhirPatient.setId(String.valueOf(patient.getId()));

        if (patient.getName() != null) {
            HumanName humanName = new HumanName();
            humanName.setText(patient.getName());
            fhirPatient.addName(humanName);
        }

        if (patient.getGender() != null) {
            fhirPatient.setGender(Enumerations.AdministrativeGender.fromCode(patient.getGender().toLowerCase()));
        }

        if (patient.getBirthDate() != null) {
            fhirPatient.setBirthDate(java.sql.Date.valueOf(patient.getBirthDate()));
        }

        if (patient.getAddress() != null) {
            Address address = new Address();
            address.setText(patient.getAddress());
            fhirPatient.addAddress(address);
        }

        if (patient.getTelephoneNumber() != null) {
            ContactPoint telecom = new ContactPoint();
            telecom.setSystem(ContactPoint.ContactPointSystem.PHONE);
            telecom.setValue(patient.getTelephoneNumber());
            fhirPatient.addTelecom(telecom);
        }

        if (patient.getManagingOrganization() != null) {
            Reference orgRef = new Reference();
            orgRef.setReference("Organization/" + patient.getManagingOrganization().getId());
            orgRef.setDisplay(patient.getManagingOrganization().getName());
            fhirPatient.setManagingOrganization(orgRef);
        }

        return fhirPatient;
    }

    private Patient convertFhirToPatient(org.hl7.fhir.r4.model.Patient fhirPatient) {
        Patient patient = new Patient();

        if (!fhirPatient.getName().isEmpty()) {
            patient.setName(fhirPatient.getName().get(0).getText());
        }

        if (fhirPatient.getGender() != null) {
            patient.setGender(fhirPatient.getGender().toCode());
        }

        if (fhirPatient.hasBirthDateElement()) {
            patient.setBirthDate(fhirPatient.getBirthDateElement().getValue()
                    .toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate());
        }

        if (!fhirPatient.getAddress().isEmpty()) {
            patient.setAddress(fhirPatient.getAddress().get(0).getText());
        }

        if (!fhirPatient.getTelecom().isEmpty()) {
            patient.setTelephoneNumber(fhirPatient.getTelecom().get(0).getValue());
        }

        if (fhirPatient.hasManagingOrganization()) {
            String orgRef = fhirPatient.getManagingOrganization().getReference();
            if (orgRef != null && orgRef.contains("/")) {
                try {
                    Long orgId = Long.parseLong(orgRef.split("/")[1]);
                    Optional<Organization> org = organizationService.getOrganizationById(orgId);
                    org.ifPresent(patient::setManagingOrganization);
                } catch (Exception e) {
                    // Ignore invalid organization reference
                    logger.error("Failed to parse managing organization reference: {}", orgRef, e);
                }
            }
        }

        return patient;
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

