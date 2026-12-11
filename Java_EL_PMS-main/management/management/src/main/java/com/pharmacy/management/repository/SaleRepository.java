package com.pharmacy.management.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pharmacy.management.models.Sale;

public interface SaleRepository extends JpaRepository<Sale, Long> {
    List<Sale> findTop100ByOrderBySoldAtDesc();
}
