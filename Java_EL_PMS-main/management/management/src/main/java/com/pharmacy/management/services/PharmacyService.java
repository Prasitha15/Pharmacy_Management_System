package com.pharmacy.management.services;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pharmacy.management.DTO.AlertResponse;
import com.pharmacy.management.DTO.ReportSummary;
import com.pharmacy.management.DTO.SaleRequest;
import com.pharmacy.management.DTO.SupplierPerformance;
import com.pharmacy.management.models.Prescription;
import com.pharmacy.management.models.Sale;
import com.pharmacy.management.models.Stock;
import com.pharmacy.management.models.Supplier;
import com.pharmacy.management.repository.PrescriptionRepository;
import com.pharmacy.management.repository.SaleRepository;
import com.pharmacy.management.repository.StockRepository;
import com.pharmacy.management.repository.SupplierRepository;

@Service
public class PharmacyService {
    private final StockRepository stocks;
    private final SaleRepository sales;
    private final PrescriptionRepository prescriptions;
    private final SupplierRepository suppliers;
    private final AuditService auditService;
    private final int lowStockThreshold;
    private final int expiryWarningDays;

    public PharmacyService(StockRepository stocks, SaleRepository sales,
            PrescriptionRepository prescriptions, SupplierRepository suppliers,
            AuditService auditService,
            @Value("${app.alerts.low-stock-threshold:10}") int lowStockThreshold,
            @Value("${app.alerts.expiry-warning-days:30}") int expiryWarningDays) {
        this.stocks = stocks;
        this.sales = sales;
        this.prescriptions = prescriptions;
        this.suppliers = suppliers;
        this.auditService = auditService;
        this.lowStockThreshold = lowStockThreshold;
        this.expiryWarningDays = expiryWarningDays;
    }

    @Transactional
    public Sale createSale(SaleRequest request) {
        if (request.quantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        Stock stock = findStock(request);
        if (stock.getQuantity() < request.quantity()) {
            throw new IllegalArgumentException("Insufficient stock");
        }

        stock.setQuantity(stock.getQuantity() - request.quantity());
        stocks.save(stock);

        Sale sale = new Sale();
        sale.setStockId(stock.getDrugID());
        sale.setDrugName(stock.getDrugName());
        sale.setQuantity(request.quantity());
        sale.setUnitPrice(stock.getPrice());
        sale.setTotal(stock.getPrice() * request.quantity());
        sale.setCashier(SecurityContextHolder.getContext().getAuthentication().getName());
        sale.setCustomerName(request.customerName());
        sale.setCustomerContact(request.customerContact());
        sale.setCustomerAddress(request.customerAddress());
        Sale saved = sales.save(sale);
        auditService.record("SALE_CREATED", "Sale " + saved.getId() + " for " + stock.getDrugName());
        return saved;
    }

    private Stock findStock(SaleRequest request) {
        if (request.stockId() != null) {
            return stocks.findById(request.stockId())
                .orElseThrow(() -> new IllegalArgumentException("Stock not found"));
        }
        if (request.barcode() != null && !request.barcode().isBlank()) {
            return stocks.findByBarcode(request.barcode())
                .orElseThrow(() -> new IllegalArgumentException("Barcode not found"));
        }
        throw new IllegalArgumentException("Stock ID or barcode is required");
    }

    public List<AlertResponse> alerts() {
        List<AlertResponse> alerts = new ArrayList<>();
        LocalDate today = LocalDate.now();
        LocalDate warningDate = today.plusDays(expiryWarningDays);
        for (Stock stock : stocks.findAll()) {
            if (stock.getQuantity() <= lowStockThreshold) {
                alerts.add(new AlertResponse("LOW_STOCK",
                    "Only " + stock.getQuantity() + " units remain", stock.getDrugID(), stock.getDrugName()));
            }
            if (stock.getExpiredDate() != null && !stock.getExpiredDate().isBlank()) {
                try {
                    LocalDate expiry = LocalDate.parse(stock.getExpiredDate());
                    if (!expiry.isAfter(today)) {
                        alerts.add(new AlertResponse("EXPIRED", "Stock has expired",
                            stock.getDrugID(), stock.getDrugName()));
                    } else if (!expiry.isAfter(warningDate)) {
                        alerts.add(new AlertResponse("EXPIRING_SOON", "Expires on " + expiry,
                            stock.getDrugID(), stock.getDrugName()));
                    }
                } catch (RuntimeException exception) {
                    alerts.add(new AlertResponse("INVALID_EXPIRY_DATE",
                        "Expiry date is invalid and requires attention",
                        stock.getDrugID(), stock.getDrugName()));
                }
            }
        }
        return alerts;
    }

    public ReportSummary reportSummary() {
        List<Stock> stockList = stocks.findAll();
        Map<String, Long> categories = stockList.stream()
            .collect(Collectors.groupingBy(stock -> stock.getDrugCategory() == null
                ? "Uncategorized" : stock.getDrugCategory(), Collectors.counting()));
        long expired = alerts().stream().filter(alert -> "EXPIRED".equals(alert.type())).count();
        long lowStock = alerts().stream().filter(alert -> "LOW_STOCK".equals(alert.type())).count();
        double salesTotal = sales.findAll().stream().mapToDouble(Sale::getTotal).sum();
        long pending = prescriptions.findAll().stream()
            .filter(prescription -> "PENDING".equals(prescription.getStatus())).count();
        return new ReportSummary(stockList.size(), lowStock, expired, pending, salesTotal, categories);
    }

    public List<SupplierPerformance> supplierPerformance() {
        return suppliers.findAll().stream().map(supplier -> {
            List<Stock> stockList = stocks.findBySupplier(supplier);
            int quantity = stockList.stream().mapToInt(Stock::getQuantity).sum();
            return new SupplierPerformance(supplier.getSupplierID(), supplier.getSupplierName(),
                stockList.size(), quantity);
        }).toList();
    }

    public List<Sale> recentSales() {
        return sales.findTop100ByOrderBySoldAtDesc();
    }

    public Prescription createPrescription(Prescription prescription) {
        if (prescription.getPatientName() == null || prescription.getPatientName().isBlank()
                || prescription.getDrugName() == null || prescription.getDrugName().isBlank()) {
            throw new IllegalArgumentException("Patient and drug names are required");
        }
        Prescription saved = prescriptions.save(prescription);
        auditService.record("PRESCRIPTION_CREATED", "Prescription " + saved.getId());
        return saved;
    }

    public Prescription updatePrescriptionStatus(Long id, String status) {
        Prescription prescription = prescriptions.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Prescription not found"));
        if (!List.of("PENDING", "DISPENSED", "CANCELLED").contains(status)) {
            throw new IllegalArgumentException("Invalid prescription status");
        }
        prescription.setStatus(status);
        Prescription saved = prescriptions.save(prescription);
        auditService.record("PRESCRIPTION_UPDATED", "Prescription " + id + " set to " + status);
        return saved;
    }

    public List<Prescription> prescriptions() {
        return prescriptions.findTop100ByOrderByCreatedAtDesc();
    }

    public List<Supplier> suppliers() {
        return suppliers.findAll();
    }
}
