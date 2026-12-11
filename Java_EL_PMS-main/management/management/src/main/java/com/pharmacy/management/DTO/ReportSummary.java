package com.pharmacy.management.DTO;

import java.util.Map;

public record ReportSummary(long totalDrugs, long lowStockDrugs, long expiredDrugs,
        long pendingPrescriptions, double salesTotal, Map<String, Long> categoryDistribution) {
}
