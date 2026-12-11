package com.pharmacy.management;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.pharmacy.management.models.Supplier;
import com.pharmacy.management.repository.SupplierRepository;
import com.pharmacy.management.services.SupplierService;

@SpringBootTest
@Transactional
class SupplierServiceTests {
    @Autowired
    private SupplierService supplierService;
    @Autowired
    private SupplierRepository supplierRepository;

    @Test
    void updatesAndListsSuppliers() {
        Supplier supplier = supplierRepository.save(supplier());
        supplier.setSupplierName("Updated supplier");

        supplierService.updateSupplier(supplier);

        assertThat(supplierService.getAllSuppliers())
            .anyMatch(item -> item.getSupplierID().equals(supplier.getSupplierID())
                && "Updated supplier".equals(item.getSupplierName()));
    }

    @Test
    void rejectsUnknownSupplierUpdate() {
        Supplier supplier = supplier();
        supplier.setSupplierID(999999);

        assertThatThrownBy(() -> supplierService.updateSupplier(supplier))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Supplier not found");
    }

    private Supplier supplier() {
        Supplier supplier = new Supplier();
        supplier.setSupplierName("Test supplier");
        supplier.setSupplierEmail("supplier@example.com");
        supplier.setSupplierContact("1234567890");
        return supplier;
    }
}
