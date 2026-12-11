package com.pharmacy.management.DTO;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SaleRequest(Integer stockId, String barcode, @Positive int quantity,
        @Size(max = 100) String customerName,
        @Size(max = 30) String customerContact,
        @Size(max = 255) String customerAddress) {
    public SaleRequest(Integer stockId, String barcode, int quantity) {
        this(stockId, barcode, quantity, null, null, null);
    }
}
