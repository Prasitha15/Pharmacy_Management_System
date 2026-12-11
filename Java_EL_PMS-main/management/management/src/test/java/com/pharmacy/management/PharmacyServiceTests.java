package com.pharmacy.management;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import com.pharmacy.management.DTO.SaleRequest;
import com.pharmacy.management.DTO.AlertResponse;
import com.pharmacy.management.models.Sale;
import com.pharmacy.management.models.Stock;
import com.pharmacy.management.repository.AuditLogRepository;
import com.pharmacy.management.repository.SaleRepository;
import com.pharmacy.management.repository.StockRepository;
import com.pharmacy.management.services.PharmacyService;

@SpringBootTest
@Transactional
class PharmacyServiceTests {
    @Autowired
    private PharmacyService pharmacyService;
    @Autowired
    private StockRepository stockRepository;
    @Autowired
    private SaleRepository saleRepository;
    @Autowired
    private AuditLogRepository auditLogRepository;

    @Test
    @WithMockUser(username = "pharmacist", roles = "PHARMACIST")
    void createsSaleAndUpdatesStock() {
        Stock stock = stock("MED-001", 5, 10);

        Sale sale = pharmacyService.createSale(new SaleRequest(stock.getDrugID(), null, 2));

        assertThat(sale.getTotal()).isEqualTo(20);
        assertThat(stockRepository.findById(stock.getDrugID()).orElseThrow().getQuantity()).isEqualTo(3);
        assertThat(saleRepository.findById(sale.getId())).isPresent();
        assertThat(auditLogRepository.findAll()).anyMatch(log -> "SALE_CREATED".equals(log.getAction()));
    }

    @Test
    @WithMockUser(username = "pharmacist", roles = "PHARMACIST")
    void rejectsSaleWhenStockIsInsufficient() {
        Stock stock = stock("MED-002", 1, 10);

        assertThatThrownBy(() -> pharmacyService.createSale(new SaleRequest(stock.getDrugID(), null, 2)))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Insufficient stock");
    }

    @Test
    void generatesLowStockExpiredAndInvalidDateAlerts() {
        Stock expired = stock("MED-003", 5, 10);
        expired.setExpiredDate("2020-01-01");
        stockRepository.save(expired);

        Stock invalidDate = stock("MED-004", 20, 10);
        invalidDate.setExpiredDate("not-a-date");
        stockRepository.save(invalidDate);

        assertThat(pharmacyService.alerts())
            .extracting(AlertResponse::type)
            .contains("LOW_STOCK", "EXPIRED", "INVALID_EXPIRY_DATE");
    }

    private Stock stock(String barcode, int quantity, int price) {
        Stock stock = new Stock();
        stock.setDrugName("Test medicine");
        stock.setBarcode(barcode);
        stock.setQuantity(quantity);
        stock.setPrice(price);
        stock.setExpiredDate("2099-12-31");
        return stockRepository.save(stock);
    }
}
