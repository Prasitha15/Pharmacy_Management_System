package com.pharmacy.management;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.pharmacy.management.models.Stock;
import com.pharmacy.management.repository.SaleRepository;
import com.pharmacy.management.repository.StockRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class InvoiceTests {
    @Autowired
    private MockMvc mvc;
    @Autowired
    private StockRepository stockRepository;
    @Autowired
    private SaleRepository saleRepository;

    @Test
    void createsSaleAndUpdatesStockFromInvoice() throws Exception {
        Stock stock = stock(5);

        mvc.perform(post("/invoice")
                .with(user("pharmacist").roles("PHARMACIST"))
                .with(csrf())
                .param("stockId", stock.getDrugID() + "")
                .param("quantity", "2")
                .param("customerName", "Test customer"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/invoice"))
            .andExpect(flash().attributeExists("sale"));

        assertThat(stockRepository.findById(stock.getDrugID()).orElseThrow().getQuantity()).isEqualTo(3);
        assertThat(saleRepository.findAll()).anyMatch(sale -> sale.getTotal() == 24);
    }

    @Test
    void rejectsInvoiceWhenStockIsInsufficient() throws Exception {
        Stock stock = stock(1);

        mvc.perform(post("/invoice")
                .with(user("pharmacist").roles("PHARMACIST"))
                .with(csrf())
                .param("stockId", stock.getDrugID() + "")
                .param("quantity", "2"))
            .andExpect(status().is3xxRedirection())
            .andExpect(flash().attribute("error", "Insufficient stock"));
    }

    private Stock stock(int quantity) {
        Stock stock = new Stock();
        stock.setDrugName("Invoice medicine");
        stock.setQuantity(quantity);
        stock.setPrice(12);
        stock.setExpiredDate("2099-12-31");
        return stockRepository.save(stock);
    }
}
