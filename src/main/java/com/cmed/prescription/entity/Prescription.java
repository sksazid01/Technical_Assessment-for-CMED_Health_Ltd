package com.cmed.prescription.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Entity
@Table(name = "prescriptions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Prescription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Prescription date is required")
    @Column(nullable = false)
    private LocalDate prescriptionDate;
    
    @NotBlank(message = "Patient name is required")
    @Size(min = 2, max = 100, message = "Patient name must be between 2 and 100 characters")
    @Column(nullable = false)
    private String patientName;
    
    @NotNull(message = "Patient age is required")
    @Min(value = 0, message = "Age must be at least 0")
    @Max(value = 150, message = "Age must not exceed 150")
    @Column(nullable = false)
    private Integer patientAge;
    
    @NotBlank(message = "Patient gender is required")
    @Pattern(regexp = "(?i)male|female|other", message = "Gender must be Male, Female, or Other")
    @Column(nullable = false)
    private String patientGender;
    
    @Column(columnDefinition = "TEXT")
    private String diagnosis;
    
    @Column(columnDefinition = "TEXT")
    private String medicines;
    
    private LocalDate nextVisitDate;
    
    @Column(nullable = false)
    private LocalDate createdAt = LocalDate.now();

    // Bean Validation cross-field checks
    // Ensures prescription date is not in the future
    @AssertTrue(message = "Prescription date cannot be in the future")
    public boolean isPrescriptionDateNotInFuture() {
        return prescriptionDate == null || !prescriptionDate.isAfter(LocalDate.now());
    }

    // Ensures next visit date (if provided) is not before prescription date
    @AssertTrue(message = "Next visit date cannot be before prescription date")
    public boolean isNextVisitDateAfterOrEqualToPrescriptionDate() {
        if (nextVisitDate == null || prescriptionDate == null) {
            return true;
        }
        return !nextVisitDate.isBefore(prescriptionDate);
    }
}
