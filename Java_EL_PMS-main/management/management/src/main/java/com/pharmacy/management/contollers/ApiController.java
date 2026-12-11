package com.pharmacy.management.contollers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.pharmacy.management.DTO.AlertResponse;
import com.pharmacy.management.DTO.ReportSummary;
import com.pharmacy.management.DTO.SaleRequest;
import com.pharmacy.management.DTO.SupplierPerformance;
import com.pharmacy.management.models.AuditLog;
import com.pharmacy.management.models.Prescription;
import com.pharmacy.management.models.Sale;
import com.pharmacy.management.models.Stock;
import com.pharmacy.management.repository.StockRepository;
import com.pharmacy.management.services.AuditService;
import com.pharmacy.management.services.PharmacyService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final StockRepository stocks;
    private final PharmacyService pharmacy;
    private final AuditService auditService;

    public ApiController(StockRepository stocks, PharmacyService pharmacy, AuditService auditService) {
        this.stocks = stocks;
        this.pharmacy = pharmacy;
        this.auditService = auditService;
    }

    @GetMapping("/stocks")
    public List<Stock> stocks() {
        return stocks.findAll();
    }

    @GetMapping("/stocks/barcode/{barcode}")
    public Stock byBarcode(@PathVariable String barcode) {
        return stocks.findByBarcode(barcode)
            .orElseThrow(() -> new IllegalArgumentException("Barcode not found"));
    }

    @PostMapping("/sales")
    @ResponseStatus(HttpStatus.CREATED)
    public Sale createSale(@Valid @RequestBody SaleRequest request) {
        return pharmacy.createSale(request);
    }

    @GetMapping("/sales")
    public List<Sale> sales() {
        return pharmacy.recentSales();
    }

    @GetMapping("/alerts")
    public List<AlertResponse> alerts() {
        return pharmacy.alerts();
    }

    @GetMapping("/prescriptions")
    public List<Prescription> prescriptions() {
        return pharmacy.prescriptions();
    }

    @PostMapping("/prescriptions")
    @ResponseStatus(HttpStatus.CREATED)
    public Prescription createPrescription(@RequestBody Prescription prescription) {
        return pharmacy.createPrescription(prescription);
    }

    @PatchMapping("/prescriptions/{id}")
    public Prescription updatePrescription(@PathVariable Long id, @RequestParam String status) {
        return pharmacy.updatePrescriptionStatus(id, status);
    }

    @GetMapping("/reports/summary")
    public ReportSummary reportSummary() {
        return pharmacy.reportSummary();
    }

    @GetMapping("/suppliers/performance")
    public List<SupplierPerformance> supplierPerformance() {
        return pharmacy.supplierPerformance();
    }

    @GetMapping("/audit")
    public List<AuditLog> auditLogs() {
        return auditService.recent();
    }
}
