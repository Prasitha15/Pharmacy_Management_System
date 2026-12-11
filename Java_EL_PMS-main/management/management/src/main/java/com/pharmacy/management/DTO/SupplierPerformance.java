package com.pharmacy.management.DTO;

public record SupplierPerformance(Integer supplierId, String supplierName, long productCount,
        int quantitySupplied) {
}
