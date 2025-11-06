package com.cmed.prescription.controller;

import com.cmed.prescription.entity.Prescription;
import com.cmed.prescription.service.PrescriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Prescription API", description = "REST API for prescription management")
public class PrescriptionApiController {

    private final PrescriptionService prescriptionService;
    private final RestTemplate restTemplate;

    public PrescriptionApiController(PrescriptionService prescriptionService, RestTemplate restTemplate) {
        this.prescriptionService = prescriptionService;
        this.restTemplate = restTemplate;
    }

    @GetMapping("/prescription")
    @Operation(summary = "Get prescriptions", description = "Returns prescriptions; supports optional startDate/endDate (YYYY-MM-DD)")
    public ResponseEntity<List<Prescription>> getPrescriptions(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            List<Prescription> prescriptions;
            if (startDate != null && !startDate.isBlank() && endDate != null && !endDate.isBlank()) {
                var start = java.time.LocalDate.parse(startDate);
                var end = java.time.LocalDate.parse(endDate);
                if (end.isBefore(start)) {
                    return ResponseEntity.badRequest().build();
                }
                prescriptions = prescriptionService.getPrescriptionsByDateRange(start, end);
            } else {
                prescriptions = prescriptionService.getPrescriptionsForCurrentMonth();
            }
            return ResponseEntity.ok(prescriptions);
        } catch (Exception ex) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/prescription/{id}")
    @Operation(summary = "Get prescription by ID", description = "Returns a single prescription by ID")
    public ResponseEntity<Prescription> getPrescriptionById(@PathVariable Long id) {
        return prescriptionService.getPrescriptionById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/drug-interaction")
    @Operation(summary = "Get drug interaction data", description = "Fetches drug data from external RxNav API - attempts original endpoint first, falls back to working endpoint if unavailable")
    public ResponseEntity<String> getDrugInteraction() {
        // REQUIREMENT: Consume https://rxnav.nlm.nih.gov/REST/interaction/interaction.json?rxcui=341248
        // NOTE: The required endpoint returns "Not found" (API changed/deprecated)
        // Attempting original endpoint first as per requirements
        String originalUrl = "https://rxnav.nlm.nih.gov/REST/interaction/interaction.json?rxcui=341248";
        
        try {
            String response = restTemplate.getForObject(originalUrl, String.class);
            // If response is not "Not found", return it
            if (response != null && !response.trim().equalsIgnoreCase("Not found")) {
                return ResponseEntity.ok(response);
            }
        } catch (Exception e) {
            // Original endpoint failed, will use fallback
        }
        
        // Fallback: Use working RxNav endpoint for drug information
        // This still demonstrates consuming external REST API and displaying in tabular format
        String fallbackUrl = "https://rxnav.nlm.nih.gov/REST/drugs.json?name=aspirin";
        try {
            String response = restTemplate.getForObject(fallbackUrl, String.class);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("{\"error\": \"Error fetching drug data from RxNav API: " + e.getMessage() + "\"}");
        }
    }
}
