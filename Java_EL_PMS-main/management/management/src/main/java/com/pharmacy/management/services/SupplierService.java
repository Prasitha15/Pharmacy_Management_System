package com.pharmacy.management.services;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import com.pharmacy.management.models.Stock;
import com.pharmacy.management.models.Supplier;
import com.pharmacy.management.repository.StockRepository;
import com.pharmacy.management.repository.SupplierRepository;
@Service
public class SupplierService {	
	    private final SupplierRepository repository;
        private final StockRepository stockRepository;
	    private final ObjectProvider<JavaMailSender> emailSender;

    public SupplierService(SupplierRepository repository, StockRepository stockRepository,
            ObjectProvider<JavaMailSender> emailSender) {
        this.repository = repository;
        this.stockRepository = stockRepository;
        this.emailSender = emailSender;
    }
	    public List<Supplier> filterSuppliersBySupplierName(String keyword) {
	        List<Supplier> allSuppliers = repository.findAll();
	        return allSuppliers.stream()
	            .filter(supplier -> supplier.getSupplierName().toLowerCase().contains(keyword.toLowerCase()))
	            .collect(Collectors.toList());
	    }
	    public void sendSimpleEmail(Supplier supplier, String drugsReq) {
	        JavaMailSender sender = emailSender.getIfAvailable();
	        if (sender == null) {
	            throw new IllegalStateException("Email is not configured");
	        }
	        if (supplier.getSupplierEmail() == null || supplier.getSupplierEmail().isBlank()) {
	            throw new IllegalArgumentException("Supplier email is required");
	        }
	        if (drugsReq == null || drugsReq.isBlank()) {
	            throw new IllegalArgumentException("Drug request is required");
	        }
	        SimpleMailMessage message = new SimpleMailMessage();
	        message.setTo(supplier.getSupplierEmail());
	        
	        String mailBody = "Dear " + supplier.getSupplierName() + ",\n\n" +
	                          "We are contacting you regarding a request for the following Medical drugs:\n" +
	                          drugsReq + "\n\n" +
	                          "Please let us know the availability and pricing for these drugs at your earliest convenience.\n\n" +
	                          "Thank you,\n" +
	                          "+PharmaPlus+";
	        
	        message.setText(mailBody);
	        message.setSubject("Medical Drug Request");
	        sender.send(message);
	    }
    public void updateSupplier(Supplier supplier) {
        if (supplier.getSupplierID() == null || !repository.existsById(supplier.getSupplierID())) {
            throw new IllegalArgumentException("Supplier not found");
        }
        repository.save(supplier);
    }
    public List<Supplier> getAllSuppliers() {
        return repository.findAll();
    }
	public List<Supplier> getAllSuppliersWithQuantity() {
		List<Supplier> suppliers = repository.findAll();
		suppliers.forEach(supplier -> {
			int totalQuantity = stockRepository.findBySupplier(supplier)
				.stream()
				.mapToInt(Stock::getQuantity)
				.sum();
			supplier.setTotalQuantitySupplied(totalQuantity);
		});	
		return suppliers;
	}
}

