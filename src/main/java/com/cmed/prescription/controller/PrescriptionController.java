package com.cmed.prescription.controller;

import com.cmed.prescription.entity.Prescription;
import com.cmed.prescription.service.PrescriptionService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Controller
@RequestMapping("/prescriptions")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @GetMapping
    public String listPrescriptions(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            Model model) {

        List<Prescription> prescriptions;

        if (startDate != null && endDate != null && !startDate.isEmpty() && !endDate.isEmpty()) {
            try {
                LocalDate start = LocalDate.parse(startDate);
                LocalDate end = LocalDate.parse(endDate);
                if (end.isBefore(start)) {
                    model.addAttribute("errorMessage", "End date cannot be before start date.");
                } else {
                    prescriptions = prescriptionService.getPrescriptionsByDateRange(start, end);
                    model.addAttribute("prescriptions", prescriptions);
                }
                model.addAttribute("startDate", startDate);
                model.addAttribute("endDate", endDate);
            } catch (Exception ex) {
                model.addAttribute("errorMessage", "Invalid date format. Please use YYYY-MM-DD.");
                // fall back to current month
                YearMonth currentMonth = YearMonth.now();
                LocalDate start = currentMonth.atDay(1);
                LocalDate end = currentMonth.atEndOfMonth();
                prescriptions = prescriptionService.getPrescriptionsByDateRange(start, end);
                model.addAttribute("prescriptions", prescriptions);
                model.addAttribute("startDate", start.toString());
                model.addAttribute("endDate", end.toString());
            }
        } else {
            // Default to current month
            YearMonth currentMonth = YearMonth.now();
            LocalDate start = currentMonth.atDay(1);
            LocalDate end = currentMonth.atEndOfMonth();
            prescriptions = prescriptionService.getPrescriptionsByDateRange(start, end);
            model.addAttribute("prescriptions", prescriptions);
            model.addAttribute("startDate", start.toString());
            model.addAttribute("endDate", end.toString());
        }

        return "prescription-list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("prescription", new Prescription());
        model.addAttribute("isEdit", false);
        return "prescription-form";
    }

    @PostMapping("/save")
    public String savePrescription(
            @Valid @ModelAttribute("prescription") Prescription prescription,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {
        
        if (result.hasErrors()) {
            model.addAttribute("isEdit", prescription.getId() != null);
            return "prescription-form";
        }

        prescriptionService.savePrescription(prescription);
        redirectAttributes.addFlashAttribute("successMessage", 
            prescription.getId() != null ? "Prescription updated successfully!" : "Prescription created successfully!");
        return "redirect:/prescriptions";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return prescriptionService.getPrescriptionById(id)
                .map(prescription -> {
                    model.addAttribute("prescription", prescription);
                    model.addAttribute("isEdit", true);
                    return "prescription-form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Prescription not found!");
                    return "redirect:/prescriptions";
                });
    }

    @PostMapping("/delete/{id}")
    public String deletePrescription(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        prescriptionService.deletePrescription(id);
        redirectAttributes.addFlashAttribute("successMessage", "Prescription deleted successfully!");
        return "redirect:/prescriptions";
    }

    @GetMapping("/report")
    public String showReport(Model model) {
        List<Object[]> reportData = prescriptionService.getDayWisePrescriptionCount();
        model.addAttribute("reportData", reportData);
        return "report";
    }

    @GetMapping("/drug-interaction")
    public String showDrugInteraction() {
        return "drug-interaction";
    }
}
